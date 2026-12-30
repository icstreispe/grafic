package col.v1;

import com.jme3.math.ColorRGBA;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UnitType implements ModelSpec {
    UNIT_CARAVEL(ColorRGBA.Blue, "Units/Caravel/Caravel.nif", 0.065f, -90f),
    UNIT_GALLEON(ColorRGBA.Blue, "Units/Galleon/Galleon.nif", 0.065f, -90f),
    UNIT_MERCHANTMAN(ColorRGBA.Blue, "Units/Merchantman/Merchantman.nif", 0.065f, -90f),
    UNIT_FRIGATE(ColorRGBA.Red, "Units/Frigate/Frigate.nif", 0.065f, -90f),
    UNIT_PRIVATEER(ColorRGBA.Black, "Units/Privateer/Privateer.nif", 0.065f, -90f),
    UNIT_COLONIST(ColorRGBA.White, "Units/Free_Colonist/Free_Colonist.nif", 0.075f, -90f),
    UNIT_FREE_COLONIST(ColorRGBA.White, "Units/Free_Colonist/Free_Colonist.nif", 0.075f, -90f),
    UNIT_SCOUT(ColorRGBA.Green, "Units/Scout/Scout.nif", 0.075f, -90f),
    UNIT_PIONEER(ColorRGBA.Yellow, "Units/Pioneer/Pioneer.nif", 0.075f, -90f),
    UNIT_SOLDIER(ColorRGBA.Red, "Units/Musketman/Musketman.nif", 0.075f, -90f),
    UNIT_DRAGOON(ColorRGBA.Red, "Units/Dragoon/Dragoon.nif", 0.075f, -90f),
    UNIT_NATIVE(ColorRGBA.Orange, "Units/Native_Warrior/Native_Warrior.nif", 0.075f, -90f),
    UNIT_DEFAULT(ColorRGBA.White, "Units/Free_Colonist/Free_Colonist.nif", 0.075f, -90f);

    private final ColorRGBA color;
    private final String nifPath;
    private final float scale;
    private final float rotXDeg;

    public static UnitType fromIdOrDefault(String raw) {
        if (raw == null || raw.isBlank()) return UNIT_DEFAULT;
        try {
            return valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNIT_DEFAULT;
        }
    }
}
