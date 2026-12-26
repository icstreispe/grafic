package col.v1;

import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import jme3tools.optimize.GeometryBatchFactory;
import lombok.RequiredArgsConstructor;

import java.util.Objects;
import java.util.stream.IntStream;

@RequiredArgsConstructor
public class FeatureRenderer implements ObjectRenderer {

    private static final float[][] TREE_OFFSETS = {
        {0.24f, 0.26f}, {0.74f, 0.28f}, {0.50f, 0.52f}, {0.28f, 0.74f}, {0.72f, 0.72f}
    };

    private final TerrainSampler sampler;
    private final NifModelSpawner spawner;

    @Override
    public Spatial build() {
        Node group = new Node(MapLayer.FEATURES.nodeName);
        sampler.plots()
            .filter(c -> c.plot().city == null && c.plot().featureType != null)
            .forEach(c -> spawnFeatureOnPlot(group, c));
        GeometryBatchFactory.optimize(group);
        return group;
    }

    private void spawnFeatureOnPlot(Node group, TerrainSampler.PlotCell c) {
        String feat = c.plot().featureType;
        if (feat.contains("FOREST") || feat.contains("JUNGLE") || feat.contains("GROVE")) {
            IntStream.range(0, TREE_OFFSETS.length)
                .mapToObj(i -> spawnTree(c, i, TREE_OFFSETS[i]))
                .filter(Objects::nonNull)
                .forEach(group::attachChild);
        } else {
            Spatial model = spawner.spawn(feat, sampler.centerPos(c.x(), c.y(), 0.05f));
            if (model != null) group.attachChild(model);
        }
    }

    private Spatial spawnTree(TerrainSampler.PlotCell c, int i, float[] off) {
        int hash = c.x() * 73 + c.y() * 37 + i * 19;
        float jx = ((hash % 11) - 5) * 0.045f;
        float jz = (((hash * 7) % 11) - 5) * 0.045f;
        Vector3f pos = new Vector3f(
            (c.x() + off[0] + jx) * TerrainSampler.TILE_SIZE,
            sampler.centerHeight(c.x(), c.y()),
            ((sampler.mapData.height - 1 - c.y()) + off[1] + jz) * TerrainSampler.TILE_SIZE
        );
        Spatial tree = spawner.spawn(c.plot().featureType, pos);
        if (tree != null) {
            tree.rotate(0f, (hash % 360) * FastMath.DEG_TO_RAD, 0f);
            float scaleJitter = 0.85f + (Math.abs(hash) % 35) * 0.01f;
            tree.scale(scaleJitter);
        }
        return tree;
    }
}