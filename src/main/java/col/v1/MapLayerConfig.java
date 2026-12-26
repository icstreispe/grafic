package col.v1;

import com.jme3.math.ColorRGBA;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MapLayerConfig {
    TERRAIN("TerrainGroup", "GrassDETAIL.dds", new ColorRGBA(0.82f, 0.74f, 0.44f, 1f), false),
    WATER_SURFACE("WaterSurface", "Terrain/Water/water.dds", new ColorRGBA(0.18f, 0.68f, 0.95f, 0.50f), true),
    GRID_LINES("MapGridLines", null, new ColorRGBA(0f, 0f, 0f, 0.24f), true),
    SMALL_RIVERS("SmallRivers", null, new ColorRGBA(0.10f, 0.58f, 0.98f, 1f), false),
    ROUTES("RoutesGroup", null, new ColorRGBA(0.58f, 0.44f, 0.26f, 1f), false),
    EUROPE_ZONES("EuropeZones", null, new ColorRGBA(0.95f, 0.80f, 0.20f, 0.35f), true);

    public final String nodeName;
    public final String texturePath;
    public final ColorRGBA color;
    public final boolean transparent;
}
