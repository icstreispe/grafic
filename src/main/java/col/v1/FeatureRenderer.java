package col.v1;

import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.*;
import jme3tools.optimize.GeometryBatchFactory;
import lombok.RequiredArgsConstructor;

import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class FeatureRenderer implements ObjectRenderer {

    private static final float[][] TREE_OFFSETS = {
        {0.14f, 0.14f}, {0.38f, 0.16f}, {0.64f, 0.14f}, {0.86f, 0.18f},
        {0.20f, 0.40f}, {0.46f, 0.38f}, {0.72f, 0.42f},
        {0.15f, 0.64f}, {0.40f, 0.62f}, {0.66f, 0.65f}, {0.87f, 0.60f},
        {0.24f, 0.85f}, {0.54f, 0.84f}, {0.82f, 0.86f}
    };

    private static final float[][] SINGLE_CENTER = { {0.50f, 0.50f} };

    private final TerrainSampler sampler;
    private final NifModelSpawner spawner;

    @Override
    public Spatial build() {
        Node landGroup = new Node("LandFeatures");
        Node marineGroup = new Node("MarineFeatures");

        sampler.plots()
            .filter(c -> c.plot().city == null)
            .forEach(c -> routePlotFeatures(c, landGroup, marineGroup));

        GeometryBatchFactory.optimize(landGroup);
        GeometryBatchFactory.optimize(marineGroup);

        Node root = new Node(MapLayer.FEATURES.nodeName);
        root.attachChild(landGroup);
        root.attachChild(marineGroup);
        return root;
    }

    private void routePlotFeatures(TerrainSampler.PlotCell c, Node landGroup, Node marineGroup) {
        Plot p = c.plot();
        if (p.plotType == PlotType.PEAK && p.feature == FeatureType.NONE) {
            Spatial peak = spawnPeak(c);
            if (peak != null) landGroup.attachChild(peak);
        }
        if (p.feature == FeatureType.NONE) return;

        if (isMarineFeature(p.feature)) {
            Spatial reef = spawnClusterItem(c, p.feature, 0, SINGLE_CENTER, 0.01f, 0.72f);
            if (reef != null) marineGroup.attachChild(reef);
        } else {
            spawnLand(c).filter(Objects::nonNull).forEach(landGroup::attachChild);
        }
    }

    private static boolean isMarineFeature(FeatureType f) {
        String id = f.name();
        return id.contains("REEF") || id.contains("KELP") || id.contains("SEAGRASS");
    }

    private Spatial spawnPeak(TerrainSampler.PlotCell c) {
        Spatial peak = spawner.spawn(FeatureType.FEATURE_REMARKABLE_MOUNTAIN1, sampler.centerPos(c.x(), c.y(), -3.6f));
        if (peak == null) return null;
        peak.rotate(0f, (plotHash(c.x(), c.y(), 0) % 360) * FastMath.DEG_TO_RAD, 0f);
        peak.scale(0.85f);
        return peak;
    }

    private Stream<Spatial> spawnLand(TerrainSampler.PlotCell c) {
        FeatureType f = c.plot().feature;
        String id = f.name();
        if (id.contains("FOREST") || id.contains("JUNGLE") || id.contains("TAIGA") || id.contains("GROVE") || id.contains("MANGROVE")) {
            int count = (id.contains("DENSE") || id.contains("JUNGLE") || id.contains("ANCIENT")) ? 14 : 10;
            return IntStream.range(0, count).mapToObj(i -> spawnClusterItem(c, f, i, TREE_OFFSETS, 0.02f, 0.58f));
        }
        return Stream.ofNullable(spawner.spawn(f, sampler.centerPos(c.x(), c.y(), 0.08f)));
    }

    private Spatial spawnClusterItem(TerrainSampler.PlotCell c, FeatureType feature, int idx,
                                     float[][] offsets, float yOffset, float baseScale) {
        int hash = plotHash(c.x(), c.y(), idx);
        float jx = ((hash & 0xFF) / 255f - 0.5f) * 0.14f;
        float jz = (((hash >> 8) & 0xFF) / 255f - 0.5f) * 0.14f;
        Vector3f pos = sampler.pointPos(c.x() + offsets[idx][0] + jx, c.y() + offsets[idx][1] + jz, yOffset);
        Spatial item = spawner.spawn(feature, pos);
        if (item != null) {
            item.rotate(0f, (hash % 360) * FastMath.DEG_TO_RAD, 0f);
            item.scale(baseScale + (Math.abs(hash) % 24) * 0.01f);
        }
        return item;
    }

    private static int plotHash(int x, int y, int idx) {
        return (x * 73856093) ^ (y * 19349663) ^ (idx * 83492791);
    }
}
