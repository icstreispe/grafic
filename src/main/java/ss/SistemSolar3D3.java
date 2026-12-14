package ss;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SistemSolar3D3 extends JPanel implements ActionListener {



    private final List<Corp> corpuri = new ArrayList<>();
    private final Timer timer;

    private double zoom = 1.0;
    private double multiplicatorViteza = 1.0;
    private int ultimulMouseX, ultimulMouseY;

    // Matricea de rotatie 3x3 a camerei (acumuleaza rotatiile relative la ecran)
    private double[][] matriceRotatie = {
        {1, 0, 0},
        {0, 1, 0},
        {0, 0, 1}
    };

    public SistemSolar3D3() {
        setBackground(Color.BLACK);
        setFocusable(true);

        // Inclinam usor scena la pornire ca sa se vada perspectiva 3D
        aplicaRotatieInSpateEcran(0, 0.55);

        // 1. Stele pe fundal
        for (int i = 0; i < 350; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.acos(2 * Math.random() - 1);
            double r = 2200 + Math.random() * 800;

            double sx = r * Math.sin(phi) * Math.cos(theta);
            double sy = r * Math.sin(phi) * Math.sin(theta);
            double sz = r * Math.cos(phi);

            int lum = 130 + (int) (Math.random() * 125);
            corpuri.add(new Corp(sx, sy, sz, (Math.random() > 0.85 ? 1.5 : 0.8), new Color(lum, lum, lum)));
        }

        // 2. Soarele si Planetele
        Corp soare = new Corp("Soare", TipCorp.STEA_CENTRALA, 0, 28, 0, Color.YELLOW, null);
        Corp mercur = new Corp("Mercur", TipCorp.PLANETA, 65, 4, 0.047, Color.GRAY, null);
        Corp venus = new Corp("Venus", TipCorp.PLANETA, 95, 7, 0.035, new Color(255, 198, 73), null);
        Corp pamant = new Corp("Pamant", TipCorp.PLANETA, 140, 8, 0.029, new Color(100, 149, 237), null);
        Corp marte = new Corp("Marte", TipCorp.PLANETA, 190, 6, 0.024, new Color(188, 39, 50), null);
        Corp jupiter = new Corp("Jupiter", TipCorp.PLANETA, 265, 18, 0.013, new Color(216, 202, 157), null);
        Corp saturn = new Corp("Saturn", TipCorp.PLANETA, 355, 15, 0.009, new Color(238, 210, 145), null);
        saturn.areInele = true;
        Corp uranus = new Corp("Uranus", TipCorp.PLANETA, 435, 11, 0.006, new Color(173, 216, 230), null);
        Corp neptun = new Corp("Neptun", TipCorp.PLANETA, 500, 11, 0.005, new Color(65, 105, 225), null);

        corpuri.add(soare);
        corpuri.add(mercur);
        corpuri.add(venus);
        corpuri.add(pamant);
        corpuri.add(marte);
        corpuri.add(jupiter);
        corpuri.add(saturn);
        corpuri.add(uranus);
        corpuri.add(neptun);

        // 3. Satelitii naturali
        corpuri.add(new Corp("Luna", TipCorp.SATELIT, 18, 2.5, 0.12, Color.LIGHT_GRAY, pamant));
        corpuri.add(new Corp("Io", TipCorp.SATELIT, 25, 2.2, 0.16, new Color(240, 230, 140), jupiter));
        corpuri.add(new Corp("Europa", TipCorp.SATELIT, 31, 2.0, 0.12, new Color(220, 220, 220), jupiter));
        corpuri.add(new Corp("Ganymede", TipCorp.SATELIT, 38, 3.2, 0.08, new Color(180, 170, 160), jupiter));
        corpuri.add(new Corp("Callisto", TipCorp.SATELIT, 45, 2.8, 0.05, new Color(140, 130, 120), jupiter));
        corpuri.add(new Corp("Titan", TipCorp.SATELIT, 34, 3.0, 0.07, new Color(230, 180, 90), saturn));
        corpuri.add(new Corp("Enceladus", TipCorp.SATELIT, 24, 1.8, 0.13, Color.WHITE, saturn));
        corpuri.add(new Corp("Triton", TipCorp.SATELIT, 24, 2.6, -0.09, new Color(200, 220, 240), neptun));

        // Control mouse (rotire libera 360 pe orice axa, mereu raportata la ecran)
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                ultimulMouseX = e.getX();
                ultimulMouseY = e.getY();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {

//                double unghiY = (e.getX() - ultimulMouseX) * 0.01;
//                double unghiX = (e.getY() - ultimulMouseY) * 0.01;
//                aplicaRotatieInSpateEcran(unghiY, unghiX);
                int dx = e.getX() - ultimulMouseX;
                int dy = e.getY() - ultimulMouseY;
                aplicaRotatieTrackball(dx, dy);


                ultimulMouseX = e.getX();
                ultimulMouseY = e.getY();
                repaint();
            }
        });

        addMouseWheelListener(e -> {
            zoom = (e.getWheelRotation() < 0) ? zoom * 1.1 : zoom / 1.1;
            zoom = Math.max(0.2, Math.min(zoom, 8.0));
            repaint();
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_PAGE_UP) {
                    multiplicatorViteza = Math.min(10.0, multiplicatorViteza + 0.25);
                } else if (e.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
                    multiplicatorViteza = Math.max(0.0, multiplicatorViteza - 0.25);
                } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    multiplicatorViteza = (multiplicatorViteza == 0) ? 1.0 : 0.0;
                }
                repaint();
            }
        });

        timer = new Timer(16, this);
        timer.start();
    }

    // Inmulteste noua rotatie (in spatiul ecranului) cu matricea curenta a scenei
    private void aplicaRotatieInSpateEcran(double unghiY, double unghiX) {
        double cosY = Math.cos(unghiY), sinY = Math.sin(unghiY);
        double cosX = Math.cos(unghiX), sinX = Math.sin(unghiX);

        // Matrice rotatie stanga-dreapta (axa Y a ecranului)
        double[][] rotY = {
            {cosY, 0, -sinY},
            {0, 1, 0},
            {sinY, 0, cosY}
        };

        // Matrice rotatie sus-jos (axa X a ecranului)
        double[][] rotX = {
            {1, 0, 0},
            {0, cosX, -sinX},
            {0, sinX, cosX}
        };

        matriceRotatie = inmultesteMatrici(rotX, inmultesteMatrici(rotY, matriceRotatie));
    }

    // Rotatie 3D naturala (Trackball): trage punctul de sub cursor exact in directia mouse-ului
    private void aplicaRotatieTrackball(double dx, double dy) {
        double lungime = Math.hypot(dx, dy);
        if (lungime < 0.001) return;

        // Axa de rotatie in spatiul ecranului este perpendiculara pe miscarea mouse-ului
        // Nota: in Swing, Y creste in jos, iar in camera noastra Z creste spre interiorul ecranului
        double ax = dy / lungime;
        double ay = -dx / lungime;
        double az = 0.0;

        double unghi = lungime * 0.008;
        double c = Math.cos(unghi);
        double s = Math.sin(unghi);
        double t = 1.0 - c;

        // Matricea de rotatie in jurul axei arbitrare (ax, ay, az)
        double[][] rot = {
                {t * ax * ax + c,      t * ax * ay - s * az, t * ax * az + s * ay},
                {t * ax * ay + s * az, t * ay * ay + c,      t * ay * az - s * ax},
                {t * ax * az - s * ay, t * ay * az + s * ax, t * az * az + c}
        };

        matriceRotatie = inmultesteMatrici(rot, matriceRotatie);
    }

    private double[][] inmultesteMatrici(double[][] A, double[][] B) {
        double[][] R = new double[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                R[i][j] = A[i][0] * B[0][j] + A[i][1] * B[1][j] + A[i][2] * B[2][j];
            }
        }
        return R;
    }

    private double[] roteste3D(double x, double y, double z) {
        double rx = matriceRotatie[0][0] * x + matriceRotatie[0][1] * y + matriceRotatie[0][2] * z;
        double ry = matriceRotatie[1][0] * x + matriceRotatie[1][1] * y + matriceRotatie[1][2] * z;
        double rz = matriceRotatie[2][0] * x + matriceRotatie[2][1] * y + matriceRotatie[2][2] * z;
        return new double[]{rx, ry, rz};
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;
        double distantaCamera = 950.0;

        // 1. Actualizam pozitiile locale ale planetelor si satelitilor
        for (Corp c : corpuri) {
            if (c.tip == TipCorp.PLANETA) {
                c.localX = c.distanta * Math.cos(c.unghi);
                c.localY = 0;
                c.localZ = c.distanta * Math.sin(c.unghi);
            }
        }
        for (Corp c : corpuri) {
            if (c.tip == TipCorp.SATELIT && c.parinte != null) {
                c.localX = c.parinte.localX + c.distanta * Math.cos(c.unghi);
                c.localY = c.parinte.localY;
                c.localZ = c.parinte.localZ + c.distanta * Math.sin(c.unghi);
            }
        }

        // 2. Desenam orbitele
        for (Corp c : corpuri) {
            if (c.tip != TipCorp.PLANETA && c.tip != TipCorp.SATELIT) continue;
            if (c.tip == TipCorp.SATELIT && zoom < 1.3) continue;

            g2d.setColor(c.tip == TipCorp.PLANETA ? new Color(45, 45, 45) : new Color(65, 65, 80));
            int segmente = (c.tip == TipCorp.PLANETA) ? 72 : 36;
            int[] punctX = new int[segmente];
            int[] punctY = new int[segmente];

            double cx = (c.parinte != null) ? c.parinte.localX : 0;
            double cz = (c.parinte != null) ? c.parinte.localZ : 0;

            for (int i = 0; i < segmente; i++) {
                double t = (2 * Math.PI * i) / segmente;
                double[] rot = roteste3D(cx + c.distanta * Math.cos(t), 0, cz + c.distanta * Math.sin(t));
                double scala = (distantaCamera / (distantaCamera + rot[2])) * zoom;
                punctX[i] = centruX + (int) (rot[0] * scala);
                punctY[i] = centruY + (int) (rot[1] * scala);
            }
            g2d.drawPolygon(punctX, punctY, segmente);
        }
// 3. Rotim toate corpurile si le sortam dupa adancime
        for (Corp c : corpuri) {
            double[] rot = roteste3D(c.localX, c.localY, c.localZ);
            c.x = rot[0];
            c.y = rot[1];
            c.z = rot[2];
        }
        List<Corp> ordineDesenare = new ArrayList<>(corpuri);
        ordineDesenare.sort(Comparator.comparingDouble((Corp c) -> c.z).reversed());

// 4. Desenam fiecare corp
        for (Corp c : ordineDesenare) {
            if (distantaCamera + c.z <= 50) continue;
            double factorZoom = (c.tip == TipCorp.STEA_FUNDAL) ? 1.0 : zoom;
            double scala = (distantaCamera / (distantaCamera + c.z)) * factorZoom;
            int ecranX = centruX + (int) (c.x * scala);
            int ecranY = centruY + (int) (c.y * scala);
            int razaEcran = Math.max(1, (int) (c.raza * scala));
            g2d.setColor(c.culoare);
            g2d.fillOval(ecranX - razaEcran, ecranY - razaEcran, razaEcran * 2, razaEcran * 2);
            if (c.areInele) {
                g2d.setColor(new Color(200, 180, 130, 180));
                int latimeInel = (int) ((c.raza + 7) * scala);
                int inaltimeInel = Math.max(2, (int) (c.raza * 0.45 * scala));
                g2d.drawOval(ecranX - latimeInel, ecranY - inaltimeInel, latimeInel * 2, inaltimeInel * 2);
            }
            boolean arataNume = (c.tip == TipCorp.PLANETA) || (c.tip == TipCorp.SATELIT && zoom >= 1.4);
            if (arataNume && c.nume != null) {
                g2d.setColor(c.tip == TipCorp.PLANETA ? Color.WHITE : Color.LIGHT_GRAY);
                int marimeFont = (c.tip == TipCorp.PLANETA) ? 11 : 9;
                g2d.setFont(new Font("SansSerif", Font.PLAIN, Math.max(9, (int) (marimeFont * Math.sqrt(zoom)))));
                g2d.drawString(c.nume, ecranX - razaEcran, ecranY - razaEcran - 4);
            }
        }
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString(String.format("Viteza: %.2fx (PageUp / PageDown | Space: Pauza)", multiplicatorViteza), 15, 25);
        g2d.drawString(String.format("Zoom: %.1fx (Rotita) | Rotire: Click stanga + Drag", zoom), 15, 45);
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        if (multiplicatorViteza > 0) {
            for (Corp c : corpuri) {
                if (c.tip == TipCorp.PLANETA || c.tip == TipCorp.SATELIT) {
                    c.unghi += c.vitezaUnghiulara * multiplicatorViteza;
                }
            }
            repaint();
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fereastra = new JFrame("Simulare Sistem Solar 3D - Java");
            fereastra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fereastra.setSize(1100, 850);
            fereastra.setLocationRelativeTo(null);
            fereastra.add(new SistemSolar3D3());
            fereastra.setVisible(true);
        });
    }
}