package col.v1;

import com.jme3.math.Vector3f;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class TerrainSampler {

    public static final float TILE_SIZE = 10f;

    private static final Set<TerrainType> WATER_TERRAINS = Set.of(
        TerrainType.TERRAIN_OCEAN, TerrainType.TERRAIN_HIGH_SEAS,
        TerrainType.TERRAIN_COAST, TerrainType.TERRAIN_SHALLOW_COAST,
        TerrainType.TERRAIN_REEF, TerrainType.TERRAIN_LAKE,
        TerrainType.TERRAIN_ICE_LAKE, TerrainType.TERRAIN_LARGE_RIVER,
        TerrainType.TERRAIN_LARGE_RIVERS
    );

    public final MapData mapData;

    public record PlotCell(int x, int y, Plot plot) {}

    public Stream<PlotCell> plots() {
        return IntStream.range(0, mapData.height).boxed()
            .flatMap(y -> IntStream.range(0, mapData.width)
                .mapToObj(x -> new PlotCell(x, y, mapData.getPlot(x, y)))
                .filter(c -> c.plot() != null));
    }

    public Plot getPlot(int x, int y) {
        return (x < 0 || y < 0 || x >= mapData.width || y >= mapData.height) ? null : mapData.getPlot(x, y);
    }

    public boolean isWater(Plot p) {
        return p == null || p.plotType == PlotType.OCEAN || WATER_TERRAINS.contains(p.terrain);
    }

    public float plotHeight(Plot p) {
        if (p == null || p.terrain == TerrainType.TERRAIN_OCEAN || p.terrain == TerrainType.TERRAIN_HIGH_SEAS) return -3.4f;
        if (isWater(p)) return -1.15f;
        if (p.plotType == PlotType.PEAK) return 19.5f;
        if (p.plotType == PlotType.HILLS) return 5.8f;
        return 0.45f;
    }

    public float cornerHeight(int cx, int cy) {
        List<Plot> adj = cornerPlots(cx, cy);
        if (adj.isEmpty()) return -3.4f;
        float avg = (float) adj.stream().mapToDouble(this::plotHeight).average().orElse(-3.4);
        boolean peak = adj.stream().anyMatch(p -> p.plotType == PlotType.PEAK);
        boolean hill = adj.stream().anyMatch(p -> p.plotType == PlotType.HILLS);
        return avg + hashNoise(cx, cy) * (peak ? 4.2f : hill ? 1.8f : 0f);
    }

    public float centerHeight(int x, int y) {
        return centerPos(x, y, 0f).y;
    }

    public Vector3f cornerPos(int cx, int cy, float yOffset) {
        return new Vector3f(cx * TILE_SIZE, cornerHeight(cx, cy) + yOffset, (mapData.height - cy) * TILE_SIZE);
    }

    public Vector3f centerPos(int x, int y, float yOffset) {
        return pointPos(x + 0.5f, y + 0.5f, yOffset);
    }

    public Vector3f pointPos(float fx, float fz, float yOffset) {
        int x0 = clamp(0, mapData.width - 1, (int) Math.floor(fx));
        int y0 = clamp(0, mapData.height - 1, (int) Math.floor(fz));
        float tx = fx - x0, ty = fz - y0;
        float h = bilinearHeight(x0, y0, tx, ty) + microRelief(getPlot(x0, y0), fx, fz, tx, ty);
        return new Vector3f(fx * TILE_SIZE, h + yOffset, (mapData.height - fz) * TILE_SIZE);
    }

    public float distanceToLand(int x, int y) {
        if (!isWater(getPlot(x, y))) return 0f;
        return (float) IntStream.rangeClosed(-4, 4).boxed()
            .flatMapToDouble(dy -> IntStream.rangeClosed(-4, 4)
                .filter(dx -> getPlot(x + dx, y + dy) != null && !isWater(getPlot(x + dx, y + dy)))
                .mapToDouble(dx -> Math.hypot(dx, dy)))
            .min().orElse(4.5);
    }

    private float bilinearHeight(int x0, int y0, float tx, float ty) {
        float h00 = cornerHeight(x0, y0), h10 = cornerHeight(x0 + 1, y0);
        float h01 = cornerHeight(x0, y0 + 1), h11 = cornerHeight(x0 + 1, y0 + 1);
        return (h00 * (1 - tx) + h10 * tx) * (1 - ty) + (h01 * (1 - tx) + h11 * tx) * ty;
    }

    private float microRelief(Plot p, float fx, float fz, float tx, float ty) {
        if (p == null || isWater(p)) return 0f;
        float bell = (float) (Math.sin(tx * Math.PI) * Math.sin(ty * Math.PI));
        float ridge = (fbm(fx * 1.8f, fz * 1.8f) - 0.5f);
        if (p.plotType == PlotType.PEAK) return bell * (4.2f + ridge * 5.0f);
        if (p.plotType == PlotType.HILLS) return bell * (2.2f + ridge * 2.0f);
        return ridge * 0.25f;
    }

    private List<Plot> cornerPlots(int cx, int cy) {
        return Stream.of(getPlot(cx - 1, cy - 1), getPlot(cx, cy - 1), getPlot(cx - 1, cy), getPlot(cx, cy))
            .filter(Objects::nonNull).toList();
    }

    private float hashNoise(int x, int y) {
        int seed = x * 374761393 + y * 668265263;
        int n = (seed ^ (seed >> 13)) * 1274126177;
        return ((n ^ (n >> 16)) & 0xFFFF) / 32768f - 1f;
    }

    private float fbm(float x, float y) {
        return (float) ((Math.sin(x * 1.7f + Math.cos(y * 1.3f)) * 0.5f + 0.5f) * 0.65f
                      + (Math.cos(x * 3.1f - y * 2.7f) * 0.5f + 0.5f) * 0.35f);
    }

    private static int clamp(int min, int max, int v) {
        return Math.max(min, Math.min(max, v));
    }
}
