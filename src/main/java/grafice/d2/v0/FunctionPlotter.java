package grafice.d2.v0;

import grafice.d2.MathParser;

import javax.swing.*;
import java.awt.*;

public class FunctionPlotter extends JFrame {
    private JTextField functionInput;
    private GraphPanel graphPanel;

    public FunctionPlotter() {
        setTitle("Grafic Funcție Matematică");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panoul de control de sus
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        topPanel.add(new JLabel("f(x) = "));

        functionInput = new JTextField("sin(x) * x", 25);
        functionInput.setFont(new Font("SansSerif", Font.PLAIN, 16));
        topPanel.add(functionInput);

        JButton plotButton = new JButton("Desenează Graficul");
        plotButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        topPanel.add(plotButton);

        add(topPanel, BorderLayout.NORTH);

        // Panoul pentru desenarea graficului
        graphPanel = new GraphPanel();
        graphPanel.setExpression(functionInput.getText());
        add(graphPanel, BorderLayout.CENTER);

        // Acțiunea la apăsarea butonului sau a tastei Enter
        Runnable updateAction = () -> {
            String expr = functionInput.getText().trim();
            if (!expr.isEmpty()) {
                try {
                    // Testăm expresia înainte de a o desena
                    MathParser.evaluate(expr, 1.0); // Validare sintaxă
                    graphPanel.setExpression(expr);
                    graphPanel.repaint();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "Expresie invalidă! Verifică sintaxa.\nExemple: x^2 - 4, sin(x), cos(x) + 2*x",
                            "Eroare de sintaxă",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        plotButton.addActionListener(e -> updateAction.run());
        functionInput.addActionListener(e -> updateAction.run());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FunctionPlotter().setVisible(true);
        });
    }
}

