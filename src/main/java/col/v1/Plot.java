package col.v1;

import java.util.ArrayList;
import java.util.List;

public class Plot {
    public int x;
    public int y;
    public PlotType plotType = PlotType.LAND;
    public String terrainType = "TERRAIN_OCEAN";
    public String featureType = null;
    public String bonusType = null;
    public String europeType = null;
    public String improvementType = null;
    public String routeType = null;
    public boolean isNOfRiver = false;
    public boolean isWOfRiver = false;

    public CityInfo city = null;
    public final List<UnitInfo> units = new ArrayList<>();

    public record CityInfo(String name, int owner, int population) {}
    public record UnitInfo(String type, int owner) {}
}
