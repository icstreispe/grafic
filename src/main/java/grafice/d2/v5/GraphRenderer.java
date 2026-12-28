package grafice.d2.v5;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GraphRenderer {
    private static final Color GRID_COLOR = new Color(235, 235, 235);
    private static final Color GUIDE_LINE_COLOR = new Color(180, 180, 180);
    private static final Color INTERSECTION_COLOR = new Color(220, 38, 38);
    private static final Color TOOLTIP_BG = new Color(30, 41, 59, 235);

    public void render(Graphics2D g2, Viewport viewport, int width, int height,
                       Map<MathFunction, Path2D> cachedPaths, List<IntersectionPoint> intersections, Point mousePos) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2, width, height);
        drawGrid(g2, viewport, width, height);
        drawAxesAndLabels(g2, viewport, width, height);

        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (Map.Entry<MathFunction, Path2D> entry : cachedPaths.entrySet()) {
            g2.setColor(entry.getKey().getColor());
            g2.draw(entry.getValue());
        }

        drawIntersections(g2, viewport, width, height, intersections);

        if (mousePos != null) {
            drawInteractiveOverlay(g2, viewport, width, height, cachedPaths, intersections, mousePos);
        }
    }

    private void drawBackground(Graphics2D g2, int width, int height) {
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);
    }

    private void drawGrid(Graphics2D g2, Viewport viewport, int width, int height) {
        g2.setColor(GRID_COLOR);
        double stepX = viewport.getNiceStepX();
        double stepY = viewport.getNiceStepY();

        double startX = Math.floor(viewport.toMathX(0, width) / stepX) * stepX;
        double endX = Math.ceil(viewport.toMathX(width, width) / stepX) * stepX;
        for (double x = startX; x <= endX; x += stepX) {
            int px = viewport.toPixelX(x, width);
            g2.drawLine(px, 0, px, height);
        }

        double originY = viewport.getOriginY(height);
        double startY = Math.floor(((originY - height) / viewport.getScaleY()) / stepY) * stepY;
        double endY = Math.ceil((originY / viewport.getScaleY()) / stepY) * stepY;
        for (double y = startY; y <= endY; y += stepY) {
            int py = viewport.toPixelY(y, height);
            g2.drawLine(0, py, width, py);
        }
    }

    private void drawAxesAndLabels(Graphics2D g2, Viewport viewport, int width, int height) {
        double originX = viewport.getOriginX(width);
        double originY = viewport.getOriginY(height);

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.8f));
        if (originY >= 0 && originY <= height) {
            g2.drawLine(0, (int) originY, width, (int) originY);
        }
        if (originX >= 0 && originX <= width) {
            g2.drawLine((int) originX, 0, (int) originX, height);
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        double stepX = viewport.getNiceStepX();
        double stepY = viewport.getNiceStepY();

        int labelY = (int) Math.min(Math.max(originY + 15, 15), height - 5);
        double startX = Math.floor(viewport.toMathX(0, width) / stepX) * stepX;
        double endX = Math.ceil(viewport.toMathX(width, width) / stepX) * stepX;
        for (double x = startX; x <= endX; x += stepX) {
            if (Math.abs(x) < 1e-9) continue;
            g2.drawString(formatNumber(x), viewport.toPixelX(x, width) - 10, labelY);
        }

        int labelX = (int) Math.min(Math.max(originX + 6, 5), width - 35);
        double startY = Math.floor(((originY - height) / viewport.getScaleY()) / stepY) * stepY;
        double endY = Math.ceil((originY / viewport.getScaleY()) / stepY) * stepY;
        for (double y = startY; y <= endY; y += stepY) {
            if (Math.abs(y) < 1e-9) continue;
            g2.drawString(formatNumber(y), labelX, viewport.toPixelY(y, height) + 4);
        }
    }

    private void drawIntersections(Graphics2D g2, Viewport viewport, int width, int height,
                                   List<IntersectionPoint> intersections) {
        for (IntersectionPoint pt : intersections) {
            int px = viewport.toPixelX(pt.getX(), width);
            int py = viewport.toPixelY(pt.getY(), height);

            if (px >= -20 && px <= width + 20 && py >= -20 && py <= height + 20) {
                g2.setColor(new Color(220, 38, 38, 60));
                g2.fillOval(px - 9, py - 9, 18, 18);

                g2.setColor(INTERSECTION_COLOR);
                g2.fillOval(px - 5, py - 5, 10, 10);

                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(Color.WHITE);
                g2.drawOval(px - 5, py - 5, 10, 10);
            }
        }
    }

    private void drawInteractiveOverlay(Graphics2D g2, Viewport viewport, int width, int height,
                                        Map<MathFunction, Path2D> cachedPaths,
                                        List<IntersectionPoint> intersections, Point mousePos) {
        double mathX = viewport.toMathX(mousePos.x, width);
        double mathY = viewport.toMathY(mousePos.y, height);
        int pointPx = mousePos.x;

        Stroke dashed = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4}, 0);
        g2.setStroke(dashed);
        g2.setColor(GUIDE_LINE_COLOR);
        g2.drawLine(pointPx, 0, pointPx, height);
        g2.drawLine(0, mousePos.y, width, mousePos.y);

        List<TooltipLine> lines = new ArrayList<>();
        lines.add(new TooltipLine(String.format("x = %.2f, y = %.2f", mathX, mathY), Color.WHITE));

        for (IntersectionPoint pt : intersections) {
            int ix = viewport.toPixelX(pt.getX(), width);
            int iy = viewport.toPixelY(pt.getY(), height);
            if (mousePos.distance(ix, iy) <= 15.0) {
                lines.add(new TooltipLine(
                        String.format("★ %s: (%.3f, %.3f)", pt.getLabel(), pt.getX(), pt.getY()),
                        new Color(252, 165, 165)
                ));
            }
        }

        for (MathFunction fn : cachedPaths.keySet()) {
            if (fn.isImplicit()) {
                Double val = FunctionEvaluator.evaluateSafe(fn.getNormalizedExpr(), mathX, mathY);
                lines.add(new TooltipLine(
                        String.format("%s(x,y) = %s", fn.getName(), val != null ? String.format("%.3f", val) : "nedef."),
                        brightenColor(fn.getColor())
                ));
            } else {
                Double valY = FunctionEvaluator.evaluateSafe(fn.getExpression(), mathX);
                if (valY != null) {
                    int py = viewport.toPixelY(valY, height);
                    if (py >= -50 && py <= height + 50) {
                        drawMarker(g2, pointPx, py, fn.getColor());
                    }
                    lines.add(new TooltipLine(String.format("%s(x) = %.2f", fn.getName(), valY), brightenColor(fn.getColor())));
                } else {
                    lines.add(new TooltipLine(fn.getName() + "(x) = nedefinit", brightenColor(fn.getColor())));
                }
            }
        }

        drawTooltipBox(g2, width, height, mousePos, lines);
    }

    private void drawMarker(Graphics2D g2, int px, int py, Color color) {
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(color);
        g2.fillOval(px - 5, py - 5, 10, 10);
        g2.setColor(Color.WHITE);
        g2.drawOval(px - 5, py - 5, 10, 10);
    }

    private void drawTooltipBox(Graphics2D g2, int width, int height, Point mousePos, List<TooltipLine> lines) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int maxW = lines.stream().mapToInt(l -> fm.stringWidth(l.text)).max().orElse(0);

        int boxW = maxW + 16;
        int boxH = lines.size() * fm.getHeight() + 8;
        int boxX = (mousePos.x + 15 + boxW > width) ? mousePos.x - boxW - 15 : mousePos.x + 15;
        int boxY = Math.max(5, Math.min(mousePos.y - boxH / 2, height - boxH - 5));

        g2.setColor(TOOLTIP_BG);
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 8, 8);

        int textY = boxY + fm.getAscent() + 4;
        for (TooltipLine line : lines) {
            g2.setColor(line.color);
            g2.drawString(line.text, boxX + 8, textY);
            textY += fm.getHeight();
        }
    }

    private Color brightenColor(Color c) {
        int r = Math.min(255, c.getRed() + 90);
        int g = Math.min(255, c.getGreen() + 90);
        int b = Math.min(255, c.getBlue() + 90);
        return new Color(r, g, b);
    }

    private String formatNumber(double val) {
        if (Math.abs(val - Math.round(val)) < 1e-6) {
            return String.valueOf(Math.round(val));
        }
        return String.format("%.2f", val);
    }

    private static class TooltipLine {
        final String text;
        final Color color;

        TooltipLine(String text, Color color) {
            this.text = text;
            this.color = color;
        }
    }
}
