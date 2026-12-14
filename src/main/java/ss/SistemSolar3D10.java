package ss;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SistemSolar3D10 extends JPanel implements ActionListener {

//    private static class Corp {
//        String nume;
//        TipCorp tip;
//        double semiaxaMare;
//        double excentricitate;
//        double raza;
//        double vitezaMedie;
//        double unghi;
//        double inclinatieRad;
//        double nodAscendentRad;
//        double argumentPeriheliuRad;
//        Color culoare;
//        Corp parinte;
//        boolean areInele;
//
//        double localX, localY, localZ;
//        double x, y, z;
//        int ecranX, ecranY, razaEcran;
//
//        Corp(String nume, TipCorp tip, double semiaxaMare, double excentricitate, double raza,
//             double vitezaMedie, double inclinatieGrade, Color culoare, Corp parinte) {
//            this.nume = nume;
//            this.tip = tip;
//            this.semiaxaMare = semiaxaMare;
//            this.excentricitate = excentricitate;
//            this.raza = raza;
//            this.vitezaMedie = vitezaMedie;
//            this.inclinatieRad = Math.toRadians(inclinatieGrade);
//            this.nodAscendentRad = Math.random() * 2 * Math.PI;
//            this.argumentPeriheliuRad = Math.random() * 2 * Math.PI;
//            this.culoare = culoare;
//            this.parinte = parinte;
//            this.unghi = Math.random() * 2 * Math.PI;
//        }
//
//        Corp(double x, double y, double z, double raza, Color culoare) {
//            this.tip = TipCorp.STEA_FUNDAL;
//            this.localX = x;
//            this.localY = y;
//            this.localZ = z;
//            this.raza = raza;
//            this.culoare = culoare;
//        }
//    }

    private static final double DISTANTA_CAMERA = 950.0;

    private final List<Corp> corpuri = new ArrayList<>();
    private final Timer timer;

    private double zoom = 1.0;
    private double unghiPlanX = 0.45;
    private double unghiPlanZ = 0.0;
    private double multiplicatorViteza = 1.0;
    private int ultimulMouseX, ultimulMouseY;
    private boolean aFostDrag = false;

    private Corp corpUrmarit;

    public SistemSolar3D10() {
        setBackground(Color.BLACK);
        setFocusable(true);

        initializeazaUnivers();
        configureazaControale();

        timer = new Timer(16, this);
        timer.start();
    }

    // --- 1. INITIALIZARE DATE ---

    private void initializeazaUnivers() {
        genereazaSteleFundal(350);

        Corp soare = new Corp("Soare", TipCorp.STEA_CENTRALA, 0, 0, 28, 0, 0, Color.YELLOW, null);
        Corp mercur = new Corp("Mercur", TipCorp.PLANETA, 65, 0.206, 4, 0.047, 7.0, Color.GRAY, null);
        Corp venus = new Corp("Venus", TipCorp.PLANETA, 95, 0.007, 7, 0.035, 3.4, new Color(255, 198, 73), null);
        Corp pamant = new Corp("Pamant", TipCorp.PLANETA, 140, 0.017, 8, 0.029, 0.0, new Color(100, 149, 237), null);
        Corp marte = new Corp("Marte", TipCorp.PLANETA, 190, 0.093, 6, 0.024, 1.85, new Color(188, 39, 50), null);
        Corp ceres = new Corp("Ceres", TipCorp.PLANETA, 226, 0.076, 2.5, 0.018, 10.6, new Color(165, 160, 155), null);
        Corp jupiter = new Corp("Jupiter", TipCorp.PLANETA, 275, 0.049, 18, 0.013, 1.3, new Color(216, 202, 157), null);
        Corp saturn = new Corp("Saturn", TipCorp.PLANETA, 360, 0.056, 15, 0.009, 2.48, new Color(238, 210, 145), null);
        saturn.areInele = true;
        Corp uranus = new Corp("Uranus", TipCorp.PLANETA, 440, 0.046, 11, 0.006, 0.77, new Color(173, 216, 230), null);
        Corp neptun = new Corp("Neptun", TipCorp.PLANETA, 505, 0.010, 11, 0.005, 1.77, new Color(65, 105, 225), null);
        Corp pluto = new Corp("Pluto", TipCorp.PLANETA, 565, 0.249, 3.5, 0.004, 17.16, new Color(190, 175, 160), null);
        Corp halley = new Corp("Cometa Halley", TipCorp.COMETA, 310, 0.92, 3.0, 0.008, 18.0, new Color(180, 240, 255), null);

        corpuri.add(soare);
        corpuri.add(mercur);
        corpuri.add(venus);
        corpuri.add(pamant);
        corpuri.add(marte);
        corpuri.add(ceres);
        corpuri.add(jupiter);
        corpuri.add(saturn);
        corpuri.add(uranus);
        corpuri.add(neptun);
        corpuri.add(pluto);
        corpuri.add(halley);

        corpUrmarit = soare;

        // Centura principala de asteroizi intre Marte (190) si Jupiter (275)
        genereazaCenturaAsteroizi(450, 208, 248);

        // Sateliti naturali
        corpuri.add(new Corp("Luna", TipCorp.SATELIT, 18, 0.055, 2.5, 0.12, 5.14, Color.LIGHT_GRAY, pamant));
        corpuri.add(new Corp("Io", TipCorp.SATELIT, 25, 0.004, 2.2, 0.16, 0.05, new Color(240, 230, 140), jupiter));
        corpuri.add(new Corp("Europa", TipCorp.SATELIT, 31, 0.009, 2.0, 0.12, 0.47, new Color(220, 220, 220), jupiter));
        corpuri.add(new Corp("Ganymede", TipCorp.SATELIT, 38, 0.001, 3.2, 0.08, 0.20, new Color(180, 170, 160), jupiter));
        corpuri.add(new Corp("Callisto", TipCorp.SATELIT, 45, 0.007, 2.8, 0.05, 0.19, new Color(140, 130, 120), jupiter));
        corpuri.add(new Corp("Titan", TipCorp.SATELIT, 34, 0.029, 3.0, 0.07, 0.35, new Color(230, 180, 90), saturn));
        corpuri.add(new Corp("Enceladus", TipCorp.SATELIT, 24, 0.005, 1.8, 0.13, 0.02, Color.WHITE, saturn));
        corpuri.add(new Corp("Triton", TipCorp.SATELIT, 24, 0.000, 2.6, -0.09, 23.0, new Color(200, 220, 240), neptun));
    }

    private void genereazaSteleFundal(int numarStele) {
        for (int i = 0; i < numarStele; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.acos(2 * Math.random() - 1);
            double r = 2200 + Math.random() * 800;

            double sx = r * Math.sin(phi) * Math.cos(theta);
            double sy = r * Math.sin(phi) * Math.sin(theta);
            double sz = r * Math.cos(phi);

            int lum = 130 + (int) (Math.random() * 125);
            corpuri.add(new Corp(sx, sy, sz, (Math.random() > 0.85 ? 1.5 : 0.8), new Color(lum, lum, lum)));
        }
    }

    private void genereazaCenturaAsteroizi(int numarAsteroizi, double distMin, double distMax) {
        for (int i = 0; i < numarAsteroizi; i++) {
            double semiaxa = distMin + Math.random() * (distMax - distMin);
            double excentricitate = Math.random() * 0.14;
            double inclinatie = (Math.random() - 0.5) * 14.0; // Dispersie verticala realista intre -7 si +7 grade
            double raza = 0.7 + Math.random() * 1.1;

            // Viteza mai mare pentru asteroizii mai apropiati de Soare (Legea a III-a a lui Kepler)
            double viteza = 0.017 + (distMax - semiaxa) * 0.00015;

            int nuanta = 105 + (int) (Math.random() * 75);
            Color culoareStanca = new Color(nuanta, nuanta - 6, nuanta - 12);

            corpuri.add(new Corp(null, TipCorp.ASTEROID, semiaxa, excentricitate, raza, viteza, inclinatie, culoareStanca, null));
        }
    }

    // --- 2. CONTROALE MOUSE SI TASTATURA ---

    private void configureazaControale() {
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
                if (SwingUtilities.isRightMouseButton(e)) {
                    corpUrmarit = gasesteSoarele();
                    repaint();
                } else if (SwingUtilities.isLeftMouseButton(e) && !aFostDrag) {
                    selecteazaCorpLaClick(e.getX(), e.getY());
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) return;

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
            zoom = Math.max(0.2, Math.min(zoom, 15.0));
            repaint();
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_PAGE_UP -> multiplicatorViteza = Math.min(10.0, multiplicatorViteza + 0.25);
                    case KeyEvent.VK_PAGE_DOWN -> multiplicatorViteza = Math.max(0.0, multiplicatorViteza - 0.25);
                    case KeyEvent.VK_SPACE -> multiplicatorViteza = (multiplicatorViteza == 0) ? 1.0 : 0.0;
                    case KeyEvent.VK_R -> {
                        corpUrmarit = gasesteSoarele();
                        zoom = 1.0;
                    }
                }
                repaint();
            }
        });
    }

    private Corp gasesteSoarele() {
        for (Corp c : corpuri) {
            if (c.tip == TipCorp.STEA_CENTRALA) return c;
        }
        return null;
    }

    private void selecteazaCorpLaClick(int mx, int my) {
        Corp gasit = null;
        double ceaMaiMicaAdancime = Double.MAX_VALUE;

        for (Corp c : corpuri) {
            if (c.tip == TipCorp.STEA_FUNDAL || c.tip == TipCorp.ASTEROID) continue;
            int razaClick = Math.max(12, c.razaEcran + 5);
            if (Math.hypot(mx - c.ecranX, my - c.ecranY) <= razaClick && c.z < ceaMaiMicaAdancime) {
                ceaMaiMicaAdancime = c.z;
                gasit = c;
            }
        }
        if (gasit != null) {
            corpUrmarit = gasit;
            if ((gasit.tip == TipCorp.PLANETA || gasit.tip == TipCorp.COMETA) && zoom < 2.5) zoom = 3.0;
            if (gasit.tip == TipCorp.SATELIT && zoom < 5.0) zoom = 6.0;
            repaint();
        }
    }
    // --- 3. MATEMATICA 3D SI ORBITE KEPLERIENE ---
    private double[] calculeazaPunctOrbita(Corp c, double t) {
        double a = c.semiaxaMare;
        double e = c.excentricitate;
        double b = a * Math.sqrt(1.0 - e * e);
        double xElipsa = a * (Math.cos(t) - e);
        double zElipsa = b * Math.sin(t);
        double xPeri = xElipsa * Math.cos(c.argumentPeriheliuRad) - zElipsa * Math.sin(c.argumentPeriheliuRad);
        double zPeri = xElipsa * Math.sin(c.argumentPeriheliuRad) + zElipsa * Math.cos(c.argumentPeriheliuRad);
        double xInc = xPeri * Math.cos(c.inclinatieRad);
        double yInc = -xPeri * Math.sin(c.inclinatieRad);
        double xFinal = xInc * Math.cos(c.nodAscendentRad) - zPeri * Math.sin(c.nodAscendentRad);
        double zFinal = xInc * Math.sin(c.nodAscendentRad) + zPeri * Math.cos(c.nodAscendentRad);
        if (c.parinte != null) {
            xFinal += c.parinte.localX;
            yInc += c.parinte.localY;
            zFinal += c.parinte.localZ;
        }
        return new double[]{xFinal, yInc, zFinal};
    }
    private double[] rotesteCamera3D(double x, double y, double z) {
        double x1 = x * Math.cos(unghiPlanZ) - y * Math.sin(unghiPlanZ);
        double y1 = x * Math.sin(unghiPlanZ) + y * Math.cos(unghiPlanZ);
        double y2 = y1 * Math.cos(unghiPlanX) - z * Math.sin(unghiPlanX);
        double z2 = y1 * Math.sin(unghiPlanX) + z * Math.cos(unghiPlanX);
        return new double[]{x1, y2, z2};
    }
    // --- 4. ACTUALIZARE SI DESENARE ---
    private void actualizeazaPozitiiLocale() {
        for (Corp c : corpuri) {
            if (c.tip == TipCorp.PLANETA || c.tip == TipCorp.COMETA || c.tip == TipCorp.ASTEROID) {
                double[] pos = calculeazaPunctOrbita(c, c.unghi);
                c.localX = pos[0];
                c.localY = pos[1];
                c.localZ = pos[2];
            }
        }
        for (Corp c : corpuri) {
            if (c.tip == TipCorp.SATELIT) {
                double[] pos = calculeazaPunctOrbita(c, c.unghi);
                c.localX = pos[0];
                c.localY = pos[1];
                c.localZ = pos[2];
            }
        }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        actualizeazaPozitiiLocale();
        double camX = (corpUrmarit != null) ? corpUrmarit.localX : 0;
        double camY = (corpUrmarit != null) ? corpUrmarit.localY : 0;
        double camZ = (corpUrmarit != null) ? corpUrmarit.localZ : 0;
        deseneazaOrbite(g2d, camX, camY, camZ);
        deseneazaCorpuri(g2d, camX, camY, camZ);
        deseneazaInterfata(g2d);
    }
    private void deseneazaOrbite(Graphics2D g2d, double camX, double camY, double camZ) {
        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;
        for (Corp c : corpuri) {
// Asteroizii nu au linii de orbita ca sa nu incarce vizual ecranul
            if (c.tip != TipCorp.PLANETA && c.tip != TipCorp.SATELIT && c.tip != TipCorp.COMETA) continue;
            if (c.tip == TipCorp.SATELIT && zoom < 1.3) continue;
            if (c.tip == TipCorp.COMETA) {
                g2d.setColor(new Color(45, 75, 95));
            } else if (c.tip == TipCorp.PLANETA) {
                g2d.setColor(new Color(48, 48, 55));
            } else {
                g2d.setColor(new Color(65, 65, 85));
            }
            int segmente = (c.tip == TipCorp.SATELIT) ? 40 : 110;
            int[] punctX = new int[segmente];
            int[] punctY = new int[segmente];
            for (int i = 0; i < segmente; i++) {
                double t = (2 * Math.PI * i) / segmente;
                double[] pos = calculeazaPunctOrbita(c, t);
                double[] rot = rotesteCamera3D(pos[0] - camX, pos[1] - camY, pos[2] - camZ);
                double scala = (DISTANTA_CAMERA / (DISTANTA_CAMERA + rot[2])) * zoom;
                punctX[i] = centruX + (int) (rot[0] * scala);
                punctY[i] = centruY + (int) (rot[1] * scala);
            }
            g2d.drawPolygon(punctX, punctY, segmente);
        }
    }
    private void deseneazaCorpuri(Graphics2D g2d, double camX, double camY, double camZ) {
        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;
        for (Corp c : corpuri) {
            double relX = (c.tip == TipCorp.STEA_FUNDAL) ? c.localX : c.localX - camX;
            double relY = (c.tip == TipCorp.STEA_FUNDAL) ? c.localY : c.localY - camY;
            double relZ = (c.tip == TipCorp.STEA_FUNDAL) ? c.localZ : c.localZ - camZ;
            double[] rot = rotesteCamera3D(relX, relY, relZ);
            c.x = rot[0];
            c.y = rot[1];
            c.z = rot[2];
        }
        List<Corp> ordineDesenare = new ArrayList<>(corpuri);
        ordineDesenare.sort(Comparator.comparingDouble((Corp c) -> c.z).reversed());
        for (Corp c : ordineDesenare) {
            if (DISTANTA_CAMERA + c.z <= 50) continue;
            double factorZoom = (c.tip == TipCorp.STEA_FUNDAL) ? 1.0 : zoom;
            double scala = (DISTANTA_CAMERA / (DISTANTA_CAMERA + c.z)) * factorZoom;
            c.ecranX = centruX + (int) (c.x * scala);
            c.ecranY = centruY + (int) (c.y * scala);
            c.razaEcran = Math.max(1, (int) (c.raza * scala));
            if (c.tip == TipCorp.COMETA) {
                deseneazaCoadaCometei(g2d, c, camX, camY, camZ);
            }
            g2d.setColor(c.culoare);
            g2d.fillOval(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran, c.razaEcran * 2, c.razaEcran * 2);
            if (c.tip == TipCorp.ASTEROID) continue;
            if (c == corpUrmarit && c.tip != TipCorp.STEA_CENTRALA) {
                g2d.setColor(new Color(0, 255, 180, 140));
                g2d.drawOval(c.ecranX - c.razaEcran - 4, c.ecranY - c.razaEcran - 4,
                        (c.razaEcran + 4) * 2, (c.razaEcran + 4) * 2);
            }
            if (c.areInele) {
                g2d.setColor(new Color(200, 180, 130, 180));
                int latimeInel = (int) ((c.raza + 7) * scala);
                int inaltimeInel = Math.max(2, (int) (c.raza * 0.45 * scala));
                g2d.drawOval(c.ecranX - latimeInel, c.ecranY - inaltimeInel, latimeInel * 2, inaltimeInel * 2);
            }
            boolean arataNume = (c.tip == TipCorp.PLANETA || c.tip == TipCorp.COMETA)
                    || (c.tip == TipCorp.SATELIT && zoom >= 1.4);
            if (arataNume && c.nume != null) {
                g2d.setColor(c == corpUrmarit ? new Color(0, 255, 180) : (c.tip == TipCorp.SATELIT ? Color.LIGHT_GRAY : Color.WHITE));
                int marimeFont = (c.tip == TipCorp.SATELIT) ? 9 : 11;
                g2d.setFont(new Font("SansSerif", Font.PLAIN, Math.max(9, (int) (marimeFont * Math.sqrt(zoom)))));
                g2d.drawString(c.nume, c.ecranX - c.razaEcran, c.ecranY - c.razaEcran - 4);
            }
        }
    }
    private void deseneazaCoadaCometei(Graphics2D g2d, Corp cometa, double camX, double camY, double camZ) {
        double distSoare = Math.hypot(cometa.localX, Math.hypot(cometa.localY, cometa.localZ));
        if (distSoare < 1.0) return;
        double dirX = cometa.localX / distSoare;
        double dirY = cometa.localY / distSoare;
        double dirZ = cometa.localZ / distSoare;
        double intensitate = Math.max(0.15, Math.min(1.0, 160.0 / distSoare));
        double lungimeCoada3D = 25.0 + 130.0 * intensitate;
        double capatX = (cometa.localX + dirX * lungimeCoada3D) - camX;
        double capatY = (cometa.localY + dirY * lungimeCoada3D) - camY;
        double capatZ = (cometa.localZ + dirZ * lungimeCoada3D) - camZ;
        double[] rotCapat = rotesteCamera3D(capatX, capatY, capatZ);
        if (DISTANTA_CAMERA + rotCapat[2] <= 50) return;
        double scalaCapat = (DISTANTA_CAMERA / (DISTANTA_CAMERA + rotCapat[2])) * zoom;
        int ecranCapatX = (getWidth() / 2) + (int) (rotCapat[0] * scalaCapat);
        int ecranCapatY = (getHeight() / 2) + (int) (rotCapat[1] * scalaCapat);
        double dx = ecranCapatX - cometa.ecranX;
        double dy = ecranCapatY - cometa.ecranY;
        double lungimeEcran = Math.hypot(dx, dy);
        if (lungimeEcran < 2) return;
        double perpX = (-dy / lungimeEcran) * (cometa.razaEcran * 2.2);
        double perpY = (dx / lungimeEcran) * (cometa.razaEcran * 2.2);
        int[] polyX = {
                cometa.ecranX,
                (int) (ecranCapatX + perpX),
                (int) (ecranCapatX - perpX)
        };
        int[] polyY = {
                cometa.ecranY,
                (int) (ecranCapatY + perpY),
                (int) (ecranCapatY - perpY)
        };
        int alpha = (int) (180 * intensitate);
        GradientPaint gradient = new GradientPaint(
                cometa.ecranX, cometa.ecranY, new Color(180, 240, 255, alpha),
                ecranCapatX, ecranCapatY, new Color(100, 180, 255, 0)
        );
        g2d.setPaint(gradient);
        g2d.fillPolygon(polyX, polyY, 3);
    }
    private void deseneazaInterfata(Graphics2D g2d) {
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String numeTinta = (corpUrmarit != null) ? corpUrmarit.nume : "Soare";
        g2d.drawString(String.format("Camera: %s (Left-Click corp: Focus | Right-Click / R: Reset Soare)", numeTinta), 15, 25);
        g2d.drawString(String.format("Viteza: %.2fx (PageUp / PageDown | Space: Pauza) | Zoom: %.1fx", multiplicatorViteza, zoom), 15, 45);
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        if (multiplicatorViteza > 0) {
            for (Corp c : corpuri) {
                if (c.tip == TipCorp.PLANETA || c.tip == TipCorp.SATELIT || c.tip == TipCorp.COMETA || c.tip == TipCorp.ASTEROID) {
                    double factorKepler = 1.0 - c.excentricitate * Math.cos(c.unghi);
                    c.unghi += (c.vitezaMedie / factorKepler) * multiplicatorViteza;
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
            fereastra.add(new SistemSolar3D10());
            fereastra.setVisible(true);
        });
    }
}