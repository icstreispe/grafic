package grafice.d2.v5;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GraphPanel extends JPanel {
    private final List<MathFunction> functions = new ArrayList<>();
    private final Map<MathFunction, Path2D> cachedPaths = new LinkedHashMap<>();
    private List<IntersectionPoint> cachedIntersections = new ArrayList<>();

    private boolean cacheDirty = true;
    private boolean highQuality = true;
    private int lastWidth = -1;
    private int lastHeight = -1;

    private Point lastMousePos;
    private Point currentMousePos = null;
    private JLabel coordsLabel;

    private final Viewport viewport = new Viewport();
    private final GraphRenderer renderer = new GraphRenderer();
    private final Timer refineTimer;

    private static final Color[] PALETTE = {
        new Color(220, 38, 38),   // Roșu
        new Color(0, 102, 204),   // Albastru
        new Color(22, 163, 74),   // Verde
        new Color(147, 51, 234),  // Mov
        new Color(234, 88, 12),   // Portocaliu
        new Color(13, 148, 136)   // Turcoaz
    };

    public GraphPanel() {
        // Timer care reface curba la calitate maximă la 120ms după oprirea zoom-ului/drag-ului
        refineTimer = new Timer(120, e -> {
            highQuality = true;
            cacheDirty = true;
            repaint();
        });
        refineTimer.setRepeats(false);

        setupMouseListeners();
    }

    private void invalidateGeometry(boolean fastPreview) {
        cacheDirty = true;
        if (fastPreview) {
            highQuality = false;
            refineTimer.restart();
        } else {
            highQuality = true;
            refineTimer.stop();
        }
    }

    private void setupMouseListeners() {
        addMouseWheelListener(e -> {
            double zoomFactor = (e.getWheelRotation() < 0) ? 1.15 : (1.0 / 1.15);
            viewport.zoom(zoomFactor);
            invalidateGeometry(true);
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMousePos = e.getPoint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!highQuality) {
                    invalidateGeometry(false);
                    repaint();
                }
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
                    invalidateGeometry(true);
                    repaint();
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                currentMousePos = e.getPoint();
                updateCoordsLabel(currentMousePos);
                // Doar redesenăm overlay-ul cursorului, fără recalcularea curbelor!
                repaint();
            }
        });
    }

    private void updateCoordsLabel(Point mousePos) {
        if (coordsLabel == null) return;
        if (mousePos == null || functions.isEmpty()) {
            coordsLabel.setText("x = - | y = -");
            return;
        }

        double mathX = viewport.toMathX(mousePos.x, getWidth());
        double mathY = viewport.toMathY(mousePos.y, getHeight());

        String valuesStr = functions.stream()
                .filter(fn -> fn.isValid() && !fn.isImplicit())
                .map(fn -> {
                    Double val = FunctionEvaluator.evaluateSafe(fn.getExpression(), mathX);
                    String strVal = (val != null) ? String.format("%.3f", val) : "nedef.";
                    return fn.getName() + "(x) = " + strVal;
                })
                .collect(Collectors.joining(" | "));

        coordsLabel.setText(String.format("x = %.3f | y = %.3f%s", mathX, mathY, valuesStr.isEmpty() ? "" : " | " + valuesStr));
    }

    public void setCoordsLabel(JLabel coordsLabel) {
        this.coordsLabel = coordsLabel;
    }

    public void setFunctions(List<MathFunction> newFunctions) {
        functions.clear();
        if (newFunctions != null) {
            functions.addAll(newFunctions);
        }
        invalidateGeometry(false);
        repaint();
    }

    public void addFunction(String name, String expression) {
        Color color = PALETTE[functions.size() % PALETTE.length];
        functions.add(new MathFunction(name, expression, color));
        invalidateGeometry(false);
        repaint();
    }

    public void resetView() {
        viewport.reset();
        invalidateGeometry(false);
        repaint();
    }

    public void autoScale() {
        int width = getWidth() > 0 ? getWidth() : 1000;
        int height = getHeight() > 0 ? getHeight() : 650;
        FunctionEvaluator.calculateAutoScale(viewport, width, height, functions);
        invalidateGeometry(false);
        repaint();
    }

    private void rebuildCacheIfNeeded(int width, int height) {
        if (!cacheDirty && width == lastWidth && height == lastHeight) {
            return;
        }
        lastWidth = width;
        lastHeight = height;
        cacheDirty = false;

        cachedPaths.clear();
        for (MathFunction fn : functions) {
            if (fn.isValid()) {
                cachedPaths.put(fn, FunctionEvaluator.buildCurvePath(fn, viewport, width, height, highQuality));
            }
        }
        cachedIntersections = FunctionEvaluator.findIntersections(functions, viewport, width);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth();
        int height = getHeight();

        rebuildCacheIfNeeded(width, height);
        renderer.render((Graphics2D) g, viewport, width, height, cachedPaths, cachedIntersections, currentMousePos);
    }
}