// BonusRenderable.java
package col.v1;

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
            .filter(c -> c.plot().bonusType != null && !c.plot().bonusType.isEmpty())
            .map(c -> spawner.spawn(c.plot().bonusType, sampler.centerPos(c.x(), c.y(), 0.15f)))
            .filter(Objects::nonNull)
            .forEach(group::attachChild);
        GeometryBatchFactory.optimize(group);
        return group;
    }
}
