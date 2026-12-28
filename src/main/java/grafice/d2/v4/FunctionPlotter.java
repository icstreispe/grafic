package grafice.d2.v4;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FunctionPlotter extends JFrame {
    private static final Color[] PALETTE = {
            new Color(220, 38, 38),   // Roșu
            new Color(0, 102, 204),   // Albastru
            new Color(22, 163, 74),   // Verde
            new Color(147, 51, 234),  // Mov
            new Color(234, 88, 12),   // Portocaliu
            new Color(13, 148, 136),  // Teal
            new Color(219, 39, 119),  // Roz
            new Color(79, 70, 229)    // Indigo
    };

    private static class EquationRow {
        JPanel panel;
        JLabel label;
        JTextField input;
        JButton removeBtn;
        Color color;
    }

    private final List<EquationRow> rows = new ArrayList<>();
    private JPanel rowsContainer;
    private JScrollPane topScrollPane;
    private GraphPanel graphPanel;
    private JLabel coordsLabel;
    private int colorIndex = 0;

    public FunctionPlotter() {
        setTitle("Grafic Funcții & Ecuații Implicite (Dinamic)");
        setSize(1050, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Container vertical pentru rândurile de ecuații
        rowsContainer = new JPanel();
        rowsContainer.setLayout(new BoxLayout(rowsContainer, BoxLayout.Y_AXIS));

        topScrollPane = new JScrollPane(rowsContainer);
        topScrollPane.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        topScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        topScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        // Bară de acțiuni globale sus
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        JButton addButton = new JButton("+ Adaugă ecuație");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        addButton.setForeground(new Color(22, 163, 74));

        JButton plotButton = new JButton("Desenează & Auto-Scale");
        plotButton.setFont(new Font("SansSerif", Font.BOLD, 13));

        JButton resetButton = new JButton("Reset 1:1");
        resetButton.setFont(new Font("SansSerif", Font.PLAIN, 13));

        actionBar.add(addButton);
        actionBar.add(plotButton);
        actionBar.add(resetButton);

        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.add(topScrollPane, BorderLayout.CENTER);
        northWrapper.add(actionBar, BorderLayout.SOUTH);
        add(northWrapper, BorderLayout.NORTH);

        // Panoul pentru desenarea graficului
        graphPanel = new GraphPanel();
        add(graphPanel, BorderLayout.CENTER);

        // Bară de status jos
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel infoLabel = new JLabel("Apasă '+' pentru a suprapune oricâte funcții sau ecuații implicite | Rotiță: Zoom | Drag: Mută");
        infoLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        bottomPanel.add(infoLabel, BorderLayout.WEST);

        coordsLabel = new JLabel("x = - | y = -");
        coordsLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
        bottomPanel.add(coordsLabel, BorderLayout.EAST);

        graphPanel.setCoordsLabel(coordsLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        // Evenimente
        addButton.addActionListener(e -> addEquationRow(""));
        plotButton.addActionListener(e -> updatePlot(true));
        resetButton.addActionListener(e -> graphPanel.resetView());

        // Adăugăm o singură ecuație implicită la pornire
        addEquationRow("(x^2 + y^2 - 1)^3 - x^2*y^3 = 0");

        SwingUtilities.invokeLater(() -> updatePlot(true));
    }

    private void addEquationRow(String defaultText) {
        EquationRow row = new EquationRow();
        row.color = PALETTE[colorIndex % PALETTE.length];
        colorIndex++;

        row.panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));

        row.label = new JLabel();
        row.label.setForeground(row.color);
        row.label.setFont(new Font("SansSerif", Font.BOLD, 14));

        row.input = new JTextField(defaultText, 30);
        row.input.setFont(new Font("SansSerif", Font.PLAIN, 14));
        row.input.addActionListener(e -> updatePlot(true));

        row.removeBtn = new JButton("✕");
        row.removeBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        row.removeBtn.setMargin(new Insets(2, 6, 2, 6));
        row.removeBtn.setToolTipText("Șterge această ecuație");
        row.removeBtn.addActionListener(e -> removeEquationRow(row));

        row.panel.add(row.label);
        row.panel.add(row.input);
        row.panel.add(row.removeBtn);

        rows.add(row);
        rowsContainer.add(row.panel);
        refreshRowLabels();

        if (!defaultText.isEmpty()) {
            row.input.requestFocusInWindow();
        }
    }

    private void removeEquationRow(EquationRow row) {
        if (rows.size() <= 1) return; // Păstrăm cel puțin un câmp
        rows.remove(row);
        rowsContainer.remove(row.panel);
        refreshRowLabels();
        updatePlot(false);
    }

    private void refreshRowLabels() {
        for (int i = 0; i < rows.size(); i++) {
            EquationRow r = rows.get(i);
            r.label.setText("Ecuația " + (i + 1) + ": ");
            r.removeBtn.setEnabled(rows.size() > 1);
        }

        // Limităm înălțimea maximă a panoului de sus la 4 rânduri, apoi activăm scroll
        int visibleRows = Math.min(rows.size(), 4);
        int preferredHeight = visibleRows * 38 + 4;
        topScrollPane.setPreferredSize(new Dimension(getWidth(), preferredHeight));

        revalidate();
        repaint();
    }

    private void updatePlot(boolean autoScale) {
        List<EquationItem> validEquations = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            String expr = rows.get(i).input.getText().trim();
            if (expr.isEmpty()) continue;

            try {
                MathParser.evaluate(FunctionEvaluator.normalizeImplicit(expr), 1.0, 1.0);
                validEquations.add(new EquationItem(expr, rows.get(i).color));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Eroare de sintaxă la Ecuația " + (i + 1) + ": \"" + expr + "\"\nVerifică parantezele și operatorii.",
                        "Expresie invalidă",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (validEquations.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Introdu cel puțin o ecuație validă!", "Atenție", JOptionPane.WARNING_MESSAGE);
            return;
        }

        graphPanel.setEquations(validEquations);
        if (autoScale) {
            graphPanel.autoScale();
        } else {
            graphPanel.repaint();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FunctionPlotter().setVisible(true));
    }
}
