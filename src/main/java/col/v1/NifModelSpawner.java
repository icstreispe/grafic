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
import com.jme3.scene.*;
import com.jme3.texture.Texture;
import com.jme3.util.BufferUtils;
import lombok.RequiredArgsConstructor;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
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

    private final Map<ModelSpec, Spatial> cache = new HashMap<>();
    private final Map<String, Texture> textureCache = new HashMap<>();
    private final Map<String, String> textureIndex = new HashMap<>();
    private boolean indexed = false;

    public Spatial spawn(ModelSpec spec, Vector3f position) {
        if (spec == null || spec.getNifPath() == null) return null;
        Spatial prototype = getOrLoad(spec);
        if (prototype == null) return null;

        Spatial clone = prototype.clone(false);
        clone.setLocalTranslation(position);
        return clone;
    }

    private Spatial getOrLoad(ModelSpec spec) {
        if (cache.containsKey(spec)) return cache.get(spec);
        try {
            Spatial raw = loadExactModel(spec);
            if (raw == null) { cache.put(spec, null); return null; }

            Node wrapper = new Node("wrapper_" + spec.name());
            wrapper.attachChild(raw);
            raw.setLocalRotation(new Quaternion().fromAngles(spec.getRotXDeg() * FastMath.DEG_TO_RAD, 0, 0));
            wrapper.updateGeometricState();

            if (wrapper.getWorldBound() == null) { cache.put(spec, null); return null; }

            float finalScale = computeAutoScale(spec, wrapper);
            wrapper.setLocalScale(finalScale);
            wrapper.updateGeometricState();
            centerModelOnGround(raw, wrapper, finalScale);

            cache.put(spec, wrapper);
            return wrapper;
        } catch (Exception e) {
            cache.put(spec, null);
            return null;
        }
    }

    private float computeAutoScale(ModelSpec spec, Spatial wrapper) {
        if (spec.isFeature()) return spec.getScale();
        float finalScale = spec.getScale();
        if (wrapper.getWorldBound() instanceof BoundingBox box) {
            float maxDim = Math.max(box.getXExtent() * 2f, Math.max(box.getYExtent() * 2f, box.getZExtent() * 2f));
            float targetMax = TerrainSampler.TILE_SIZE * 0.68f;
            if (maxDim > 0.001f && maxDim * finalScale > targetMax) finalScale = targetMax / maxDim;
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

    private Spatial loadExactModel(ModelSpec spec) throws IOException {
        File nifFile = findCaseInsensitiveFile(spec.getNifPath());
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
            String texCandidate = resolveCandidateTextureName(sub.textureName, headerTextures, idx++);
            Geometry geom = new Geometry(nifFile.getName() + "_part" + idx, mesh);
            geom.setMaterial(createTexturedMaterial(spec, nifFile.getParentFile(), texCandidate));
            modelNode.attachChild(geom);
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
            Matcher m = TEX_PATTERN.matcher(new String(buf, StandardCharsets.ISO_8859_1));
            while (m.find()) {
                String candidate = m.group(1);
                String low = candidate.toLowerCase();
                if (low.contains("shadow") || low.contains("gloss") || low.contains("env")
                        || low.contains("mask") || low.contains("spec") || low.contains("normal")) continue;
                if (!found.contains(candidate)) found.add(candidate);
            }
        } catch (IOException ignored) {}
        return found;
    }

    private Material createTexturedMaterial(ModelSpec spec, File modelDir, String texName) {
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);

        Texture tex = resolveTexture(modelDir, texName);
        if (tex == null && spec.isFeature()) tex = resolveTexture(modelDir, "Trees_1024.dds");

        if (tex != null) {
            mat.setTexture("DiffuseMap", tex);
            mat.setColor("Diffuse", ColorRGBA.White);
            mat.setColor("Ambient", ColorRGBA.White);
            mat.setFloat("AlphaDiscardThreshold", 0.42f);
            mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);
        } else {
            ColorRGBA base = (spec.getColor() != null) ? spec.getColor() : FALLBACK_DIFFUSE;
            mat.setColor("Diffuse", base);
            mat.setColor("Ambient", base.mult(0.85f));
        }
        return mat;
    }


    private Mesh createJmeMesh(SimpleNifParser.NifSubMesh sub) {
        if (sub == null || sub.vertices == null || sub.vertices.length < 9 || sub.indices == null || sub.indices.length < 3) return null;
        int vertCount = sub.vertices.length / 3;
        for (int idx : sub.indices) if (idx < 0 || idx >= vertCount) return null;

        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(sub.vertices));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(sub.indices));
        if (sub.normals != null && sub.normals.length == sub.vertices.length)
            mesh.setBuffer(VertexBuffer.Type.Normal, 3, BufferUtils.createFloatBuffer(sub.normals));
        if (sub.uvs != null && sub.uvs.length == vertCount * 2)
            mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(sub.uvs));
        mesh.updateBound();
        return mesh;
    }

    public Texture resolveTexture(File modelDir, String texName) {
        if (texName == null || texName.isBlank()) return null;
        String cleanName = new File(texName.replace("\\", "/")).getName().toLowerCase();
        if (textureCache.containsKey(cleanName)) return textureCache.get(cleanName);

        ensureTexturesIndexed();
        String relPath = resolveRelativeArtPath(modelDir, cleanName);
        if (relPath == null) { textureCache.put(cleanName, null); return null; }

        try {
            Texture tex = assetManager.loadTexture(new TextureKey(relPath, false));
            tex.setWrap(Texture.WrapMode.Repeat);
            tex.setMagFilter(Texture.MagFilter.Bilinear);
            tex.setMinFilter(Texture.MinFilter.Trilinear);
            textureCache.put(cleanName, tex);
            return tex;
        } catch (Exception e) {
            textureCache.put(cleanName, null);
            return null;
        }
    }

    private String resolveRelativeArtPath(File modelDir, String cleanName) {
        File local = findFileInFolderIgnoreCase(modelDir, cleanName);
        if (local != null) {
            Path localPath = local.toPath().toAbsolutePath();
            for (String rootStr : artRoots) {
                Path rootPath = Paths.get(rootStr).toAbsolutePath();
                if (localPath.startsWith(rootPath)) return rootPath.relativize(localPath).toString().replace("\\", "/");
            }
        }
        return textureIndex.get(cleanName);
    }

    private void ensureTexturesIndexed() {
        if (indexed) return;
        indexed = true;
        for (String rootStr : artRoots) {
            Path root = Paths.get(rootStr).toAbsolutePath();
            if (!Files.exists(root)) continue;
            try (Stream<Path> walk = Files.walk(root)) {
                walk.filter(Files::isRegularFile)
                    .filter(p -> isImageFile(p.getFileName().toString().toLowerCase()))
                    .filter(p -> !p.toString().toLowerCase().contains("buttons"))
                    .forEach(p -> textureIndex.putIfAbsent(
                        p.getFileName().toString().toLowerCase(),
                            root.relativize(p.toAbsolutePath()).toString().replace("\\", "/")
                            ));
            } catch (IOException ignored) {}
        }
    }
    private static boolean isImageFile(String name) {
        return name.endsWith(".dds") || name.endsWith(".tga") || name.endsWith(".bmp");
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
    private static File findFileInFolderIgnoreCase(File folder, String targetName) {
        if (folder == null || !folder.isDirectory()) return null;
        File[] files = folder.listFiles();
        if (files == null) return null;
        for (File f : files) if (f.getName().equalsIgnoreCase(targetName)) return f;
        return null;
    }
}