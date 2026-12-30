package col.v1;

import java.util.ArrayList;
import java.util.List;

public class Plot {
    public int x, y;
    public PlotType plotType = PlotType.LAND;
    public TerrainType terrain = TerrainType.TERRAIN_OCEAN;
    public FeatureType feature = FeatureType.NONE;
    public int featureVariety = 0;
    public BonusType bonus = BonusType.NONE;
    public ImprovementType improvement = ImprovementType.NONE;
    public RouteType route = RouteType.NONE;
    public EuropeType europe = EuropeType.NONE;
    public boolean isNOfRiver, isWOfRiver;
    public int riverNSDirection = -1, riverWEDirection = -1;
    public CityInfo city;
    public final List<UnitInfo> units = new ArrayList<>();

    public record CityInfo(int owner, String name, int population) {}
    public record UnitInfo(int owner, String type) {}
}
