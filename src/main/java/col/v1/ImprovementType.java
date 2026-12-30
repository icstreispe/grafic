package col.v1;

import com.jme3.math.ColorRGBA;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ImprovementType implements ModelSpec {
    NONE(ColorRGBA.White, null, 0f, 0f),
    IMPROVEMENT_ANCIENT_RUINS(ColorRGBA.Gray, "structures/buildings/Ruins/Ruins_North.nif", 0.065f, -90f),
    IMPROVEMENT_FARM(ColorRGBA.Yellow, "structures/improvements/Farm/farm_1x1_building.nif", 0.065f, -90f),
    IMPROVEMENT_MINE(ColorRGBA.DarkGray, "structures/improvements/Mine2/mine.nif", 0.065f, -90f),
    IMPROVEMENT_LODGE(ColorRGBA.Brown, "structures/improvements/Lodge/Lodge.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT(ColorRGBA.Brown, "structures/buildings/Ruins/Ruins_North.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT2(ColorRGBA.Brown, "structures/improvements/NativeHostileVillage/tribalvillage.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT3(ColorRGBA.Brown, "structures/buildings/Ruins/Ruins_South.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT4(ColorRGBA.Brown, "structures/improvements/caves/cave.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT5(ColorRGBA.Brown, "structures/improvements/campfire/campfire.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT6(ColorRGBA.Brown, "structures/improvements/shipwreck/shipwreck.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT7(ColorRGBA.Brown, "structures/buildings/Ruins/Ruins_North.nif", 0.065f, -90f),
    IMPROVEMENT_GOODY_HUT8(ColorRGBA.Brown, "structures/buildings/Ruins/Ruins_South.nif", 0.065f, -90f);

    private final ColorRGBA color;
    private final String nifPath;
    private final float scale;
    private final float rotXDeg;

    public static ImprovementType fromId(String raw) {
        if (raw == null || raw.isBlank()) throw new IllegalStateException("ImprovementType gol");
        try {
            return valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("ImprovementType necunoscut in WBSave: '" + raw + "'");
        }
    }
}