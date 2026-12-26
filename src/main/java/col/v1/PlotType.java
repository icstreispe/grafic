package col.v1;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum PlotType {
    PEAK(0, "Munte", 26f),
    HILLS(1, "Deal", 11f),
    LAND(2, "Campie", 3f),
    OCEAN(3, "Apa", 0f);

    public final int id;
    public final String label;
    public final float elevation;

    public static PlotType fromId(int id) {
        for (PlotType pt : values()) if (pt.id == id) return pt;
        return LAND;
    }
}
