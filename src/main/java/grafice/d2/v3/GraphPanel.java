package grafice.d2.v3;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Path2D;

class GraphPanel extends JPanel {
    private String exprF = "";
    private String exprG = "";
    private double scaleX = 40.0;
    private double scaleY = 40.0;
    private double offsetX = 0;
    private double offsetY = 0;
    private Point lastMousePos;
    private Point currentMousePos = null;
    private JLabel coordsLabel;

    private final Color colorF = new Color(0, 102, 204);   // Albastru pentru f(x)
    private final Color colorG = new Color(22, 163, 74);   // Verde pentru g(x)

    public GraphPanel() {
        addMouseWheelListener(e -> {
            double zoomFactor = (e.getWheelRotation() < 0) ? 1.15 : (1.0 / 1.15);
            scaleX *= zoomFactor;
            scaleY *= zoomFactor;
            offsetX *= zoomFactor;
            offsetY *= zoomFactor;
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMousePos = e.getPoint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                currentMousePos = null;
                if (coordsLabel != null) {
                    coordsLabel.setText("x = - | f(x) = - | g(x) = -");
                }
                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (lastMousePos != null) {
                    offsetX += e.getX() - lastMousePos.x;
                    offsetY += e.getY() - lastMousePos.y;
                    lastMousePos = e.getPoint();
                    currentMousePos = e.getPoint();
                    repaint();
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                currentMousePos = e.getPoint();
                repaint();
            }
        });
    }

    public void setCoordsLabel(JLabel coordsLabel) {
        this.coordsLabel = coordsLabel;
    }

    public void setExpressions(String exprF, String exprG) {
        this.exprF = exprF != null ? exprF.trim() : "";
        this.exprG = exprG != null ? exprG.trim() : "";
    }

    public void resetView() {
        scaleX = 40.0;
        scaleY = 40.0;
        offsetX = 0;
        offsetY = 0;
        repaint();
    }

    public void autoScale() {
        int width = getWidth() > 0 ? getWidth() : 1000;
        int height = getHeight() > 0 ? getHeight() : 650;

        scaleX = width / 20.0;
        offsetX = 0;

        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;

        String[] expressions = {exprF, exprG};
        for (String expr : expressions) {
            if (expr.isEmpty()) continue;
            for (int px = 0; px < width; px += 2) {
                double x = (px - width / 2.0) / scaleX;
                try {
                    double y = MathParser.evaluate(expr, x);
                    if (!Double.isNaN(y) && !Double.isInfinite(y) && Math.abs(y) < 10000) {
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                } catch (Exception ignored) {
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

        scaleY = height / (maxY - minY);
        double midY = (minY + maxY) / 2.0;
        offsetY = midY * scaleY;

        repaint();
    }

    private double getNiceStep(double scale) {
        double rawStep = 60.0 / scale;
        double mag = Math.pow(10, Math.floor(Math.log10(rawStep)));
        double norm = rawStep / mag;
        if (norm < 1.5) return 1 * mag;
        if (norm < 3.5) return 2 * mag;
        if (norm < 7.5) return 5 * mag;
        return 10 * mag;
    }

    private void drawFunctionCurve(Graphics2D g2, String expr, Color color, int width, int height, double originX, double originY) {
        if (expr.isEmpty()) return;

        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.5f));

        Path2D path = new Path2D.Double();
        boolean firstPoint = true;

        for (int pixelX = 0; pixelX < width; pixelX++) {
            double x = (pixelX - originX) / scaleX;
            try {
                double y = MathParser.evaluate(expr, x);
                if (Double.isNaN(y) || Double.isInfinite(y)) {
                    firstPoint = true;
                    continue;
                }

                double pixelY = originY - (y * scaleY);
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
            } catch (Exception e) {
                firstPoint = true;
            }
        }
        g2.draw(path);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        double originX = width / 2.0 + offsetX;
        double originY = height / 2.0 + offsetY;

        // Fundal alb
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        double stepX = getNiceStep(scaleX);
        double stepY = getNiceStep(scaleY);
// Desenare caroiaj
        g2.setColor(new Color(235, 235, 235));
        double startX = Math.floor((-originX / scaleX) / stepX) * stepX;
        double endX = Math.ceil(((width - originX) / scaleX) / stepX) * stepX;
        for (double x = startX; x <= endX; x += stepX) {
            int px = (int) (originX + x * scaleX);
            g2.drawLine(px, 0, px, height);
        }
        double startY = Math.floor(((originY - height) / scaleY) / stepY) * stepY;
        double endY = Math.ceil((originY / scaleY) / stepY) * stepY;
        for (double y = startY; y <= endY; y += stepY) {
            int py = (int) (originY - y * scaleY);
            g2.drawLine(0, py, width, py);
        }
// Desenare axe principale OX și OY
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.8f));
        if (originY >= 0 && originY <= height) {
            g2.drawLine(0, (int) originY, width, (int) originY);
        }
        if (originX >= 0 && originX <= width) {
            g2.drawLine((int) originX, 0, (int) originX, height);
        }
// Etichete numerice pe axe
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        int labelY = (int) Math.min(Math.max(originY + 15, 15), height - 5);
        for (double x = startX; x <= endX; x += stepX) {
            if (Math.abs(x) < 1e-9) continue;
            int px = (int) (originX + x * scaleX);
            g2.drawString(formatNumber(x), px - 10, labelY);
        }
        int labelX = (int) Math.min(Math.max(originX + 6, 5), width - 35);
        for (double y = startY; y <= endY; y += stepY) {
            if (Math.abs(y) < 1e-9) continue;
            int py = (int) (originY - y * scaleY);
            g2.drawString(formatNumber(y), labelX, py + 4);
        }
// Desenarea celor două funcții
        drawFunctionCurve(g2, exprF, colorF, width, height, originX, originY);
        drawFunctionCurve(g2, exprG, colorG, width, height, originX, originY);
// Desenare cursor interactiv și coordonate pentru ambele funcții
        if (currentMousePos != null) {
            double mathX = (currentMousePos.x - originX) / scaleX;
            int pointPx = currentMousePos.x;
// Linie verticală fină de ghidaj la poziția x a cursorului
            Stroke dashed = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4}, 0);
            g2.setStroke(dashed);
            g2.setColor(new Color(180, 180, 180));
            g2.drawLine(pointPx, 0, pointPx, height);
            Double valF = evaluateSafe(exprF, mathX);
            Double valG = evaluateSafe(exprG, mathX);
// Actualizare text în bara de jos
            if (coordsLabel != null) {
                String strF = exprF.isEmpty() ? "-" : (valF != null ? String.format("%.3f", valF) : "nedef.");
                String strG = exprG.isEmpty() ? "-" : (valG != null ? String.format("%.3f", valG) : "nedef.");
                coordsLabel.setText(String.format("x = %.3f | f(x) = %s | g(x) = %s", mathX, strF, strG));
            }
// Punct pe f(x)
            if (valF != null) {
                int pyF = (int) Math.round(originY - (valF * scaleY));
                if (pyF >= -50 && pyF <= height + 50) {
                    drawMarker(g2, pointPx, pyF, colorF);
                }
            }
// Punct pe g(x)
            if (valG != null) {
                int pyG = (int) Math.round(originY - (valG * scaleY));
                if (pyG >= -50 && pyG <= height + 50) {
                    drawMarker(g2, pointPx, pyG, colorG);
                }
            }
// Tooltip flotant lângă cursor
            var lines = new java.util.ArrayList<String>();
            lines.add(String.format("x = %.2f", mathX));
            if (!exprF.isEmpty()) {
                lines.add("f(x) = " + (valF != null ? String.format("%.2f", valF) : "nedefinit"));
            }
            if (!exprG.isEmpty()) {
                lines.add("g(x) = " + (valG != null ? String.format("%.2f", valG) : "nedefinit"));
            }
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int maxW = 0;
            for (String line : lines) {
                maxW = Math.max(maxW, fm.stringWidth(line));
            }
            int boxW = maxW + 16;
            int boxH = lines.size() * fm.getHeight() + 8;
            int boxX = currentMousePos.x + 15;
            int boxY = currentMousePos.y - boxH / 2;
            if (boxX + boxW > width) boxX = currentMousePos.x - boxW - 15;
            if (boxY < 5) boxY = 5;
            if (boxY + boxH > height - 5) boxY = height - boxH - 5;
            g2.setColor(new Color(30, 41, 59, 230));
            g2.fillRoundRect(boxX, boxY, boxW, boxH, 8, 8);
            int textY = boxY + fm.getAscent() + 4;
            for (int i = 0; i < lines.size(); i++) {
                if (i == 0) g2.setColor(Color.WHITE);
                else if (lines.get(i).startsWith("f(x)")) g2.setColor(new Color(147, 197, 253)); // Albastru deschis
                else g2.setColor(new Color(134, 239, 172)); // Verde deschis
                g2.drawString(lines.get(i), boxX + 8, textY);
                textY += fm.getHeight();
            }
        }
    }

    private void drawMarker(Graphics2D g2, int px, int py, Color color) {
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(color);
        g2.fillOval(px - 5, py - 5, 10, 10);
        g2.setColor(Color.WHITE);
        g2.drawOval(px - 5, py - 5, 10, 10);
    }

    private Double evaluateSafe(String expr, double x) {
        if (expr.isEmpty()) return null;
        try {
            double y = MathParser.evaluate(expr, x);
            if (Double.isNaN(y) || Double.isInfinite(y)) return null;
            return y;
        } catch (Exception e) {
            return null;
        }
    }

    private String formatNumber(double val) {
        if (Math.abs(val - Math.round(val)) < 1e-6) {
            return String.valueOf(Math.round(val));
        }
        return String.format("%.2f", val);
    }
}
