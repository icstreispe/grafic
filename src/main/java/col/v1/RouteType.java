package col.v1;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RouteType {
    NONE(0f, null),
    ROUTE_TRAIL(0.28f, "RoadPRIMITIVE.dds"),
    ROUTE_ROAD(0.36f, "RoadPRIMITIVE.dds"),
    ROUTE_COUNTRY_ROAD(0.40f, "RoadPRIMITIVE.dds"),
    ROUTE_PLASTERED_ROAD(0.44f, "RoadPRIMITIVE.dds"),
    ROUTE_RAILROAD(0.46f, "RoadPRIMITIVE.dds");

    public final float halfWidth;
    public final String textureName;

    public static RouteType fromId(String raw) {
        if (raw == null || raw.isBlank()) return NONE;
        try {
            return valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("RouteType necunoscut in WBSave: '" + raw + "'");
        }
    }
}
