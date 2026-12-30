package col.v1;

import com.jme3.asset.AssetManager;
import com.jme3.font.*;
import com.jme3.math.*;
import com.jme3.scene.*;
import com.jme3.scene.control.BillboardControl;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CityRenderer implements ObjectRenderer {

    private final AssetManager assetManager;
    private final TerrainSampler sampler;
    private final NifModelSpawner spawner;

    @Override
    public Spatial build() {
        Node group = new Node(MapLayer.CITIES.nodeName);
        BitmapFont font = assetManager.loadFont("Interface/Fonts/Default.fnt");
        sampler.plots()
            .filter(c -> c.plot().city != null)
            .map(c -> buildCity(c.plot().city, c.x(), c.y(), font))
            .forEach(group::attachChild);
        return group;
    }

    private Node buildCity(Plot.CityInfo city, int x, int y, BitmapFont font) {
        Node node = new Node("City_" + city.name());
        node.setLocalTranslation(sampler.centerPos(x, y, 0f));
        Spatial model = getModel(city, y);
        if (model != null) node.attachChild(model);

        BitmapText label = createLabel(city, font);
        node.attachChild(label);
        return node;
    }

    private Spatial getModel(Plot.CityInfo city, int y) {
        CityStyle style = city.owner() <= 4 ? CityStyle.CITY_EUROPEAN
            : (y >= 115 && y <= 165 ? CityStyle.CITY_CARIBBEAN : CityStyle.CITY_NATIVE);
        return spawner.spawn(style, Vector3f.ZERO);
    }

    private static BitmapText createLabel(Plot.CityInfo city, BitmapFont font) {
        BitmapText label = new BitmapText(font);
        label.setSize(3.0f);
        label.setColor(ColorRGBA.White);
        label.setText(city.name() + " [" + city.population() + "]");
        label.setLocalTranslation(-label.getLineWidth() * 0.5f, 11.0f, 0);
        label.addControl(new BillboardControl());
        return label;
    }
}
