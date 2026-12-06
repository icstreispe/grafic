package grafice.d2.v4;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;

public class FunctionPlotter extends JFrame {
    private JTextField fInput;
    private JTextField gInput;
    private GraphPanel graphPanel;
    private JLabel coordsLabel;

    public FunctionPlotter() {
        setTitle("Grafic Funcții Matematice (f(x) și g(x))");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panoul de control de sus
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JLabel fLabel = new JLabel("f(x) = ");
        fLabel.setForeground(new Color(0, 102, 204));
        fLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        topPanel.add(fLabel);

        fInput = new JTextField("x^2 - 4", 16);
        fInput.setFont(new Font("SansSerif", Font.PLAIN, 15));
        topPanel.add(fInput);

        JLabel gLabel = new JLabel("g(x) = ");
        gLabel.setForeground(new Color(22, 163, 74));
        gLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        topPanel.add(gLabel);

        gInput = new JTextField("2*x + 1", 16);
        gInput.setFont(new Font("SansSerif", Font.PLAIN, 15));
        topPanel.add(gInput);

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

        // Bară de status jos
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel infoLabel = new JLabel("Rotiță mouse: Zoom | Click + Drag: Mută | Lasă g(x) gol pentru o singură funcție");
        infoLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        bottomPanel.add(infoLabel, BorderLayout.WEST);

        coordsLabel = new JLabel("x = - | f(x) = - | g(x) = -");
        coordsLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
        bottomPanel.add(coordsLabel, BorderLayout.EAST);

        graphPanel.setCoordsLabel(coordsLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        // Acțiunea la desenare + auto-scalare
        Runnable updateAction = () -> {
            String exprF = fInput.getText().trim();
            String exprG = gInput.getText().trim();

            if (exprF.isEmpty() && exprG.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Introdu cel puțin o funcție!", "Atenție", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                if (!exprF.isEmpty()) MathParser.evaluate(exprF, 1.0);
                if (!exprG.isEmpty()) MathParser.evaluate(exprG, 1.0);

                graphPanel.setExpressions(exprF, exprG);
                graphPanel.autoScale();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Expresie invalidă! Verifică sintaxa în f(x) sau g(x).\nExemple: x^2 - 4, sin(x), 2*x + 1",
                        "Eroare de sintaxă",
                        JOptionPane.ERROR_MESSAGE);
            }
        };

        plotButton.addActionListener(e -> updateAction.run());
        fInput.addActionListener(e -> updateAction.run());
        gInput.addActionListener(e -> updateAction.run());
        resetButton.addActionListener(e -> graphPanel.resetView());

        // Auto-scalare inițială după afișarea ferestrei
        SwingUtilities.invokeLater(() -> {
            graphPanel.setExpressions(fInput.getText(), gInput.getText());
            graphPanel.autoScale();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FunctionPlotter().setVisible(true));
    }
}

