package col.v1;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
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
import java.util.Arrays;
import java.util.function.BiFunction;
import java.util.stream.IntStream;

@RequiredArgsConstructor
public class TerrainRenderer implements ObjectRenderer {

    private static final int MESH_SUBDIV = 4;
    private static final int ALPHA_SUBDIV = 8;

    private static final String[] LAYER_TEXTURES = {
        "GrassGRIDS.dds",               // 0: Grass
        "plainsgrids.dds",              // 1: Plains / Prairie / Savannah
        "desertgrids.dds",              // 2: Desert
        "Shallow_Coast_Detail.dds",     // 3: Shallow Coast / Reef
        "OceanDETAIL.dds",              // 4: Coast / Ocean / High Seas
        "hillgrids.dds",                // 5: Hills
        "peakgrids.dds",                // 6: Peaks
        "marshgrids.dds"                // 7: Marsh / Swamp
    };

    private final AssetManager assetManager;
    private final TerrainSampler sampler;
    private final NifModelSpawner spawner;

    @Override
    public Spatial build() {
        int w = sampler.mapData.width, h = sampler.mapData.height;
        Geometry terrain = new Geometry("Terrain_Surface", buildSubdividedMesh(w, h));
        terrain.setMaterial(createCivTerrainMaterial(w, h));

        Node group = new Node("TerrainGroup");
        group.attachChild(terrain);
        return group;
    }

    private Material createCivTerrainMaterial(int w, int h) {
        Material mat = new Material(assetManager, "MatDefs/CivTerrain.j3md");
        mat.setTexture("AlphaMap", buildAlphaMap(w, h, 0));
        mat.setTexture("AlphaMap_1", buildAlphaMap(w, h, 4));
        mat.setFloat("TileScale", TerrainSampler.TILE_SIZE * 1.4f);
        mat.setFloat("DetailScale", TerrainSampler.TILE_SIZE * 0.85f);

        bindOptionalTex(mat, "DetailLand", "GrassDETAIL.dds");
        bindOptionalTex(mat, "DetailWater", "OceanDETAIL.dds");
        bindOptionalTex(mat, "DetailPeak", "PeakDETAIL.dds");
        IntStream.range(0, LAYER_TEXTURES.length).forEach(i -> bindLayerTex(mat, i));
        return mat;
    }

    private void bindLayerTex(Material mat, int i) {
        String param = (i == 0) ? "DiffuseMap" : "DiffuseMap_" + i;
        Texture tex = spawner.resolveTexture(null, LAYER_TEXTURES[i]);
        if (tex == null) tex = spawner.resolveTexture(null, "OceanDETAIL.dds");
        if (tex != null) mat.setTexture(param, tex);
    }

    private void bindOptionalTex(Material mat, String param, String texName) {
        Texture tex = spawner.resolveTexture(null, texName);
        if (tex != null) mat.setTexture(param, tex);
    }

    private Texture2D buildAlphaMap(int w, int h, int offset) {
        int aw = w * ALPHA_SUBDIV, ah = h * ALPHA_SUBDIV;
        float[][] raw = sampleLayerWeights(w, h, aw, ah, offset);
        return uploadAlphaTexture(blurGrid(raw, aw, ah), aw, ah);
    }

    private float[][] sampleLayerWeights(int w, int h, int aw, int ah, int offset) {
        float[][] raw = new float[aw * ah][4];
        for (int cy = 0; cy < ah; cy++) {
            for (int cx = 0; cx < aw; cx++) {
                float fx = (cx + 0.5f) / ALPHA_SUBDIV, fy = (cy + 0.5f) / ALPHA_SUBDIV;
                float warpX = (float) (Math.sin(fy * 3.1f) * 0.14f + Math.cos(fx * 5.7f + fy * 4.3f) * 0.08f);
                float warpY = (float) (Math.cos(fx * 3.1f) * 0.14f + Math.sin(fx * 4.3f - fy * 5.7f) * 0.08f);
                Plot p = sampler.getPlot(clamp(0, w - 1, (int) Math.floor(fx + warpX)),
                                         clamp(0, h - 1, (int) Math.floor(fy + warpY)));
                int layer = resolveLayer(p);
                if (layer >= offset && layer < offset + 4) raw[cy * aw + cx][layer - offset] = 1f;
            }
        }
        return raw;
    }

    private int resolveLayer(Plot p) {
        if (p == null) return 4;
        if (sampler.isWater(p)) {
            if (p.terrain == TerrainType.TERRAIN_SHALLOW_COAST || p.terrain == TerrainType.TERRAIN_REEF) return 3;
            return 4;
        }
        if (p.plotType == PlotType.PEAK) return 6;
        if (p.plotType == PlotType.HILLS && p.terrain.layerIndex < 5) return 5;
        return p.terrain.layerIndex;
    }

    private float[][] blurGrid(float[][] src, int w, int h) {
        float[][] dst = new float[w * h][4];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float weight = 0f;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        int nx = x + dx, ny = y + dy;
                        if (nx < 0 || ny < 0 || nx >= w || ny >= h) continue;
                        float k = (dx == 0 && dy == 0) ? 4f : (dx == 0 || dy == 0) ? 2f : 1f;
                        for (int c = 0; c < 4; c++) dst[y * w + x][c] += src[ny * w + nx][c] * k;
                        weight += k;
                    }
                }
                for (int c = 0; c < 4; c++) dst[y * w + x][c] /= weight;
            }
        }
        return dst;
    }

    private Texture2D uploadAlphaTexture(float[][] grid, int w, int h) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int y = h - 1; y >= 0; y--) {
            for (int x = 0; x < w; x++) {
                float[] px = grid[y * w + x];
                for (int c = 0; c < 4; c++) buf.put((byte) Math.min(255, (int) (px[c] * 255)));
            }
        }
        buf.flip();
        Texture2D tex = new Texture2D(new Image(Image.Format.RGBA8, w, h, buf, ColorSpace.Linear));
        tex.setMagFilter(Texture.MagFilter.Bilinear);
        tex.setMinFilter(Texture.MinFilter.BilinearNoMipMaps);
        return tex;
    }

    private Mesh buildSubdividedMesh(int w, int h) {
        int gw = w * MESH_SUBDIV, gh = h * MESH_SUBDIV, cols = gw + 1, rows = gh + 1;
        Vector3f[] verts = sampleGrid(new Vector3f[0], cols, rows, (cx, cy) -> sampler.pointPos((float) cx / MESH_SUBDIV, (float) cy / MESH_SUBDIV, 0f));
        Vector2f[] uvs = sampleGrid(new Vector2f[0], cols, rows, (cx, cy) -> new Vector2f((float) cx / gw, 1f - (float) cy / gh));
        int[] indices = buildIndices(gw, gh, cols);

        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(verts));
        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(uvs));
        mesh.setBuffer(VertexBuffer.Type.Normal, 3, BufferUtils.createFloatBuffer(computeNormals(verts, indices)));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(indices));
        mesh.updateBound();
        return mesh;
    }

    private <T> T[] sampleGrid(T[] seed, int cols, int rows, BiFunction<Integer, Integer, T> fn) {
        T[] arr = Arrays.copyOf(seed, cols * rows);
        for (int cy = 0; cy < rows; cy++)
            for (int cx = 0; cx < cols; cx++)
                arr[cy * cols + cx] = fn.apply(cx, cy);
        return arr;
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

    private static int clamp(int min, int max, int v) {
        return Math.max(min, Math.min(max, v));
    }
}
