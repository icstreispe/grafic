package col.v1;

import com.jme3.math.ColorRGBA;

import static col.v1.Colonization3DViewer.GREEN;

public enum MapItemType {

    // --- TERENURI (texturile reale *DETAIL.dds din Art/Terrain/Textures + culorile lor naturale) ---
    TERRAIN_OCEAN(new ColorRGBA(0.06f, 0.20f, 0.42f, 1f), "OceanDETAIL.dds"),
    TERRAIN_HIGH_SEAS(new ColorRGBA(0.04f, 0.14f, 0.32f, 1f), "OceanDETAIL.dds"),
    TERRAIN_COAST(new ColorRGBA(0.14f, 0.76f, 0.88f, 1f), "CoastDETAIL.dds"),
    TERRAIN_SHALLOW_COAST(new ColorRGBA(0.24f, 0.88f, 0.92f, 1f), "Shallow_Coast_Detail.dds"),
    TERRAIN_GRASS(new ColorRGBA(0.28f, 0.52f, 0.14f, 1f), "GrassDETAIL.dds"),
    TERRAIN_PRAIRIE(new ColorRGBA(0.56f, 0.58f, 0.20f, 1f), "prairiedetail.dds"),
    TERRAIN_PLAINS(new ColorRGBA(0.72f, 0.60f, 0.24f, 1f), "PlainsDETAIL.dds"),
    TERRAIN_PLAINS_FERTILE(new ColorRGBA(0.52f, 0.58f, 0.20f, 1f), "PlainsDETAIL.dds"),
    TERRAIN_SAVANNAH(new ColorRGBA(0.68f, 0.60f, 0.22f, 1f), "savannahdetail.dds"),
    TERRAIN_SAVANNAH_LIGHT(new ColorRGBA(0.76f, 0.66f, 0.28f, 1f), "Savannah_light_DETAIL.dds"),
    TERRAIN_SHRUBLAND(new ColorRGBA(0.60f, 0.54f, 0.26f, 1f), "Shrubland_Detail.dds"),
    TERRAIN_ROCK_STEPPES(new ColorRGBA(0.58f, 0.50f, 0.34f, 1f), "Rock_Steppes_Detail.dds"),
    TERRAIN_DESERT(new ColorRGBA(0.88f, 0.74f, 0.42f, 1f), "DesertDETAIL.dds"),
    TERRAIN_HILL(new ColorRGBA(0.54f, 0.48f, 0.28f, 1f), "hilldetail.dds"),
    TERRAIN_PEAK(new ColorRGBA(0.78f, 0.78f, 0.80f, 1f), "PeakDETAIL.dds"),

    NONE(ColorRGBA.White, null),
//    TERRAIN_SALT_FLATS(new ColorRGBA(0.88f, 0.86f, 0.80f, 1f), "DesertDETAIL.dds"),
//    TERRAIN_WETLANDS(new ColorRGBA(0.32f, 0.46f, 0.24f, 1f), "marshdetail.dds"),

    TERRAIN_LAKE(new ColorRGBA(0.16f, 0.54f, 0.78f, 1f), "Lake_Detail.dds"),
    TERRAIN_ICE_LAKE(new ColorRGBA(0.75f, 0.90f, 0.98f, 1f), "IceLakeDETAIL.dds"),
    TERRAIN_LARGE_RIVER(new ColorRGBA(0.16f, 0.54f, 0.78f, 1f), "LargeRiverDETAIL.dds"),
    TERRAIN_MARSH(new ColorRGBA(0.28f, 0.42f, 0.28f, 1f), "marshdetail.dds"),
    TERRAIN_WETLAND(new ColorRGBA(0.28f, 0.42f, 0.28f, 1f), "wetlandsdetail1.dds"),
    TERRAIN_TAIGA(new ColorRGBA(0.32f, 0.42f, 0.30f, 1f), "TundraDETAIL.dds"),
    TERRAIN_TUNDRA(new ColorRGBA(0.48f, 0.50f, 0.44f, 1f), "TundraDETAIL.dds"),
    TERRAIN_PERMAFROST(new ColorRGBA(0.76f, 0.82f, 0.88f, 1f), "frostdetail.dds"),
    TERRAIN_SNOW(new ColorRGBA(0.92f, 0.96f, 1.0f, 1f), "IceDETAIL.dds"),
    TERRAIN_ICE(new ColorRGBA(0.92f, 0.96f, 1.0f, 1f), "IceDETAIL.dds"),


//    TERRAIN_OCEAN(new ColorRGBA(0.08f, 0.34f, 0.68f, 1f), "OceanDETAIL.dds"),
//    TERRAIN_HIGH_SEAS(new ColorRGBA(0.05f, 0.24f, 0.54f, 1f), "OceanDETAIL.dds"),
//    TERRAIN_COAST(new ColorRGBA(0.16f, 0.56f, 0.78f, 1f), "CoastDETAIL.dds"),
//    TERRAIN_SHALLOW_COAST(new ColorRGBA(0.24f, 0.72f, 0.84f, 1f), "Shallow_Coast_Detail.dds"),
//    TERRAIN_LAKE(new ColorRGBA(0.14f, 0.52f, 0.76f, 1f), "Lake_Detail.dds"),
//    TERRAIN_ICE_LAKE(new ColorRGBA(0.72f, 0.88f, 0.96f, 1f), "IceLakeDETAIL.dds"),
//    TERRAIN_LARGE_RIVER(new ColorRGBA(0.14f, 0.52f, 0.76f, 1f), "LargeRiverDETAIL.dds"),
//    TERRAIN_GRASS(new ColorRGBA(0.42f, 0.52f, 0.24f, 1f), "GrassDETAIL.dds"),
//    TERRAIN_PRAIRIE(new ColorRGBA(0.52f, 0.54f, 0.26f, 1f), "prairiedetail.dds"),
//    TERRAIN_PLAINS(new ColorRGBA(0.64f, 0.56f, 0.30f, 1f), "PlainsDETAIL.dds"),
//    TERRAIN_PLAINS_FERTILE(new ColorRGBA(0.54f, 0.56f, 0.28f, 1f), "PlainsDETAIL.dds"),
//    TERRAIN_SAVANNAH(new ColorRGBA(0.56f, 0.56f, 0.26f, 1f), "savannahdetail.dds"),
//    TERRAIN_SAVANNAH_LIGHT(new ColorRGBA(0.62f, 0.60f, 0.30f, 1f), "Savannah_light_DETAIL.dds"),
//    TERRAIN_SHRUBLAND(new ColorRGBA(0.54f, 0.52f, 0.32f, 1f), "Shrubland_Detail.dds"),
//    TERRAIN_ROCK_STEPPES(new ColorRGBA(0.52f, 0.48f, 0.42f, 1f), "Rock_Steppes_Detail.dds"),
//    TERRAIN_DESERT(new ColorRGBA(0.84f, 0.72f, 0.46f, 1f), "DesertDETAIL.dds"),
//    TERRAIN_MARSH(new ColorRGBA(0.32f, 0.46f, 0.32f, 1f), "marshdetail.dds"),
//    TERRAIN_WETLAND(new ColorRGBA(0.32f, 0.46f, 0.32f, 1f), "wetlandsdetail1.dds"),
//    TERRAIN_TAIGA(new ColorRGBA(0.36f, 0.46f, 0.34f, 1f), "TundraDETAIL.dds"),
//    TERRAIN_TUNDRA(new ColorRGBA(0.54f, 0.56f, 0.50f, 1f), "TundraDETAIL.dds"),
//    TERRAIN_PERMAFROST(new ColorRGBA(0.78f, 0.84f, 0.90f, 1f), "frostdetail.dds"),
//    TERRAIN_SNOW(new ColorRGBA(0.92f, 0.96f, 1.0f, 1f), "IceDETAIL.dds"),
//    TERRAIN_ICE(new ColorRGBA(0.92f, 0.96f, 1.0f, 1f), "IceDETAIL.dds"),
//    TERRAIN_HILL(new ColorRGBA(0.54f, 0.50f, 0.38f, 1f), "hilldetail.dds"),
//    TERRAIN_PEAK(new ColorRGBA(0.58f, 0.56f, 0.54f, 1f), "PeakDETAIL.dds"),

//    TERRAIN_OCEAN(new ColorRGBA(0.03f, 0.18f, 0.48f, 1f), "OceanDETAIL.dds"),
//    TERRAIN_HIGH_SEAS(new ColorRGBA(0.02f, 0.12f, 0.36f, 1f), "OceanDETAIL.dds"),
//    TERRAIN_COAST(new ColorRGBA(0.10f, 0.48f, 0.72f, 1f), "CoastDETAIL.dds"),
//    TERRAIN_SHALLOW_COAST(new ColorRGBA(0.16f, 0.64f, 0.78f, 1f), "Shallow_Coast_Detail.dds"),
//    TERRAIN_GRASS(new ColorRGBA(0.38f, 0.45f, 0.22f, 1f), "GrassDETAIL.dds"),
//    TERRAIN_PRAIRIE(new ColorRGBA(0.46f, 0.48f, 0.24f, 1f), "GrassDETAIL.dds"),
//    TERRAIN_PLAINS(new ColorRGBA(0.58f, 0.52f, 0.28f, 1f), "PlainsDETAIL.dds"),
//    TERRAIN_PLAINS_FERTILE(new ColorRGBA(0.48f, 0.50f, 0.25f, 1f), "PlainsDETAIL.dds"),
//    TERRAIN_SAVANNAH(new ColorRGBA(0.50f, 0.50f, 0.24f, 1f), "SavannahDETAIL.dds"),
//    TERRAIN_MARSH(new ColorRGBA(0.14f, 0.38f, 0.20f, 1f), "MarshDETAIL.dds"),
//    TERRAIN_WETLAND(new ColorRGBA(0.14f, 0.38f, 0.20f, 1f), "MarshDETAIL.dds"),

    TERRAIN_REEF(new ColorRGBA(0.18f, 0.76f, 0.82f, 1f), "CoastDETAIL.dds"),
//    TERRAIN_LARGE_RIVER(new ColorRGBA(0.14f, 0.62f, 0.85f, 1f), "CoastDETAIL.dds"),
    TERRAIN_LARGE_RIVERS(new ColorRGBA(0.14f, 0.62f, 0.85f, 1f), "LargeRiverDETAIL.dds"),
//    TERRAIN_ICE_LAKE(new ColorRGBA(0.35f, 0.75f, 0.92f, 1f), "IceLakeDETAIL.dds"),
//    TERRAIN_LAKE(new ColorRGBA(0.14f, 0.62f, 0.85f, 1f), "Lake_Detail.dds"),
//    TERRAIN_SHRUBLAND(new ColorRGBA(0.64f, 0.66f, 0.30f, 1f), "Shrubland_Detail.dds"),
//    TERRAIN_DESERT(new ColorRGBA(0.95f, 0.84f, 0.44f, 1f), "DesertDETAIL.dds"),
    TERRAIN_SALT_FLAT(new ColorRGBA(0.96f, 0.94f, 0.88f, 1f), "DesertDETAIL.dds"),
    TERRAIN_MANGROVE(new ColorRGBA(0.18f, 0.52f, 0.26f, 1f), "MarshDETAIL.dds"),
//    TERRAIN_TUNDRA(new ColorRGBA(0.56f, 0.64f, 0.54f, 1f), "TundraDETAIL.dds"),
//    TERRAIN_TAIGA(new ColorRGBA(0.30f, 0.56f, 0.34f, 1f), "TundraDETAIL.dds"),
//    TERRAIN_ROCK_STEPPES(new ColorRGBA(0.62f, 0.56f, 0.44f, 1f), "Rock_Steppes_Detail.dds"),
//    TERRAIN_SNOW(new ColorRGBA(0.96f, 0.98f, 1.00f, 1f), "IceDETAIL.dds"),
//    TERRAIN_PEAK(new ColorRGBA(0.64f, 0.60f, 0.54f, 1f), "PeakDETAIL.dds"),

    // --- PĂDURI & FEATURES (scară mărită la 0.075 - 0.095 ca să se vadă clar coroanele!) ---
    // --- PĂDURI & VEGETAȚIE REALĂ DIN WTP (cu .nif și .dds proprii) ---
    FEATURE_FOREST(new ColorRGBA(0.16f, 0.36f, 0.10f, 1f), "Terrain/Features/TreeLeafy/Leafy_single_tree.nif", 0.22f, -90f),
    FEATURE_LIGHT_FOREST(new ColorRGBA(0.22f, 0.42f, 0.14f, 1f), "Terrain/Features/Light_forest/Light_forest_single_tree.nif", 0.22f, -90f),
    FEATURE_DENSE_FOREST(new ColorRGBA(0.09f, 0.24f, 0.07f, 1f), "Terrain/Features/dense_forest/dichterwald01_01.nif", 0.11f, -90f),
    FEATURE_ANCIENT_FOREST(new ColorRGBA(0.08f, 0.22f, 0.08f, 1f), "Terrain/Features/ancient_forest/anc01_01.nif", 0.11f, -90f),
    FEATURE_JUNGLE(new ColorRGBA(0.12f, 0.38f, 0.09f, 1f), "Terrain/Features/Jungle/Jungle_single_tree.nif", 0.22f, -90f),
    FEATURE_TROPICAL_GROVE(new ColorRGBA(0.14f, 0.40f, 0.10f, 1f), "Terrain/Features/tropical_grove/sumpf_3_01.nif", 0.11f, -90f),
    FEATURE_TROPICAL_GROVES(new ColorRGBA(0.14f, 0.40f, 0.10f, 1f), "Terrain/Features/tropical_grove/sumpf_3_01.nif", 0.11f, -90f),
    FEATURE_MANGROVE(new ColorRGBA(0.14f, 0.36f, 0.14f, 1f), "Terrain/Features/mangrove/mangrove.nif", 0.11f, -90f),
    FEATURE_THICKET(new ColorRGBA(0.20f, 0.38f, 0.12f, 1f), "Terrain/Features/shrub/strauch_01.nif", 0.12f, -90f),
    FEATURE_SHRUB(new ColorRGBA(0.28f, 0.40f, 0.16f, 1f), "Terrain/Features/shrub/strauch_02.nif", 0.11f, -90f),
    FEATURE_CACTUS_TREES(new ColorRGBA(0.24f, 0.46f, 0.16f, 1f), "Terrain/Features/Cactus/cactus.nif", 0.12f, -90f),
    FEATURE_BARREL_CACTUS(new ColorRGBA(0.24f, 0.46f, 0.16f, 1f), "Terrain/Features/barrel_cactus/barrel_cactus.nif", 0.10f, -90f),
    FEATURE_REEF(new ColorRGBA(0.20f, 0.72f, 0.76f, 1f), "Terrain/Features/Coral_Rock/coral1.nif", 0.09f, -90f),
    FEATURE_STONE_REEF(new ColorRGBA(0.42f, 0.56f, 0.62f, 1f), "Terrain/Features/Coral_Rock/coral2.nif", 0.09f, -90f),
    FEATURE_PEARL_REEF(new ColorRGBA(0.30f, 0.78f, 0.82f, 1f), "Terrain/Features/Coral_Rock/coral1.nif", 0.09f, -90f),
    FEATURE_KELP(new ColorRGBA(0.10f, 0.42f, 0.28f, 1f), "Terrain/Features/kelp/wheat.nif", 0.09f, -90f),
    FEATURE_SEAGRASS(new ColorRGBA(0.12f, 0.48f, 0.36f, 1f), "Terrain/Features/seagrass/seagrass.nif", 0.09f, -90f),
    FEATURE_CRATER(new ColorRGBA(0.38f, 0.34f, 0.30f, 1f), "Terrain/Features/Crater/crater.nif", 0.10f, -90f),
    FEATURE_VOLCANO(new ColorRGBA(0.45f, 0.20f, 0.15f, 1f), "Terrain/Features/volcano/sopka7.nif", 0.12f, -90f),
    FEATURE_REMARKABLE_MOUNTAIN1(new ColorRGBA(0.52f, 0.48f, 0.44f, 1f), "Terrain/Features/Impassable_Mountain/peak_single.nif", 0.12f, -90f),
    FEATURE_REMARKABLE_MOUNTAIN2(new ColorRGBA(0.52f, 0.48f, 0.44f, 1f), "Terrain/Features/Impassable_Mountain/peak_single.nif", 0.12f, -90f),
    FEATURE_REMARKABLE_MOUNTAIN3(new ColorRGBA(0.52f, 0.48f, 0.44f, 1f), "Terrain/Features/Impassable_Mountain/peak_single.nif", 0.12f, -90f),
    FEATURE_FOREST_EVERGREEN(GREEN, "terrain/features/TreeEvergreen/Evergreen_single_tree.nif",       0.21f, -90f),
    FEATURE_FOREST_TUNDRA(GREEN,    "terrain/features/TreeSnowy/Snowy_single_tree.nif",               0.20f, -90f),
    FEATURE_ICE(new ColorRGBA(0.85f, 0.93f, 0.98f, 1f)),
    FEATURE_WILD_FLOWERS(new ColorRGBA(0.85f, 0.75f, 0.25f, 1f), null),
    FEATURE_BOG(new ColorRGBA(0.20f, 0.36f, 0.18f, 1f), "Terrain/Features/FloodPlains/Floodplain.nif", 0.10f, -90f),
    FEATURE_SWAMP(new ColorRGBA(0.18f, 0.34f, 0.18f, 1f), "Terrain/Features/FloodPlains/Floodplain.nif", 0.10f, -90f),
    FEATURE_FLOOD_PLAINS(new ColorRGBA(0.28f, 0.48f, 0.18f, 1f), "Terrain/Features/FloodPlains/Floodplain.nif", 0.10f, -90f),
    FEATURE_RIVER_FORD(new ColorRGBA(0.45f, 0.40f, 0.28f, 1f), null),
    FEATURE_LUSHGRASS(new ColorRGBA(0.22f, 0.52f, 0.14f, 1f), null),
    FEATURE_MEADOW(new ColorRGBA(0.26f, 0.54f, 0.16f, 1f), null),
    FEATURE_MOSS(new ColorRGBA(0.24f, 0.42f, 0.22f, 1f), null),
    FEATURE_LICHEN(new ColorRGBA(0.48f, 0.52f, 0.44f, 1f), null),
    FEATURE_SALT_PAN(new ColorRGBA(0.92f, 0.90f, 0.84f, 1f), null),
    FEATURE_SALT_DRAINAGE(new ColorRGBA(0.86f, 0.84f, 0.76f, 1f), null),
    FEATURE_TAR_PIT(new ColorRGBA(0.12f, 0.12f, 0.14f, 1f), null),
    FEATURE_BLIZZARD(new ColorRGBA(0.90f, 0.95f, 1.0f, 1f), null),
    FEATURE_SANDSTORM(new ColorRGBA(0.88f, 0.74f, 0.42f, 1f), null),
    FEATURE_ROCK_FORMATIONS_TEMPERATE(new ColorRGBA(0.50f, 0.48f, 0.45f, 1f), null),
    FEATURE_ROCK_FORMATIONS_DESERT(new ColorRGBA(0.72f, 0.54f, 0.36f, 1f), null),
    FEATURE_ROCK_FORMATIONS_POLAR(new ColorRGBA(0.76f, 0.82f, 0.88f, 1f), null),

    // Curenți oceanici / vânturi comerciale (ignorate curat, fără spam în log)
    FEATURE_ARROW_N(ColorRGBA.Cyan, null),
    FEATURE_ARROW_S(ColorRGBA.Cyan, null),
    FEATURE_ARROW_E(ColorRGBA.Cyan, null),
    FEATURE_ARROW_W(ColorRGBA.Cyan, null),
    FEATURE_ARROW_NE(ColorRGBA.Cyan, null),
    FEATURE_ARROW_NW(ColorRGBA.Cyan, null),
    FEATURE_ARROW_SE(ColorRGBA.Cyan, null),
    FEATURE_ARROW_SW(ColorRGBA.Cyan, null),

    // --- AȘEZĂRI (modele .nif reale din Civ4: Colonization / WTP) ---
    CITY_EUROPEAN(ColorRGBA.Red,     "structures/cities/colony_euro_early.nif",   0.16f, -90f),
    CITY_NATIVE(ColorRGBA.Orange,    "structures/cities/nativeamerican_east.nif", 0.16f, -90f),
    CITY_CARIBBEAN(ColorRGBA.Orange, "structures/cities/caribbean.nif",           0.16f, -90f),
    CITY_MESO(ColorRGBA.Yellow,      "structures/cities/meso-american_city.nif",  0.16f, -90f),

    // --- UNITĂȚI REALE (.nif) ---
    UNIT_CARAVEL(ColorRGBA.Blue,     "Units/Caravel/Caravel.nif",                 0.065f, -90f),
    UNIT_GALLEON(ColorRGBA.Blue,     "Units/Galleon/Galleon.nif",                 0.065f, -90f),
    UNIT_MERCHANTMAN(ColorRGBA.Blue, "Units/Merchantman/Merchantman.nif",         0.065f, -90f),
    UNIT_FRIGATE(ColorRGBA.Red,      "Units/Frigate/Frigate.nif",                 0.065f, -90f),
    UNIT_PRIVATEER(ColorRGBA.Black,  "Units/Privateer/Privateer.nif",             0.065f, -90f),
    UNIT_COLONIST(ColorRGBA.White,   "Units/Free_Colonist/Free_Colonist.nif",     0.075f, -90f),
    UNIT_FREE_COLONIST(ColorRGBA.White, "Units/Free_Colonist/Free_Colonist.nif",  0.075f, -90f),
    UNIT_SCOUT(ColorRGBA.Green,      "Units/Scout/Scout.nif",                     0.075f, -90f),
    UNIT_PIONEER(ColorRGBA.Yellow,   "Units/Pioneer/Pioneer.nif",                 0.075f, -90f),
    UNIT_SOLDIER(ColorRGBA.Red,      "Units/Musketman/Musketman.nif",             0.075f, -90f),
    UNIT_DRAGOON(ColorRGBA.Red,      "Units/Dragoon/Dragoon.nif",                 0.075f, -90f),
    UNIT_NATIVE(ColorRGBA.Orange,    "Units/Native_Warrior/Native_Warrior.nif",   0.075f, -90f),
    UNIT_DEFAULT(ColorRGBA.White,    "Units/Free_Colonist/Free_Colonist.nif",     0.075f, -90f),

    // --- ÎMBUNĂTĂȚIRI REALE (.nif) ---
    IMPROVEMENT_ANCIENT_RUINS(ColorRGBA.Gray, "structures/buildings/Ruins/Ruins_North.nif", 0.065f, -90f),
    IMPROVEMENT_FARM(ColorRGBA.Yellow,      "structures/improvements/Farm/farm_1x1_building.nif", 0.065f, -90f),
    IMPROVEMENT_MINE(ColorRGBA.DarkGray,    "structures/improvements/Mine2/mine.nif",     0.065f, -90f),
    IMPROVEMENT_LODGE(ColorRGBA.Brown,      "structures/improvements/Lodge/Lodge.nif",    0.065f, -90f),


    // --- ÎMBUNĂTĂȚIRI & GOODY HUTS REALE ---
    IMPROVEMENT_GOODY_HUT(ColorRGBA.Brown,  "structures/buildings/Ruins/Ruins_North.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT2(ColorRGBA.Brown, "structures/improvements/NativeHostileVillage/tribalvillage.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT3(ColorRGBA.Brown, "structures/buildings/Ruins/Ruins_South.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT4(ColorRGBA.Brown, "structures/improvements/caves/cave.nif",     0.065f, -90f),
    IMPROVEMENT_GOODY_HUT5(ColorRGBA.Brown, "structures/improvements/campfire/campfire.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT6(ColorRGBA.Brown, "structures/improvements/shipwreck/shipwreck.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT7(ColorRGBA.Brown, "structures/buildings/Ruins/Ruins_North.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT8(ColorRGBA.Brown, "structures/buildings/Ruins/Ruins_South.nif", 0.065f, -90f),

    // --- RESURSE (unice, fără duplicate, cu rotația corectă pentru plante vs modele Z-up) ---
    BONUS_BANANA(ColorRGBA.Yellow,        "Terrain/Resources/Banana/Banana.NIF",                   0.045f, -90f),
    BONUS_APPLE(ColorRGBA.Red,            "terrain/resources/apple/banana.nif",                    0.045f, -90f),
    BONUS_APPLES(ColorRGBA.Red,           "terrain/resources/apple/banana.nif",                    0.045f, -90f),
    BONUS_PINE_APPLE(ColorRGBA.Yellow,    "terrain/resources/Pine_Apple/banana.nif",               0.045f, -90f),
    BONUS_PAPAYA(ColorRGBA.Orange,        "terrain/resources/Papaya/papaya.nif",                   0.045f,   0f),
    BONUS_GUAVA(ColorRGBA.Green,          "terrain/resources/Guava/guava.nif",                     0.045f,   -90f),
    BONUS_CHERRIES(ColorRGBA.Red,         "terrain/resources/Cherries/Cherry_Trees.nif",           0.045f, -90f),
    BONUS_MELON(ColorRGBA.Green,          "terrain/resources/Melon/watermelon.nif",                0.045f,   0f),
    BONUS_BLUE_BERRIES(ColorRGBA.Blue,    "terrain/resources/Blue_Berries/dye.nif",                0.045f,   0f),
    BONUS_CRAN_BERRIES(ColorRGBA.Red,     "terrain/resources/Cran_Berries/wheat.nif",              0.045f,   0f),
    BONUS_HUCKLE_BERRIES(ColorRGBA.Blue,  "terrain/resources/Huckle_Berries/dye.nif",              0.045f,   0f),
    BONUS_TUNDRA_BERRIES(ColorRGBA.Red,   "terrain/resources/Berries/lemqes.nif",                   0.045f,   0f),
    BONUS_TOBACCO(ColorRGBA.Brown,        "terrain/resources/tobacco/tobacco_civlopedia.nif",      0.045f, -90f),
    BONUS_SUGAR(ColorRGBA.White,          "terrain/resources/Sugar/Sugar.nif",                     0.045f, -90f),
    BONUS_COTTON(ColorRGBA.White,         "terrain/resources/cotton/cotton_civlopedia.nif",        0.045f, -90f),
    BONUS_COFFEE(ColorRGBA.Brown,         "terrain/resources/Coffee/cofwes.nif",                   0.045f,   0f),
    BONUS_COCA(ColorRGBA.Green,           "terrain/resources/Coca/wheat.nif",                      0.045f,   0f),
    BONUS_HEMP(ColorRGBA.Green,           "terrain/resources/Hemp/Cnq.nif",                        0.045f,   0f),
    BONUS_YERBA(ColorRGBA.Green,          "terrain/resources/Yerba/cnq.nif",                       0.045f,   0f),
    BONUS_BEANS(ColorRGBA.Brown,          "terrain/resources/Beans/cnq.nif",                       0.045f,   0f),
    BONUS_FLAX(ColorRGBA.Blue,            "terrain/resources/Flax/flax_pedia.nif",                 0.045f,   0f),
    BONUS_RAPE(ColorRGBA.Yellow,          "terrain/resources/Rape/rape_colopedia.nif",             0.045f,   0f),
    BONUS_RICE(ColorRGBA.Yellow,          "terrain/resources/rice/rice.nif",                       0.045f,   0f),
    BONUS_BARLEY(ColorRGBA.Yellow,        "terrain/resources/Barley/wheat.nif",                    0.045f,   0f),
    BONUS_WHEAT(ColorRGBA.Yellow,         "terrain/resources/Wheat_new/wheat.nif",                 0.045f,   0f),
    BONUS_CORN(ColorRGBA.Yellow,          "terrain/resources/corn/crops.nif",                       0.045f, -90f),
    BONUS_SWEET_POTATO(ColorRGBA.Orange,  "terrain/resources/Sweet_Potato/wheat.nif",              0.045f,   0f),
    BONUS_POTATO(ColorRGBA.Brown,         "terrain/resources/potato/potato.nif",                   0.045f,   0f),
    BONUS_PUMPKIN(ColorRGBA.Orange,       "terrain/resources/pumpkin/Wheat.nif",                   0.045f,   0f),
    BONUS_SQUASH(ColorRGBA.Orange,        "terrain/resources/Squash/lemqes.nif",                   0.045f,   0f),
    BONUS_TOMATO(ColorRGBA.Red,           "terrain/resources/Tomato/lemqes.nif",                   0.045f,   0f),
    BONUS_LEMONS(ColorRGBA.Yellow,        "terrain/resources/lemon/lemqes.nif",                    0.045f,   0f),
    BONUS_OLIVES(ColorRGBA.Green,         "terrain/resources/Olive/olives.nif",                    0.045f,   0f),
    BONUS_VANILLA(ColorRGBA.Yellow,       "terrain/resources/Vanilla/vanilla.nif",                 0.045f,   0f),
    BONUS_RED_PEPPER(ColorRGBA.Red,       "terrain/resources/Paprika/Paprika.nif",                 0.045f,   0f),
    BONUS_PASSION_FRUIT(ColorRGBA.Magenta,"terrain/resources/Passion_Fruit/Passion_Fruit.nif",     0.045f,   0f),
    BONUS_AVOCADO(ColorRGBA.Green,        "terrain/resources/Avocado/Avocado.nif",                 0.045f,   0f),
    BONUS_GRAPES(ColorRGBA.Magenta,       "terrain/resources/Grape/wine.nif",                    0.045f, -90f),
    BONUS_COCOA(ColorRGBA.Brown,          "terrain/resources/cocoa/cocoa.nif",                     0.045f,   0f),
    BONUS_COCONUT(ColorRGBA.Brown,        "terrain/resources/Coconut/coconut.nif",                 0.045f,   0f),
    BONUS_CACTUS(ColorRGBA.Green,         "terrain/resources/Cactus/cactus.nif",                   0.045f,   0f),
    BONUS_CASSAVA(ColorRGBA.Brown,        "terrain/resources/Cassava/wheat.nif",                   0.045f,   0f),
    BONUS_KAUTSCHUK(ColorRGBA.White,      "terrain/resources/rubber/silk.nif",                     0.045f, -90f),
    BONUS_INDIGO(ColorRGBA.Blue,          "terrain/resources/Indigo/Indigo.nif",                   0.045f, 0f),
    BONUS_MUSHROOMS(ColorRGBA.Brown,      "terrain/resources/Mushrooms/mushrooms.nif",             0.045f,   -90f),
    BONUS_TIMBER(ColorRGBA.Brown,         "terrain/resources/holz/timber.nif",                     0.045f, -90f),
    BONUS_HARDWOOD(ColorRGBA.Brown,       "terrain/resources/Hard_Wood/olive_press.nif",           0.045f, -90f),
    BONUS_BLOODWOOD(ColorRGBA.Red,        "terrain/resources/Bloodwood/blauholz.nif",              0.045f, -90f),
    BONUS_MAPLE_TREES(ColorRGBA.Orange,   "terrain/resources/Maple_Trees/blauholz.nif",            0.045f, -90f),
    BONUS_BOREAL_FOREST(ColorRGBA.Green,  "terrain/resources/giant_tree/giant_tree.nif",           0.045f, -90f),
    BONUS_GIANT_TREE(ColorRGBA.Green,     "terrain/resources/giant_tree/giant_tree.nif",           0.045f, -90f),
    BONUS_BEE_HIVE(ColorRGBA.Yellow,      "terrain/resources/beehive/banana.nif",                  0.045f, -90f),

    // --- ANIMALE & PĂSĂRI ---
    BONUS_HORSE(ColorRGBA.Brown,          "terrain/resources/Horse/horse.nif",                     0.035f, -90f),
    BONUS_HORSES(ColorRGBA.Brown,         "terrain/resources/Horse/horse.nif",                     0.035f, -90f),
    BONUS_COW(ColorRGBA.Brown,            "terrain/resources/cow/cow_fx.nif",                      0.035f, -90f),
    BONUS_CATTLE(ColorRGBA.Brown,         "terrain/resources/cow/cow_fx.nif",                      0.035f, -90f),
    BONUS_BISON(ColorRGBA.Brown,          "terrain/resources/bison/cow_fx2.nif",                   0.035f, -90f),
    BONUS_DEER(ColorRGBA.Brown,           "terrain/resources/deer/deer.nif",                       0.035f, -90f),
    BONUS_MOOSE(ColorRGBA.Brown,          "terrain/resources/moose/Moose_FX.nif",                  0.035f, -90f),
    BONUS_CARIBOU(ColorRGBA.Brown,        "terrain/resources/caribou/Caribou_FX.nif",              0.035f, -90f),
    BONUS_MUSK_OX(ColorRGBA.Brown,        "terrain/resources/muskox/Muskox_FX.nif",                0.035f, -90f),
    BONUS_SHEEP(ColorRGBA.White,          "terrain/resources/sheep/sheep_fx.nif",                0.035f, -90f),
    BONUS_GOAT(ColorRGBA.White,           "terrain/resources/Goat/Goat_FX.nif",                     0.035f, -90f),
    BONUS_BIG_HORN(ColorRGBA.Brown,       "terrain/resources/big_horn_sheep/Bighorn_Sheep_FX.nif", 0.035f, -90f),
    BONUS_LLAMA(ColorRGBA.Brown,          "terrain/resources/llama/Llama.nif",                     0.035f, -90f),
    BONUS_PIG(ColorRGBA.Pink,             "terrain/resources/Pig/Pig_FX.nif",                      0.035f, -90f),
    BONUS_CHICKEN(ColorRGBA.White,        "terrain/resources/Chickens/Chickens_FX.nif",            0.035f, -90f),
    BONUS_TURKEYS(ColorRGBA.Brown,        "terrain/resources/turkeys/Turkey_FX.nif",             0.035f, -90f),
    BONUS_DOMESTIC_GOOSE(ColorRGBA.White, "terrain/resources/Goose/Goose_FX.nif",                   0.035f, -90f),
    BONUS_CANADA_GOOSE(ColorRGBA.Brown,   "terrain/resources/Canada_Goose/Goose_FX.nif",           0.035f, -90f),
    BONUS_DUCK(ColorRGBA.Brown,           "terrain/resources/duck/Duck_FX.nif",                    0.035f, -90f),
    BONUS_RABBIT(ColorRGBA.Gray,          "terrain/resources/rabbits/Rabbit_FX.nif",                0.035f, -90f),
    BONUS_GUINEA_PIG(ColorRGBA.Brown,     "terrain/resources/guinea_pig/Guinea_Pig_FX.nif",        0.035f, -90f),
    BONUS_RED_FOX(ColorRGBA.Orange,       "terrain/resources/redfox/Red_Fox_FX.nif",                0.035f, -90f),
    BONUS_POLAR_FOX(ColorRGBA.White,      "terrain/resources/arcticfox/Arctic_Fox_FX.nif",          0.035f, -90f),
    BONUS_CAPYBARA(ColorRGBA.Brown,       "terrain/resources/capybara/Capybara_FX.nif",             0.035f, -90f),
    BONUS_TAPIR(ColorRGBA.Brown,          "terrain/resources/tapir/Tapir_FX.nif",                  0.035f, -90f),
    BONUS_IGUANA(ColorRGBA.Green,         "terrain/resources/iguana/Iguana_FX.nif",                0.035f, -90f),
    BONUS_VULTURE(ColorRGBA.DarkGray,     "terrain/resources/vulture/Vulture_FX.nif",              0.035f, -90f),
    BONUS_TOUCAN(ColorRGBA.Orange,        "terrain/resources/toucan/toucan.nif",                   0.035f, -90f),
    BONUS_PARROTS(ColorRGBA.Red,          "terrain/resources/parrots/bird2.nif",                   0.035f, -90f),
    BONUS_GULL(ColorRGBA.White,           "terrain/resources/gull/Gull_FX.nif",                    0.035f, -90f),
    BONUS_LOON(ColorRGBA.Black,           "terrain/resources/loon/Loon_FX.nif",                    0.035f, -90f),
    BONUS_BOOBY(ColorRGBA.White,          "terrain/resources/booby/Booby_FX.nif",                  0.035f, -90f),
    BONUS_PENGUIN(ColorRGBA.Black,        "terrain/resources/penguin/Penguin_FX.nif",              0.035f, -90f),

    // --- APĂ & MINERALE ---
    BONUS_SEALS(ColorRGBA.Gray,           "terrain/resources/Fur_Seal/Crab.nif",                   0.035f, -90f),
    BONUS_FUR_SEAL(ColorRGBA.Gray,        "terrain/resources/Fur_Seal/Crab.nif",                   0.035f, -90f),
    BONUS_SEA_OTTERS(ColorRGBA.Brown,     "terrain/resources/Sea_Otter/Fur.nif",                   0.035f, -90f),
    BONUS_WALRUSS(ColorRGBA.Gray,         "terrain/resources/Sea_Walrus/Sea_Lions_fx.nif",       0.035f, -90f),
    BONUS_FUR(ColorRGBA.Brown,            "Terrain/Resources/Fur/Fur.nif",                         0.035f, -90f),
    BONUS_FISH(ColorRGBA.Cyan,            "terrain/resources/fish/Fish.nif",                       0.035f, -90f),
    BONUS_HIGH_SEA_FISH(ColorRGBA.Cyan,   "terrain/resources/HighSeaFish/fish.nif",                    0.035f, -90f),
    BONUS_HIGH_SEA_FISH2(ColorRGBA.Cyan,  "terrain/resources/mackerel/mackerel_FX.nif",                0.035f, -90f),
    BONUS_HIGH_SEA_FISH3(ColorRGBA.Cyan,  "terrain/resources/marlin/marlin_FX.nif",                0.035f, -90f),
    BONUS_HIGH_SEA_FISH4(ColorRGBA.Cyan,  "terrain/resources/tuna/tuna_FX.nif",                    0.035f, -90f),
    BONUS_WHALE(ColorRGBA.Blue,           "terrain/resources/whale/whale.nif",                     0.035f, -90f),
    BONUS_HUMPBACK_WHALE(ColorRGBA.Blue,  "terrain/resources/humpback_whale/Whale.nif",            0.035f, -90f),
    BONUS_SHRIMP(ColorRGBA.Pink,          "terrain/resources/Shrimp/shrimp.nif",                   0.035f, -90f),
    BONUS_CRAB(ColorRGBA.Red,             "terrain/resources/Crab/Crab.nif",                       0.035f, -90f),
    BONUS_PEARLS(ColorRGBA.White,         "terrain/resources/pearls/clam.nif",                     0.035f, -90f),
    BONUS_PEARLS_2(ColorRGBA.White,       "terrain/resources/Pearls_2/clam.nif",                   0.035f, -90f),
    BONUS_SILVER(ColorRGBA.LightGray,     "Terrain/Resources/Silver/Silver.nif",                      0.045f, -90f),
    BONUS_GOLD(ColorRGBA.Yellow,          "terrain/resources/Gold/Gold.nif",                 0.045f, -90f),
    BONUS_IRON(ColorRGBA.DarkGray,        "Terrain/Resources/Iron/Iron.nif",                          0.045f, -90f),
    BONUS_COAL(ColorRGBA.Black,           "terrain/resources/Coal/coal.nif",                       0.045f, -90f),
    BONUS_CLAY(ColorRGBA.Orange,          "terrain/resources/Clay/clay.nif",                       0.045f, -90f),
    BONUS_STONE(ColorRGBA.Gray,           "terrain/resources/Stone/Stone.nif",                     0.045f, -90f),
    BONUS_SALT(ColorRGBA.White,           "terrain/resources/salt/marble.nif",                     0.045f, -90f),
    BONUS_GEMS(ColorRGBA.Cyan,            "terrain/resources/Gems/gems.nif",                       0.045f, -90f),
    BONUS_MINERALS(ColorRGBA.Magenta,     "terrain/resources/bodenschatz/gems.nif",                    0.045f, -90f),
    BONUS_BOG_ORE(ColorRGBA.Brown,        "terrain/resources/Bog_Ore/gems.nif",                    0.045f, -90f),
    BONUS_PEAT(ColorRGBA.DarkGray,        "terrain/resources/Peat/peat.nif",                       0.045f,   0f),
    BONUS_OASIS(ColorRGBA.Cyan,           "terrain/resources/oase/oase.nif",                       0.045f, -90f),
    BONUS_WATERHOLE(ColorRGBA.Cyan,       "terrain/resources/Waterhole/oase.nif",                   0.045f, -90f),
    // --- FALLBACK UNIVERSAL ---
    UNKNOWN(new ColorRGBA(0.8f, 0.2f, 0.8f, 1f)),
    ;


    public final ColorRGBA color;
    public final String textureName;
    public final String nifPath;
    public final float scale;
    public final float rotXDeg;

    MapItemType(ColorRGBA color) {
        this(color, null, null, 0f, 0f);
    }
    MapItemType(ColorRGBA color, String textureName) {
        this(color, textureName, null, 0f, 0f);
    }
    MapItemType(ColorRGBA color, String nifPath, float scale, float rotXDeg) {
        this(color, null, nifPath, scale, rotXDeg);
    }
    MapItemType(ColorRGBA color, String textureName, String nifPath, float scale, float rotXDeg) {
        this.color = color;
        this.textureName = textureName;
        this.nifPath = nifPath;
        this.scale = scale;
        this.rotXDeg = rotXDeg;
    }
    public boolean hasModel() {
        return nifPath != null;
    }
    public static MapItemType fromString(String name) {
        if (name == null || name.isBlank()) return UNKNOWN;
        try {
            return valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Tip neconfigurat in MapItemType: " + name);
            return UNKNOWN;
        }
    }

    public boolean isValid() {
        return this != NONE;
    }

}