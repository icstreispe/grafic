// ImprovementRenderable.java
package col.v1;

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
        Node group = new Node("ImprovementsGroup");
        sampler.plots()
            .filter(c -> c.plot().improvementType != null && c.plot().city == null)
            .map(c -> spawner.spawn(c.plot().improvementType, sampler.centerPos(c.x(), c.y(), 0.10f)))
            .filter(Objects::nonNull)
            .forEach(group::attachChild);
        GeometryBatchFactory.optimize(group);
        return group;
    }
}
