package grafice.d2.v1;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;

public class FunctionPlotter extends JFrame {
    private JTextField functionInput;
    private GraphPanel graphPanel;

    public FunctionPlotter() {
        setTitle("Grafic Funcție Matematică (Cu Auto-Scalare și Zoom)");
        setSize(900, 650);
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

        // Bară de informații jos
        JLabel infoLabel = new JLabel("  Sfaturi: Folosește rotița mouse-ului pentru Zoom | Click și trage (Drag) pentru a muta graficul");
        infoLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(infoLabel, BorderLayout.SOUTH);

        // Acțiunea la desenare + auto-scalare
        Runnable updateAction = () -> {
            String expr = functionInput.getText().trim();
            if (!expr.isEmpty()) {
                try {
                    MathParser.evaluate(expr, 1.0); // Validare sintaxă
                    graphPanel.setExpression(expr);
                    graphPanel.autoScale(); // Ajustează automat scara pentru noua funcție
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
        SwingUtilities.invokeLater(() -> {
            new FunctionPlotter().setVisible(true);
        });
    }
}

