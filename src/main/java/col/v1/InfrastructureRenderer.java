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
public class InfrastructureRenderer implements ObjectRenderer {

    private final AssetManager assetManager;
    private final TerrainSampler sampler;
    private final NifModelSpawner spawner;

    @Override
    public Spatial build() {
        Node group = new Node("Infrastructure");
        group.attachChild(buildSmallRivers());
        group.attachChild(buildRoutes());
        group.attachChild(buildEuropeZones());
        return group;
    }

    private Geometry buildSmallRivers() {
        QuadMeshBuilder qb = new QuadMeshBuilder();
        sampler.plots().filter(c -> !sampler.isWater(c.plot())).forEach(c -> {
            if (c.plot().isNOfRiver) addMeanderingRiver(qb, c.x(), c.y(), c.x() + 1, c.y(), 0f, 0.65f);
            if (c.plot().isWOfRiver) addMeanderingRiver(qb, c.x() + 1, c.y(), c.x() + 1, c.y() + 1, 0.65f, 0f);
        });
        Geometry g = qb.buildGeometry(MapLayer.RIVERS.nodeName, createRiverMaterial());
        g.setQueueBucket(RenderQueue.Bucket.Transparent);
        return g;
    }

    private Material createRiverMaterial() {
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", new ColorRGBA(0.20f, 0.44f, 0.48f, 0.88f));
        mat.setColor("Ambient", new ColorRGBA(0.20f, 0.44f, 0.48f, 0.88f));
        Texture tex = spawner.resolveTexture(null, "AllRivers.dds");
        if (tex != null) mat.setTexture("DiffuseMap", tex);
        mat.setFloat("AlphaDiscardThreshold", 0.22f);
        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        return mat;
    }

    private void addMeanderingRiver(QuadMeshBuilder qb, float x0, float y0, float x1, float y1, float bendX, float bendY) {
        int steps = 6;
        Vector3f prev = sampler.pointPos(x0, y0, 0.16f);
        for (int i = 1; i <= steps; i++) {
            float t = (float) i / steps;
            float wave = (float) Math.sin(t * Math.PI * 2.0) * 0.14f;
            Vector3f next = sampler.pointPos(x0 + (x1 - x0) * t + bendX * wave, y0 + (y1 - y0) * t + bendY * wave, 0.16f);
            addContinuousSegment(qb, prev, next, 0.54f);
            prev = next;
        }
    }

    private Geometry buildRoutes() {
        QuadMeshBuilder qb = new QuadMeshBuilder();
        int[][] dirs = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        sampler.plots().filter(c -> !sampler.isWater(c.plot()) && c.plot().route != RouteType.NONE).forEach(c -> {
            Vector3f p1 = sampler.centerPos(c.x(), c.y(), 0.25f);
            for (int[] d : dirs) {
                Plot nb = sampler.getPlot(c.x() + d[0], c.y() + d[1]);
                if (nb != null && !sampler.isWater(nb) && nb.route != RouteType.NONE) {
                    addContinuousSegment(qb, p1, sampler.centerPos(c.x() + d[0], c.y() + d[1], 0.25f), c.plot().route.halfWidth);
                }
            }
        });
        Geometry g = qb.buildGeometry(MapLayer.ROUTES.nodeName, createTexturedSurfaceMaterial(RouteType.ROUTE_ROAD.textureName));
        g.setQueueBucket(RenderQueue.Bucket.Transparent);
        return g;
    }

    private Geometry buildEuropeZones() {
        QuadMeshBuilder qb = new QuadMeshBuilder();
        float s = TerrainSampler.TILE_SIZE;
        sampler.plots().filter(c -> c.plot().europe != EuropeType.NONE).forEach(c -> {
            float x0 = c.x() * s, z0 = (sampler.mapData.height - c.y()) * s;
            qb.addQuad(new Vector3f(x0, 0.35f, z0), new Vector3f(x0, 0.35f, z0 - s),
                       new Vector3f(x0 + s, 0.35f, z0), new Vector3f(x0 + s, 0.35f, z0 - s), 1f);
        });
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", new ColorRGBA(0.2f, 0.6f, 1.0f, 0.25f));
        mat.setColor("Ambient", new ColorRGBA(0.2f, 0.6f, 1.0f, 0.25f));
        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        Geometry g = qb.buildGeometry(MapLayer.EUROPE.nodeName, mat);
        g.setQueueBucket(RenderQueue.Bucket.Transparent);
        return g;
    }

    private void addContinuousSegment(QuadMeshBuilder qb, Vector3f a, Vector3f b, float halfWidth) {
        Vector3f unit = new Vector3f(b.x - a.x, 0f, b.z - a.z).normalizeLocal();
        Vector3f side = new Vector3f(-unit.z * halfWidth, 0f, unit.x * halfWidth);
        Vector3f start = a.subtract(unit.mult(halfWidth * 0.6f));
        Vector3f end = b.add(unit.mult(halfWidth * 0.6f));
        qb.addQuad(start.subtract(side), start.add(side), end.subtract(side), end.add(side), 1f);
    }

    private Material createTexturedSurfaceMaterial(String textureName) {
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        Texture tex = spawner.resolveTexture(null, textureName);
        if (tex != null) mat.setTexture("DiffuseMap", tex);
        return mat;
    }
}
