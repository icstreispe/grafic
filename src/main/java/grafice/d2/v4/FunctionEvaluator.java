package grafice.d2.v4;

import grafice.d2.MathParser;

import java.awt.geom.Path2D;

public class FunctionEvaluator {

    public static Double evaluateSafe(String expr, double x) {
        if (expr == null || expr.isEmpty()) return null;
        try {
            double y = MathParser.evaluate(expr, x);
            return (Double.isNaN(y) || Double.isInfinite(y)) ? null : y;
        } catch (Exception e) {
            return null;
        }
    }

    public static Path2D buildCurvePath(String expr, Viewport viewport, int width, int height) {
        Path2D path = new Path2D.Double();
        if (expr == null || expr.isEmpty()) return path;

        boolean firstPoint = true;
        for (int pixelX = 0; pixelX < width; pixelX++) {
            double x = viewport.toMathX(pixelX, width);
            Double y = evaluateSafe(expr, x);

            if (y == null) {
                firstPoint = true;
                continue;
            }

            double pixelY = viewport.toPixelYDouble(y, height);
            if (pixelY < -height * 2 || pixelY > height * 3) {
                firstPoint = true;
                continue;
            }

            if (firstPoint) {
                path.moveTo(pixelX, pixelY);
                firstPoint = false;
            } else {
                path.lineTo(pixelX, pixelY);
            }
        }
        return path;
    }

    public static void calculateAutoScale(Viewport viewport, int width, int height, String... expressions) {
        double scaleX = width / 20.0;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;

        for (String expr : expressions) {
            if (expr == null || expr.isEmpty()) continue;
            for (int px = 0; px < width; px += 2) {
                double x = (px - width / 2.0) / scaleX;
                Double y = evaluateSafe(expr, x);
                if (y != null && Math.abs(y) < 10000) {
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        if (minY == Double.POSITIVE_INFINITY || maxY == Double.NEGATIVE_INFINITY) {
            minY = -10;
            maxY = 10;
        } else if (Math.abs(maxY - minY) < 1e-5) {
            minY -= 5;
            maxY += 5;
        }

        double rangeY = maxY - minY;
        minY -= rangeY * 0.15;
        maxY += rangeY * 0.15;

        double scaleY = height / (maxY - minY);
        double midY = (minY + maxY) / 2.0;
        double offsetY = midY * scaleY;

        viewport.setBounds(scaleX, scaleY, 0, offsetY);
    }
}
