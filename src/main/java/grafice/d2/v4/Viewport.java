package grafice.d2.v4;

public class Viewport {
    private double scaleX = 120.0; // Zoom inițial mai bun pentru curbe gen inimă
    private double scaleY = 120.0;
    private double offsetX = 0;
    private double offsetY = 0;

    public void zoom(double factor) {
        scaleX *= factor;
        scaleY *= factor;
        offsetX *= factor;
        offsetY *= factor;
    }

    public void pan(double dx, double dy) {
        offsetX += dx;
        offsetY += dy;
    }

    public void reset() {
        scaleX = 100.0;
        scaleY = 100.0;
        offsetX = 0;
        offsetY = 0;
    }

    public void setBounds(double scaleX, double scaleY, double offsetX, double offsetY) {
        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    public double getOriginX(int width) {
        return width / 2.0 + offsetX;
    }

    public double getOriginY(int height) {
        return height / 2.0 + offsetY;
    }

    public double toMathX(int pixelX, int width) {
        return (pixelX - getOriginX(width)) / scaleX;
    }

    public double toMathY(int pixelY, int height) {
        return (getOriginY(height) - pixelY) / scaleY;
    }

    public int toPixelX(double mathX, int width) {
        return (int) Math.round(getOriginX(width) + mathX * scaleX);
    }

    public double toPixelYDouble(double mathY, int height) {
        return getOriginY(height) - (mathY * scaleY);
    }

    public int toPixelY(double mathY, int height) {
        return (int) Math.round(toPixelYDouble(mathY, height));
    }

    public double getNiceStepX() {
        return calculateNiceStep(scaleX);
    }

    public double getNiceStepY() {
        return calculateNiceStep(scaleY);
    }

    private double calculateNiceStep(double scale) {
        double rawStep = 60.0 / scale;
        double mag = Math.pow(10, Math.floor(Math.log10(rawStep)));
        double norm = rawStep / mag;
        if (norm < 1.5) return 1 * mag;
        if (norm < 3.5) return 2 * mag;
        if (norm < 7.5) return 5 * mag;
        return 10 * mag;
    }

    public double getScaleX() { return scaleX; }
    public double getScaleY() { return scaleY; }
}
