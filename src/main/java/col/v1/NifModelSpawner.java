package col.v1;

import com.jme3.asset.AssetManager;
import com.jme3.asset.TextureKey;
import com.jme3.bounding.BoundingBox;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer;
import com.jme3.texture.Texture;
import com.jme3.util.BufferUtils;
import lombok.RequiredArgsConstructor;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class NifModelSpawner {

    private static final Pattern TEX_PATTERN = Pattern.compile("([a-zA-Z0-9_\\-./\\\\]+\\.(?:dds|tga|bmp))", Pattern.CASE_INSENSITIVE);
    private static final ColorRGBA FALLBACK_DIFFUSE = new ColorRGBA(0.55f, 0.45f, 0.32f, 1f);

    private final AssetManager assetManager;
    private final List<String> artRoots;

    private final Map<MapItemType, Spatial> cache = new HashMap<>();
    private final Map<String, Texture> textureCache = new HashMap<>();
    private final Map<String, String> textureIndex = new HashMap<>();
    private final Set<String> warnedTypes = new HashSet<>();
    private boolean indexed = false;

    public Spatial spawn(String rawType, Vector3f position) {
        MapItemType type = MapItemType.fromString(rawType);
        if (type == MapItemType.UNKNOWN) {
            if (rawType != null && !rawType.isBlank() && warnedTypes.add(rawType)) {
                System.out.println("Tip neconfigurat in MapItemType: " + rawType);
            }
            return null;
        }
        return spawn(type, position);
    }

    public Spatial spawn(MapItemType type, Vector3f position) {
        if (type == null || type.nifPath == null) return null;
        Spatial prototype = getOrLoad(type);
        if (prototype == null) return null;

        Spatial clone = prototype.clone(false);
        clone.setLocalTranslation(position);
        return clone;
    }

    private Spatial getOrLoad(MapItemType type) {
        if (cache.containsKey(type)) return cache.get(type);
        try {
            Spatial raw = loadExactModel(type);
            if (raw == null) { cache.put(type, null); return null; }

            Node wrapper = new Node("wrapper_" + type.name());
            wrapper.attachChild(raw);
            raw.setLocalRotation(new Quaternion().fromAngles(type.rotXDeg * FastMath.DEG_TO_RAD, 0, 0));
            wrapper.updateGeometricState();

            if (wrapper.getWorldBound() == null) { cache.put(type, null); return null; }

            float finalScale = computeAutoScale(type, wrapper);
            wrapper.setLocalScale(finalScale);
            wrapper.updateGeometricState();
            centerModelOnGround(raw, wrapper, finalScale);

            cache.put(type, wrapper);
            return wrapper;
        } catch (Exception e) {
            cache.put(type, null);
            return null;
        }
    }

    private float computeAutoScale(MapItemType type, Spatial wrapper) {
        if (type.name().startsWith("FEATURE_")) return type.scale;
        float finalScale = type.scale;
        if (wrapper.getWorldBound() instanceof BoundingBox box) {
            float maxDim = Math.max(box.getXExtent() * 2f, Math.max(box.getYExtent() * 2f, box.getZExtent() * 2f));
            float targetMax = MapMeshBuilder.TILE_SIZE * 0.68f;
            if (maxDim > 0.001f && maxDim * finalScale > targetMax) {
                finalScale = targetMax / maxDim;
            }
        }
        return finalScale;
    }

    private void centerModelOnGround(Spatial raw, Node wrapper, float finalScale) {
        if (wrapper.getWorldBound() instanceof BoundingBox box) {
            float cx = box.getCenter().x;
            float cz = box.getCenter().z;
            float minY = box.getCenter().y - box.getYExtent();
            raw.move(-cx / finalScale, -minY / finalScale, -cz / finalScale);
        }
    }

    private Spatial loadExactModel(MapItemType type) throws IOException {
        File nifFile = findCaseInsensitiveFile(type.nifPath);
        if (nifFile == null) return null;

        List<String> headerTextures = extractTexturesFromNifHeader(nifFile);
        SimpleNifParser.NifData nifData;
        try (FileInputStream fis = new FileInputStream(nifFile)) {
            nifData = SimpleNifParser.parse(fis);
        }
        if (nifData == null || nifData.meshes.isEmpty()) return null;

        Node modelNode = new Node(nifFile.getName());
        int idx = 0;
        for (SimpleNifParser.NifSubMesh sub : nifData.meshes) {
            Mesh mesh = createJmeMesh(sub);
            if (mesh == null) continue;

            String texCandidate = resolveCandidateTextureName(sub.textureName, headerTextures, idx);
            Geometry geom = new Geometry(nifFile.getName() + "_part" + idx, mesh);
            Material mat = createTexturedMaterial(type, nifFile.getParentFile(), texCandidate);
            geom.setMaterial(mat);
            if (mat.getTextureParam("DiffuseMap") != null) {
                geom.setQueueBucket(RenderQueue.Bucket.Transparent);
            }
            modelNode.attachChild(geom);
            idx++;
        }
        return modelNode.getQuantity() > 0 ? modelNode : null;
    }

    private String resolveCandidateTextureName(String subTex, List<String> headerTextures, int meshIdx) {
        if (subTex != null && !subTex.isBlank()) return subTex;
        if (headerTextures.isEmpty()) return null;
        return headerTextures.get(Math.min(meshIdx, headerTextures.size() - 1));
    }

    private List<String> extractTexturesFromNifHeader(File nifFile) {
        List<String> found = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(nifFile)) {
            byte[] buf = fis.readNBytes(24576);
            String ascii = new String(buf, StandardCharsets.ISO_8859_1);
            Matcher m = TEX_PATTERN.matcher(ascii);
            while (m.find()) {
                String candidate = m.group(1);
                if (!found.contains(candidate)) found.add(candidate);
            }
        } catch (IOException ignored) {}
        return found;
    }

    private Material createTexturedMaterial(MapItemType type, File modelDir, String texName) {
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);

        Texture tex = resolveTexture(modelDir, texName);
        if (tex == null && type.name().startsWith("FEATURE_")) {
            tex = resolveTexture(modelDir, "Trees_1024.dds");
        }

        if (tex != null) {
            mat.setTexture("DiffuseMap", tex);
            mat.setColor("Diffuse", ColorRGBA.White);
            mat.setColor("Ambient", ColorRGBA.White);
            mat.setFloat("AlphaDiscardThreshold", 0.42f);
            mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);
        } else {
            ColorRGBA base = (type.color != null) ? type.color : FALLBACK_DIFFUSE;
            mat.setColor("Diffuse", base);
            mat.setColor("Ambient", base.mult(0.85f));
        }
        return mat;
    }

    private Mesh createJmeMesh(SimpleNifParser.NifSubMesh sub) {
        if (sub == null || sub.vertices == null || sub.vertices.length < 9 || sub.indices == null || sub.indices.length < 3) {
            return null;
        }
        int vertCount = sub.vertices.length / 3;
        for (int idx : sub.indices) {
            if (idx < 0 || idx >= vertCount) return null;
        }
        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(sub.vertices));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(sub.indices));
        if (sub.normals != null && sub.normals.length == sub.vertices.length) {
            mesh.setBuffer(VertexBuffer.Type.Normal, 3, BufferUtils.createFloatBuffer(sub.normals));
        }
        if (sub.uvs != null && sub.uvs.length == vertCount * 2) {
            mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(sub.uvs));
        }
        mesh.updateBound();
        return mesh;
    }

    public Texture resolveTexture(File modelDir, String texName) {
        if (texName == null || texName.isBlank()) return null;
        String cleanName = new File(texName.replace("\\", "/")).getName().toLowerCase();
        if (textureCache.containsKey(cleanName)) return textureCache.get(cleanName);

        ensureTexturesIndexed();
        File local = findFileInFolderIgnoreCase(modelDir, cleanName);
        String resolvedPath = (local != null) ? local.getAbsolutePath() : textureIndex.get(cleanName);
        if (resolvedPath == null) { textureCache.put(cleanName, null); return null; }

        try {
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(new File(resolvedPath));
            if (img != null) {
                com.jme3.texture.Image jmeImg = new com.jme3.texture.plugins.AWTLoader().load(img, true);
                Texture tex = new com.jme3.texture.Texture2D(jmeImg);
                tex.setWrap(Texture.WrapMode.Repeat);
                tex.setMagFilter(Texture.MagFilter.Bilinear);
                tex.setMinFilter(Texture.MinFilter.Trilinear);
                textureCache.put(cleanName, tex);
                return tex;
            }
        } catch (Exception ignored) {}

        try {
            TextureKey key = new TextureKey(resolvedPath, false);
            key.setGenerateMips(true);
            Texture tex = assetManager.loadTexture(key);
            tex.setWrap(Texture.WrapMode.Repeat);
            textureCache.put(cleanName, tex);
            return tex;
        } catch (Exception e) {
            textureCache.put(cleanName, null);
            return null;
        }
    }

    private void ensureTexturesIndexed() {
        if (indexed) return;
        indexed = true;
        for (String rootStr : artRoots) {
            Path root = Paths.get(rootStr);
            if (!Files.exists(root)) continue;
            try (Stream<Path> walk = Files.walk(root)) {
                walk.filter(Files::isRegularFile)
                        .filter(p -> {
                            String n = p.getFileName().toString().toLowerCase();
                            return n.endsWith(".dds") || n.endsWith(".tga") || n.endsWith(".bmp");
                        })
                        .forEach(p -> textureIndex.putIfAbsent(p.getFileName().toString().toLowerCase(), p.toAbsolutePath().toString()));
                textureIndex.keySet().stream()
                        .filter(k -> k.contains("tree") || k.contains("forest") || k.contains("jungle") || k.contains("grass"))
                        .sorted()
                        .forEach(k -> System.out.println("TEX GASITA: " + k + " -> " + textureIndex.get(k)));
            } catch (IOException ignored) {}
        }
    }
    private File findCaseInsensitiveFile(String relativePath) {
        String[] parts = relativePath.replace("\\", "/").split("/");
        for (String rootStr : artRoots) {
            File current = new File(rootStr);
            for (String part : parts) {
                current = findFileInFolderIgnoreCase(current, part);
                if (current == null) break;
            }
            if (current != null && current.isFile()) return current;
        }
        return null;
    }
    private File findFileInFolderIgnoreCase(File folder, String targetName) {
        if (folder == null || !folder.isDirectory()) return null;
        File[] files = folder.listFiles();
        if (files == null) return null;
        for (File f : files) {
            if (f.getName().equalsIgnoreCase(targetName)) return f;
        }
        return null;
    }
}