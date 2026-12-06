package grafice.d2.v2;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Path2D;

public class GraphPanel extends JPanel {
    private String expression = "x";
    private double scaleX = 40.0;
    private double scaleY = 40.0;
    private double offsetX = 0;
    private double offsetY = 0;
    private Point lastMousePos;
    private Point currentMousePos = null;
    private JLabel coordsLabel;

    public GraphPanel() {
        // Zoom cu rotița mouse-ului
        addMouseWheelListener(e -> {
            double zoomFactor = (e.getWheelRotation() < 0) ? 1.15 : (1.0 / 1.15);
            scaleX *= zoomFactor;
            scaleY *= zoomFactor;
            offsetX *= zoomFactor;
            offsetY *= zoomFactor;
            repaint();
        });

        // Gestionare click și ieșire cursor
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMousePos = e.getPoint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                currentMousePos = null;
                if (coordsLabel != null) {
                    coordsLabel.setText("x = - , f(x) = -");
                }
                repaint();
            }
        });

        // Gestionare mișcare mouse (urmărire coordonate + drag)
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

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public void resetView() {
        scaleX = 40.0;
        scaleY = 40.0;
        offsetX = 0;
        offsetY = 0;
        repaint();
    }

    public void autoScale() {
        int width = getWidth() > 0 ? getWidth() : 900;
        int height = getHeight() > 0 ? getHeight() : 600;

        scaleX = width / 20.0;
        offsetX = 0;

        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;

        for (int px = 0; px < width; px += 2) {
            double x = (px - width / 2.0) / scaleX;
            try {
                double y = MathParser.evaluate(expression, x);
                if (!Double.isNaN(y) && !Double.isInfinite(y) && Math.abs(y) < 10000) {
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            } catch (Exception ignored) {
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

        // Desenare caroiaj (grid)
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

        // Desenare grafic funcție
        g2.setColor(new Color(0, 102, 204));
        g2.setStroke(new BasicStroke(2.5f));

        Path2D path = new Path2D.Double();
        boolean firstPoint = true;

        for (int pixelX = 0; pixelX < width; pixelX++) {
            double x = (pixelX - originX) / scaleX;
            try {
                double y = MathParser.evaluate(expression, x);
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
// Desenare cursor interactiv și coordonate pe grafic
        if (currentMousePos != null) {
            double mathX = (currentMousePos.x - originX) / scaleX;
            try {
                double mathY = MathParser.evaluate(expression, mathX);
                if (!Double.isNaN(mathY) && !Double.isInfinite(mathY)) {
                    int pointPx = currentMousePos.x;
                    int pointPy = (int) Math.round(originY - (mathY * scaleY));
// Actualizare bară de status jos
                    if (coordsLabel != null) {
                        coordsLabel.setText(String.format("x = %.3f , f(x) = %.3f", mathX, mathY));
                    }
// Desenăm punctul și ghidajele doar dacă sunt în zona vizibilă
                    if (pointPy >= -50 && pointPy <= height + 50) {
// Linii punctate de ghidaj către axe
                        Stroke dashed = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4}, 0);
                        g2.setStroke(dashed);
                        g2.setColor(new Color(150, 150, 150));
                        g2.drawLine(pointPx, pointPy, pointPx, (int) originY);
                        g2.drawLine(pointPx, pointPy, (int) originX, pointPy);
// Punct roșu pe curbă
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.setColor(new Color(220, 38, 38));
                        g2.fillOval(pointPx - 5, pointPy - 5, 10, 10);
                        g2.setColor(Color.WHITE);
                        g2.drawOval(pointPx - 5, pointPy - 5, 10, 10);
// Casetă (Tooltip) lângă punct
                        String tooltip = String.format("(%.2f, %.2f)", mathX, mathY);
                        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                        FontMetrics fm = g2.getFontMetrics();
                        int textW = fm.stringWidth(tooltip) + 12;
                        int textH = fm.getHeight() + 6;
// Poziționare inteligentă ca să nu iasă din ecran
                        int boxX = pointPx + 12;
                        int boxY = pointPy - textH - 6;
                        if (boxX + textW > width) boxX = pointPx - textW - 12;
                        if (boxY < 5) boxY = pointPy + 12;
                        g2.setColor(new Color(30, 41, 59, 230));
                        g2.fillRoundRect(boxX, boxY, textW, textH, 8, 8);
                        g2.setColor(Color.WHITE);
                        g2.drawString(tooltip, boxX + 6, boxY + fm.getAscent() + 3);
                    }
                } else if (coordsLabel != null) {
                    coordsLabel.setText(String.format("x = %.3f , f(x) = nedefinit", mathX));
                }
            } catch (Exception ignored) {
            }
        }
    }

    private String formatNumber(double val) {
        if (Math.abs(val - Math.round(val)) < 1e-6) {
            return String.valueOf(Math.round(val));
        }
        return String.format("%.2f", val);
    }
}
