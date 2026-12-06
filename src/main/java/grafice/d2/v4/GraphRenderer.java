package grafice.d2.v4;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

public class GraphRenderer {
    private static final Color GRID_COLOR = new Color(235, 235, 235);
    private static final Color GUIDE_LINE_COLOR = new Color(180, 180, 180);
    private static final Color TOOLTIP_BG = new Color(30, 41, 59, 230);
    private static final Color TOOLTIP_F_COLOR = new Color(147, 197, 253);
    private static final Color TOOLTIP_G_COLOR = new Color(134, 239, 172);

    public void render(Graphics2D g2, Viewport viewport, int width, int height,
                       String exprF, Color colorF, String exprG, Color colorG, Point mousePos) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2, width, height);
        drawGrid(g2, viewport, width, height);
        drawAxesAndLabels(g2, viewport, width, height);

        drawFunction(g2, viewport, width, height, exprF, colorF);
        drawFunction(g2, viewport, width, height, exprG, colorG);

        if (mousePos != null) {
            drawInteractiveOverlay(g2, viewport, width, height, exprF, colorF, exprG, colorG, mousePos);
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
        Path2D path = FunctionEvaluator.buildCurvePath(expr, viewport, width, height);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.5f));
        g2.draw(path);
    }

    private void drawInteractiveOverlay(Graphics2D g2, Viewport viewport, int width, int height,
                                        String exprF, Color colorF, String exprG, Color colorG, Point mousePos) {
        double mathX = viewport.toMathX(mousePos.x, width);
        int pointPx = mousePos.x;

        // Linie verticală de ghidaj
        Stroke dashed = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4}, 0);
        g2.setStroke(dashed);
        g2.setColor(GUIDE_LINE_COLOR);
        g2.drawLine(pointPx, 0, pointPx, height);

        Double valF = FunctionEvaluator.evaluateSafe(exprF, mathX);
        Double valG = FunctionEvaluator.evaluateSafe(exprG, mathX);

        drawPointMarkerIfVisible(g2, viewport, height, pointPx, valF, colorF);
        drawPointMarkerIfVisible(g2, viewport, height, pointPx, valG, colorG);
        drawTooltip(g2, width, height, mousePos, mathX, exprF, valF, exprG, valG);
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
                             double mathX, String exprF, Double valF, String exprG, Double valG) {
        List<String> lines = new ArrayList<>();
        lines.add(String.format("x = %.2f", mathX));
        if (!exprF.isEmpty()) {
            lines.add("f(x) = " + (valF != null ? String.format("%.2f", valF) : "nedefinit"));
        }
        if (!exprG.isEmpty()) {
            lines.add("g(x) = " + (valG != null ? String.format("%.2f", valG) : "nedefinit"));
        }

        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int maxW = lines.stream().mapToInt(fm::stringWidth).max().orElse(0);

        int boxW = maxW + 16;
        int boxH = lines.size() * fm.getHeight() + 8;
        int boxX = (mousePos.x + 15 + boxW > width) ? mousePos.x - boxW - 15 : mousePos.x + 15;
        int boxY = Math.max(5, Math.min(mousePos.y - boxH / 2, height - boxH - 5));

        g2.setColor(TOOLTIP_BG);
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 8, 8);

        int textY = boxY + fm.getAscent() + 4;
        for (int i = 0; i < lines.size(); i++) {
            if (i == 0) g2.setColor(Color.WHITE);
            else if (lines.get(i).startsWith("f(x)")) g2.setColor(TOOLTIP_F_COLOR);
            else g2.setColor(TOOLTIP_G_COLOR);

            g2.drawString(lines.get(i), boxX + 8, textY);
            textY += fm.getHeight();
        }
    }

    private String formatNumber(double val) {
        if (Math.abs(val - Math.round(val)) < 1e-6) {
            return String.valueOf(Math.round(val));
        }
        return String.format("%.2f", val);
    }
}
