package grafice.d2.v4;

import grafice.d2.MathParser;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

public class FunctionEvaluator {

    public static boolean isImplicit(String expr) {
        if (expr == null) return false;
        String clean = expr.toLowerCase().replaceAll("sin|cos|tan|sqrt|abs|log|ln|exp", "");
        return clean.contains("y") || clean.contains("=");
    }

    public static String normalizeImplicit(String expr) {
        if (expr == null || expr.trim().isEmpty()) return "";
        if (expr.contains("=")) {
            String[] parts = expr.split("=");
            if (parts.length == 2) {
                return "(" + parts[0] + ") - (" + parts[1] + ")";
            }
        }
        return expr;
    }

    public static Double evaluateSafe(String expr, double x, double y) {
        if (expr == null || expr.isEmpty()) return null;
        try {
            double res = MathParser.evaluate(expr, x, y);
            return (Double.isNaN(res) || Double.isInfinite(res)) ? null : res;
        } catch (Exception e) {
            return null;
        }
    }

    public static Path2D buildExplicitPath(String expr, Viewport viewport, int width, int height) {
        Path2D path = new Path2D.Double();
        if (expr == null || expr.isEmpty()) return path;

        boolean firstPoint = true;
        for (int pixelX = 0; pixelX < width; pixelX++) {
            double x = viewport.toMathX(pixelX, width);
            Double y = evaluateSafe(expr, x, 0);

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

    public static Path2D buildImplicitPath(String rawExpr, Viewport viewport, int width, int height) {
        Path2D path = new Path2D.Double();
        String expr = normalizeImplicit(rawExpr);
        if (expr.isEmpty()) return path;

        int step = 3;
        int cols = width / step + 2;
        int rows = height / step + 2;

        Double[][] grid = new Double[rows][cols];

        for (int r = 0; r < rows; r++) {
            double mathY = viewport.toMathY(r * step, height);
            for (int c = 0; c < cols; c++) {
                double mathX = viewport.toMathX(c * step, width);
                grid[r][c] = evaluateSafe(expr, mathX, mathY);
            }
        }

        for (int r = 0; r < rows - 1; r++) {
            for (int c = 0; c < cols - 1; c++) {
                Double v0 = grid[r][c];
                Double v1 = grid[r][c + 1];
                Double v2 = grid[r + 1][c + 1];
                Double v3 = grid[r + 1][c];

                if (v0 == null || v1 == null || v2 == null || v3 == null) continue;

                int state = 0;
                if (v0 > 0) state |= 8;
                if (v1 > 0) state |= 4;
                if (v2 > 0) state |= 2;
                if (v3 > 0) state |= 1;

                if (state == 0 || state == 15) continue;

                double x = c * step;
                double y = r * step;

                double topX = x + step * interp(v0, v1);
                double topY = y;
                double rightX = x + step;
                double rightY = y + step * interp(v1, v2);
                double bottomX = x + step * interp(v3, v2);
                double bottomY = y + step;
                double leftX = x;
                double leftY = y + step * interp(v0, v3);

                switch (state) {
                    case 1: case 14: addSegment(path, leftX, leftY, bottomX, bottomY); break;
                    case 2: case 13: addSegment(path, bottomX, bottomY, rightX, rightY); break;
                    case 3: case 12: addSegment(path, leftX, leftY, rightX, rightY); break;
                    case 4: case 11: addSegment(path, topX, topY, rightX, rightY); break;
                    case 5:
                        addSegment(path, leftX, leftY, topX, topY);
                        addSegment(path, bottomX, bottomY, rightX, rightY);
                        break;
                    case 6: case 9: addSegment(path, topX, topY, bottomX, bottomY); break;
                    case 7: case 8: addSegment(path, leftX, leftY, topX, topY); break;
                    case 10:
                        addSegment(path, topX, topY, rightX, rightY);
                        addSegment(path, leftX, leftY, bottomX, bottomY);
                        break;
                }
            }
        }
        return path;
    }

    private static double interp(double v1, double v2) {
        if (Math.abs(v1 - v2) < 1e-12) return 0.5;
        double t = -v1 / (v2 - v1);
        return Math.max(0.0, Math.min(1.0, t));
    }

    private static void addSegment(Path2D path, double x1, double y1, double x2, double y2) {
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
    }

    public static void calculateAutoScale(Viewport viewport, int width, int height, List<EquationItem> equations) {
        boolean hasImplicit = false;
        for (EquationItem item : equations) {
            if (isImplicit(item.expression)) {
                hasImplicit = true;
                break;
            }
        }

        if (hasImplicit) {
            double scale = Math.min(width, height) / 4.0;
            viewport.setBounds(scale, scale, 0, 0);
            return;
        }

        double scaleX = width / 20.0;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;

        for (EquationItem item : equations) {
            String expr = item.expression;
            if (expr == null || expr.isEmpty()) continue;
            for (int px = 0; px < width; px += 2) {
                double x = (px - width / 2.0) / scaleX;
                Double y = evaluateSafe(expr, x, 0);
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
