package col.v1;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class WbsMapParser {

    public static class MapData {
        public final int width;
        public final int height;
        public final Plot[][] grid;

        public MapData(int width, int height, Plot[][] grid) {
            this.width = width;
            this.height = height;
            this.grid = grid;
        }
    }

    public static MapData parse(String filePath) {
        int width = 48, height = 72;
        List<Plot> parsedPlots = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            Plot current = null;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("grid width=")) width = parseIntAfterEquals(line);
                else if (line.startsWith("grid height=")) height = parseIntAfterEquals(line);
                else if (line.equals("BeginPlot")) current = new Plot();
                else if (line.equals("EndPlot") && current != null) {
                    parsedPlots.add(current);
                    current = null;
                } else if (current != null) {
                    parsePlotBlock(br, line, current);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return buildMapData(width, height, parsedPlots);
    }

    private static MapData buildMapData(int width, int height, List<Plot> parsedPlots) {
        Plot[][] grid = new Plot[width][height];
        for (Plot p : parsedPlots) {
            if (p.x >= 0 && p.x < width && p.y >= 0 && p.y < height) {
                grid[p.x][p.y] = p;
            }
        }
        System.out.println("WBSave parsat: " + width + "x" + height + " (" + parsedPlots.size() + " celule)");
        return new MapData(width, height, grid);
    }

    private static void parsePlotBlock(BufferedReader br, String line, Plot plot) throws Exception {
        if (line.equals("BeginCity")) {
            plot.city = parseCityBlock(br);
        } else if (line.equals("BeginUnit")) {
            plot.units.add(parseUnitBlock(br));
        } else {
            parsePlotLine(line, plot);
        }
    }

    private static Plot.CityInfo parseCityBlock(BufferedReader br) throws Exception {
        String name = "Colonie";
        int owner = 0, pop = 1;
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.equals("EndCity")) break;
            if (line.startsWith("CityName=")) name = line.split("=")[1].trim();
            else if (line.startsWith("CityOwner=")) owner = parseIntAfterEquals(line);
            else if (line.startsWith("Population=")) pop = parseIntAfterEquals(line);
        }
        return new Plot.CityInfo(name, owner, pop);
    }

    private static Plot.UnitInfo parseUnitBlock(BufferedReader br) throws Exception {
        String type = "UNIT_UNKNOWN";
        int owner = 0;
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.equals("EndUnit")) break;
            if (line.startsWith("UnitType=")) type = line.split("=")[1].split(",")[0].trim();
            else if (line.startsWith("UnitOwner=")) owner = parseIntAfterEquals(line);
        }
        return new Plot.UnitInfo(type, owner);
    }

    private static void parsePlotLine(String line, Plot plot) {
        if (line.startsWith("x=")) {
            String[] parts = line.split(",");
            plot.x = parseIntAfterEquals(parts[0]);
            plot.y = parseIntAfterEquals(parts[1]);
        } else if (line.startsWith("PlotType=")) plot.plotType = PlotType.fromId(parseIntAfterEquals(line));
        else if (line.startsWith("TerrainType=")) plot.terrainType = line.split("=")[1].trim();
        else if (line.startsWith("FeatureType=")) plot.featureType = line.split("=")[1].split(",")[0].trim();
        else if (line.startsWith("BonusType=")) plot.bonusType = line.split("=")[1].trim();
        else if (line.startsWith("EuropeType=")) plot.europeType = line.split("=")[1].trim();
        else if (line.startsWith("ImprovementType=")) plot.improvementType = line.split("=")[1].trim();
        else if (line.startsWith("RouteType=")) plot.routeType = line.split("=")[1].trim();
        else if (line.startsWith("isNOfRiver")) plot.isNOfRiver = true;
        else if (line.startsWith("isWOfRiver")) plot.isWOfRiver = true;
    }

    private static int parseIntAfterEquals(String part) {
        return Integer.parseInt(part.split("=")[1].trim());
    }
}
