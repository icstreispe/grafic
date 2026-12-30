package col.v1;

import com.jme3.math.Vector3f;
import com.jme3.scene.*;
import jme3tools.optimize.GeometryBatchFactory;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
public class BonusRenderer implements ObjectRenderer {

    private final TerrainSampler sampler;
    private final NifModelSpawner spawner;

    @Override
    public Spatial build() {
        Node group = new Node(MapLayer.BONUSES.nodeName);
        sampler.plots()
            .filter(c -> c.plot().bonus != BonusType.NONE)
            .map(this::spawnBonus)
            .filter(Objects::nonNull)
            .forEach(group::attachChild);
        GeometryBatchFactory.optimize(group);
        return group;
    }

    private Spatial spawnBonus(TerrainSampler.PlotCell c) {
        Vector3f pos = sampler.centerPos(c.x(), c.y(), 0.15f);
        if (sampler.isWater(c.plot())) pos.y = -0.35f;
        return spawner.spawn(c.plot().bonus, pos);
    }
}
