package grafice.d2.v5;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FunctionPlotter extends JFrame {
    private final List<FunctionRow> functionRows = new ArrayList<>();
    private final JPanel rowsContainer;
    private final JScrollPane scrollPane;
    private final GraphPanel graphPanel;
    private final JLabel coordsLabel;

    private static final Color[] PALETTE = {
            new Color(220, 38, 38),
            new Color(0, 102, 204),
            new Color(22, 163, 74),
            new Color(147, 51, 234),
            new Color(234, 88, 12),
            new Color(13, 148, 136)
    };

    private static final String[] FUNCTION_NAMES = {"f", "g", "h", "p", "q", "r", "s", "t"};

    public FunctionPlotter() {
        setTitle("Grafic Functii & Ecuatii Implicite");
        setSize(1050, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topWrapper = new JPanel(new BorderLayout(10, 0));
        topWrapper.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        topWrapper.setBackground(new Color(248, 250, 252));

        rowsContainer = new JPanel(new GridLayout(0, 2, 12, 4));
        rowsContainer.setOpaque(false);

        scrollPane = new JScrollPane(rowsContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        topWrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        buttonsPanel.setOpaque(false);

        JButton addButton = createCompactButton("+", true);
        addButton.setToolTipText("Adauga o functie sau ecuatie noua");
        JButton plotButton = createCompactButton("Deseneaza", true);
        JButton resetButton = createCompactButton("Reset 1:1", false);

        buttonsPanel.add(addButton);
        buttonsPanel.add(plotButton);
        buttonsPanel.add(resetButton);
        topWrapper.add(buttonsPanel, BorderLayout.EAST);

        add(topWrapper, BorderLayout.NORTH);

        graphPanel = new GraphPanel();
        add(graphPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JLabel infoLabel = new JLabel("Rotita mouse: Zoom | Click + Drag: Muta | Enter: Actualizeaza | Suporta f(x) si F(x,y) = 0");
        infoLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        bottomPanel.add(infoLabel, BorderLayout.WEST);

        coordsLabel = new JLabel("x = - | y = -");
        coordsLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        bottomPanel.add(coordsLabel, BorderLayout.EAST);

        graphPanel.setCoordsLabel(coordsLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addFunctionRow(""));
        plotButton.addActionListener(e -> updatePlot(true));
        resetButton.addActionListener(e -> graphPanel.resetView());

        addFunctionRow("(x^2 + y^2 - 1)^3 - x^2*y^3 = 0");

        SwingUtilities.invokeLater(() -> updatePlot(true));
    }

    private JButton createCompactButton(String text, boolean bold) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, 12));
        btn.setMargin(new Insets(4, 10, 4, 10));
        btn.setFocusPainted(false);
        return btn;
    }

    private String getNameForIndex(int index) {
        if (Math.max(index, FUNCTION_NAMES.length - 1) == FUNCTION_NAMES.length - 1) {
            return FUNCTION_NAMES[index];
        }
        return "f" + (index + 1);
    }

    private void addFunctionRow(String initialExpr) {
        int index = functionRows.size();
        String name = getNameForIndex(index);
        Color color = PALETTE[index % PALETTE.length];

        FunctionRow row = new FunctionRow(name, color, initialExpr);
        functionRows.add(row);
        rowsContainer.add(row.panel);

        refreshRowsLayout();
        row.inputField.requestFocusInWindow();
    }

    private void removeFunctionRow(FunctionRow row) {
        if (Math.max(functionRows.size(), 1) == 1) {
            row.inputField.setText("");
            updatePlot(false);
            return;
        }
        functionRows.remove(row);
        rowsContainer.remove(row.panel);
        reassignNamesAndColors();
        refreshRowsLayout();
        updatePlot(false);
    }

    private void reassignNamesAndColors() {
        for (int i = 0; i != functionRows.size(); i++) {
            FunctionRow row = functionRows.get(i);
            String name = getNameForIndex(i);
            Color color = PALETTE[i % PALETTE.length];
            row.updateIdentity(name, color);
        }
    }

    private void refreshRowsLayout() {
        int totalRows = (int) Math.ceil(functionRows.size() / 2.0);
        int visibleRows = Math.max(1, Math.min(totalRows, 3));
        int dynamicHeight = visibleRows * 30;

        scrollPane.setPreferredSize(new Dimension(620, dynamicHeight));
        scrollPane.revalidate();
        getContentPane().revalidate();
        repaint();
    }

    private void updatePlot(boolean autoScale) {
        List<MathFunction> activeFunctions = new ArrayList<>();

        for (FunctionRow row : functionRows) {
            String expr = row.inputField.getText().trim();
            if (expr.isEmpty()) continue;

            MathFunction fn = new MathFunction(row.name, expr, row.color);
            row.updateLabelStyle(fn.isImplicit());

            try {
                MathParser.evaluate(fn.getNormalizedExpr(), 1.0, 1.0);
                activeFunctions.add(fn);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Expresie invalida la " + row.name + "!\nVerifica sintaxa: " + expr,
                        "Eroare de sintaxa",
                        JOptionPane.ERROR_MESSAGE);
                row.inputField.requestFocusInWindow();
                return;
            }
        }

        if (activeFunctions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Introdu cel putin o functie sau ecuatie!", "Atentie", JOptionPane.WARNING_MESSAGE);
            return;
        }

        graphPanel.setFunctions(activeFunctions);
        if (autoScale) {
            graphPanel.autoScale();
        }
    }

    private class FunctionRow {
        String name;
        Color color;
        final JPanel panel;
        final JLabel label;
        final JTextField inputField;

        FunctionRow(String name, Color color, String initialExpr) {
            this.name = name;
            this.color = color;

            panel = new JPanel(new BorderLayout(5, 0));
            panel.setOpaque(false);
            panel.setPreferredSize(new Dimension(290, 26));

            label = new JLabel();
            label.setFont(new Font("SansSerif", Font.BOLD, 12));
            label.setPreferredSize(new Dimension(48, 24));

            inputField = new JTextField(initialExpr);
            inputField.setFont(new Font("SansSerif", Font.PLAIN, 13));
            inputField.addActionListener(e -> updatePlot(true));

            JButton removeBtn = new JButton("x");
            removeBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
            removeBtn.setForeground(new Color(120, 120, 120));
            removeBtn.setMargin(new Insets(0, 6, 0, 6));
            removeBtn.setFocusPainted(false);
            removeBtn.setContentAreaFilled(false);
            removeBtn.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
            removeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            removeBtn.setToolTipText("Elimina");
            removeBtn.addActionListener(e -> removeFunctionRow(this));

            panel.add(label, BorderLayout.WEST);
            panel.add(inputField, BorderLayout.CENTER);
            panel.add(removeBtn, BorderLayout.EAST);

            updateIdentity(name, color);
        }

        void updateIdentity(String newName, Color newColor) {
            this.name = newName;
            this.color = newColor;
            boolean isImp = new MathFunction(newName, inputField.getText(), newColor).isImplicit();
            updateLabelStyle(isImp);
            label.setForeground(newColor);
            inputField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 3, 1, 1, newColor),
                    BorderFactory.createEmptyBorder(2, 6, 2, 6)
            ));
        }

        void updateLabelStyle(boolean isImplicit) {
            label.setText(isImplicit ? name + ":" : name + "(x) =");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FunctionPlotter().setVisible(true));
    }
}
