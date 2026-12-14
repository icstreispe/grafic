package ss;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SistemSolar extends JPanel implements ActionListener {



    private final Planeta[] planete;
    private final Timer timer;

    public SistemSolar() {
        setBackground(Color.BLACK);

        // Initializam cele 8 planete (distanta, raza, viteza, culoare)
        planete = new Planeta[]{
            new Planeta("Mercur", 60, 4, 0.047, Color.GRAY),
            new Planeta("Venus", 90, 7, 0.035, new Color(255, 198, 73)),
            new Planeta("Pamant", 130, 8, 0.029, new Color(100, 149, 237)),
            new Planeta("Marte", 170, 6, 0.024, new Color(188, 39, 50)),
            new Planeta("Jupiter", 230, 18, 0.013, new Color(216, 202, 157)),
            new Planeta("Saturn", 295, 15, 0.009, new Color(238, 210, 145)),
            new Planeta("Uranus", 350, 11, 0.006, new Color(173, 216, 230)),
            new Planeta("Neptun", 400, 11, 0.005, new Color(65, 105, 225))
        };

        // Timer-ul actualizeaza ecranul la fiecare 16 ms (~60 FPS)
        timer = new Timer(16, this);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Activam antialiasing pentru margini fine
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;

        // 1. Desenam Soarele in centru
        int razaSoare = 30;
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(centruX - razaSoare, centruY - razaSoare, razaSoare * 2, razaSoare * 2);

        // 2. Desenam orbitele si planetele
        for (Planeta p : planete) {
            // Desenam linia orbitei
            g2d.setColor(new Color(50, 50, 50));
            g2d.drawOval(centruX - p.getDistanta(), centruY - p.getDistanta(), p.getDistanta() * 2, p.getDistanta() * 2);

            // Calculam coordonatele (x, y) pe cerc
            int x = centruX + (int) (p.distanta * Math.cos(p.unghi));
            int y = centruY + (int) (p.distanta * Math.sin(p.unghi));

            // Desenam planeta
            g2d.setColor(p.culoare);
            g2d.fillOval(x - p.getRaza(), y - p.getRaza(), p.getRaza() * 2, p.getRaza() * 2);

            // Desenam inelul lui Saturn
            if (p.nume.equals("Saturn")) {
                g2d.setColor(new Color(200, 180, 130, 180));
                g2d.drawOval(x - p.getRaza() - 6, y - p.getRaza() / 2, (p.getRaza() + 6) * 2, p.getRaza());
            }

            // Afisam numele planetei
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2d.drawString(p.nume, x - p.getRaza(), y - p.getRaza() - 5);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Actualizam unghiul fiecarei planete la fiecare cadru
        for (Planeta p : planete) {
            p.unghi += p.vitezaUnghiulara;
        }
        repaint(); // Redeseneaza fereastra
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fereastra = new JFrame("Simulare Sistem Solar - Java");
            fereastra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fereastra.setSize(900, 900);
            fereastra.setLocationRelativeTo(null); // Centreaza fereastra pe ecran
            fereastra.add(new SistemSolar());
            fereastra.setVisible(true);
        });
    }
}
