package col.v1;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.*;
import com.jme3.texture.Texture;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class WaterRenderer implements ObjectRenderer {

    private final AssetManager assetManager;
    private final TerrainSampler sampler;

    @Override
    public Spatial build() {
        int mw = sampler.mapData.width, mh = sampler.mapData.height;
        float w = mw * TerrainSampler.TILE_SIZE, h = mh * TerrainSampler.TILE_SIZE;
        float waterSurfaceY = -0.15f;

        QuadMeshBuilder qb = new QuadMeshBuilder();
        qb.addQuad(
            new Vector3f(0, waterSurfaceY, h), new Vector3f(0, waterSurfaceY, 0),
            new Vector3f(w, waterSurfaceY, h), new Vector3f(w, waterSurfaceY, 0),
            260f
        );

        Geometry water = qb.buildGeometry("WaterPlane", createSubmergedWaterMaterial());
        water.setQueueBucket(RenderQueue.Bucket.Transparent);
        return water;
    }

    private Material createSubmergedWaterMaterial() {
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", new ColorRGBA(0.08f, 0.24f, 0.30f, 0.64f));
        mat.setColor("Ambient", new ColorRGBA(0.08f, 0.24f, 0.30f, 0.64f));
        mat.setColor("Specular", new ColorRGBA(0.35f, 0.55f, 0.62f, 0.64f));
        mat.setFloat("Shininess", 28f);

        Texture waveTex = loadWaveTexture();
        if (waveTex != null) mat.setTexture("DiffuseMap", waveTex);

        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        mat.getAdditionalRenderState().setDepthWrite(false);
        return mat;
    }

    private Texture loadWaveTexture() {
        for (String path : new String[]{"Terrain/Textures/OceanDETAIL.dds", "Terrain/Textures/CoastDETAIL.dds"}) {
            try {
                Texture tex = assetManager.loadTexture(path);
                tex.setWrap(Texture.WrapMode.Repeat);
                return tex;
            } catch (Exception ignored) {}
        }
        return null;
    }
}
