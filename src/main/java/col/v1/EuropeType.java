package col.v1;

import com.jme3.math.ColorRGBA;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum EuropeType {
    NONE("Niciuna", new ColorRGBA(0f, 0f, 0f, 0f)),
    EUROPE_WEST("Europa Vest", new ColorRGBA(0.95f, 0.80f, 0.20f, 0.45f)),
    EUROPE_EAST("Europa Est", new ColorRGBA(0.95f, 0.80f, 0.20f, 0.45f)),
    EUROPE_NORTH("Europa Nord", new ColorRGBA(0.95f, 0.80f, 0.20f, 0.45f)),
    EUROPE_SOUTH("Europa Sud", new ColorRGBA(0.95f, 0.80f, 0.20f, 0.45f));

    public final String label;
    public final ColorRGBA color;

    public static EuropeType fromId(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("Valoare EuropeType goala");
        }
        try {
            return valueOf(raw.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Valoare EuropeType necunoscuta: '" + raw + "'");
        }
    }
}
