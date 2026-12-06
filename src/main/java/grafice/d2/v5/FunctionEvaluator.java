package grafice.d2.v5;

import grafice.d2.MathParser;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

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

    public static void calculateAutoScale(Viewport viewport, int width, int height, List<MathFunction> functions) {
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
                if (!f1.isValid() || !f2.isValid()) continue;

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
                // Evităm asimptotele (salturi uriașe pe interval mic)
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
            if (Math.abs(fm) < 1e-9 || (b - a) / 2.0 < 1e-8) {
                return mid;
            }

            if (fa * fm < 0) {
                b = mid;
            } else {
                a = mid;
                fa = fm;
            }
        }
        return (a + b) / 2.0;
    }

    private static void addUniquePoint(List<IntersectionPoint> list, double x, double y, String label) {
        for (IntersectionPoint p : list) {
            if (Math.abs(p.getX() - x) < 1e-4 && Math.abs(p.getY() - y) < 1e-4) {
                return;
            }
        }
        list.add(new IntersectionPoint(x, y, label));
    }
}
