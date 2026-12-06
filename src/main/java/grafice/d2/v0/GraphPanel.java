package grafice.d2.v0;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

// Panoul custom care desenează axele și curba funcției
class GraphPanel extends JPanel {
    private String expression = "x";
    private double scale = 40.0; // 40 pixeli = 1 unitate matematică

    public void setExpression(String expression) {
        this.expression = expression;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Activăm antialiasing pentru linii fine
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int centerX = width / 2;
        int centerY = height / 2;

        // Fundal alb
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        // Desenare caroiaj (grid)
        g2.setColor(new Color(230, 230, 230));
        for (int x = centerX; x < width; x += scale) g2.drawLine(x, 0, x, height);
        for (int x = centerX; x > 0; x -= scale) g2.drawLine(x, 0, x, height);
        for (int y = centerY; y < height; y += scale) g2.drawLine(0, y, width, y);
        for (int y = centerY; y > 0; y -= scale) g2.drawLine(0, y, width, y);

        // Desenare axe X și Y
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(0, centerY, width, centerY); // Axa OX
        g2.drawLine(centerX, 0, centerX, height); // Axa OY

        // Etichete numerice pe axe
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (int i = 1; centerX + i * scale < width; i++) {
            int xPos = (int) (centerX + i * scale);
            g2.drawLine(xPos, centerY - 3, xPos, centerY + 3);
            g2.drawString(String.valueOf(i), xPos - 3, centerY + 15);
        }
        for (int i = -1; centerX + i * scale > 0; i--) {
            int xPos = (int) (centerX + i * scale);
            g2.drawLine(xPos, centerY - 3, xPos, centerY + 3);
            g2.drawString(String.valueOf(i), xPos - 6, centerY + 15);
        }
        for (int i = 1; centerY - i * scale > 0; i++) {
            int yPos = (int) (centerY - i * scale);
            g2.drawLine(centerX - 3, yPos, centerX + 3, yPos);
            g2.drawString(String.valueOf(i), centerX + 8, yPos + 4);
        }
        for (int i = -1; centerY - i * scale < height; i--) {
            int yPos = (int) (centerY - i * scale);
            g2.drawLine(centerX - 3, yPos, centerX + 3, yPos);
            g2.drawString(String.valueOf(i), centerX + 8, yPos + 4);
        }

        // Desenare grafic funcție
        g2.setColor(new Color(0, 102, 204));
        g2.setStroke(new BasicStroke(2.5f));

        Path2D path = new Path2D.Double();
        boolean firstPoint = true;

        for (int pixelX = 0; pixelX < width; pixelX++) {
            double x = (pixelX - centerX) / scale;
            try {
                double y = MathParser.evaluate(expression, x);

                // Ignorăm valorile infinite sau nedefinite (ex: 1/x în 0 sau sqrt(-1))
                if (Double.isNaN(y) || Double.isInfinite(y)) {
                    firstPoint = true;
                    continue;
                }

                double pixelY = centerY - (y * scale);

                // Evităm liniile verticale false la asimptote (ex: tan(x))
                if (pixelY < -height || pixelY > height * 2) {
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
}
