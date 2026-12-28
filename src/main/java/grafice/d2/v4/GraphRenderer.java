package grafice.d2.v4;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

public class GraphRenderer {
    private static final Color GRID_COLOR = new Color(235, 235, 235);
    private static final Color GUIDE_LINE_COLOR = new Color(180, 180, 180);
    private static final Color TOOLTIP_BG = new Color(30, 41, 59, 235);

    private static class TooltipLine {
        String text;
        Color color;
        TooltipLine(String text, Color color) {
            this.text = text;
            this.color = color;
        }
    }

    public void render(Graphics2D g2, Viewport viewport, int width, int height,
                       List<EquationItem> equations, Point mousePos) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2, width, height);
        drawGrid(g2, viewport, width, height);
        drawAxesAndLabels(g2, viewport, width, height);

        for (EquationItem eq : equations) {
            drawFunction(g2, viewport, width, height, eq.expression, eq.color);
        }

        if (mousePos != null) {
            drawInteractiveOverlay(g2, viewport, width, height, equations, mousePos);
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

    private void drawFunction(Graphics2D g2, Viewport viewport, int width, int height, String expr, Color color) {
        if (expr == null || expr.isEmpty()) return;

        Path2D path = FunctionEvaluator.isImplicit(expr)
                ? FunctionEvaluator.buildImplicitPath(expr, viewport, width, height)
                : FunctionEvaluator.buildExplicitPath(expr, viewport, width, height);

        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(path);
    }

    private void drawInteractiveOverlay(Graphics2D g2, Viewport viewport, int width, int height,
                                        List<EquationItem> equations, Point mousePos) {
        double mathX = viewport.toMathX(mousePos.x, width);
        double mathY = viewport.toMathY(mousePos.y, height);

        Stroke dashed = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4}, 0);
        g2.setStroke(dashed);
        g2.setColor(GUIDE_LINE_COLOR);
        g2.drawLine(mousePos.x, 0, mousePos.x, height);
        g2.drawLine(0, mousePos.y, width, mousePos.y);

        for (EquationItem eq : equations) {
            if (!eq.expression.isEmpty() && !FunctionEvaluator.isImplicit(eq.expression)) {
                Double valY = FunctionEvaluator.evaluateSafe(eq.expression, mathX, 0);
                drawPointMarkerIfVisible(g2, viewport, height, mousePos.x, valY, eq.color);
            }
        }

        drawTooltip(g2, width, height, mousePos, mathX, mathY, equations);
    }

    private void drawPointMarkerIfVisible(Graphics2D g2, Viewport viewport, int height, int px, Double valY, Color color) {
        if (valY == null) return;
        int py = viewport.toPixelY(valY, height);
        if (py >= -50 && py <= height + 50) {
            g2.setStroke(new BasicStroke(1.5f));
            g2.setColor(color);
            g2.fillOval(px - 5, py - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawOval(px - 5, py - 5, 10, 10);
        }
    }

    private void drawTooltip(Graphics2D g2, int width, int height, Point mousePos,
                             double mathX, double mathY, List<EquationItem> equations) {
        List<TooltipLine> lines = new ArrayList<>();
        lines.add(new TooltipLine(String.format("x = %.2f, y = %.2f", mathX, mathY), Color.WHITE));

        for (int i = 0; i < equations.size(); i++) {
            EquationItem eq = equations.get(i);
            if (eq.expression.isEmpty()) continue;

            // Deschidem puțin culoarea ca să fie vizibilă pe fundalul închis al tooltip-ului
            Color brightColor = brightenForDarkBg(eq.color);
            int idx = i + 1;

            if (FunctionEvaluator.isImplicit(eq.expression)) {
                Double val = FunctionEvaluator.evaluateSafe(FunctionEvaluator.normalizeImplicit(eq.expression), mathX, mathY);
                lines.add(new TooltipLine(
                        String.format("E%d(x,y) = %s", idx, val != null ? String.format("%.3f", val) : "nedef."),
                        brightColor));
            } else {
                Double val = FunctionEvaluator.evaluateSafe(eq.expression, mathX, 0);
                lines.add(new TooltipLine(
                        String.format("f%d(x) = %s", idx, val != null ? String.format("%.2f", val) : "nedef."),
                        brightColor));
            }
        }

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

    private Color brightenForDarkBg(Color c) {
        int r = Math.min(255, (int) (c.getRed() * 0.5 + 128));
        int g = Math.min(255, (int) (c.getGreen() * 0.5 + 128));
        int b = Math.min(255, (int) (c.getBlue() * 0.5 + 128));
        return new Color(r, g, b);
    }

    private String formatNumber(double val) {
        if (Math.abs(val - Math.round(val)) < 1e-6) {
            return String.valueOf(Math.round(val));
        }
        return String.format("%.2f", val);
    }
}
