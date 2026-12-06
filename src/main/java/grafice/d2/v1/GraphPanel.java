package grafice.d2.v1;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Path2D;

class GraphPanel extends JPanel {
    private String expression = "x";
    private double scaleX = 40.0; // Pixeli per unitate pe X
    private double scaleY = 40.0; // Pixeli per unitate pe Y
    private double offsetX = 0;   // Deplasare orizontală a originii (în pixeli)
    private double offsetY = 0;   // Deplasare verticală a originii (în pixeli)
    private Point lastMousePos;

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

        // Pan (mutare grafic) cu mouse-ul
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMousePos = e.getPoint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (lastMousePos != null) {
                    offsetX += e.getX() - lastMousePos.x;
                    offsetY += e.getY() - lastMousePos.y;
                    lastMousePos = e.getPoint();
                    repaint();
                }
            }
        });
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    // Resetează vederea la proporții egale 1:1 centrate în (0,0)
    public void resetView() {
        scaleX = 40.0;
        scaleY = 40.0;
        offsetX = 0;
        offsetY = 0;
        repaint();
    }

    // Calculează automat scara pe Y și centrarea pentru ca graficul să fie vizibil
    public void autoScale() {
        int width = getWidth() > 0 ? getWidth() : 900;
        int height = getHeight() > 0 ? getHeight() : 600;

        // Resetăm domeniul X la un interval standard [-10, 10]
        scaleX = width / 20.0;
        offsetX = 0;

        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;

        // Eșantionăm funcția pe tot ecranul pentru a găsi min și max
        for (int px = 0; px < width; px += 2) {
            double x = (px - width / 2.0) / scaleX;
            try {
                double y = MathParser.evaluate(expression, x);
                // Ignorăm asimptotele extreme (ex: 1/x foarte aproape de 0)
                if (!Double.isNaN(y) && !Double.isInfinite(y) && Math.abs(y) < 10000) {
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            } catch (Exception ignored) {
            }
        }

        // Dacă funcția e constantă sau invalidă, folosim valori implicite
        if (minY == Double.POSITIVE_INFINITY || maxY == Double.NEGATIVE_INFINITY) {
            minY = -10;
            maxY = 10;
        } else if (Math.abs(maxY - minY) < 1e-5) {
            minY -= 5;
            maxY += 5;
        }

        // Adăugăm o margine (padding) de 15% sus și jos
        double rangeY = maxY - minY;
        minY -= rangeY * 0.15;
        maxY += rangeY * 0.15;

        // Calculăm noua scară verticală și deplasarea astfel încât [minY, maxY] să încapă în ecran
        scaleY = height / (maxY - minY);
        double midY = (minY + maxY) / 2.0;
        offsetY = midY * scaleY;

        repaint();
    }

    // Calculează un pas "frumos" pentru grilă (1, 2, 5, 10, 20, 50...) în funcție de zoom
    private double getNiceStep(double scale) {
        double rawStep = 60.0 / scale; // Dorim o linie la aprox. 60 pixeli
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

        // Desenare caroiaj (grid) adaptiv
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

                // Evităm salturile brusce la asimptote (ex: tan(x) sau 1/x)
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

    private String formatNumber(double val) {
        if (Math.abs(val - Math.round(val)) < 1e-6) {
            return String.valueOf(Math.round(val));
        }
        return String.format("%.2f", val);
    }
}
