package grafice.d2.v5;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GraphPanel extends JPanel {
    private final List<MathFunction> functions = new ArrayList<>();
    private Point lastMousePos;
    private Point currentMousePos = null;
    private JLabel coordsLabel;

    private final Viewport viewport = new Viewport();
    private final GraphRenderer renderer = new GraphRenderer();

    private static final Color[] PALETTE = {
        new Color(0, 102, 204),   // Albastru
        new Color(22, 163, 74),   // Verde
        new Color(147, 51, 234),  // Mov
        new Color(234, 88, 12),   // Portocaliu
        new Color(13, 148, 136)   // Turcoaz
    };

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
        if (mousePos == null || functions.isEmpty()) {
            coordsLabel.setText("x = -");
            return;
        }

        double mathX = viewport.toMathX(mousePos.x, getWidth());
        String valuesStr = functions.stream()
                .filter(MathFunction::isValid)
                .map(fn -> {
                    Double val = FunctionEvaluator.evaluateSafe(fn.getExpression(), mathX);
                    String strVal = (val != null) ? String.format("%.3f", val) : "nedef.";
                    return fn.getName() + "(x) = " + strVal;
                })
                .collect(Collectors.joining(" | "));

        coordsLabel.setText(String.format("x = %.3f%s", mathX, valuesStr.isEmpty() ? "" : " | " + valuesStr));
    }

    public void setCoordsLabel(JLabel coordsLabel) {
        this.coordsLabel = coordsLabel;
    }

    // Metodă păstrată pentru compatibilitate cu codul existent (f și g)
    public void setExpressions(String exprF, String exprG) {
        functions.clear();
        if (exprF != null && !exprF.trim().isEmpty()) {
            functions.add(new MathFunction("f", exprF, PALETTE[0]));
        }
        if (exprG != null && !exprG.trim().isEmpty()) {
            functions.add(new MathFunction("g", exprG, PALETTE[1]));
        }
        repaint();
    }

    // Metode noi pentru o listă dinamică de funcții
    public void setFunctions(List<MathFunction> newFunctions) {
        functions.clear();
        if (newFunctions != null) {
            functions.addAll(newFunctions);
        }
        repaint();
    }

    public void addFunction(String name, String expression) {
        Color color = PALETTE[functions.size() % PALETTE.length];
        functions.add(new MathFunction(name, expression, color));
        repaint();
    }

    public void resetView() {
        viewport.reset();
        repaint();
    }

    public void autoScale() {
        int width = getWidth() > 0 ? getWidth() : 1000;
        int height = getHeight() > 0 ? getHeight() : 650;
        FunctionEvaluator.calculateAutoScale(viewport, width, height, functions);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth();
        int height = getHeight();
        List<IntersectionPoint> intersections = FunctionEvaluator.findIntersections(functions, viewport, width);
        renderer.render((Graphics2D) g, viewport, width, height, functions, intersections, currentMousePos);
    }
}
