package ss;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SistemSolar3D0 extends JPanel implements ActionListener {


    private final List<Planeta> corpuri = new ArrayList<>();
    private final Timer timer;

    private double zoom = 1.0;
    private double unghiRotatieX = 0.5;
    private double unghiRotatieY = 0.0;
    private int ultimulMouseX, ultimulMouseY;

    public SistemSolar3D0() {
        setBackground(Color.BLACK);

        // Adaugam Soarele in aceeasi lista (distanta 0, viteza 0)
        corpuri.add(new Planeta("Soare", 0, 30, 0, Color.YELLOW));

        // Adaugam cele 8 planete
        corpuri.add(new Planeta("Mercur", 65, 4, 0.047, Color.GRAY));
        corpuri.add(new Planeta("Venus", 95, 7, 0.035, new Color(255, 198, 73)));
        corpuri.add(new Planeta("Pamant", 135, 8, 0.029, new Color(100, 149, 237)));
        corpuri.add(new Planeta("Marte", 175, 6, 0.024, new Color(188, 39, 50)));
        corpuri.add(new Planeta("Jupiter", 235, 18, 0.013, new Color(216, 202, 157)));
        corpuri.add(new Planeta("Saturn", 300, 15, 0.009, new Color(238, 210, 145)));
        corpuri.add(new Planeta("Uranus", 355, 11, 0.006, new Color(173, 216, 230)));
        corpuri.add(new Planeta("Neptun", 405, 11, 0.005, new Color(65, 105, 225)));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                ultimulMouseX = e.getX();
                ultimulMouseY = e.getY();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                unghiRotatieY += (e.getX() - ultimulMouseX) * 0.01;
                unghiRotatieX += (e.getY() - ultimulMouseY) * 0.01;
                ultimulMouseX = e.getX();
                ultimulMouseY = e.getY();
                repaint();
            }
        });

        addMouseWheelListener(e -> {
            zoom = (e.getWheelRotation() < 0) ? zoom * 1.1 : zoom / 1.1;
            zoom = Math.max(0.2, Math.min(zoom, 5.0));
            repaint();
        });

        timer = new Timer(16, this);
        timer.start();
    }

    private double[] roteste3D(double x, double y, double z) {
        double x1 = x * Math.cos(unghiRotatieY) - z * Math.sin(unghiRotatieY);
        double z1 = x * Math.sin(unghiRotatieY) + z * Math.cos(unghiRotatieY);
        double y2 = y * Math.cos(unghiRotatieX) - z1 * Math.sin(unghiRotatieX);
        double z2 = y * Math.sin(unghiRotatieX) + z1 * Math.cos(unghiRotatieX);
        return new double[]{x1, y2, z2};
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;
        double distantaCamera = 900.0;

        // 1. Desenam orbitele (doar pentru corpurile care au distanta > 0)
        g2d.setColor(new Color(45, 45, 45));
        for (Planeta p : corpuri) {
            if (p.distanta == 0) continue;

            int segmente = 72;
            int[] punctX = new int[segmente];
            int[] punctY = new int[segmente];

            for (int i = 0; i < segmente; i++) {
                double t = (2 * Math.PI * i) / segmente;
                double[] rot = roteste3D(p.distanta * Math.cos(t), 0, p.distanta * Math.sin(t));
                double scala = (distantaCamera / (distantaCamera + rot[2])) * zoom;
                punctX[i] = centruX + (int) (rot[0] * scala);
                punctY[i] = centruY + (int) (rot[1] * scala);
            }
            g2d.drawPolygon(punctX, punctY, segmente);
        }

        // 2. Actualizam coordonatele 3D direct pe fiecare obiect Planeta
        for (Planeta p : corpuri) {
            double px = p.distanta * Math.cos(p.unghi);
            double pz = p.distanta * Math.sin(p.unghi);
            double[] rot = roteste3D(px, 0, pz);
            p.x = rot[0];
            p.y = rot[1];
            p.z = rot[2];
        }

        // Sortam direct lista de planete dupa adancimea Z
        List<Planeta> ordineDesenare = new ArrayList<>(corpuri);
        ordineDesenare.sort(Comparator.comparingDouble((Planeta p) -> p.z).reversed());

        // 3. Desenam totul
        for (Planeta p : ordineDesenare) {
            if (distantaCamera + p.z <= 50) continue;

            double scala = (distantaCamera / (distantaCamera + p.z)) * zoom;
            int ecranX = centruX + (int) (p.x * scala);
            int ecranY = centruY + (int) (p.y * scala);
            int razaEcran = Math.max(2, (int) (p.raza * scala));

            g2d.setColor(p.culoare);
            g2d.fillOval(ecranX - razaEcran, ecranY - razaEcran, razaEcran * 2, razaEcran * 2);

            if (p.nume.equals("Saturn")) {
                g2d.setColor(new Color(200, 180, 130, 180));
                int latimeInel = (int) ((p.raza + 7) * scala);
                int inaltimeInel = Math.max(2, (int) (p.raza * 0.45 * scala));
                g2d.drawOval(ecranX - latimeInel, ecranY - inaltimeInel, latimeInel * 2, inaltimeInel * 2);
            }

            if (!p.nume.equals("Soare")) {
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("SansSerif", Font.PLAIN, Math.max(9, (int) (11 * Math.sqrt(zoom)))));
                g2d.drawString(p.nume, ecranX - razaEcran, ecranY - razaEcran - 4);
            }
        }

        g2d.setColor(Color.LIGHT_GRAY);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString("Click stanga + Drag: Rotire 3D | Rotita mouse: Zoom", 15, 25);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        for (Planeta p : corpuri) {
            p.unghi += p.vitezaUnghiulara;
        }
        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fereastra = new JFrame("Simulare Sistem Solar 3D - Java");
            fereastra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fereastra.setSize(1000, 800);
            fereastra.setLocationRelativeTo(null);
            fereastra.add(new SistemSolar3D0());
            fereastra.setVisible(true);
        });
    }
}
