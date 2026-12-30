package col.v1;

import com.jme3.math.Vector3f;
import com.jme3.scene.*;
import jme3tools.optimize.GeometryBatchFactory;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
public class ImprovementRenderer implements ObjectRenderer {

    private final TerrainSampler sampler;
    private final NifModelSpawner spawner;

    @Override
    public Spatial build() {
        Node group = new Node("Improvements");
        sampler.plots()
            .filter(c -> c.plot().city == null && c.plot().improvement != ImprovementType.NONE)
            .map(this::spawnImprovement)
            .filter(Objects::nonNull)
            .forEach(group::attachChild);
        GeometryBatchFactory.optimize(group);
        return group;
    }

    private Spatial spawnImprovement(TerrainSampler.PlotCell c) {
        Vector3f pos = sampler.centerPos(c.x(), c.y(), 0.15f);
        return spawner.spawn(c.plot().improvement, pos);
    }
}
