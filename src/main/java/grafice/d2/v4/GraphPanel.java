package grafice.d2.v4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

class GraphPanel extends JPanel {
    private String exprF = "";
    private String exprG = "";
    private Point lastMousePos;
    private Point currentMousePos = null;
    private JLabel coordsLabel;

    private final Viewport viewport = new Viewport();
    private final GraphRenderer renderer = new GraphRenderer();

    private final Color colorF = new Color(0, 102, 204);
    private final Color colorG = new Color(22, 163, 74);

    public GraphPanel() {
        setupMouseListeners();
    }

    private void setupMouseListeners() {
        addMouseWheelListener(e -> {
            double zoomFactor = (e.getWheelRotation() < 0) ? 1.15 : (1.0 / 1.15);
            viewport.zoom(zoomFactor);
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
                updateCoordsLabel(null);
                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (lastMousePos != null) {
                    viewport.pan(e.getX() - lastMousePos.x, e.getY() - lastMousePos.y);
                    lastMousePos = e.getPoint();
                    currentMousePos = e.getPoint();
                    updateCoordsLabel(currentMousePos);
                    repaint();
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                currentMousePos = e.getPoint();
                updateCoordsLabel(currentMousePos);
                repaint();
            }
        });
    }

    private void updateCoordsLabel(Point mousePos) {
        if (coordsLabel == null) return;
        if (mousePos == null) {
            coordsLabel.setText("x = - | f(x) = - | g(x) = -");
            return;
        }

        double mathX = viewport.toMathX(mousePos.x, getWidth());
        Double valF = FunctionEvaluator.evaluateSafe(exprF, mathX);
        Double valG = FunctionEvaluator.evaluateSafe(exprG, mathX);

        String strF = exprF.isEmpty() ? "-" : (valF != null ? String.format("%.3f", valF) : "nedef.");
        String strG = exprG.isEmpty() ? "-" : (valG != null ? String.format("%.3f", valG) : "nedef.");
        coordsLabel.setText(String.format("x = %.3f | f(x) = %s | g(x) = %s", mathX, strF, strG));
    }

    public void setCoordsLabel(JLabel coordsLabel) {
        this.coordsLabel = coordsLabel;
    }

    public void setExpressions(String exprF, String exprG) {
        this.exprF = exprF != null ? exprF.trim() : "";
        this.exprG = exprG != null ? exprG.trim() : "";
    }

    public void resetView() {
        viewport.reset();
        repaint();
    }

    public void autoScale() {
        int width = getWidth() > 0 ? getWidth() : 1000;
        int height = getHeight() > 0 ? getHeight() : 650;
        FunctionEvaluator.calculateAutoScale(viewport, width, height, exprF, exprG);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderer.render((Graphics2D) g, viewport, getWidth(), getHeight(),
                        exprF, colorF, exprG, colorG, currentMousePos);
    }
}
