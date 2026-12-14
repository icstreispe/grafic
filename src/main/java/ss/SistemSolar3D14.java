package ss;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SistemSolar3D14 extends JPanel implements ActionListener {


//    private static class Corp {
//        String nume;
//        String categorie;
//        TipCorp tip;
//        double semiaxaMare;
//        double excentricitate;
//        double raza;
//        double vitezaMedie;
//        double unghi;
//        double inclinatieGrade;
//        double inclinatieRad;
//        double nodAscendentRad;
//        double argumentPeriheliuRad;
//        String distantaReala;
//        String perioadaOrbitala;
//        Color culoare;
//        Corp parinte;
//        boolean areInele;
//
//        double localX, localY, localZ;
//        double x, y, z;
//        int ecranX, ecranY, razaEcran;
//
//        Corp(String nume, String categorie, TipCorp tip, double semiaxaMare, double excentricitate,
//             double raza, double vitezaMedie, double inclinatieGrade,
//             String distantaReala, String perioadaOrbitala, Color culoare, Corp parinte) {
//            this.nume = nume;
//            this.categorie = categorie;
//            this.tip = tip;
//            this.semiaxaMare = semiaxaMare;
//            this.excentricitate = excentricitate;
//            this.raza = raza;
//            this.vitezaMedie = vitezaMedie;
//            this.inclinatieGrade = inclinatieGrade;
//            this.inclinatieRad = Math.toRadians(inclinatieGrade);
//            this.nodAscendentRad = Math.random() * 2 * Math.PI;
//            this.argumentPeriheliuRad = Math.random() * 2 * Math.PI;
//            this.distantaReala = distantaReala;
//            this.perioadaOrbitala = perioadaOrbitala;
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
//
//        @Override
//        public String toString() {
//            if (tip == TipCorp.SATELIT && parinte != null) {
//                return nume + " (" + parinte.nume + ")";
//            }
//            return nume;
//        }
//    }

    private static final double DISTANTA_CAMERA = 950.0;
    private static final int PANOU_INFO_LATIME = 290;
    private static final int PANOU_INFO_INALTIME = 205;

    private final List<Corp> corpuri = new ArrayList<>();
    private final Timer timer;

    private double zoom = 1.0;
    private double unghiPlanX = 0.45;
    private double unghiPlanZ = 0.0;
    private double multiplicatorViteza = 1.0;
    private int ultimulMouseX, ultimulMouseY;
    private boolean aFostDrag = false;
    private boolean arataPanouControl = true; // Tasta H comuta vizibilitatea

    private Corp corpUrmarit;
    private JComboBox<Corp> comboSelectieCorp;
    private boolean actualizareInternaCombo = false;

    public SistemSolar3D14() {
        setBackground(Color.BLACK);
        setFocusable(true);
        setLayout(null);

        initializeazaUnivers();
        configureazaComboSelectie();
        configureazaControale();

        timer = new Timer(16, this);
        timer.start();
    }

    // --- 1. INITIALIZARE DATE SI UI ---

    private void initializeazaUnivers() {
        genereazaSteleFundal(400);

        Corp soare = new Corp("Soare", "Stea (Tip G2V)", TipCorp.STEA_CENTRALA, 0, 0, 28, 0, 0,
                "0 UA (Centru)", "230 mil. ani (galactic)", Color.YELLOW, null);

        Corp mercur = new Corp("Mercur", "Planeta telurica", TipCorp.PLANETA, 65, 0.206, 4, 0.047, 7.0,
                "0.39 UA (57.9 mil. km)", "88 zile", Color.GRAY, null);
        Corp venus = new Corp("Venus", "Planeta telurica", TipCorp.PLANETA, 95, 0.007, 7, 0.035, 3.4,
                "0.72 UA (108.2 mil. km)", "225 zile", new Color(255, 198, 73), null);
        Corp pamant = new Corp("Pamant", "Planeta telurica", TipCorp.PLANETA, 140, 0.017, 8, 0.029, 0.0,
                "1.00 UA (149.6 mil. km)", "365.25 zile", new Color(100, 149, 237), null);
        Corp marte = new Corp("Marte", "Planeta telurica", TipCorp.PLANETA, 190, 0.093, 6, 0.024, 1.85,
                "1.52 UA (227.9 mil. km)", "687 zile", new Color(188, 39, 50), null);
        Corp ceres = new Corp("Ceres", "Planeta pitica (Centura)", TipCorp.PLANETA, 226, 0.076, 2.5, 0.018, 10.6,
                "2.77 UA (414 mil. km)", "4.6 ani", new Color(165, 160, 155), null);
        Corp jupiter = new Corp("Jupiter", "Gigant gazos", TipCorp.PLANETA, 275, 0.049, 18, 0.013, 1.3,
                "5.20 UA (778.5 mil. km)", "11.86 ani", new Color(216, 202, 157), null);
        Corp saturn = new Corp("Saturn", "Gigant gazos", TipCorp.PLANETA, 360, 0.056, 15, 0.009, 2.48,
                "9.58 UA (1.43 mld. km)", "29.45 ani", new Color(238, 210, 145), null);
        saturn.areInele = true;
        Corp uranus = new Corp("Uranus", "Gigant de gheata", TipCorp.PLANETA, 440, 0.046, 11, 0.006, 0.77,
                "19.20 UA (2.87 mld. km)", "84 ani", new Color(173, 216, 230), null);
        Corp neptun = new Corp("Neptun", "Gigant de gheata", TipCorp.PLANETA, 505, 0.010, 11, 0.005, 1.77,
                "30.05 UA (4.50 mld. km)", "164.8 ani", new Color(65, 105, 225), null);
        Corp pluto = new Corp("Pluto", "Planeta pitica (Kuiper)", TipCorp.PLANETA, 565, 0.249, 3.5, 0.004, 17.16,
                "39.48 UA (5.91 mld. km)", "248 ani", new Color(190, 175, 160), null);
        Corp eris = new Corp("Eris", "Planeta pitica (Dispersat)", TipCorp.PLANETA, 650, 0.44, 3.4, 0.003, 44.0,
                "67.78 UA (10.1 mld. km)", "558 ani", new Color(220, 225, 235), null);

        Corp halley = new Corp("Cometa Halley", "Cometa periodica", TipCorp.COMETA, 310, 0.92, 3.0, 0.008, 18.0,
                "0.59 - 35.1 UA", "75.3 ani", new Color(180, 240, 255), null);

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
        corpuri.add(eris);
        corpuri.add(halley);

        corpUrmarit = soare;

        genereazaCentura(420, 208, 248, 14.0, 0.14, 0.017, false);
        genereazaCentura(550, 530, 640, 30.0, 0.18, 0.0038, true);

        corpuri.add(new Corp("Luna", "Satelit natural", TipCorp.SATELIT, 18, 0.055, 2.5, 0.12, 5.14,
                "384,400 km (de Pamant)", "27.3 zile", Color.LIGHT_GRAY, pamant));
        corpuri.add(new Corp("Io", "Satelit galileean", TipCorp.SATELIT, 25, 0.004, 2.2, 0.16, 0.05,
                "421,700 km (de Jupiter)", "1.77 zile", new Color(240, 230, 140), jupiter));
        corpuri.add(new Corp("Europa", "Satelit galileean", TipCorp.SATELIT, 31, 0.009, 2.0, 0.12, 0.47,
                "671,000 km (de Jupiter)", "3.55 zile", new Color(220, 220, 220), jupiter));
        corpuri.add(new Corp("Ganymede", "Satelit galileean", TipCorp.SATELIT, 38, 0.001, 3.2, 0.08, 0.20,
                "1,070,400 km (de Jupiter)", "7.15 zile", new Color(180, 170, 160), jupiter));
        corpuri.add(new Corp("Callisto", "Satelit galileean", TipCorp.SATELIT, 45, 0.007, 2.8, 0.05, 0.19,
                "1,882,700 km (de Jupiter)", "16.69 zile", new Color(140, 130, 120), jupiter));
        corpuri.add(new Corp("Titan", "Satelit major", TipCorp.SATELIT, 34, 0.029, 3.0, 0.07, 0.35,
                "1,221,870 km (de Saturn)", "15.95 zile", new Color(230, 180, 90), saturn));
        corpuri.add(new Corp("Enceladus", "Satelit inghetat", TipCorp.SATELIT, 24, 0.005, 1.8, 0.13, 0.02,
                "238,000 km (de Saturn)", "1.37 zile", Color.WHITE, saturn));
        corpuri.add(new Corp("Triton", "Satelit retrograd", TipCorp.SATELIT, 24, 0.000, 2.6, -0.09, 23.0,
                "354,760 km (de Neptun)", "5.88 zile (retrograd)", new Color(200, 220, 240), neptun));
    }

    private void configureazaComboSelectie() {
        comboSelectieCorp = new JComboBox<>();
        comboSelectieCorp.setFocusable(false);
        comboSelectieCorp.setBackground(new Color(28, 36, 52));
        comboSelectieCorp.setForeground(Color.WHITE);
        comboSelectieCorp.setFont(new Font("SansSerif", Font.BOLD, 12));

        for (Corp c : corpuri) {
            if (c.tip != TipCorp.STEA_FUNDAL && c.tip != TipCorp.ASTEROID) {
                comboSelectieCorp.addItem(c);
            }
        }

        comboSelectieCorp.addActionListener(e -> {
            if (actualizareInternaCombo) return;
            Corp ales = (Corp) comboSelectieCorp.getSelectedItem();
            if (ales != null) {
                focuseazaPeCorp(ales);
            }
        });

        add(comboSelectieCorp);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                pozitioneazaCombo();
            }
        });
    }

    private void pozitioneazaCombo() {
        int panouX = getWidth() - PANOU_INFO_LATIME - 15;
        int panouY = 15;
        comboSelectieCorp.setBounds(panouX + 14, panouY + 12, PANOU_INFO_LATIME - 28, 26);
    }

    private void focuseazaPeCorp(Corp tinta) {
        if (tinta == null) return;
        corpUrmarit = tinta;

        if (comboSelectieCorp != null && comboSelectieCorp.getSelectedItem() != tinta) {
            actualizareInternaCombo = true;
            comboSelectieCorp.setSelectedItem(tinta);
            actualizareInternaCombo = false;
        }

        if ((tinta.tip == TipCorp.PLANETA || tinta.tip == TipCorp.COMETA) && zoom < 2.2) {
            zoom = 2.6;
        } else if (tinta.tip == TipCorp.SATELIT && zoom < 5.0) {
            zoom = 6.0;
        }
        requestFocusInWindow();
        repaint();
    }
    private void genereazaSteleFundal(int numarStele) {
        for (int i = 0; i < numarStele; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.acos(2 * Math.random() - 1);
            double r = 2400 + Math.random() * 900;
            double sx = r * Math.sin(phi) * Math.cos(theta);
            double sy = r * Math.sin(phi) * Math.sin(theta);
            double sz = r * Math.cos(phi);
            int lum = 130 + (int) (Math.random() * 125);
            corpuri.add(new Corp(sx, sy, sz, (Math.random() > 0.85 ? 1.5 : 0.8), new Color(lum, lum, lum)));
        }
    }
    private void genereazaCentura(int numarObiecte, double distMin, double distMax,
                                  double dispersieGrade, double excentricitateMax,
                                  double vitezaBaza, boolean esteKuiper) {
        for (int i = 0; i < numarObiecte; i++) {
            double semiaxa = distMin + Math.random() * (distMax - distMin);
            double excentricitate = Math.random() * excentricitateMax;
            double inclinatie = (Math.random() - 0.5) * dispersieGrade;
            double raza = esteKuiper ? (0.8 + Math.random() * 1.3) : (0.7 + Math.random() * 1.1);
            double viteza = vitezaBaza + (distMax - semiaxa) * (esteKuiper ? 0.00001 : 0.00015);
            int baza = 100 + (int) (Math.random() * 80);
            Color culoare = esteKuiper
                    ? new Color(baza - 15, baza, Math.min(255, baza + 30))
                    : new Color(baza, baza - 6, baza - 12);
            corpuri.add(new Corp(null, null, TipCorp.ASTEROID, semiaxa, excentricitate,
                    raza, viteza, inclinatie, null, null, culoare, null));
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
                    focuseazaPeCorp(gasesteSoarele());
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
            zoom = Math.max(0.15, Math.min(zoom, 15.0));
            repaint();
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_PAGE_UP -> multiplicatorViteza = Math.min(10.0, multiplicatorViteza + 0.25);
                    case KeyEvent.VK_PAGE_DOWN -> multiplicatorViteza = Math.max(0.0, multiplicatorViteza - 0.25);
                    case KeyEvent.VK_SPACE -> multiplicatorViteza = (multiplicatorViteza == 0) ? 1.0 : 0.0;
                    case KeyEvent.VK_H -> arataPanouControl = !arataPanouControl;
                    case KeyEvent.VK_R -> {
                        zoom = 1.0;
                        focuseazaPeCorp(gasesteSoarele());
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
            focuseazaPeCorp(gasit);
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
        if (arataPanouControl) {
            deseneazaPanouControl(g2d);
        } else {
            deseneazaIndiciuTastaH(g2d);
        }
        deseneazaPanouInfoCorp(g2d);
    }
    private void deseneazaOrbite(Graphics2D g2d, double camX, double camY, double camZ) {
        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;
        for (Corp c : corpuri) {
            if (c.tip != TipCorp.PLANETA && c.tip != TipCorp.SATELIT && c.tip != TipCorp.COMETA) continue;
            if (c.tip == TipCorp.SATELIT && zoom < 1.3) continue;
            if (c == corpUrmarit) {
                g2d.setColor(new Color(0, 200, 150, 110));
            } else if (c.tip == TipCorp.COMETA) {
                g2d.setColor(new Color(45, 75, 95));
            } else if (c.tip == TipCorp.PLANETA) {
                g2d.setColor(new Color(45, 45, 52));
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
            if (c.tip == TipCorp.STEA_CENTRALA) {
                deseneazaSoareCuCoroana(g2d, c);
            } else if (c.tip == TipCorp.PLANETA || c.tip == TipCorp.SATELIT || c.tip == TipCorp.COMETA) {
                deseneazaCorpCuIluminare(g2d, c);
            } else {
// Stele de fundal si asteroizi
                g2d.setColor(c.culoare);
                g2d.fillOval(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran, c.razaEcran * 2, c.razaEcran * 2);
            }
            if (c.tip == TipCorp.ASTEROID || c.tip == TipCorp.STEA_FUNDAL) continue;
            if (c == corpUrmarit && c.tip != TipCorp.STEA_CENTRALA) {
                g2d.setColor(new Color(0, 255, 180, 150));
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
    // Coroana luminoasa radiala pentru Soare
    private void deseneazaSoareCuCoroana(Graphics2D g2d, Corp soare) {
        int razaCoroana = soare.razaEcran * 3;
        Point2D centru = new Point2D.Float(soare.ecranX, soare.ecranY);
        float[] fractiuni = {0.0f, 0.32f, 0.65f, 1.0f};
        Color[] culori = {
                new Color(255, 255, 220, 255),
                new Color(255, 210, 50, 220),
                new Color(255, 140, 0, 70),
                new Color(255, 100, 0, 0)
        };
        RadialGradientPaint coroana = new RadialGradientPaint(centru, Math.max(1, razaCoroana), fractiuni, culori);
        g2d.setPaint(coroana);
        g2d.fillOval(soare.ecranX - razaCoroana, soare.ecranY - razaCoroana, razaCoroana * 2, razaCoroana * 2);
    }
    // Iluminare 3D realista (faze zi-noapte) in functie de directia spre Soare
    private void deseneazaCorpCuIluminare(Graphics2D g2d, Corp c) {
        if (c.razaEcran <= 2) {
            g2d.setColor(c.culoare);
            g2d.fillOval(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran, c.razaEcran * 2, c.razaEcran * 2);
            return;
        }
// Vectorul dinspre planeta catre Soare (0,0,0) in spatiul local
        double dist = Math.hypot(c.localX, Math.hypot(c.localY, c.localZ));
        if (dist < 0.001) return;
// Rotim vectorul catre Soare in spatiul camerei 3D
        double[] dirLumina = rotesteCamera3D(-c.localX / dist, -c.localY / dist, -c.localZ / dist);
// Nota: dirLumina[2] < 0 inseamna ca lumina vine dinspre privitor (faza plina),
// iar dirLumina[2] > 0 inseamna ca lumina vine din spatele planetei (faza de secera/umbra)
        float focusX = (float) (c.ecranX + dirLumina[0] * c.razaEcran * 0.65);
        float focusY = (float) (c.ecranY + dirLumina[1] * c.razaEcran * 0.65);
// Raza gradientului se restrange cand planeta este in fata Soarelui (umbra dominanta)
        float factorFaza = (float) (1.15 - dirLumina[2] * 0.45);
        float razaLumina = Math.max(2.0f, c.razaEcran * 1.45f * factorFaza);
        Color culoareStralucire = new Color(
                Math.min(255, c.culoare.getRed() + 45),
                Math.min(255, c.culoare.getGreen() + 45),
                Math.min(255, c.culoare.getBlue() + 45)
        );
        Color culoareNoapte = new Color(
                (int) (c.culoare.getRed() * 0.08),
                (int) (c.culoare.getGreen() * 0.08),
                (int) (c.culoare.getBlue() * 0.10)
        );
        Point2D centruSfera = new Point2D.Float(c.ecranX, c.ecranY);
        Point2D punctFocus = new Point2D.Float(focusX, focusY);
        float[] fractiuni = {0.0f, 0.55f, 1.0f};
        Color[] culori = {culoareStralucire, c.culoare, culoareNoapte};
        RadialGradientPaint iluminare = new RadialGradientPaint(
                centruSfera, razaLumina, punctFocus, fractiuni, culori, MultipleGradientPaint.CycleMethod.NO_CYCLE
        );
        g2d.setPaint(iluminare);
        g2d.fillOval(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran, c.razaEcran * 2, c.razaEcran * 2);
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
        int[] polyX = {cometa.ecranX, (int) (ecranCapatX + perpX), (int) (ecranCapatX - perpX)};
        int[] polyY = {cometa.ecranY, (int) (ecranCapatY + perpY), (int) (ecranCapatY - perpY)};
        int alpha = (int) (180 * intensitate);
        GradientPaint gradient = new GradientPaint(
                cometa.ecranX, cometa.ecranY, new Color(180, 240, 255, alpha),
                ecranCapatX, ecranCapatY, new Color(100, 180, 255, 0)
        );
        g2d.setPaint(gradient);
        g2d.fillPolygon(polyX, polyY, 3);
    }
    // Panou HUD stanga sus (comutabil cu tasta H)
    private void deseneazaPanouControl(Graphics2D g2d) {
        int x = 15;
        int y = 15;
        int latime = 290;
        int inaltime = 215;
        g2d.setColor(new Color(15, 20, 30, 200));
        g2d.fillRoundRect(x, y, latime, inaltime, 12, 12);
        g2d.setColor(new Color(100, 140, 180, 120));
        g2d.drawRoundRect(x, y, latime, inaltime, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Control & Navigare 3D", x + 14, y + 25);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.setColor(multiplicatorViteza == 0 ? new Color(255, 120, 100) : new Color(0, 255, 180));
        String stareViteza = (multiplicatorViteza == 0)
                ? "PAUZA (0.00x)"
                : String.format("Viteza: %.2fx", multiplicatorViteza);
        g2d.drawString(String.format("%s   |   Zoom: %.2fx", stareViteza, zoom), x + 14, y + 48);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        int randY = y + 74;
        int pas = 19;
        deseneazaRandComanda(g2d, x + 14, randY, "Left-Click + Drag:", "Rotire plan 3D");
        deseneazaRandComanda(g2d, x + 14, randY + pas, "Left-Click corp:", "Urmarire (Focus)");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 2, "Right-Click:", "Revenire la Soare");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 3, "Rotita mouse:", "Zoom In / Out");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 4, "PageUp / PageDown:", "Viteza +/-");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 5, "Space / Tasta R:", "Pauza / Reset complet");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 6, "Tasta H:", "Ascunde / Arata panou");
    }
    private void deseneazaIndiciuTastaH(Graphics2D g2d) {
        g2d.setColor(new Color(150, 170, 190, 150));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2d.drawString("Apasa [H] pentru panoul de control", 15, 25);
    }
    private void deseneazaRandComanda(Graphics2D g2d, int x, int y, String tasta, String descriere) {
        g2d.setColor(new Color(140, 195, 255));
        g2d.drawString(tasta, x, y);
        g2d.setColor(new Color(200, 210, 220));
        g2d.drawString(descriere, x + 125, y);
    }
    private void deseneazaPanouInfoCorp(Graphics2D g2d) {
        if (corpUrmarit == null) return;
        int x = getWidth() - PANOU_INFO_LATIME - 15;
        int y = 15;
        g2d.setColor(new Color(15, 20, 30, 200));
        g2d.fillRoundRect(x, y, PANOU_INFO_LATIME, PANOU_INFO_INALTIME, 12, 12);
        g2d.setColor(new Color(0, 220, 170, 120));
        g2d.drawRoundRect(x, y, PANOU_INFO_LATIME, PANOU_INFO_INALTIME, 12, 12);
        g2d.setColor(corpUrmarit.culoare);
        g2d.fillOval(x + 14, y + 48, 13, 13);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2d.drawString(corpUrmarit.nume, x + 34, y + 60);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.setColor(new Color(180, 200, 220));
        int randY = y + 84;
        int pas = 21;
        g2d.drawString("Tip: " + corpUrmarit.categorie, x + 14, randY);
        g2d.drawString("Distanta: " + corpUrmarit.distantaReala, x + 14, randY + pas);
        g2d.drawString("Perioada orbitala: " + corpUrmarit.perioadaOrbitala, x + 14, randY + pas * 2);
        g2d.drawString(String.format("Excentricitate: %.3f | Inclinatie: %.2f°",
                corpUrmarit.excentricitate, corpUrmarit.inclinatieGrade), x + 14, randY + pas * 3);
        long nrSateliti = corpuri.stream().filter(c -> c.parinte == corpUrmarit).count();
        String infoExtra = (nrSateliti > 0)
                ? "Sateliti simulati: " + nrSateliti
                : (corpUrmarit.parinte != null ? "Orbiteaza: " + corpUrmarit.parinte.nume : "Sateliti simulati: 0");
        g2d.setColor(new Color(0, 255, 180));
        g2d.drawString(infoExtra, x + 14, randY + pas * 4);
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
            fereastra.setSize(1280, 900);
            fereastra.setLocationRelativeTo(null);
            fereastra.add(new SistemSolar3D14());
            fereastra.setVisible(true);
        });
    }
}