package col.v1;

import col.v1.Plot.CityInfo;
import col.v1.Plot.UnitInfo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

public class WbsMapParser {

    private static final Set<String> IGNORED_PLOT_KEYS = Set.of(
        "TeamReveal", "ScriptData", "Landmark", "StartingPlot", "RiverCrossingCount"
    );

    private static final Set<String> IGNORED_UNIT_KEYS = Set.of(
            "UnitName", "LeaderUnitType", "Damage", "Level", "Experience",
            "PromotionType", "FacingDirection", "Sleep", "Fortify", "Patrol",
            "RouteTo", "Profession", "ProfessionType", "YieldStored", "YieldType",
            "UnitAIType", "IsImmobile", "CommandType"
    );
    private static final Set<String> IGNORED_CITY_KEYS = Set.of(
            "BuildingType", "CitizenType", "CitizenProfession", "YieldStored",
            "Culture", "ScriptData", "ProductionUnit", "ProductionBuilding",
            "ProductionProcess", "PopConscript", "EverOwned", "LandWorked",
            "HurryType", "RebelSentiment", "CityDefense"
    );

    private static final Map<String, BiConsumer<Plot, String>> PLOT_HANDLERS = Map.ofEntries(
        Map.entry("PlotType", (p, v) -> p.plotType = PlotType.fromCode(Integer.parseInt(v))),
        Map.entry("TerrainType", (p, v) -> p.terrain = TerrainType.fromId(v)),
        Map.entry("FeatureType", (p, v) -> {
            String[] parts = v.split(",");
            p.feature = FeatureType.fromId(parts[0].trim());
            if (parts.length > 1) {
                String varPart = parts[1].trim();
                if (!varPart.startsWith("FeatureVariety=")) {
                    throw new IllegalStateException("Format necunoscut la FeatureType: " + v);
                }
                p.featureVariety = Integer.parseInt(extractVal(varPart));
            }
        }),
        Map.entry("BonusType", (p, v) -> p.bonus = BonusType.fromId(v)),
        Map.entry("ImprovementType", (p, v) -> p.improvement = ImprovementType.fromId(v)),
        Map.entry("RouteType", (p, v) -> p.route = RouteType.fromId(v)),
        Map.entry("EuropeType", (p, v) -> p.europe = EuropeType.fromId(v)),
        Map.entry("RiverNSDirection", (p, v) -> p.riverNSDirection = Integer.parseInt(v)),
        Map.entry("RiverWEDirection", (p, v) -> p.riverWEDirection = Integer.parseInt(v)),
        Map.entry("UnitType", (p, v) -> {
            String[] parts = v.split(",");
            int owner = -1;
            for (int i = 1; i < parts.length; i++) {
                String kv = parts[i].trim();
                if (kv.startsWith("UnitOwner=")) owner = Integer.parseInt(extractVal(kv));
                else throw new IllegalStateException("Atribut necunoscut la UnitType: " + kv);
            }
            if (owner < 0) throw new IllegalStateException("UnitType fara UnitOwner: " + v);
            p.units.add(new UnitInfo(owner, parts[0].trim()));
        })
    );

    public static MapData parse(String filePath) {
        try {
            List<String> lines = Files.readAllLines(Path.of(filePath));
            MapData data = parseHeader(lines);
            parsePlots(lines, data);
            System.out.println("WBSave parsat 100% strict: " + data.width + "x" + data.height);
            return data;
        } catch (IOException e) {
            throw new RuntimeException("Nu s-a putut citi harta: " + filePath, e);
        }
    }

    private static MapData parseHeader(List<String> lines) {
        int w = 0, h = 0;
        for (String raw : lines) {
            String line = raw.trim();
            if (line.startsWith("grid width=")) w = Integer.parseInt(extractVal(line));
            else if (line.startsWith("grid height=")) h = Integer.parseInt(extractVal(line));
            else if (line.equals("BeginPlot")) break;
        }
        if (w <= 0 || h <= 0) throw new IllegalStateException("Dimensiuni harta invalide: " + w + "x" + h);
        return new MapData(w, h);
    }

    private static void parsePlots(List<String> lines, MapData data) {
        Plot current = null;
        boolean inCity = false;
        int cityOwner = -1, cityPop = 1;
        String cityName = "";

        boolean inUnit = false;
        int unitOwner = -1;
        String unitType = "";

        for (int lineIdx = 0; lineIdx < lines.size(); lineIdx++) {
            String line = lines.get(lineIdx).trim();
            int lineNum = lineIdx + 1;
            if (line.isEmpty()) continue;

            if (line.equals("BeginPlot")) {
                if (current != null) throw new IllegalStateException("BeginPlot imbricat la linia " + lineNum);
                current = new Plot();
            } else if (line.equals("EndPlot")) {
                if (current == null || inCity || inUnit) throw new IllegalStateException("EndPlot invalid la linia " + lineNum);
                data.setPlot(current.x, current.y, current);
                current = null;
            } else if (current != null) {
                if (line.equals("BeginCity")) {
                    inCity = true;
                    cityOwner = -1;
                    cityPop = 1;
                    cityName = "";
                } else if (line.equals("EndCity")) {
                    if (!inCity) throw new IllegalStateException("EndCity fara BeginCity la linia " + lineNum);
                    inCity = false;
                    current.city = new CityInfo(cityOwner, cityName, cityPop);
                } else if (line.equals("BeginUnit")) {
                    inUnit = true;
                    unitOwner = -1;
                    unitType = "";
                } else if (line.equals("EndUnit")) {
                    if (!inUnit) throw new IllegalStateException("EndUnit fara BeginUnit la linia " + lineNum);
                    inUnit = false;
                    if (unitType.isEmpty() || unitOwner < 0) {
                        throw new IllegalStateException("BeginUnit incomplet la linia " + lineNum);
                    }
                    current.units.add(new UnitInfo(unitOwner, unitType));
                } else if (inCity) {
                    parseCityLine(line, lineNum);
                    if (line.startsWith("CityOwner=")) cityOwner = Integer.parseInt(extractVal(line));
                    else if (line.startsWith("CityName=")) cityName = cleanCityName(extractVal(line));
                    else if (line.startsWith("CityPopulation=")) cityPop = Integer.parseInt(extractVal(line));
                } else if (inUnit) {
                    if (line.startsWith("UnitType=")) {
                        String[] parts = extractVal(line).split(",");
                        unitType = parts[0].trim();
                        for (int i = 1; i < parts.length; i++) {
                            String kv = parts[i].trim();
                            if (kv.startsWith("UnitOwner=")) unitOwner = Integer.parseInt(extractVal(kv));
                            else throw new IllegalStateException("Atribut necunoscut la UnitType in BeginUnit la linia " + lineNum + ": " + kv);
                        }
                    } else if (line.startsWith("UnitOwner=")) {
                        unitOwner = Integer.parseInt(extractVal(line));
                    } else {
                        int eq = line.indexOf('=');
                        String key = eq > 0 ? line.substring(0, eq).trim() : line;
                        if (!IGNORED_UNIT_KEYS.contains(key)) {
                            throw new IllegalStateException("Camp necunoscut in BeginUnit la linia " + lineNum + ": " + line);
                        }
                    }
                } else {
                    parsePlotLine(line, lineNum, current);
                }
            }
        }
    }

    private static void parseCityLine(String line, int lineNum) {
        int eq = line.indexOf('=');
        String key = eq > 0 ? line.substring(0, eq).trim() : line;
        if (!key.equals("CityOwner") && !key.equals("CityName") && !key.equals("CityPopulation")
                && !IGNORED_CITY_KEYS.contains(key)
                && !(key.startsWith("Player") && key.endsWith("Culture"))) {
            throw new IllegalStateException("Camp necunoscut in BeginCity la linia " + lineNum + ": " + line);
        }
    }

    private static void parsePlotLine(String line, int lineNum, Plot p) {
        if (line.equals("isNOfRiver")) { p.isNOfRiver = true; return; }
        if (line.equals("isWOfRiver")) { p.isWOfRiver = true; return; }

        int eq = line.indexOf('=');
        if (eq < 0) {
            throw new IllegalStateException("Linie fara '=' neasteptata in BeginPlot la linia " + lineNum + ": " + line);
        }

        String key = line.substring(0, eq).trim();
        String val = line.substring(eq + 1).trim();

        if ("x".equals(key)) {
            for (String part : line.split(",")) {
                String kv = part.trim();
                if (kv.startsWith("x=")) p.x = Integer.parseInt(extractVal(kv));
                else if (kv.startsWith("y=")) p.y = Integer.parseInt(extractVal(kv));
                else throw new IllegalStateException("Coordonata necunoscuta la linia " + lineNum + ": " + kv);
            }
            return;
        }

        if (IGNORED_PLOT_KEYS.contains(key)) return;

        BiConsumer<Plot, String> handler = PLOT_HANDLERS.get(key);
        if (handler == null) {
            throw new IllegalStateException("Cheie necunoscuta in BeginPlot la linia " + lineNum + ": '" + key + "' (linie: " + line + ")");
        }
        handler.accept(p, val);
    }

    private static String extractVal(String line) {
        return line.substring(line.indexOf('=') + 1).trim();
    }

    private static String cleanCityName(String raw) {
        return raw.replace("TXT_KEY_CITY_NAME_", "").replace("_", " ").trim();
    }
}
