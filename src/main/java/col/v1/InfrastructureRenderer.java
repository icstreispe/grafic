package col.v1;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class InfrastructureRenderer implements ObjectRenderer {

    private final AssetManager assetManager;
    private final TerrainSampler sampler;

    @Override
    public Spatial build() {
        Node group = new Node("InfrastructureGroup");
        List.of(buildGridLines(), buildSmallRivers(), buildRoutes(), buildEuropeZones())
            .forEach(group::attachChild);
        return group;
    }

    private Geometry buildGridLines() {
        QuadMeshBuilder qb = new QuadMeshBuilder();
        for (int x = 0; x < sampler.mapData.width; x++) {
            for (int y = 0; y < sampler.mapData.height; y++) {
                addSegment(qb, sampler.cornerPos(x, y, 0.22f), sampler.cornerPos(x + 1, y, 0.22f), 0.08f);
                addSegment(qb, sampler.cornerPos(x, y, 0.22f), sampler.cornerPos(x, y + 1, 0.22f), 0.08f);
            }
        }
        Geometry grid = qb.buildGeometry(MapLayer.GRID.nodeName, createAlphaMaterial(new ColorRGBA(0f, 0f, 0f, 0.22f)));
        grid.setQueueBucket(RenderQueue.Bucket.Transparent);
        return grid;
    }

    private Geometry buildSmallRivers() {
        QuadMeshBuilder qb = new QuadMeshBuilder();
        sampler.plots().filter(c -> !sampler.isWater(c.plot())).forEach(c -> {
            if (c.plot().isNOfRiver) addSegment(qb, sampler.cornerPos(c.x(), c.y(), 0.45f), sampler.cornerPos(c.x() + 1, c.y(), 0.45f), 0.75f);
            if (c.plot().isWOfRiver) addSegment(qb, sampler.cornerPos(c.x() + 1, c.y() + 1, 0.45f), sampler.cornerPos(c.x() + 1, c.y(), 0.45f), 0.75f);
        });
        return qb.buildGeometry(MapLayer.RIVERS.nodeName, createLitMaterial(new ColorRGBA(0.10f, 0.62f, 1.0f, 1f)));
    }

    private Geometry buildRoutes() {
        QuadMeshBuilder qb = new QuadMeshBuilder();
        int[][] dirs = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        sampler.plots().filter(c -> c.plot().routeType != null).forEach(c -> {
            Vector3f from = sampler.centerPos(c.x(), c.y(), 0.45f);
            for (int[] d : dirs) {
                Plot nb = sampler.getPlot(c.x() + d[0], c.y() + d[1]);
                if (nb != null && nb.routeType != null) addSegment(qb, from, sampler.centerPos(c.x() + d[0], c.y() + d[1], 0.45f), 0.55f);
            }
        });
        return qb.buildGeometry(MapLayer.ROUTES.nodeName, createLitMaterial(new ColorRGBA(0.65f, 0.50f, 0.30f, 1f)));
    }

    private Geometry buildEuropeZones() {
        QuadMeshBuilder qb = new QuadMeshBuilder();
        sampler.plots().filter(c -> c.plot().europeType != null && !c.plot().europeType.equals("NONE")).forEach(c ->
            qb.addQuad(sampler.cornerPos(c.x(), c.y() + 1, 0.25f), sampler.cornerPos(c.x(), c.y(), 0.25f),
                       sampler.cornerPos(c.x() + 1, c.y() + 1, 0.25f), sampler.cornerPos(c.x() + 1, c.y(), 0.25f), 1f)
        );
        Geometry geom = qb.buildGeometry(MapLayer.EUROPE.nodeName, createAlphaMaterial(new ColorRGBA(0.95f, 0.80f, 0.20f, 0.35f)));
        geom.setQueueBucket(RenderQueue.Bucket.Transparent);
        return geom;
    }

    private void addSegment(QuadMeshBuilder qb, Vector3f a, Vector3f b, float halfWidth) {
        Vector3f dir = b.subtract(a).normalizeLocal();
        Vector3f side = new Vector3f(-dir.z * halfWidth, 0f, dir.x * halfWidth);
        qb.addQuad(a.subtract(side), a.add(side), b.subtract(side), b.add(side), 1f);
    }

    private Material createLitMaterial(ColorRGBA color) {
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", color);
        mat.setColor("Ambient", color);
        return mat;
    }

    private Material createAlphaMaterial(ColorRGBA color) {
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        return mat;
    }
}
