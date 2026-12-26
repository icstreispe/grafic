package col.v1;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.scene.*;
import com.jme3.texture.Image;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.util.BufferUtils;
import lombok.RequiredArgsConstructor;

import java.nio.ByteBuffer;

@RequiredArgsConstructor
public class TerrainRenderer implements ObjectRenderer {

    private final AssetManager assetManager;
    private final TerrainSampler sampler;
    private final NifModelSpawner spawner;

    @Override
    public Spatial build() {
        int w = sampler.mapData.width, h = sampler.mapData.height;
        Mesh mesh = buildContinuousMesh(w, h);
        Geometry geom = new Geometry("Terrain_Splatted", mesh);
        geom.setMaterial(createSplatMaterial(w, h));

        Node group = new Node("TerrainGroup");
        group.attachChild(geom);
        return group;
    }

    private Mesh buildContinuousMesh(int w, int h) {
        int cols = w + 1, rows = h + 1;
        Vector3f[] verts = sampleVertices(cols, rows);
        Vector2f[] uvs = sampleUvs(cols, rows, w, h);
        int[] indices = buildIndices(w, h, cols);

        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(verts));
        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(uvs));
        mesh.setBuffer(VertexBuffer.Type.Normal, 3, BufferUtils.createFloatBuffer(computeNormals(verts, indices)));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(indices));
        mesh.updateBound();
        return mesh;
    }

    private Vector3f[] sampleVertices(int cols, int rows) {
        Vector3f[] v = new Vector3f[cols * rows];
        for (int cy = 0; cy < rows; cy++)
            for (int cx = 0; cx < cols; cx++)
                v[cy * cols + cx] = sampler.cornerPos(cx, cy, 0f);
        return v;
    }

    private Vector2f[] sampleUvs(int cols, int rows, int w, int h) {
        Vector2f[] uv = new Vector2f[cols * rows];
        for (int cy = 0; cy < rows; cy++)
            for (int cx = 0; cx < cols; cx++)
                uv[cy * cols + cx] = new Vector2f((float) cx / w, 1f - (float) cy / h);
        return uv;
    }

    private Material createSplatMaterial(int w, int h) {
        Material mat = new Material(assetManager, "Common/MatDefs/Terrain/TerrainLighting.j3md");
        mat.setTexture("AlphaMap", buildSplatAlphaMap(w, h));
        bindLayer(mat, "DiffuseMap",   "DiffuseMap_0_scale", MapItemType.TERRAIN_GRASS.textureName,  w * 0.35f);
        bindLayer(mat, "DiffuseMap_1", "DiffuseMap_1_scale", MapItemType.TERRAIN_PLAINS.textureName, w * 0.35f);
        bindLayer(mat, "DiffuseMap_2", "DiffuseMap_2_scale", MapItemType.TERRAIN_OCEAN.textureName,  w * 0.35f);
        bindLayer(mat, "DiffuseMap_3", "DiffuseMap_3_scale", MapItemType.TERRAIN_PEAK.textureName,   w * 0.35f);
        return mat;
    }

    private void bindLayer(Material mat, String mapParam, String scaleParam, String texName, float scale) {
        Texture tex = spawner.resolveTexture(null, texName);
        if (tex != null) mat.setTexture(mapParam, tex);
        mat.setFloat(scaleParam, scale);
    }

    private Texture2D buildSplatAlphaMap(int w, int h) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int y = h - 1; y >= 0; y--) {
            for (int x = 0; x < w; x++) {
                ColorRGBA weights = computePlotWeights(sampler.getPlot(x, y));
                buf.put((byte) (weights.r * 255)).put((byte) (weights.g * 255))
                   .put((byte) (weights.b * 255)).put((byte) (weights.a * 255));
            }
        }
        buf.flip();
        Texture2D tex = new Texture2D(new Image(Image.Format.RGBA8, w, h, buf, ColorSpace.Linear));
        tex.setMagFilter(Texture.MagFilter.Bilinear);
        tex.setMinFilter(Texture.MinFilter.BilinearNoMipMaps);
        return tex;
    }

    private ColorRGBA computePlotWeights(Plot p) {
        if (p == null) return new ColorRGBA(1f, 0f, 0f, 0f);
        if (sampler.isWater(p)) return new ColorRGBA(0f, 0f, 1f, 0f);
        if (p.plotType == PlotType.PEAK) return new ColorRGBA(0f, 0f, 0f, 1f);
        if ("TERRAIN_DESERT".equals(p.terrainType) || "TERRAIN_PLAINS".equals(p.terrainType)
                || "TERRAIN_SAVANNAH".equals(p.terrainType) || p.plotType == PlotType.HILLS) {
            return new ColorRGBA(0.20f, 0.80f, 0f, 0f);
        }
        return new ColorRGBA(1f, 0f, 0f, 0f);
    }


    private int[] buildIndices(int w, int h, int cols) {
        int[] idx = new int[w * h * 6];
        int p = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int v01 = y * cols + x, v11 = v01 + 1, v00 = (y + 1) * cols + x, v10 = v00 + 1;
                idx[p++] = v00; idx[p++] = v01; idx[p++] = v10;
                idx[p++] = v10; idx[p++] = v01; idx[p++] = v11;
            }
        }
        return idx;
    }

    private Vector3f[] computeNormals(Vector3f[] verts, int[] indices) {
        Vector3f[] normals = new Vector3f[verts.length];
        for (int i = 0; i < normals.length; i++) normals[i] = new Vector3f();
        for (int i = 0; i < indices.length; i += 3) {
            Vector3f n = verts[indices[i + 1]].subtract(verts[indices[i]]).crossLocal(verts[indices[i + 2]].subtract(verts[indices[i]]));
            if (n.y < 0) n.negateLocal();
            normals[indices[i]].addLocal(n); normals[indices[i + 1]].addLocal(n); normals[indices[i + 2]].addLocal(n);
        }
        for (Vector3f n : normals) n.normalizeLocal();
        return normals;
    }
}
