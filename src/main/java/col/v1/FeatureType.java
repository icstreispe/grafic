package col.v1;

import com.jme3.math.ColorRGBA;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import static col.v1.Colonization3DViewer.GREEN;

@Getter
@RequiredArgsConstructor
public enum FeatureType implements ModelSpec {

    FEATURE_REEF(new ColorRGBA(0.18f, 0.72f, 0.85f, 1f), "Terrain/Features/Reef/fungus01_01.nif", 0.14f, -90f),
    FEATURE_PEARL_REEF(new ColorRGBA(0.22f, 0.78f, 0.88f, 1f), "Terrain/Features/Coral_Rock/coral1.nif", 0.16f, -90f),
    FEATURE_STONE_REEF(new ColorRGBA(0.35f, 0.65f, 0.75f, 1f), "Terrain/Features/Coral_Rock/coral2.nif", 0.16f, -90f),
    FEATURE_KELP(new ColorRGBA(0.16f, 0.48f, 0.32f, 1f), "Terrain/Features/kelp/wheat.nif", 0.14f, -90f),
    FEATURE_SEAGRASS(new ColorRGBA(0.20f, 0.56f, 0.36f, 1f), "Terrain/Features/seagrass/seagrass.nif", 0.14f, -90f),
    FEATURE_MANGROVE(new ColorRGBA(0.18f, 0.48f, 0.16f, 1f), "Terrain/Features/mangrove/mangrove.nif", 0.28f, -90f),


    NONE(ColorRGBA.White, null, 0f, 0f),
    FEATURE_FOREST(new ColorRGBA(0.16f, 0.36f, 0.10f, 1f), "Terrain/Features/TreeLeafy/Leafy_single_tree.nif", 0.22f, -90f),
    FEATURE_LIGHT_FOREST(new ColorRGBA(0.22f, 0.42f, 0.14f, 1f), "Terrain/Features/Light_forest/Light_forest_single_tree.nif", 0.22f, -90f),
    FEATURE_DENSE_FOREST(new ColorRGBA(0.09f, 0.24f, 0.07f, 1f), "Terrain/Features/dense_forest/dichterwald01_01.nif", 0.11f, -90f),
    FEATURE_ANCIENT_FOREST(new ColorRGBA(0.08f, 0.22f, 0.08f, 1f), "Terrain/Features/ancient_forest/anc01_01.nif", 0.11f, -90f),
    FEATURE_JUNGLE(new ColorRGBA(0.12f, 0.38f, 0.09f, 1f), "Terrain/Features/Jungle/Jungle_single_tree.nif", 0.22f, -90f),
    FEATURE_TROPICAL_GROVE(new ColorRGBA(0.14f, 0.40f, 0.10f, 1f), "Terrain/Features/tropical_grove/sumpf_3_01.nif", 0.11f, -90f),
    FEATURE_TROPICAL_GROVES(new ColorRGBA(0.14f, 0.40f, 0.10f, 1f), "Terrain/Features/tropical_grove/sumpf_3_01.nif", 0.11f, -90f),
    FEATURE_THICKET(new ColorRGBA(0.20f, 0.38f, 0.12f, 1f), "Terrain/Features/shrub/strauch_01.nif", 0.12f, -90f),
    FEATURE_SHRUB(new ColorRGBA(0.28f, 0.40f, 0.16f, 1f), "Terrain/Features/shrub/strauch_02.nif", 0.11f, -90f),
    FEATURE_CACTUS_TREES(new ColorRGBA(0.24f, 0.46f, 0.16f, 1f), "Terrain/Features/Cactus/cactus.nif", 0.12f, -90f),
    FEATURE_BARREL_CACTUS(new ColorRGBA(0.24f, 0.46f, 0.16f, 1f), "Terrain/Features/barrel_cactus/barrel_cactus.nif", 0.10f, -90f),
    FEATURE_CRATER(new ColorRGBA(0.38f, 0.34f, 0.30f, 1f), "Terrain/Features/Crater/crater.nif", 0.10f, -90f),
    FEATURE_VOLCANO(new ColorRGBA(0.45f, 0.20f, 0.15f, 1f), "Terrain/Features/volcano/sopka7.nif", 0.12f, -90f),
    FEATURE_REMARKABLE_MOUNTAIN1(new ColorRGBA(0.52f, 0.48f, 0.44f, 1f), "Terrain/Features/Impassable_Mountain/peak_single.nif", 0.12f, -90f),
    FEATURE_REMARKABLE_MOUNTAIN2(new ColorRGBA(0.52f, 0.48f, 0.44f, 1f), "Terrain/Features/Impassable_Mountain/peak_single.nif", 0.12f, -90f),
    FEATURE_REMARKABLE_MOUNTAIN3(new ColorRGBA(0.52f, 0.48f, 0.44f, 1f), "Terrain/Features/Impassable_Mountain/peak_single.nif", 0.12f, -90f),
    FEATURE_FOREST_EVERGREEN(GREEN, "terrain/features/TreeEvergreen/Evergreen_single_tree.nif", 0.21f, -90f),
    FEATURE_FOREST_TUNDRA(GREEN, "terrain/features/TreeSnowy/Snowy_single_tree.nif", 0.20f, -90f),
    FEATURE_ICE(new ColorRGBA(0.85f, 0.93f, 0.98f, 1f), null, 0f, 0f),
    FEATURE_WILD_FLOWERS(new ColorRGBA(0.85f, 0.75f, 0.25f, 1f), null, 0f, 0f),
    FEATURE_BOG(new ColorRGBA(0.20f, 0.36f, 0.18f, 1f), "Terrain/Features/FloodPlains/Floodplain.nif", 0.10f, -90f),
    FEATURE_SWAMP(new ColorRGBA(0.18f, 0.34f, 0.18f, 1f), "Terrain/Features/FloodPlains/Floodplain.nif", 0.10f, -90f),
    FEATURE_FLOOD_PLAINS(new ColorRGBA(0.28f, 0.48f, 0.18f, 1f), "Terrain/Features/FloodPlains/Floodplain.nif", 0.10f, -90f),
    FEATURE_RIVER_FORD(new ColorRGBA(0.45f, 0.40f, 0.28f, 1f), null, 0f, 0f),
    FEATURE_LUSHGRASS(new ColorRGBA(0.22f, 0.52f, 0.14f, 1f), null, 0f, 0f),
    FEATURE_MEADOW(new ColorRGBA(0.26f, 0.54f, 0.16f, 1f), null, 0f, 0f),
    FEATURE_MOSS(new ColorRGBA(0.24f, 0.42f, 0.22f, 1f), null, 0f, 0f),
    FEATURE_LICHEN(new ColorRGBA(0.48f, 0.52f, 0.44f, 1f), null, 0f, 0f),
    FEATURE_SALT_PAN(new ColorRGBA(0.92f, 0.90f, 0.84f, 1f), null, 0f, 0f),
    FEATURE_SALT_DRAINAGE(new ColorRGBA(0.86f, 0.84f, 0.76f, 1f), null, 0f, 0f),
    FEATURE_TAR_PIT(new ColorRGBA(0.12f, 0.12f, 0.14f, 1f), null, 0f, 0f),
    FEATURE_BLIZZARD(new ColorRGBA(0.90f, 0.95f, 1.0f, 1f), null, 0f, 0f),
    FEATURE_SANDSTORM(new ColorRGBA(0.88f, 0.74f, 0.42f, 1f), null, 0f, 0f),
    FEATURE_ROCK_FORMATIONS_TEMPERATE(new ColorRGBA(0.50f, 0.48f, 0.45f, 1f), null, 0f, 0f),
    FEATURE_ROCK_FORMATIONS_DESERT(new ColorRGBA(0.72f, 0.54f, 0.36f, 1f), null, 0f, 0f),
    FEATURE_ROCK_FORMATIONS_POLAR(new ColorRGBA(0.76f, 0.82f, 0.88f, 1f), null, 0f, 0f),
    FEATURE_ARROW_N(ColorRGBA.Cyan, null, 0f, 0f),
    FEATURE_ARROW_S(ColorRGBA.Cyan, null, 0f, 0f),
    FEATURE_ARROW_E(ColorRGBA.Cyan, null, 0f, 0f),
    FEATURE_ARROW_W(ColorRGBA.Cyan, null, 0f, 0f),
    FEATURE_ARROW_NE(ColorRGBA.Cyan, null, 0f, 0f),
    FEATURE_ARROW_NW(ColorRGBA.Cyan, null, 0f, 0f),
    FEATURE_ARROW_SE(ColorRGBA.Cyan, null, 0f, 0f),
    FEATURE_ARROW_SW(ColorRGBA.Cyan, null, 0f, 0f);

    private final ColorRGBA color;
    private final String nifPath;
    private final float scale;
    private final float rotXDeg;

    @Override
    public boolean isFeature() {
        return true;
    }

    public static FeatureType fromId(String raw) {
        if (raw == null || raw.isBlank()) throw new IllegalStateException("FeatureType gol");
        try {
            return valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("FeatureType necunoscut in WBSave: '" + raw + "'");
        }
    }
}
