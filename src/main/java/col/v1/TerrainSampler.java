package col.v1;

import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class TerrainSampler {

    public static final float TILE_SIZE = 10f;
    private static final int[][] CORNER_OFFSETS = {{-1, -1}, {0, -1}, {-1, 0}, {0, 0}};

    public final WbsMapParser.MapData mapData;

    public record PlotCell(Plot plot, int x, int y) {}

    public Stream<PlotCell> plots() {
        return IntStream.range(0, mapData.width)
            .boxed()
            .flatMap(x -> IntStream.range(0, mapData.height)
                .mapToObj(y -> mapData.grid[x][y] != null ? new PlotCell(mapData.grid[x][y], x, y) : null))
            .filter(Objects::nonNull);
    }

    public Plot getPlot(int x, int y) {
        return (x >= 0 && x < mapData.width && y >= 0 && y < mapData.height) ? mapData.grid[x][y] : null;
    }

    public List<Plot> cornerPlots(int cx, int cy) {
        return Arrays.stream(CORNER_OFFSETS)
            .map(o -> getPlot(cx + o[0], cy + o[1]))
            .filter(Objects::nonNull)
            .toList();
    }

    public boolean isWater(Plot p) {
        return p.plotType == PlotType.OCEAN || p.terrainType.contains("OCEAN") || p.terrainType.contains("COAST")
            || p.terrainType.contains("LAKE") || p.terrainType.equals("TERRAIN_LARGE_RIVER") || p.terrainType.equals("TERRAIN_HIGH_SEAS");
    }

    public float cornerHeight(int cx, int cy) {
        List<Plot> adj = cornerPlots(cx, cy);
        double landAvg = adj.stream().filter(p -> !isWater(p)).mapToDouble(p -> p.plotType.elevation).average().orElse(Double.NaN);
        if (!Double.isNaN(landAvg)) return (float) landAvg;
        return (float) adj.stream().mapToDouble(this::waterBedDepth).average().orElse(-1.5);
    }

    public float centerHeight(int x, int y) {
        return (cornerHeight(x, y) + cornerHeight(x + 1, y) + cornerHeight(x, y + 1) + cornerHeight(x + 1, y + 1)) * 0.25f;
    }

    public Vector3f cornerPos(int cx, int cy, float lift) {
        return new Vector3f(cx * TILE_SIZE, cornerHeight(cx, cy) + lift, (mapData.height - cy) * TILE_SIZE);
    }

    public Vector3f centerPos(int x, int y, float lift) {
        return new Vector3f((x + 0.5f) * TILE_SIZE, centerHeight(x, y) + lift, ((mapData.height - 1 - y) + 0.5f) * TILE_SIZE);
    }

    public ColorRGBA cornerColor(int cx, int cy) {
        List<Plot> adj = cornerPlots(cx, cy);
        List<Plot> land = adj.stream().filter(p -> !isWater(p)).toList();
        if (land.isEmpty()) return averageColor(adj, false);

        ColorRGBA base = averageColor(land, true);
        return (land.size() < adj.size())
            ? new ColorRGBA(base.r * 0.80f + 0.16f, base.g * 0.80f + 0.14f, base.b * 0.80f + 0.08f, 1f)
            : base;
    }

    private ColorRGBA averageColor(List<Plot> plots, boolean allowPeak) {
        if (plots.isEmpty()) return ColorRGBA.White;
        float r = 0, g = 0, b = 0;
        for (Plot p : plots) {
            ColorRGBA c = MapItemType.fromString(allowPeak && p.plotType == PlotType.PEAK ? "TERRAIN_PEAK" : p.terrainType).color;
            r += c.r; g += c.g; b += c.b;
        }
        float inv = 1.0f / plots.size();
        return new ColorRGBA(r * inv, g * inv, b * inv, 1f);
    }

    private float waterBedDepth(Plot p) {
        if (p.terrainType.contains("SHALLOW") || p.terrainType.contains("REEF")) return -0.55f;
        return (p.terrainType.contains("COAST") || p.terrainType.contains("LAKE")) ? -0.95f : -2.6f;
    }
}
