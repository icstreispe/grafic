package grafice.d2.v5;

import grafice.d2.MathParser;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class FunctionEvaluator {

    public static Double evaluateSafe(String expr, double x) {
        return evaluateSafe(expr, x, 0.0);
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

    public static Path2D buildCurvePath(MathFunction fn, Viewport viewport, int width, int height, boolean highQuality) {
        if (!fn.isValid()) return new Path2D.Double();
        return fn.isImplicit()
                ? buildImplicitPath(fn.getNormalizedExpr(), viewport, width, height, highQuality ? 2 : 6)
                : buildExplicitPath(fn.getExpression(), viewport, width, height);
    }

    private static Path2D buildExplicitPath(String expr, Viewport viewport, int width, int height) {
        Path2D path = new Path2D.Double();
        boolean firstPoint = true;

        for (int pixelX = 0; pixelX < width; pixelX++) {
            double x = viewport.toMathX(pixelX, width);
            Double y = evaluateSafe(expr, x, 0.0);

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

    private static Path2D buildImplicitPath(String expr, Viewport viewport, int width, int height, int step) {
        Path2D path = new Path2D.Double();
        int cols = width / step + 2;
        int rows = height / step + 2;

        double[][] grid = new double[rows][cols];

        // Evaluare paralelă pe toate nucleele CPU pentru viteză maximă la zoom
        IntStream.range(0, rows).parallel().forEach(r -> {
            double mathY = viewport.toMathY(r * step, height);
            for (int c = 0; c < cols; c++) {
                double mathX = viewport.toMathX(c * step, width);
                try {
                    grid[r][c] = MathParser.evaluate(expr, mathX, mathY);
                } catch (Exception e) {
                    grid[r][c] = Double.NaN;
                }
            }
        });

        for (int r = 0; r < rows - 1; r++) {
            for (int c = 0; c < cols - 1; c++) {
                double v0 = grid[r][c];
                double v1 = grid[r][c + 1];
                double v2 = grid[r + 1][c + 1];
                double v3 = grid[r + 1][c];

                if (Double.isNaN(v0) || Double.isNaN(v1) || Double.isNaN(v2) || Double.isNaN(v3) ||
                    Double.isInfinite(v0) || Double.isInfinite(v1) || Double.isInfinite(v2) || Double.isInfinite(v3)) {
                    continue;
                }

                int state = 0;
                if (v0 > 0) state |= 8;
                if (v1 > 0) state |= 4;
                if (v2 > 0) state |= 2;
                if (v3 > 0) state |= 1;

                if (state == 0 || state == 15) continue;

                double x = c * step;
                double y = r * step;

                double topX = x + step * interp(v0, v1), topY = y;
                double rightX = x + step, rightY = y + step * interp(v1, v2);
                double bottomX = x + step * interp(v3, v2), bottomY = y + step;
                double leftX = x, leftY = y + step * interp(v0, v3);

                switch (state) {
                    case 1: case 14: addSeg(path, leftX, leftY, bottomX, bottomY); break;
                    case 2: case 13: addSeg(path, bottomX, bottomY, rightX, rightY); break;
                    case 3: case 12: addSeg(path, leftX, leftY, rightX, rightY); break;
                    case 4: case 11: addSeg(path, topX, topY, rightX, rightY); break;
                    case 5:
                        addSeg(path, leftX, leftY, topX, topY);
                        addSeg(path, bottomX, bottomY, rightX, rightY);
                        break;
                    case 6: case 9: addSeg(path, topX, topY, bottomX, bottomY); break;
                    case 7: case 8: addSeg(path, leftX, leftY, topX, topY); break;
                    case 10:
                        addSeg(path, topX, topY, rightX, rightY);
                        addSeg(path, leftX, leftY, bottomX, bottomY);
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

    private static void addSeg(Path2D path, double x1, double y1, double x2, double y2) {
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
    }

    public static void calculateAutoScale(Viewport viewport, int width, int height, List<MathFunction> functions) {
        boolean hasImplicit = functions.stream().anyMatch(fn -> fn.isValid() && fn.isImplicit());

        // Păstrăm raportul 1:1 dacă avem ecuații implicite (cerc, inimă etc.)
        if (hasImplicit) {
            double scale = Math.min(width, height) / 4.0;
            viewport.setBounds(scale, scale, 0, 0);
            return;
        }

        double scaleX = width / 20.0;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;

        for (MathFunction fn : functions) {
            if (!fn.isValid()) continue;
            for (int px = 0; px < width; px += 2) {
                double x = (px - width / 2.0) / scaleX;
                Double y = evaluateSafe(fn.getExpression(), x);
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

    public static List<IntersectionPoint> findIntersections(List<MathFunction> functions, Viewport viewport, int width) {
        List<IntersectionPoint> results = new ArrayList<>();
        if (functions == null || functions.size() < 2) return results;

        double minX = viewport.toMathX(0, width);
        double maxX = viewport.toMathX(width, width);
        int samples = Math.max(width, 800);
        double step = (maxX - minX) / samples;

        for (int i = 0; i < functions.size(); i++) {
            for (int j = i + 1; j < functions.size(); j++) {
                MathFunction f1 = functions.get(i);
                MathFunction f2 = functions.get(j);
                // Intersecțiile analitice pe X se calculează pentru funcțiile explicite
                if (!f1.isValid() || !f2.isValid() || f1.isImplicit() || f2.isImplicit()) continue;

                findPairIntersections(f1, f2, minX, maxX, step, results);
            }
        }
        return results;
    }

    private static void findPairIntersections(MathFunction f1, MathFunction f2, double minX, double maxX,
                                              double step, List<IntersectionPoint> results) {
        Double prevDiff = null;
        double prevX = minX;

        for (double x = minX; x <= maxX; x += step) {
            Double y1 = evaluateSafe(f1.getExpression(), x);
            Double y2 = evaluateSafe(f2.getExpression(), x);

            if (y1 == null || y2 == null) {
                prevDiff = null;
                continue;
            }

            double diff = y1 - y2;

            if (Math.abs(diff) < 1e-9) {
                addUniquePoint(results, x, y1, f1.getName() + " = " + f2.getName());
            } else if (prevDiff != null && (prevDiff * diff < 0)) {
                if (Math.abs(diff - prevDiff) < 1000) {
                    Double rootX = bisect(f1.getExpression(), f2.getExpression(), prevX, x);
                    if (rootX != null) {
                        Double rootY = evaluateSafe(f1.getExpression(), rootX);
                        if (rootY != null) {
                            addUniquePoint(results, rootX, rootY, f1.getName() + " = " + f2.getName());
                        }
                    }
                }
            }

            prevDiff = diff;
            prevX = x;
        }
    }

    private static Double bisect(String expr1, String expr2, double a, double b) {
        Double fa1 = evaluateSafe(expr1, a);
        Double fa2 = evaluateSafe(expr2, a);
        if (fa1 == null || fa2 == null) return null;
        double fa = fa1 - fa2;

        for (int iter = 0; iter < 40; iter++) {
            double mid = (a + b) / 2.0;
            Double fm1 = evaluateSafe(expr1, mid);
            Double fm2 = evaluateSafe(expr2, mid);
            if (fm1 == null || fm2 == null) return null;

            double fm = fm1 - fm2;
            if (Math.abs(fm) < 1e-9 || (b - a) / 2.0 < 1e-8) return mid;

            if (fa * fm < 0) b = mid;
            else { a = mid; fa = fm; }
        }
        return (a + b) / 2.0;
    }

    private static void addUniquePoint(List<IntersectionPoint> list, double x, double y, String label) {
        for (IntersectionPoint p : list) {
            if (Math.abs(p.getX() - x) < 1e-4 && Math.abs(p.getY() - y) < 1e-4) return;
        }
        list.add(new IntersectionPoint(x, y, label));
    }
}