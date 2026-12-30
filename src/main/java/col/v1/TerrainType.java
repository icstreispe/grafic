package col.v1;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TerrainType {
    TERRAIN_GRASS(0, "GrassGRIDS.dds", "GrassDETAIL.dds"),
    TERRAIN_PLAINS(1, "plainsgrids.dds", "plainsdetail.dds"),
    TERRAIN_PLAINS_FERTILE(1, "plainsgrids.dds", "plainsdetail.dds"),
    TERRAIN_PRAIRIE(1, "prairiegrids.dds", "prairiedetail.dds"),
    TERRAIN_SAVANNAH(1, "savannahgrids.dds", "savannahdetail.dds"),
    TERRAIN_SAVANNAH_LIGHT(1, "Savannah_light_GRIDS.dds", "Savannah_light_DETAIL.dds"),
    TERRAIN_DESERT(2, "desertgrids.dds", "DesertDETAIL.dds"),
    TERRAIN_SALT_FLAT(2, "desertgrids.dds", "DesertDETAIL.dds"),
    TERRAIN_COAST(3, "OceanGRIDS.dds", "CoastDETAIL.dds"),
    TERRAIN_SHALLOW_COAST(3, "OceanGRIDS.dds", "Shallow_Coast_Detail.dds"),
    TERRAIN_LAKE(3, "OceanGRIDS.dds", "Lake_Detail.dds"),
    TERRAIN_ICE_LAKE(3, "IceGRIDS.dds", "IceLakeDETAIL.dds"),
    TERRAIN_LARGE_RIVER(3, "OceanGRIDS.dds", "LargeRiverDETAIL.dds"),
    TERRAIN_LARGE_RIVERS(3, "OceanGRIDS.dds", "LargeRiverDETAIL.dds"),
    TERRAIN_REEF(3, "OceanGRIDS.dds", "CoastDETAIL.dds"),
    TERRAIN_OCEAN(4, "OceanGRIDS.dds", "OceanDETAIL.dds"),
    TERRAIN_HIGH_SEAS(4, "OceanGRIDS.dds", "OceanDETAIL.dds"),
    TERRAIN_HILL(5, "hillgrids.dds", "hilldetail.dds"),
    TERRAIN_SHRUBLAND(5, "Shrubland_Grids.dds", "Shrubland_Detail.dds"),
    TERRAIN_ROCK_STEPPES(5, "Rock_Steppes_Grids.dds", "Rock_Steppes_Detail.dds"),
    TERRAIN_PEAK(6, "peakgrids.dds", "PeakDETAIL.dds"),
    TERRAIN_TAIGA(6, "TundraGRIDS.dds", "TundraDETAIL.dds"),
    TERRAIN_TUNDRA(6, "TundraGRIDS.dds", "TundraDETAIL.dds"),
    TERRAIN_PERMAFROST(6, "frostgrids.dds", "frostdetail.dds"),
    TERRAIN_SNOW(6, "IceGRIDS.dds", "IceDETAIL.dds"),
    TERRAIN_ICE(6, "IceGRIDS.dds", "IceDETAIL.dds"),
    TERRAIN_MARSH(7, "marshgrids.dds", "marshdetail.dds"),
    TERRAIN_WETLAND(7, "wetlandsgrids.dds", "wetlandsdetail1.dds"),
    TERRAIN_MANGROVE(7, "SwampGRIDS.dds", "SwampDETAIL.dds");

    public final int layerIndex;
    public final String gridTexture;
    public final String detailTexture;

    public static TerrainType fromId(String raw) {
        if (raw == null || raw.isBlank()) throw new IllegalStateException("TerrainType gol");
        try {
            return valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("TerrainType necunoscut in WBSave: '" + raw + "'");
        }
    }
}
