package ss;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SistemSolar3D6 extends JPanel implements ActionListener {

    private final List<Corp> corpuri = new ArrayList<>();
    private final Timer timer;

    private double zoom = 1.0;
    private double unghiPlanX = 0.55;
    private double unghiPlanZ = 0.0;
    private double multiplicatorViteza = 1.0;
    private int ultimulMouseX, ultimulMouseY;
    private boolean aFostDrag = false;

    private Corp corpUrmarit; // Corpul pe care este centrata camera

    public SistemSolar3D6() {
        setBackground(Color.BLACK);
        setFocusable(true);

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

        // Implicit urmarim Soarele
        corpUrmarit = soare;

        // 3. Satelitii naturali
        corpuri.add(new Corp("Luna", TipCorp.SATELIT, 18, 2.5, 0.12, Color.LIGHT_GRAY, pamant));
        corpuri.add(new Corp("Io", TipCorp.SATELIT, 25, 2.2, 0.16, new Color(240, 230, 140), jupiter));
        corpuri.add(new Corp("Europa", TipCorp.SATELIT, 31, 2.0, 0.12, new Color(220, 220, 220), jupiter));
        corpuri.add(new Corp("Ganymede", TipCorp.SATELIT, 38, 3.2, 0.08, new Color(180, 170, 160), jupiter));
        corpuri.add(new Corp("Callisto", TipCorp.SATELIT, 45, 2.8, 0.05, new Color(140, 130, 120), jupiter));
        corpuri.add(new Corp("Titan", TipCorp.SATELIT, 34, 3.0, 0.07, new Color(230, 180, 90), saturn));
        corpuri.add(new Corp("Enceladus", TipCorp.SATELIT, 24, 1.8, 0.13, Color.WHITE, saturn));
        corpuri.add(new Corp("Triton", TipCorp.SATELIT, 24, 2.6, -0.09, new Color(200, 220, 240), neptun));

        // Mouse: distingem intre Drag (rotire) si Click simplu (selectie planeta)
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                ultimulMouseX = e.getX();
                ultimulMouseY = e.getY();
                aFostDrag = false;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!aFostDrag) {
                    selecteazaCorpLaClick(e.getX(), e.getY(), soare);
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - ultimulMouseX;
                int dy = e.getY() - ultimulMouseY;

                if (Math.abs(dx) > 2 || Math.abs(dy) > 2) {
                    aFostDrag = true;
                }

                double directie = (Math.cos(unghiPlanX) >= 0) ? 1.0 : -1.0;
                unghiPlanZ += dx * 0.01 * directie;
                unghiPlanX += dy * 0.01;

                ultimulMouseX = e.getX();
                ultimulMouseY = e.getY();
                repaint();
            }
        });

        addMouseWheelListener(e -> {
            zoom = (e.getWheelRotation() < 0) ? zoom * 1.15 : zoom / 1.15;
            zoom = Math.max(0.2, Math.min(zoom, 15.0)); // Am marit zoom-ul maxim pana la 15x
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
                } else if (e.getKeyCode() == KeyEvent.VK_R) {
                    // Reset camera pe Soare
                    corpUrmarit = soare;
                    zoom = 1.0;
                }
                repaint();
            }
        });

        timer = new Timer(16, this);
        timer.start();
    }

    // Verifica daca am dat click pe vreun corp ceresc
    private void selecteazaCorpLaClick(int mx, int my, Corp implicit) {
        Corp gasit = null;
        double ceaMaiMicaAdancime = Double.MAX_VALUE;

        for (Corp c : corpuri) {
            if (c.tip == TipCorp.STEA_FUNDAL) continue;

            // Raza de click putin mai generoasa (minim 12 pixeli) ca sa prinzi usor si planetele mici
            int razaClick = Math.max(12, c.razaEcran + 5);
            double dist = Math.hypot(mx - c.ecranX, my - c.ecranY);

            if (dist <= razaClick && c.z < ceaMaiMicaAdancime) {
                ceaMaiMicaAdancime = c.z;
                gasit = c;
            }
        }

        if (gasit != null) {
            corpUrmarit = gasit;
            // Daca dam click pe o planeta/satelit si zoom-ul e mic, apropiem automat putin camera
            if (gasit.tip == TipCorp.PLANETA && zoom < 2.5) {
                zoom = 3.0;
            } else if (gasit.tip == TipCorp.SATELIT && zoom < 5.0) {
                zoom = 6.0;
            }
        } else {
            // Click in spatiul gol readuce camera pe Soare
            corpUrmarit = implicit;
        }
        repaint();
    }

    private double[] roteste3D(double x, double y, double z) {
        double x1 = x * Math.cos(unghiPlanZ) - y * Math.sin(unghiPlanZ);
        double y1 = x * Math.sin(unghiPlanZ) + y * Math.cos(unghiPlanZ);

        double y2 = y1 * Math.cos(unghiPlanX) - z * Math.sin(unghiPlanX);
        double z2 = y1 * Math.sin(unghiPlanX) + z * Math.cos(unghiPlanX);

        return new double[]{x1, y2, z2};
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;
        double distantaCamera = 950.0;

        // 1. Calculam pozitiile locale ale planetelor si satelitilor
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

        // Offset-ul camerei este pozitia corpului urmarit (0,0,0 daca urmarim Soarele)
        double camX = (corpUrmarit != null) ? corpUrmarit.localX : 0;
        double camY = (corpUrmarit != null) ? corpUrmarit.localY : 0;
        double camZ = (corpUrmarit != null) ? corpUrmarit.localZ : 0;
// 2. Desenam orbitele (translate cu -camX, -camY, -camZ)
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
                double ox = (cx + c.distanta * Math.cos(t)) - camX;
                double oy = -camY;
                double oz = (cz + c.distanta * Math.sin(t)) - camZ;
                double[] rot = roteste3D(ox, oy, oz);
                double scala = (distantaCamera / (distantaCamera + rot[2])) * zoom;
                punctX[i] = centruX + (int) (rot[0] * scala);
                punctY[i] = centruY + (int) (rot[1] * scala);
            }
            g2d.drawPolygon(punctX, punctY, segmente);
        }
// 3. Rotim toate corpurile (stelele nu se translateaza cu planeta ca sa ramana la infinit)
        for (Corp c : corpuri) {
            double relX = (c.tip == TipCorp.STEA_FUNDAL) ? c.localX : c.localX - camX;
            double relY = (c.tip == TipCorp.STEA_FUNDAL) ? c.localY : c.localY - camY;
            double relZ = (c.tip == TipCorp.STEA_FUNDAL) ? c.localZ : c.localZ - camZ;
            double[] rot = roteste3D(relX, relY, relZ);
            c.x = rot[0];
            c.y = rot[1];
            c.z = rot[2];
        }
        List<Corp> ordineDesenare = new ArrayList<>(corpuri);
        ordineDesenare.sort(Comparator.comparingDouble((Corp c) -> c.z).reversed());
// 4. Desenam corpurile
        for (Corp c : ordineDesenare) {
            if (distantaCamera + c.z <= 50) continue;
            double factorZoom = (c.tip == TipCorp.STEA_FUNDAL) ? 1.0 : zoom;
            double scala = (distantaCamera / (distantaCamera + c.z)) * factorZoom;
            c.ecranX = centruX + (int) (c.x * scala);
            c.ecranY = centruY + (int) (c.y * scala);
            c.razaEcran = Math.max(1, (int) (c.raza * scala));
            g2d.setColor(c.culoare);
            g2d.fillOval(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran, c.razaEcran * 2, c.razaEcran * 2);
// Contur discret pe corpul urmarit
            if (c == corpUrmarit && c.tip != TipCorp.STEA_CENTRALA) {
                g2d.setColor(new Color(0, 255, 180, 140));
                g2d.drawOval(c.ecranX - c.razaEcran - 4, c.ecranY - c.razaEcran - 4, (c.razaEcran + 4) * 2, (c.razaEcran + 4) * 2);
            }
            if (c.areInele) {
                g2d.setColor(new Color(200, 180, 130, 180));
                int latimeInel = (int) ((c.raza + 7) * scala);
                int inaltimeInel = Math.max(2, (int) (c.raza * 0.45 * scala));
                g2d.drawOval(c.ecranX - latimeInel, c.ecranY - inaltimeInel, latimeInel * 2, inaltimeInel * 2);
            }
            boolean arataNume = (c.tip == TipCorp.PLANETA) || (c.tip == TipCorp.SATELIT && zoom >= 1.4);
            if (arataNume && c.nume != null) {
                g2d.setColor(c == corpUrmarit ? new Color(0, 255, 180) : (c.tip == TipCorp.PLANETA ? Color.WHITE : Color.LIGHT_GRAY));
                int marimeFont = (c.tip == TipCorp.PLANETA) ? 11 : 9;
                g2d.setFont(new Font("SansSerif", Font.PLAIN, Math.max(9, (int) (marimeFont * Math.sqrt(zoom)))));
                g2d.drawString(c.nume, c.ecranX - c.razaEcran, c.ecranY - c.razaEcran - 4);
            }
        }
// Panou informatii
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String numeTinta = (corpUrmarit != null) ? corpUrmarit.nume : "Soare";
        g2d.drawString(String.format("Camera: %s (Click pe planeta pt focus | R / Click gol: Reset)", numeTinta), 15, 25);
        g2d.drawString(String.format("Viteza: %.2fx (PageUp / PageDown | Space: Pauza) | Zoom: %.1fx", multiplicatorViteza, zoom), 15, 45);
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
            fereastra.add(new SistemSolar3D6());
            fereastra.setVisible(true);
        });
    }
}