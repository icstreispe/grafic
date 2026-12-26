package col.v1;

import com.jme3.asset.*;
import com.jme3.material.Material;
import com.jme3.material.RenderState.FaceCullMode;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.scene.*;
import com.jme3.scene.VertexBuffer.Type;
import com.jme3.texture.Texture;
import com.jme3.util.BufferUtils;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class CivNifLoader implements AssetLoader {

    // Index global cu toate texturile .dds găsite în folderele Art (nume_lowercase -> cale_relativa)
    private static final Map<String, String> globalDdsIndex = new HashMap<>();
    private static boolean indexed = false;

    public static void indexArtFolders(String... artRoots) {
        if (indexed) return; // <--- ASTA lipsea! Scanează hard-disk-ul O SINGURĂ DATĂ!
        globalDdsIndex.clear();
        for (String root : artRoots) {
            File rootDir = new File(root);
            if (rootDir.exists()) {
                scanForDds(rootDir, rootDir);
            }
        }
        indexed = true;
        System.out.println("Indexate " + globalDdsIndex.size() + " texturi .dds din folderele Art.");
    }

    private static void scanForDds(File baseDir, File current) {
        File[] files = current.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                scanForDds(baseDir, f);
            } else if (f.getName().toLowerCase().endsWith(".dds")) {
                String rel = baseDir.toURI().relativize(f.toURI()).getPath();
                // Nu suprascriem dacă modul a înregistrat deja textura (primul folder are prioritate)
                globalDdsIndex.putIfAbsent(f.getName().toLowerCase(), rel);
            }
        }
    }

    @Override
    public Object load(AssetInfo assetInfo) throws IOException {
        AssetManager assetManager = assetInfo.getManager();
        String folderPath = assetInfo.getKey().getFolder();

        try (InputStream is = assetInfo.openStream()) {
            SimpleNifParser.NifData nif = SimpleNifParser.parse(is);
            Node root = new Node(assetInfo.getKey().getName());

            for (SimpleNifParser.NifSubMesh sub : nif.meshes) {
                if (sub.vertices == null || sub.indices == null || sub.indices.length == 0) continue; // <-- sare peste nodurile fără triunghiuri!

                Mesh mesh = new Mesh();
                mesh.setBuffer(Type.Position, 3, BufferUtils.createFloatBuffer(sub.vertices));
                if (sub.normals != null) {
                    mesh.setBuffer(Type.Normal, 3, BufferUtils.createFloatBuffer(sub.normals));
                }
                if (sub.uvs != null) {
                    mesh.setBuffer(Type.TexCoord, 2, BufferUtils.createFloatBuffer(sub.uvs));
                }
                mesh.setBuffer(Type.Index, 3, BufferUtils.createIntBuffer(sub.indices));
                mesh.updateBound();

                Texture tex = resolveTexture(assetManager, folderPath, sub.textureName);
                // Ignorăm DOAR planul de umbră pătrat de sub animale!
                if (sub.textureName != null && sub.textureName.toLowerCase().contains("shadow")) {
                    continue;
                }
                Geometry geom = new Geometry("nif_part", mesh);
                Material mat;
                if (tex != null) {
                    mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
                    mat.setTexture("ColorMap", tex);
                    mat.setFloat("AlphaDiscardThreshold", 0.45f);
                    mat.getAdditionalRenderState().setFaceCullMode(FaceCullMode.Off);
                } else {
                    mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
                    mat.setBoolean("UseMaterialColors", true);
                    mat.setColor("Diffuse", new ColorRGBA(0.14f, 0.45f, 0.12f, 1f));
                    mat.setColor("Ambient", new ColorRGBA(0.10f, 0.32f, 0.08f, 1f));
                    mat.getAdditionalRenderState().setFaceCullMode(FaceCullMode.Off);
                }

                geom.setMaterial(mat);
                root.attachChild(geom);
            }

            // Rotim din Z-up (Civ4) în Y-up (jME)
            root.rotate(-FastMath.HALF_PI, 0, 0);
            // Aliniem baza modelului exact pe sol (Y = 0) ca să nu plutească și să nu intre sub pământ!
            root.updateGeometricState();
            if (root.getWorldBound() instanceof com.jme3.bounding.BoundingBox box) {
                float minY = box.getCenter().y - box.getYExtent();
                root.move(0, -minY, 0);
            }

            return root;
        }
    }

    private Texture resolveTexture(AssetManager assetManager, String folderPath, String rawTexName) {
        if (rawTexName == null) return null;
        String ddsName = rawTexName.replace(".tga", ".dds").replace(".bmp", ".dds")
                                   .replace(".TGA", ".dds").replace(".BMP", ".dds");

        // 1. Încercăm direct în folderul modelului .nif
        try {
            return assetManager.loadTexture(folderPath + ddsName);
        } catch (Exception ignored) {}

        // 2. Căutăm în indexul global (indiferent de folder sau majuscule)
        String indexedPath = globalDdsIndex.get(ddsName.toLowerCase());
        if (indexedPath != null) {
            try {
                return assetManager.loadTexture(indexedPath);
            } catch (Exception ignored) {}
        }

        return null;
    }
}
