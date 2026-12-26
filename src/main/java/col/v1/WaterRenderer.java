package col.v1;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Spatial;
import com.jme3.texture.Texture;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class WaterRenderer implements ObjectRenderer {

    private final AssetManager assetManager;
    private final TerrainSampler sampler;

    @Override
    public Spatial build() {
        float w = sampler.mapData.width * TerrainSampler.TILE_SIZE;
        float h = sampler.mapData.height * TerrainSampler.TILE_SIZE;
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", new ColorRGBA(0.05f, 0.36f, 0.72f, 0.52f));
        try {
            Texture tex = assetManager.loadTexture("Terrain/Water/water.dds");
            tex.setWrap(Texture.WrapMode.Repeat);
            mat.setTexture("ColorMap", tex);
        } catch (Exception ignored) {}
        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);

        Geometry water = new QuadMeshBuilder()
            .addQuad(new Vector3f(0, 0f, h), new Vector3f(0, 0f, 0), new Vector3f(w, 0f, h), new Vector3f(w, 0f, 0), 36f)
            .buildGeometry("WaterSurface", mat);
        water.setQueueBucket(RenderQueue.Bucket.Transparent);
        return water;
    }
}
