package grafice.d2.v2;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;

public class FunctionPlotter extends JFrame {
    private JTextField functionInput;
    private GraphPanel graphPanel;
    private JLabel coordsLabel;

    public FunctionPlotter() {
        setTitle("Grafic Funcție Matematică (Auto-Scalare, Zoom și Coordonate Live)");
        setSize(950, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panoul de control de sus
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        topPanel.add(new JLabel("f(x) = "));

        functionInput = new JTextField("3*x*x - 5*x + 9", 25);
        functionInput.setFont(new Font("SansSerif", Font.PLAIN, 16));
        topPanel.add(functionInput);

        JButton plotButton = new JButton("Desenează & Auto-Scale");
        plotButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        topPanel.add(plotButton);

        JButton resetButton = new JButton("Reset 1:1");
        resetButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        topPanel.add(resetButton);

        add(topPanel, BorderLayout.NORTH);

        // Panoul pentru desenarea graficului
        graphPanel = new GraphPanel();
        add(graphPanel, BorderLayout.CENTER);

        // Bară de status jos (stânga: sfaturi, dreapta: coordonate live)
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel infoLabel = new JLabel("Rotiță mouse: Zoom | Click + Drag: Mută graficul");
        infoLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        bottomPanel.add(infoLabel, BorderLayout.WEST);

        coordsLabel = new JLabel("x = - , f(x) = -");
        coordsLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
        coordsLabel.setForeground(new Color(0, 102, 204));
        bottomPanel.add(coordsLabel, BorderLayout.EAST);

        graphPanel.setCoordsLabel(coordsLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        // Acțiunea la desenare + auto-scalare
        Runnable updateAction = () -> {
            String expr = functionInput.getText().trim();
            if (!expr.isEmpty()) {
                try {
                    MathParser.evaluate(expr, 1.0); // Validare sintaxă
                    graphPanel.setExpression(expr);
                    graphPanel.autoScale();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "Expresie invalidă! Verifică sintaxa.\nExemple: 3*x^2 - 5*x + 9, sin(x), 1/x",
                            "Eroare de sintaxă",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        plotButton.addActionListener(e -> updateAction.run());
        functionInput.addActionListener(e -> updateAction.run());
        resetButton.addActionListener(e -> graphPanel.resetView());

        // Auto-scalare inițială după afișarea ferestrei
        SwingUtilities.invokeLater(() -> {
            graphPanel.setExpression(functionInput.getText());
            graphPanel.autoScale();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FunctionPlotter().setVisible(true));
    }
}

