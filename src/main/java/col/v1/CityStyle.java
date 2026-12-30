package col.v1;

import com.jme3.math.ColorRGBA;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CityStyle implements ModelSpec {
    CITY_EUROPEAN(ColorRGBA.Red, "structures/cities/colony_euro_early.nif", 0.16f, -90f),
    CITY_NATIVE(ColorRGBA.Orange, "structures/cities/nativeamerican_east.nif", 0.16f, -90f),
    CITY_CARIBBEAN(ColorRGBA.Orange, "structures/cities/caribbean.nif", 0.16f, -90f),
    CITY_MESO(ColorRGBA.Yellow, "structures/cities/meso-american_city.nif", 0.16f, -90f);

    private final ColorRGBA color;
    private final String nifPath;
    private final float scale;
    private final float rotXDeg;
}
