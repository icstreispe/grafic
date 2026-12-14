package ss.ss19;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SistemSolar3D extends JPanel implements ActionListener {

    private static final int PANOU_INFO_LATIME = 290;
    private static final int PANOU_INFO_INALTIME = 205;
    private static final DateTimeFormatter FORMAT_DATA = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    private final List<Corp> corpuri = new ArrayList<>();
    private final List<Corp[]> liniiConstelatii = new ArrayList<>();
    private final Timer timer;

    // Stare simulare si timp astronomic (porneste la data reala curenta)
    private LocalDateTime dataSimulare = LocalDateTime.now();
    private double zilePeCadru = 0.25; // Viteza initiala: 0.25 zile (~6 ore) pe cadru (~15 zile/sec)
    private double zoom = 1.0;
    private double unghiPlanX = 0.45;
    private double unghiPlanZ = 0.0;

    private int ultimulMouseX, ultimulMouseY;
    private boolean aFostDrag = false;
    private boolean arataPanouControl = true;
    private boolean arataConstelatii = true;
    private boolean esteFullScreen = false;
    private Rectangle dimensiuneAnterioara;
    private volatile String statusTexturi = "Se incarca texturile...";

    private Corp corpUrmarit;
    private JComboBox<Corp> comboSelectieCorp;
    private boolean actualizareInternaCombo = false;

    public SistemSolar3D() {
        setBackground(Color.BLACK);
        setFocusable(true);
        setLayout(null);

        corpUrmarit = UniversBuilder.construiesteUnivers(corpuri, liniiConstelatii);
        UniversBuilder.incarcaTexturiAsincron(corpuri, status -> {
            statusTexturi = (String) status;
            repaint();
        });

        configureazaComboSelectie();
        configureazaControale();

        timer = new Timer(16, this);
        timer.start();
    }

    // --- 1. CONFIGURARE INTERFATA SI CONTROALE ---

    private void configureazaComboSelectie() {
        comboSelectieCorp = new JComboBox<>();
        comboSelectieCorp.setFocusable(false);
        comboSelectieCorp.setBackground(new Color(28, 36, 52));
        comboSelectieCorp.setForeground(Color.WHITE);
        comboSelectieCorp.setFont(new Font("SansSerif", Font.BOLD, 12));

        for (Corp c : corpuri) {
            if (c.tip != TipCorp.STEA_FUNDAL && c.tip != TipCorp.STEA_CONSTELATIE && c.tip != TipCorp.ASTEROID) {
                comboSelectieCorp.addItem(c);
            }
        }

        comboSelectieCorp.addActionListener(e -> {
            if (actualizareInternaCombo) return;
            Corp ales = (Corp) comboSelectieCorp.getSelectedItem();
            if (ales != null) focuseazaPeCorp(ales);
        });

        add(comboSelectieCorp);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int panouX = getWidth() - PANOU_INFO_LATIME - 15;
                comboSelectieCorp.setBounds(panouX + 14, 27, PANOU_INFO_LATIME - 28, 26);
            }
        });
    }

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
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    toggleFullScreen();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    focuseazaPeCorp(gasesteSoarele());
                } else if (SwingUtilities.isLeftMouseButton(e) && !aFostDrag && e.getClickCount() == 1) {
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
                if (Math.abs(dx) > 2 || Math.abs(dy) > 2) aFostDrag = true;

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
                    case KeyEvent.VK_PAGE_UP -> zilePeCadru = Math.min(30.0, zilePeCadru + 0.25);
                    case KeyEvent.VK_PAGE_DOWN -> zilePeCadru = Math.max(-30.0, zilePeCadru - 0.25); // Merge si inapoi in timp!
                    case KeyEvent.VK_SPACE -> zilePeCadru = (zilePeCadru == 0) ? 0.25 : 0.0;
                    case KeyEvent.VK_H -> arataPanouControl = !arataPanouControl;
                    case KeyEvent.VK_C -> arataConstelatii = !arataConstelatii;
                    case KeyEvent.VK_D -> alegeDataCalendaristica();
                    case KeyEvent.VK_T -> dataSimulare = LocalDateTime.now(); // Revine la data de azi
                    case KeyEvent.VK_ESCAPE -> { if (esteFullScreen) toggleFullScreen(); }
                    case KeyEvent.VK_R -> {
                        zoom = 1.0;
                        dataSimulare = LocalDateTime.now();
                        focuseazaPeCorp(gasesteSoarele());
                    }
                }
                repaint();
            }
        });
    }

    private void alegeDataCalendaristica() {
        String input = JOptionPane.showInputDialog(
                this,
                "Introdu data dorita (format AAAA-LL-ZZ, ex: 1995-08-15):",
                dataSimulare.toLocalDate().toString()
        );
        if (input != null && !input.isBlank()) {
            try {
                LocalDate dataNoua = LocalDate.parse(input.trim());
                dataSimulare = dataNoua.atTime(12, 0);
                repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Format invalid. Foloseste AAAA-LL-ZZ (ex: 2026-12-14).");
            }
        }
        requestFocusInWindow();
    }

    private void toggleFullScreen() {
        Window fereastra = SwingUtilities.getWindowAncestor(this);
        if (!(fereastra instanceof JFrame frame)) return;

        esteFullScreen = !esteFullScreen;
        frame.dispose();

        if (esteFullScreen) {
            dimensiuneAnterioara = frame.getBounds();
            frame.setUndecorated(true);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        } else {
            frame.setUndecorated(false);
            frame.setExtendedState(JFrame.NORMAL);
            if (dimensiuneAnterioara != null) frame.setBounds(dimensiuneAnterioara);
        }

        frame.setVisible(true);
        requestFocusInWindow();
    }

    private Corp gasesteSoarele() {
        for (Corp c : corpuri) {
            if (c.tip == TipCorp.STEA_CENTRALA) return c;
        }
        return null;
    }

    private void focuseazaPeCorp(Corp tinta) {
        if (tinta == null) return;
        corpUrmarit = tinta;

        if (comboSelectieCorp != null && comboSelectieCorp.getSelectedItem() != tinta) {
            actualizareInternaCombo = true;
            comboSelectieCorp.setSelectedItem(tinta);
            actualizareInternaCombo = false;
        }

        if ((tinta.tip == TipCorp.PLANETA || tinta.tip == TipCorp.COMETA) && zoom < 2.8) zoom = 3.8;
        if (tinta.tip == TipCorp.SATELIT && zoom < 5.0) zoom = 6.5;

        requestFocusInWindow();
        repaint();
    }

    private void selecteazaCorpLaClick(int mx, int my) {
        Corp gasit = null;
        double ceaMaiMicaAdancime = Double.MAX_VALUE;

        for (Corp c : corpuri) {
            if (c.tip == TipCorp.STEA_FUNDAL || c.tip == TipCorp.STEA_CONSTELATIE || c.tip == TipCorp.ASTEROID) continue;

            int razaClick = Math.max(12, c.razaEcran + 5);
            if (Math.hypot(mx - c.ecranX, my - c.ecranY) <= razaClick && c.z < ceaMaiMicaAdancime) {
                ceaMaiMicaAdancime = c.z;
                gasit = c;
            }
        }
        if (gasit != null) focuseazaPeCorp(gasit);
    }

    // --- 2. RANDARE SCENA 3D ---

    private void actualizeazaPozitiiUnivers() {
        double zileJ2000 = Motor3D.calculeazaZileJ2000(dataSimulare);

        for (Corp c : corpuri) {
            if (c.tip == TipCorp.PLANETA || c.tip == TipCorp.COMETA || c.tip == TipCorp.ASTEROID) {
                Motor3D.actualizeazaPozitieKepler(c, zileJ2000);
            }
        }
        for (Corp c : corpuri) {
            if (c.tip == TipCorp.SATELIT) {
                Motor3D.actualizeazaPozitieKepler(c, zileJ2000);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        actualizeazaPozitiiUnivers();
        double camX = (corpUrmarit != null) ? corpUrmarit.localX : 0;
        double camY = (corpUrmarit != null) ? corpUrmarit.localY : 0;
        double camZ = (corpUrmarit != null) ? corpUrmarit.localZ : 0;
        deseneazaOrbite(g2d, camX, camY, camZ);
        deseneazaCorpuri(g2d, camX, camY, camZ);
        if (arataPanouControl) {
            deseneazaPanouControl(g2d);
        } else {
            g2d.setColor(new Color(150, 170, 190, 160));
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2d.drawString("Data: " + dataSimulare.format(FORMAT_DATA) + "  |  Apasa [H] pentru panou", 15, 25);
        }
        deseneazaPanouInfoCorp(g2d);
    }
    private void deseneazaOrbite(Graphics2D g2d, double camX, double camY, double camZ) {
        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;
        for (Corp c : corpuri) {
            if (c.tip != TipCorp.PLANETA && c.tip != TipCorp.SATELIT && c.tip != TipCorp.COMETA) continue;
            if (c.tip == TipCorp.SATELIT && zoom < 1.3) continue;
            if (c == corpUrmarit) g2d.setColor(new Color(0, 200, 150, 110));
            else if (c.tip == TipCorp.COMETA) g2d.setColor(new Color(45, 75, 95));
            else if (c.tip == TipCorp.PLANETA) g2d.setColor(new Color(45, 45, 52));
            else g2d.setColor(new Color(65, 65, 85));
            int segmente = (c.tip == TipCorp.SATELIT) ? 40 : 110;
            int[] punctX = new int[segmente];
            int[] punctY = new int[segmente];
            for (int i = 0; i < segmente; i++) {
                double t = (2 * Math.PI * i) / segmente;
                double[] pos = Motor3D.calculeazaPunctOrbita(c, t);
                double[] rot = Motor3D.rotesteCamera3D(pos[0] - camX, pos[1] - camY, pos[2] - camZ, unghiPlanX, unghiPlanZ);
                double scala = (Motor3D.DISTANTA_CAMERA / (Motor3D.DISTANTA_CAMERA + rot[2])) * zoom;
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
            boolean esteSteaIndepartata = (c.tip == TipCorp.STEA_FUNDAL || c.tip == TipCorp.STEA_CONSTELATIE);
            double relX = esteSteaIndepartata ? c.localX : c.localX - camX;
            double relY = esteSteaIndepartata ? c.localY : c.localY - camY;
            double relZ = esteSteaIndepartata ? c.localZ : c.localZ - camZ;
            double[] rot = Motor3D.rotesteCamera3D(relX, relY, relZ, unghiPlanX, unghiPlanZ);
            c.x = rot[0];
            c.y = rot[1];
            c.z = rot[2];
        }
// Liniile constelatiilor pe fundal
        if (arataConstelatii) {
            g2d.setColor(new Color(65, 105, 150, 75));
            for (Corp[] pereche : liniiConstelatii) {
                Corp s1 = pereche[0], s2 = pereche[1];
                if (Motor3D.DISTANTA_CAMERA + s1.z <= 100 || Motor3D.DISTANTA_CAMERA + s2.z <= 100) continue;
                double sc1 = Motor3D.DISTANTA_CAMERA / (Motor3D.DISTANTA_CAMERA + s1.z);
                double sc2 = Motor3D.DISTANTA_CAMERA / (Motor3D.DISTANTA_CAMERA + s2.z);
                g2d.drawLine(
                        centruX + (int) (s1.x * sc1), centruY + (int) (s1.y * sc1),
                        centruX + (int) (s2.x * sc2), centruY + (int) (s2.y * sc2)
                );
            }
        }
        List<Corp> ordineDesenare = new ArrayList<>(corpuri);
        ordineDesenare.sort(Comparator.comparingDouble((Corp c) -> c.z).reversed());
        for (Corp c : ordineDesenare) {
            if (Motor3D.DISTANTA_CAMERA + c.z <= 50) continue;
            boolean esteSteaIndepartata = (c.tip == TipCorp.STEA_FUNDAL || c.tip == TipCorp.STEA_CONSTELATIE);
            double factorZoom = esteSteaIndepartata ? 1.0 : zoom;
            double scala = (Motor3D.DISTANTA_CAMERA / (Motor3D.DISTANTA_CAMERA + c.z)) * factorZoom;
            c.ecranX = centruX + (int) (c.x * scala);
            c.ecranY = centruY + (int) (c.y * scala);
            c.razaEcran = Math.max(1, (int) (c.raza * scala));
            if (c.tip == TipCorp.COMETA) deseneazaCoadaCometei(g2d, c, camX, camY, camZ);
            if (c.areInele) deseneazaBandaInele3D(g2d, c, camX, camY, camZ, false);
            if (c.tip == TipCorp.STEA_CENTRALA) {
                deseneazaSoareCuCoroana(g2d, c);
            } else if (c.tip == TipCorp.PLANETA || c.tip == TipCorp.SATELIT || c.tip == TipCorp.COMETA) {
                deseneazaCorpCuIluminare(g2d, c);
            } else {
                g2d.setColor(c.culoare);
                g2d.fillOval(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran, c.razaEcran * 2, c.razaEcran * 2);
            }
            if (c.areInele) deseneazaBandaInele3D(g2d, c, camX, camY, camZ, true);
            if (c.tip == TipCorp.STEA_CONSTELATIE && arataConstelatii && c.nume != null) {
                g2d.setColor(new Color(120, 160, 205, 155));
                g2d.setFont(new Font("SansSerif", Font.ITALIC, 10));
                g2d.drawString(c.nume, c.ecranX + 5, c.ecranY + 3);
            }
            if (esteSteaIndepartata || c.tip == TipCorp.ASTEROID) continue;
            if (c == corpUrmarit && c.tip != TipCorp.STEA_CENTRALA) {
                g2d.setColor(new Color(0, 255, 180, 150));
                g2d.drawOval(c.ecranX - c.razaEcran - 4, c.ecranY - c.razaEcran - 4,
                        (c.razaEcran + 4) * 2, (c.razaEcran + 4) * 2);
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
    private BufferedImage randareSferaTexturata(Corp c) {
        int r = Math.min(c.razaEcran, 260);
        int dim = r * 2;
        BufferedImage sferaImg = new BufferedImage(dim, dim, BufferedImage.TYPE_INT_ARGB);
        BufferedImage tex = c.texturaImg;
        int texW = tex.getWidth();
        int texH = tex.getHeight();
        for (int py = 0; py < dim; py++) {
            double ny = (py - r + 0.5) / r;
            double ny2 = ny * ny;
            if (ny2 > 1.0) continue;
            double lat = Math.asin(Math.max(-1.0, Math.min(1.0, ny)));
            int v = (int) (((lat / Math.PI) + 0.5) * (texH - 1));
            for (int px = 0; px < dim; px++) {
                double nx = (px - r + 0.5) / r;
                double d2 = nx * nx + ny2;
                if (d2 > 1.0) continue;
                double nz = Math.sqrt(1.0 - d2);
                double lon = Math.atan2(nx, nz) + c.rotatieAxa;
                double uNorm = (lon / (2.0 * Math.PI)) % 1.0;
                if (uNorm < 0) uNorm += 1.0;
                int u = (int) (uNorm * (texW - 1));
                int rgb = tex.getRGB(u, v);
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;
// Efect sferic 3D pe margini, pastrand textura clara si luminoasa peste tot
                double lumina = (c.tip == TipCorp.STEA_CENTRALA) ? (0.80 + 0.30 * nz) : (0.55 + 0.55 * nz);
                int alpha = (d2 > 0.96) ? (int) (255 * ((1.0 - d2) / 0.04)) : 255;
                int rOut = Math.min(255, (int) (red * lumina));
                int gOut = Math.min(255, (int) (green * lumina));
                int bOut = Math.min(255, (int) (blue * lumina));
                sferaImg.setRGB(px, py, (alpha << 24) | (rOut << 16) | (gOut << 8) | bOut);
            }
        }
        return sferaImg;
    }
    private void deseneazaBandaInele3D(Graphics2D g2d, Corp planeta, double camX, double camY, double camZ, boolean parteFata) {
        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;
        int segmente = 72;
        double rInt = planeta.raza * planeta.inelIntFactor;
        double rExt = planeta.raza * planeta.inelExtFactor;
        double distSoare = Math.hypot(planeta.localX, Math.hypot(planeta.localY, planeta.localZ));
        double sunToPlanetX = (distSoare > 0.1) ? planeta.localX / distSoare : 1.0;
        double sunToPlanetY = (distSoare > 0.1) ? planeta.localY / distSoare : 0.0;
        double sunToPlanetZ = (distSoare > 0.1) ? planeta.localZ / distSoare : 0.0;
        for (int i = 0; i < segmente; i++) {
            double t1 = (2 * Math.PI * i) / segmente;
            double t2 = (2 * Math.PI * (i + 1)) / segmente;
            double[] pInt1 = Motor3D.punctPeInel3D(planeta, rInt, t1);
            double[] pExt1 = Motor3D.punctPeInel3D(planeta, rExt, t1);
            double[] pExt2 = Motor3D.punctPeInel3D(planeta, rExt, t2);
            double[] pInt2 = Motor3D.punctPeInel3D(planeta, rInt, t2);
            double[] rotInt1 = Motor3D.rotesteCamera3D(planeta.localX + pInt1[0] - camX, planeta.localY + pInt1[1] - camY, planeta.localZ + pInt1[2] - camZ, unghiPlanX, unghiPlanZ);
            double[] rotExt1 = Motor3D.rotesteCamera3D(planeta.localX + pExt1[0] - camX, planeta.localY + pExt1[1] - camY, planeta.localZ + pExt1[2] - camZ, unghiPlanX, unghiPlanZ);
            double[] rotExt2 = Motor3D.rotesteCamera3D(planeta.localX + pExt2[0] - camX, planeta.localY + pExt2[1] - camY, planeta.localZ + pExt2[2] - camZ, unghiPlanX, unghiPlanZ);
            double[] rotInt2 = Motor3D.rotesteCamera3D(planeta.localX + pInt2[0] - camX, planeta.localY + pInt2[1] - camY, planeta.localZ + pInt2[2] - camZ, unghiPlanX, unghiPlanZ);
            double zMediuSegment = (rotInt1[2] + rotExt1[2] + rotExt2[2] + rotInt2[2]) * 0.25;
            if ((zMediuSegment < planeta.z) != parteFata) continue;
            if (Motor3D.DISTANTA_CAMERA + zMediuSegment <= 50) continue;
            double midLocalX = (pInt1[0] + pExt2[0]) * 0.5;
            double midLocalY = (pInt1[1] + pExt2[1]) * 0.5;
            double midLocalZ = (pInt1[2] + pExt2[2]) * 0.5;
            double proiectiePeUmbra = midLocalX * sunToPlanetX + midLocalY * sunToPlanetY + midLocalZ * sunToPlanetZ;
            boolean inUmbraPlanetei = false;
            if (proiectiePeUmbra > 0) {
                double perpX = midLocalX - proiectiePeUmbra * sunToPlanetX;
                double perpY = midLocalY - proiectiePeUmbra * sunToPlanetY;
                double perpZ = midLocalZ - proiectiePeUmbra * sunToPlanetZ;
                if (Math.hypot(perpX, Math.hypot(perpY, perpZ)) < planeta.raza * 0.98) inUmbraPlanetei = true;
            }
            double s1 = (Motor3D.DISTANTA_CAMERA / (Motor3D.DISTANTA_CAMERA + rotInt1[2])) * zoom;
            double s2 = (Motor3D.DISTANTA_CAMERA / (Motor3D.DISTANTA_CAMERA + rotExt1[2])) * zoom;
            double s3 = (Motor3D.DISTANTA_CAMERA / (Motor3D.DISTANTA_CAMERA + rotExt2[2])) * zoom;
            double s4 = (Motor3D.DISTANTA_CAMERA / (Motor3D.DISTANTA_CAMERA + rotInt2[2])) * zoom;
            Path2D.Double banda = new Path2D.Double();
            banda.moveTo(centruX + rotInt1[0] * s1, centruY + rotInt1[1] * s1);
            banda.lineTo(centruX + rotExt1[0] * s2, centruY + rotExt1[1] * s2);
            banda.lineTo(centruX + rotExt2[0] * s3, centruY + rotExt2[1] * s3);
            banda.lineTo(centruX + rotInt2[0] * s4, centruY + rotInt2[1] * s4);
            banda.closePath();
            if (inUmbraPlanetei) {
                g2d.setColor(new Color(20, 20, 25, 190));
            } else {
                int mod = (i % 2 == 0) ? 0 : -12;
                g2d.setColor(new Color(
                        Math.max(0, planeta.culoareInel.getRed() + mod),
                        Math.max(0, planeta.culoareInel.getGreen() + mod),
                        Math.max(0, planeta.culoareInel.getBlue() + mod),
                        planeta.culoareInel.getAlpha()
                ));
            }
            g2d.fill(banda);
        }
    }
    private void deseneazaSoareCuCoroana(Graphics2D g2d, Corp soare) {
        int razaCoroana = soare.razaEcran * 3;
        Point2D centru = new Point2D.Float(soare.ecranX, soare.ecranY);
        float[] fractiuni = {0.0f, 0.32f, 0.65f, 1.0f};
        Color[] culori = {
                new Color(255, 255, 220, 255),
                new Color(255, 210, 50, 200),
                new Color(255, 140, 0, 70),
                new Color(255, 100, 0, 0)
        };
        g2d.setPaint(new RadialGradientPaint(centru, Math.max(1, razaCoroana), fractiuni, culori));
        g2d.fillOval(soare.ecranX - razaCoroana, soare.ecranY - razaCoroana, razaCoroana * 2, razaCoroana * 2);
        if (soare.texturaImg != null && soare.razaEcran >= 4) {
            BufferedImage sferaSoare = randareSferaTexturata(soare);
            g2d.drawImage(sferaSoare, soare.ecranX - soare.razaEcran, soare.ecranY - soare.razaEcran,
                    soare.razaEcran * 2, soare.razaEcran * 2, null);
        }
    }
    private void deseneazaCorpCuIluminare(Graphics2D g2d, Corp c) {
        boolean inEclipsa = Motor3D.esteInEclipsa(c);
        if (c.razaEcran <= 2) {
            g2d.setColor(inEclipsa ? c.culoare.darker().darker() : c.culoare);
            g2d.fillOval(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran, c.razaEcran * 2, c.razaEcran * 2);
            return;
        }
        double dist = Math.hypot(c.localX, Math.hypot(c.localY, c.localZ));
        if (dist < 0.001) return;
        double[] dirLumina = Motor3D.rotesteCamera3D(-c.localX / dist, -c.localY / dist, -c.localZ / dist, unghiPlanX, unghiPlanZ);
        if (c.culoareAtmosfera != null && c.razaEcran >= 5) {
            deseneazaHalouAtmosfera(g2d, c, dirLumina);
        }
// Daca are textura, randam harta sferica luminoasa; altfel pastram shader-ul procedural cu noapte
        if (c.texturaImg != null && c.razaEcran >= 5) {
            BufferedImage sfera = randareSferaTexturata(c);
            g2d.drawImage(sfera, c.ecranX - c.razaEcran, c.ecranY - c.razaEcran,
                    c.razaEcran * 2, c.razaEcran * 2, null);
            return;
        }
        Shape formaSfera = new Ellipse2D.Double(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran,
                c.razaEcran * 2, c.razaEcran * 2);
        float focusX = (float) (c.ecranX + dirLumina[0] * c.razaEcran * 0.58);
        float focusY = (float) (c.ecranY + dirLumina[1] * c.razaEcran * 0.58);
        float factorFaza = (float) (1.22 - dirLumina[2] * 0.42);
        float razaLumina = Math.max(3.0f, c.razaEcran * 1.55f * factorFaza);
        Color highlight = new Color(
                Math.min(255, c.culoare.getRed() + 65),
                Math.min(255, c.culoare.getGreen() + 65),
                Math.min(255, c.culoare.getBlue() + 65)
        );
        Color noapte = new Color(
                (int) (c.culoare.getRed() * (inEclipsa ? 0.05 : 0.12)),
                (int) (c.culoare.getGreen() * (inEclipsa ? 0.05 : 0.12)),
                (int) (c.culoare.getBlue() * (inEclipsa ? 0.05 : 0.15))
        );
        g2d.setPaint(new RadialGradientPaint(
                new Point2D.Float(c.ecranX, c.ecranY), razaLumina,
                new Point2D.Float(focusX, focusY),
                new float[]{0.0f, 0.55f, 1.0f},
                new Color[]{highlight, c.culoare, noapte},
                MultipleGradientPaint.CycleMethod.NO_CYCLE
        ));
        g2d.fill(formaSfera);
    }
    private void deseneazaHalouAtmosfera(Graphics2D g2d, Corp c, double[] dirLumina) {
        int grosimeAtm = Math.max(2, (int) (c.razaEcran * 0.24));
        int razaTot = c.razaEcran + grosimeAtm;
        float offsetX = (float) (dirLumina[0] * grosimeAtm * 0.45);
        float offsetY = (float) (dirLumina[1] * grosimeAtm * 0.45);
        Point2D centru = new Point2D.Float(c.ecranX + offsetX, c.ecranY + offsetY);
        float raportInterior = (float) c.razaEcran / razaTot;
        if (raportInterior >= 0.98f) return;
        float[] fractiuni = {raportInterior, Math.min(0.99f, raportInterior + (1f - raportInterior) * 0.4f), 1.0f};
        Color[] culori = {
                new Color(c.culoareAtmosfera.getRed(), c.culoareAtmosfera.getGreen(), c.culoareAtmosfera.getBlue(), 135),
                new Color(c.culoareAtmosfera.getRed(), c.culoareAtmosfera.getGreen(), c.culoareAtmosfera.getBlue(), 45),
                new Color(c.culoareAtmosfera.getRed(), c.culoareAtmosfera.getGreen(), c.culoareAtmosfera.getBlue(), 0)
        };
        g2d.setPaint(new RadialGradientPaint(centru, razaTot, fractiuni, culori));
        g2d.fillOval((int) (c.ecranX + offsetX - razaTot), (int) (c.ecranY + offsetY - razaTot), razaTot * 2, razaTot * 2);
    }
    private void deseneazaCoadaCometei(Graphics2D g2d, Corp cometa, double camX, double camY, double camZ) {
        double distSoare = Math.hypot(cometa.localX, Math.hypot(cometa.localY, cometa.localZ));
        if (distSoare < 1.0) return;
        double dirX = cometa.localX / distSoare;
        double dirY = cometa.localY / distSoare;
        double dirZ = cometa.localZ / distSoare;
        double intensitate = Math.max(0.15, Math.min(1.0, 160.0 / distSoare));
        double lungimeCoada3D = 25.0 + 130.0 * intensitate;
        double[] rotCapat = Motor3D.rotesteCamera3D(
                (cometa.localX + dirX * lungimeCoada3D) - camX,
                (cometa.localY + dirY * lungimeCoada3D) - camY,
                (cometa.localZ + dirZ * lungimeCoada3D) - camZ,
                unghiPlanX, unghiPlanZ
        );
        if (Motor3D.DISTANTA_CAMERA + rotCapat[2] <= 50) return;
        double scalaCapat = (Motor3D.DISTANTA_CAMERA / (Motor3D.DISTANTA_CAMERA + rotCapat[2])) * zoom;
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
        g2d.setPaint(new GradientPaint(
                cometa.ecranX, cometa.ecranY, new Color(180, 240, 255, alpha),
                ecranCapatX, ecranCapatY, new Color(100, 180, 255, 0)
        ));
        g2d.fillPolygon(polyX, polyY, 3);
    }
    // --- 3. PANOURI HUD ---
    private void deseneazaPanouControl(Graphics2D g2d) {
        int x = 15, y = 15, latime = 305, inaltime = 292;
        g2d.setColor(new Color(15, 20, 30, 205));
        g2d.fillRoundRect(x, y, latime, inaltime, 12, 12);
        g2d.setColor(new Color(100, 140, 180, 120));
        g2d.drawRoundRect(x, y, latime, inaltime, 12, 12);
// Ceas astronomic live
        g2d.setColor(new Color(255, 220, 110));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Data: " + dataSimulare.format(FORMAT_DATA), x + 14, y + 25);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.setColor(zilePeCadru == 0 ? new Color(255, 120, 100) : new Color(0, 255, 180));
        String stareTimp = (zilePeCadru == 0)
                ? "PAUZA"
                : String.format("Pas: %.2f zile/cadru", zilePeCadru);
        g2d.drawString(String.format("%s  |  Zoom: %.2fx", stareTimp, zoom), x + 14, y + 47);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        int randY = y + 74;
        int pas = 19;
        deseneazaRandComanda(g2d, x + 14, randY, "Left-Click + Drag:", "Rotire plan 3D");
        deseneazaRandComanda(g2d, x + 14, randY + pas, "Left-Click corp:", "Urmarire (Focus)");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 2, "Right-Click:", "Revenire la Soare");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 3, "Double-Click / ESC:", "Full Screen On / Off");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 4, "Rotita mouse:", "Zoom In / Out");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 5, "PageUp / PageDown:", "Timp inainte / inapoi");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 6, "Tasta D / Tasta T:", "Alege data / Azi");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 7, "Tasta C / Tasta H:", "Constelatii / Ascunde HUD");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 8, "Space / Tasta R:", "Pauza / Reset complet");
        g2d.setColor(new Color(130, 170, 210));
        g2d.setFont(new Font("SansSerif", Font.ITALIC, 11));
        g2d.drawString(statusTexturi, x + 14, randY + pas * 9 + 6);
    }
    private void deseneazaRandComanda(Graphics2D g2d, int x, int y, String tasta, String descriere) {
        g2d.setColor(new Color(140, 195, 255));
        g2d.drawString(tasta, x, y);
        g2d.setColor(new Color(200, 210, 220));
        g2d.drawString(descriere, x + 132, y);
    }
    private void deseneazaPanouInfoCorp(Graphics2D g2d) {
        if (corpUrmarit == null) return;
        int x = getWidth() - PANOU_INFO_LATIME - 15;
        int y = 15;
        g2d.setColor(new Color(15, 20, 30, 205));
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
        if (zilePeCadru != 0) {
            long secundeDeAdaugat = (long) (zilePeCadru * 86400.0);
            dataSimulare = dataSimulare.plusSeconds(secundeDeAdaugat);
            for (Corp c : corpuri) {
                c.rotatieAxa += c.vitezaRotatieAxa * Math.signum(zilePeCadru);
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
            fereastra.add(new SistemSolar3D());
            fereastra.setVisible(true);
        });
    }
}