package grafice.d2.v5;

import com.formdev.flatlaf.FlatLightLaf;
import lombok.SneakyThrows;

import javax.swing.*;
import java.awt.*;

public class Main {
    @SneakyThrows
    public static void main(String[] args) {
//        UIManager.setLookAndFeel(new FlatLightLaf());

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Plotter Funcții Matematice");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1050, 720);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout());

            GraphPanel graphPanel = new GraphPanel();
            JLabel coordsLabel = new JLabel("x = -");
            coordsLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            coordsLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
            graphPanel.setCoordsLabel(coordsLabel);

            // Panoul de sus cu controale pentru adăugarea funcțiilor
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
            JTextField nameField = new JTextField("f", 3);
            JTextField exprField = new JTextField("x^2", 18);
            JButton addBtn = new JButton("<html><b><font color='blue'>Adaugă</font> funcție</b></html>");
            JButton clearBtn = new JButton("Șterge tot");
            JButton autoScaleBtn = new JButton("Auto-Scale");
            JButton resetBtn = new JButton("Reset View");

            topPanel.add(new JLabel("Nume:"));
            topPanel.add(nameField);
            topPanel.add(new JLabel("Expresie:"));
            topPanel.add(exprField);
            topPanel.add(addBtn);
            topPanel.add(clearBtn);
            topPanel.add(autoScaleBtn);
            topPanel.add(resetBtn);

            // Adăugăm implicit funcțiile din exemplul tău
            graphPanel.addFunction("f", "x^2");
            graphPanel.addFunction("g", "1.2^x");
            nameField.setText("h");
            exprField.setText("");

            // Acțiuni butoane
            addBtn.addActionListener(e -> {
                String name = nameField.getText().trim();
                String expr = exprField.getText().trim();
                if (!expr.isEmpty()) {
                    if (name.isEmpty()) name = "fn";
                    graphPanel.addFunction(name, expr);
                    // Sugerăm următoarea literă pentru nume
                    char nextChar = (char) (name.charAt(0) + 1);
                    nameField.setText(String.valueOf(nextChar));
                    exprField.setText("");
                }
            });

            // Permite adăugarea și la apăsarea tastei Enter în câmpul de expresie
            exprField.addActionListener(e -> addBtn.doClick());

            clearBtn.addActionListener(e -> {
                graphPanel.setFunctions(null);
                nameField.setText("f");
            });

            autoScaleBtn.addActionListener(e -> graphPanel.autoScale());
            resetBtn.addActionListener(e -> graphPanel.resetView());

            frame.add(topPanel, BorderLayout.NORTH);
            frame.add(graphPanel, BorderLayout.CENTER);
            frame.add(coordsLabel, BorderLayout.SOUTH);

            frame.setVisible(true);
        });
    }
}
