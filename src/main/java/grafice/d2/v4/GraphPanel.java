package grafice.d2.v4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;

class GraphPanel extends JPanel {
    private List<EquationItem> equations = new ArrayList<>();
    private Point lastMousePos;
    private Point currentMousePos = null;
    private JLabel coordsLabel;

    private final Viewport viewport = new Viewport();
    private final GraphRenderer renderer = new GraphRenderer();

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
            coordsLabel.setText("x = - | y = -");
            return;
        }

        double mathX = viewport.toMathX(mousePos.x, getWidth());
        double mathY = viewport.toMathY(mousePos.y, getHeight());
        coordsLabel.setText(String.format("Cursor: x = %.3f | y = %.3f", mathX, mathY));
    }

    public void setCoordsLabel(JLabel coordsLabel) {
        this.coordsLabel = coordsLabel;
    }

    public void setEquations(List<EquationItem> equations) {
        this.equations = new ArrayList<>(equations);
    }

    public void resetView() {
        viewport.reset();
        repaint();
    }

    public void autoScale() {
        int width = getWidth() > 0 ? getWidth() : 1000;
        int height = getHeight() > 0 ? getHeight() : 650;
        FunctionEvaluator.calculateAutoScale(viewport, width, height, equations);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderer.render((Graphics2D) g, viewport, getWidth(), getHeight(), equations, currentMousePos);
    }
}
