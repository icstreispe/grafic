package col.v1;

public class MapData {
    public final int width;
    public final int height;
    public final Plot[][] grid;

    public MapData(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new Plot[width][height];
    }

    public Plot getPlot(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return null;
        return grid[x][y];
    }

    public void setPlot(int x, int y, Plot plot) {
        if (x >= 0 && y >= 0 && x < width && y < height) {
            grid[x][y] = plot;
        }
    }
}
