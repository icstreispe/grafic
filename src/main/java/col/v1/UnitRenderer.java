// UnitRenderable.java
package col.v1;

import com.jme3.math.Vector3f;
import com.jme3.scene.*;
import jme3tools.optimize.GeometryBatchFactory;
import lombok.RequiredArgsConstructor;
import java.util.Objects;

@RequiredArgsConstructor
public class UnitRenderer implements ObjectRenderer {
    private final TerrainSampler sampler;
    private final NifModelSpawner spawner;

    @Override
    public Spatial build() {
        Node group = new Node(MapLayer.UNITS.nodeName);
        sampler.plots()
            .filter(c -> !c.plot().units.isEmpty())
            .map(c -> spawnUnit(c.plot().units.get(0), c.x(), c.y()))
            .filter(Objects::nonNull)
            .forEach(group::attachChild);
        GeometryBatchFactory.optimize(group);
        return group;
    }

    private Spatial spawnUnit(Plot.UnitInfo unit, int x, int y) {
        Vector3f pos = sampler.centerPos(x, y, 0.2f).add(1.5f, 0, 1.5f);
        MapItemType type = MapItemType.fromString(unit.type());
        return spawner.spawn(type == MapItemType.UNKNOWN ? MapItemType.UNIT_DEFAULT : type, pos);
    }
}
