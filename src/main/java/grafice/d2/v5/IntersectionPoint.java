package grafice.d2.v5;

public class IntersectionPoint {
    private final double x;
    private final double y;
    private final String label;

    public IntersectionPoint(double x, double y, String label) {
        this.x = x;
        this.y = y;
        this.label = label;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public String getLabel() { return label; }
}
