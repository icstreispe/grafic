package ss;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static ss.TipCorp.STEA_CONSTELATIE;
import static ss.TipCorp.STEA_FUNDAL;

public class SistemSolar3D18 extends JPanel implements ActionListener {

    private static final double DISTANTA_CAMERA = 950.0;
    private static final int PANOU_INFO_LATIME = 290;
    private static final int PANOU_INFO_INALTIME = 205;

    private final List<Corp> corpuri = new ArrayList<>();
    private final Timer timer;

    private double zoom = 1.0;
    private double unghiPlanX = 0.45;
    private double unghiPlanZ = 0.0;
    private double multiplicatorViteza = 0.1;
    private int ultimulMouseX, ultimulMouseY;
    private boolean aFostDrag = false;
    private boolean arataPanouControl = true;
    private volatile String statusTexturi = "Se incarca texturile...";

    private Corp corpUrmarit;
    private JComboBox<Corp> comboSelectieCorp;
    private boolean actualizareInternaCombo = false;
    private boolean esteFullScreen = false;
    private Rectangle dimensiuneAnterioara;

    private final List<Corp[]> liniiConstelatii = new ArrayList<>();
    private boolean arataConstelatii = true; // Tasta C aprinde/stinge liniile si numele constelatiilor


    public SistemSolar3D18() {
        setBackground(Color.BLACK);
        setFocusable(true);
        setLayout(null);

        initializeazaUnivers();
        incarcaTexturiAsincron();
        configureazaComboSelectie();
        configureazaControale();

        timer = new Timer(16, this);
        timer.start();
    }

    // --- 1. INITIALIZARE DATE SI TEXTURI ---

    private void initializeazaUnivers() {
        //genereazaSteleFundal(400);
        genereazaCerReal();

        String bazaUrl = "https://solarsystemscope.com";

        Corp soare = new Corp("Soare", "Stea (Tip G2V)", TipCorp.STEA_CENTRALA, 0, 0, 28, 0, 0.008, 0,
                "0 UA (Centru)", "230 mil. ani (galactic)", Color.YELLOW, null);
        soare.seteazaTextura("sun.jpg", bazaUrl + "2k_sun.jpg");

        Corp mercur = new Corp("Mercur", "Planeta telurica", TipCorp.PLANETA, 65, 0.206, 4, 0.047, 0.005, 7.0,
                "0.39 UA (57.9 mil. km)", "88 zile", new Color(165, 160, 155), null);
        mercur.seteazaTextura("mercury.jpg", bazaUrl + "2k_mercury.jpg");

        Corp venus = new Corp("Venus", "Planeta telurica", TipCorp.PLANETA, 95, 0.007, 7, 0.035, -0.003, 3.4,
                "0.72 UA (108.2 mil. km)", "225 zile", new Color(245, 190, 95), null);
        venus.culoareAtmosfera = new Color(255, 215, 130);
        venus.seteazaTextura("venus.jpg", bazaUrl + "2k_venus_atmosphere.jpg");

        Corp pamant = new Corp("Pamant", "Planeta telurica", TipCorp.PLANETA, 140, 0.017, 8, 0.029, 0.035, 0.0,
                "1.00 UA (149.6 mil. km)", "365.25 zile", new Color(65, 135, 235), null);
        pamant.culoareAtmosfera = new Color(110, 195, 255);
        pamant.seteazaTextura("earth.png", bazaUrl + "2k_earth_daymap.jpg");

        Corp marte = new Corp("Marte", "Planeta telurica", TipCorp.PLANETA, 190, 0.093, 6, 0.024, 0.033, 1.85,
                "1.52 UA (227.9 mil. km)", "687 zile", new Color(205, 75, 50), null);
        marte.culoareAtmosfera = new Color(235, 120, 85);
        marte.seteazaTextura("mars.jpg", bazaUrl + "2k_mars.jpg");

        Corp ceres = new Corp("Ceres", "Planeta pitica (Centura)", TipCorp.PLANETA, 226, 0.076, 2.5, 0.018, 0.04, 10.6,
                "2.77 UA (414 mil. km)", "4.6 ani", new Color(165, 160, 155), null);

        Corp jupiter = new Corp("Jupiter", "Gigant gazos", TipCorp.PLANETA, 275, 0.049, 18, 0.013, 0.075, 1.3,
                "5.20 UA (778.5 mil. km)", "11.86 ani", new Color(224, 158, 92), null);
        jupiter.culoareAtmosfera = new Color(240, 185, 125);
        jupiter.seteazaTextura("jupiter.jpg", bazaUrl + "2k_jupiter.jpg");

        Corp saturn = new Corp("Saturn", "Gigant gazos", TipCorp.PLANETA, 360, 0.056, 15, 0.009, 0.068, 2.48,
                "9.58 UA (1.43 mld. km)", "29.45 ani", new Color(232, 198, 132), null);
        saturn.culoareAtmosfera = new Color(245, 215, 155);
        saturn.configureazaInele(26.7, 1.35, 2.35, new Color(225, 200, 150, 175));
        saturn.seteazaTextura("saturn.png", bazaUrl + "2k_saturn.jpg");

        Corp uranus = new Corp("Uranus", "Gigant de gheata", TipCorp.PLANETA, 440, 0.046, 11, 0.006, -0.05, 0.77,
                "19.20 UA (2.87 mld. km)", "84 ani", new Color(115, 205, 225), null);
        uranus.culoareAtmosfera = new Color(155, 235, 250);
        uranus.configureazaInele(97.8, 1.55, 1.85, new Color(160, 215, 235, 110));
        uranus.seteazaTextura("uranus.jpg", bazaUrl + "2k_uranus.jpg");

        Corp neptun = new Corp("Neptun", "Gigant de gheata", TipCorp.PLANETA, 505, 0.010, 11, 0.005, 0.052, 1.77,
                "30.05 UA (4.50 mld. km)", "164.8 ani", new Color(55, 105, 235), null);
        neptun.culoareAtmosfera = new Color(95, 155, 255);
        neptun.seteazaTextura("neptune.jpg", bazaUrl + "2k_neptune.jpg");

        Corp pluto = new Corp("Pluto", "Planeta pitica (Kuiper)", TipCorp.PLANETA, 565, 0.249, 3.5, 0.004, 0.015, 17.16,
                "39.48 UA (5.91 mld. km)", "248 ani", new Color(195, 175, 155), null);
        Corp eris = new Corp("Eris", "Planeta pitica (Dispersat)", TipCorp.PLANETA, 650, 0.44, 3.4, 0.003, 0.02, 44.0,
                "67.78 UA (10.1 mld. km)", "558 ani", new Color(215, 225, 240), null);

        Corp halley = new Corp("Cometa Halley", "Cometa periodica", TipCorp.COMETA, 310, 0.92, 3.0, 0.008, 0.03, 18.0,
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

        Corp luna = new Corp("Luna", "Satelit natural", TipCorp.SATELIT, 18, 0.055, 2.5, 0.12, 0.01, 5.14,
                "384,400 km (de Pamant)", "27.3 zile", new Color(195, 195, 200), pamant);
        luna.seteazaTextura("moon.jpg", bazaUrl + "2k_moon.jpg");
        corpuri.add(luna);

        Corp io = new Corp("Io", "Satelit galileean", TipCorp.SATELIT, 25, 0.004, 2.2, 0.16, 0.02, 0.05,
                "421,700 km (de Jupiter)", "1.77 zile", new Color(240, 215, 110), jupiter);
        corpuri.add(io);
        io.seteazaTextura("io.png", bazaUrl + "?");
        Corp europa = new Corp("Europa", "Satelit galileean", TipCorp.SATELIT, 31, 0.009, 2.0, 0.12, 0.02, 0.47,
                "671,000 km (de Jupiter)", "3.55 zile", new Color(220, 215, 205), jupiter);
        corpuri.add(europa);
        europa.seteazaTextura("europa.jpg", bazaUrl + "?");
        Corp ganimede = new Corp("Ganymede", "Satelit galileean", TipCorp.SATELIT, 38, 0.001, 3.2, 0.08, 0.02, 0.20,
                "1,070,400 km (de Jupiter)", "7.15 zile", new Color(175, 165, 155), jupiter);
        corpuri.add(ganimede);
        ganimede.seteazaTextura("ganymede.jpg", bazaUrl + "?");
        Corp callisto = new Corp("Callisto", "Satelit galileean", TipCorp.SATELIT, 45, 0.007, 2.8, 0.05, 0.02, 0.19,
                "1,882,700 km (de Jupiter)", "16.69 zile", new Color(145, 135, 125), jupiter);
        corpuri.add(callisto);
        callisto.seteazaTextura("callisto.jpg", bazaUrl + "callisto.jpg");
        Corp titan = new Corp("Titan", "Satelit major", TipCorp.SATELIT, 38, 0.029, 3.0, 0.07, 0.02, 26.7,
                "1,221,870 km (de Saturn)", "15.95 zile", new Color(235, 175, 80), saturn);
        titan.culoareAtmosfera = new Color(255, 195, 95);
        titan.seteazaTextura("titan.png", bazaUrl + "?");
        corpuri.add(titan);
        Corp enceladus = new Corp("Enceladus", "Satelit inghetat", TipCorp.SATELIT, 29, 0.005, 1.8, 0.13, 0.02, 26.7,
                "238,000 km (de Saturn)", "1.37 zile", new Color(240, 248, 255), saturn);
        corpuri.add(enceladus);
        enceladus.seteazaTextura("enceladus.jpg", bazaUrl+"?");
        corpuri.add(new Corp("Triton", "Satelit retrograd", TipCorp.SATELIT, 24, 0.000, 2.6, -0.09, 0.02, 23.0,
                "354,760 km (de Neptun)", "5.88 zile (retrograd)", new Color(195, 215, 235), neptun));
    }
    // Descarca si salveaza texturile in folderul local 'texturi/' intr-un thread separat
    private void incarcaTexturiAsincron() {
        new Thread(() -> {
            File folderCache = new File("texturi");
            if (!folderCache.exists()) {
                folderCache.mkdirs();
            }
            int incarcate = 0;
            int total = 0;
            for (Corp c : corpuri) {
                if (c.fisierTextura == null) continue;
                total++;
                try {
                    File fisierLocal = new File(folderCache, c.fisierTextura);
                    BufferedImage img;
                    if (fisierLocal.exists()) {
                        img = ImageIO.read(fisierLocal);
                    } else {
                        URL url = URI.create(c.urlTextura).toURL();
                        img = ImageIO.read(url);
                        if (img != null) {
                            ImageIO.write(img, "jpg", fisierLocal);
                        }
                    }
                    if (img != null) {
// Redimensionam la 512x256 pentru randare rapida la 60 FPS
                        c.texturaImg = redimensioneazaTextura(img, 512, 256);
                        incarcate++;
                        statusTexturi = String.format("Texturi HD: %d/%d", incarcate, total);
                        repaint();
                    }
                } catch (Exception ignored) {
// Daca nu este internet, ramane shader-ul 3D procedural
                }
            }
            statusTexturi = (incarcate > 0)
                    ? String.format("Texturi HD active (%d/%d)", incarcate, total)
                    : "Mod procedural 3D (offline)";
            repaint();
        }, "Loader-Texturi").start();
    }
    private BufferedImage redimensioneazaTextura(BufferedImage src, int w, int h) {
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return dst;
    }
    private void configureazaComboSelectie() {
        comboSelectieCorp = new JComboBox<>();
        comboSelectieCorp.setFocusable(false);
        comboSelectieCorp.setBackground(new Color(28, 36, 52));
        comboSelectieCorp.setForeground(Color.WHITE);
        comboSelectieCorp.setFont(new Font("SansSerif", Font.BOLD, 12));
        for (Corp c : corpuri) {
            if (c.tip != STEA_FUNDAL && c.tip != TipCorp.ASTEROID) {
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
        if ((tinta.tip == TipCorp.PLANETA || tinta.tip == TipCorp.COMETA) && zoom < 2.8) {
            zoom = 3.8;
        } else if (tinta.tip == TipCorp.SATELIT && zoom < 5.0) {
            zoom = 6.5;
        }
        requestFocusInWindow();
        repaint();
    }
    // --- HARTA STELARA REALA (COORDONATE ECUATORIALE -> ECLIPTICA 3D) ---

    private void genereazaCerReal() {
        // 1. Constelatiile principale (stele reale cu RA in ore, Dec in grade, magnitudine si culoare spectrala)
        // ORION
        Corp betelgeuse = adaugaSteaReala("Betelgeuse", 5.919, 7.407, 0.45, new Color(255, 190, 140));
        Corp rigel      = adaugaSteaReala("Rigel", 5.242, -8.201, 0.18, new Color(185, 215, 255));
        Corp bellatrix  = adaugaSteaReala(null, 5.418, 6.349, 1.64, new Color(200, 220, 255));
        Corp saiph      = adaugaSteaReala(null, 5.795, -9.669, 2.07, new Color(200, 220, 255));
        Corp alnitak    = adaugaSteaReala(null, 5.679, -1.942, 1.74, new Color(195, 220, 255));
        Corp alnilam    = adaugaSteaReala(null, 5.603, -1.201, 1.69, new Color(195, 220, 255));
        Corp mintaka    = adaugaSteaReala(null, 5.533, -0.299, 2.25, new Color(195, 220, 255));
        leagaStele(betelgeuse, bellatrix, mintaka, alnilam, alnitak, saiph, rigel, mintaka);
        leagaStele(betelgeuse, alnitak);

        // CANIS MAJOR (Sirius - cea mai stralucitoare stea de pe cer)
        Corp sirius = adaugaSteaReala("Sirius", 6.752, -16.716, -1.46, new Color(210, 230, 255));
        Corp adhara = adaugaSteaReala(null, 6.977, -28.972, 1.50, new Color(200, 220, 255));
        Corp wezen  = adaugaSteaReala(null, 7.139, -26.393, 1.83, new Color(255, 245, 210));
        Corp mirzam = adaugaSteaReala(null, 6.378, -17.955, 1.98, new Color(200, 220, 255));
        leagaStele(mirzam, sirius, wezen, adhara);

        // URSA MARE (Carul Mare)
        Corp dubhe  = adaugaSteaReala("Ursa Mare", 11.062, 61.751, 1.81, new Color(255, 220, 175));
        Corp merak  = adaugaSteaReala(null, 11.030, 56.382, 2.34, new Color(235, 242, 255));
        Corp phecda = adaugaSteaReala(null, 11.897, 53.694, 2.41, new Color(235, 242, 255));
        Corp megrez = adaugaSteaReala(null, 12.257, 57.032, 3.32, new Color(235, 242, 255));
        Corp alioth = adaugaSteaReala(null, 12.900, 55.959, 1.76, new Color(235, 242, 255));
        Corp mizar  = adaugaSteaReala(null, 13.398, 54.925, 2.23, new Color(235, 242, 255));
        Corp alkaid = adaugaSteaReala(null, 13.792, 49.313, 1.85, new Color(200, 220, 255));
        leagaStele(dubhe, merak, phecda, megrez, dubhe);
        leagaStele(megrez, alioth, mizar, alkaid);

        // URSA MICA & STEAUA POLARA (Polaris)
        Corp polaris = adaugaSteaReala("Polaris", 2.530, 89.264, 1.97, new Color(255, 245, 215));
        Corp yildun  = adaugaSteaReala(null, 17.536, 86.586, 4.35, new Color(235, 242, 255));
        Corp kochab  = adaugaSteaReala(null, 14.845, 74.155, 2.07, new Color(255, 200, 150));
        Corp pherkad = adaugaSteaReala(null, 15.345, 71.834, 3.00, new Color(235, 242, 255));
        leagaStele(polaris, yildun, kochab, pherkad, yildun);

        // CASSIOPEIA (W-ul caracteristic)
        Corp schedar = adaugaSteaReala("Cassiopeia", 0.675, 56.537, 2.24, new Color(255, 210, 165));
        Corp caph    = adaugaSteaReala(null, 0.152, 59.149, 2.28, new Color(255, 245, 220));
        Corp gammaC  = adaugaSteaReala(null, 0.945, 60.716, 2.15, new Color(195, 220, 255));
        Corp ruchbah = adaugaSteaReala(null, 1.430, 60.235, 2.68, new Color(235, 242, 255));
        Corp segin   = adaugaSteaReala(null, 1.906, 63.670, 3.35, new Color(200, 220, 255));
        leagaStele(caph, schedar, gammaC, ruchbah, segin);

        // TAUR (Aldebaran & Pleiadele - pe planul eclipticii)
        Corp aldebaran = adaugaSteaReala("Aldebaran (Taur)", 4.598, 16.509, 0.87, new Color(255, 185, 130));
        Corp elnath    = adaugaSteaReala(null, 5.438, 28.607, 1.65, new Color(200, 220, 255));
        Corp zetaTau   = adaugaSteaReala(null, 5.627, 21.142, 2.97, new Color(200, 220, 255));
        Corp pleiade   = adaugaSteaReala("Pleiadele", 3.790, 24.105, 1.60, new Color(185, 215, 255));
        leagaStele(elnath, aldebaran, zetaTau);

        // GEMENI (Castor & Pollux - pe planul eclipticii)
        Corp castor = adaugaSteaReala("Castor", 7.576, 31.888, 1.58, new Color(235, 242, 255));
        Corp pollux = adaugaSteaReala("Pollux (Gemeni)", 7.755, 28.026, 1.16, new Color(255, 215, 170));
        Corp alhena = adaugaSteaReala(null, 6.628, 16.399, 1.93, new Color(235, 242, 255));
        leagaStele(castor, pollux, alhena);

        // LEU (Regulus - pe planul eclipticii)
        Corp regulus = adaugaSteaReala("Regulus (Leu)", 10.139, 11.967, 1.36, new Color(200, 220, 255));
        Corp algieba = adaugaSteaReala(null, 10.332, 19.841, 2.01, new Color(255, 215, 165));
        Corp denebola = adaugaSteaReala(null, 11.817, 14.572, 2.14, new Color(235, 242, 255));
        leagaStele(regulus, algieba, denebola, regulus);

        // SCORPION (Antares - pe planul eclipticii)
        Corp antares  = adaugaSteaReala("Antares (Scorpion)", 16.490, -26.432, 1.06, new Color(255, 145, 110));
        Corp graffias = adaugaSteaReala(null, 16.090, -19.805, 2.56, new Color(200, 220, 255));
        Corp shaula   = adaugaSteaReala(null, 17.560, -37.103, 1.62, new Color(195, 220, 255));
        leagaStele(graffias, antares, shaula);

        // TRIUNGHIUL DE VARA (Vega, Deneb, Altair)
        Corp vega   = adaugaSteaReala("Vega (Lira)", 18.615, 38.783, 0.03, new Color(210, 230, 255));
        Corp deneb  = adaugaSteaReala("Deneb (Lebada)", 20.690, 45.280, 1.25, new Color(225, 238, 255));
        Corp altair = adaugaSteaReala("Altair (Vulturul)", 19.846, 8.868, 0.76, new Color(235, 242, 255));
        leagaStele(vega, deneb, altair, vega);

        // CRUCEA SUDULUI (Crux)
        Corp acrux  = adaugaSteaReala("Crucea Sudului", 12.443, -63.099, 0.77, new Color(195, 220, 255));
        Corp gacrux = adaugaSteaReala(null, 12.519, -57.113, 1.59, new Color(255, 175, 130));
        Corp mimosa = adaugaSteaReala(null, 12.795, -59.688, 1.25, new Color(195, 220, 255));
        Corp imai   = adaugaSteaReala(null, 12.252, -58.748, 2.79, new Color(200, 220, 255));
        leagaStele(acrux, gacrux);
        leagaStele(mimosa, imai);

        // Stele izolate celebre
        adaugaSteaReala("Canopus", 6.399, -52.695, -0.74, new Color(245, 248, 255));
        adaugaSteaReala("Arcturus", 14.261, 19.182, -0.05, new Color(255, 205, 155));
        adaugaSteaReala("Capella", 5.278, 45.997, 0.08, new Color(255, 235, 185));
        adaugaSteaReala("Spica (Fecioara)", 13.419, -11.161, 0.98, new Color(195, 220, 255));

        // 2. Generam banda Calei Lactee (650 stele fine concentrate de-a lungul planului galactic)
        generazaCaleaLactee(650);
    }

    // Converteste coordonatele astronomice (RA ore, Dec grade) in coordonate 3D ecliptice
    private Corp adaugaSteaReala(String nume, double raOre, double decGrade, double magnitudine, Color culoare) {
        double raRad = Math.toRadians(raOre * 15.0);
        double decRad = Math.toRadians(decGrade);
        double r = 2800.0;

        // 1. Coordonate 3D ecuatoriale
        double xEq = r * Math.cos(decRad) * Math.cos(raRad);
        double yEq = r * Math.sin(decRad);
        double zEq = r * Math.cos(decRad) * Math.sin(raRad);

        // 2. Rotim cu oblicitatea eclipticii (23.44 grade) ca constelatiile zodiacale sa fie pe planul orbitelor
        double obliq = Math.toRadians(23.44);
        double yEcl = -(yEq * Math.cos(obliq) - zEq * Math.sin(obliq)); // Minus pt axa Y in jos in Swing
        double zEcl = yEq * Math.sin(obliq) + zEq * Math.cos(obliq);

        // Marimea stelei pe ecran in functie de magnitudinea reala (magnitudine mica = stea mai mare)
        double razaStea = Math.max(1.2, Math.min(3.6, 2.6 - magnitudine * 0.45));

        Corp stea = new Corp(xEq, yEcl, zEcl, razaStea, culoare);
        stea.nume = nume;
        stea.tip = STEA_CONSTELATIE;
        corpuri.add(stea);
        return stea;
    }

    private void leagaStele(Corp... lant) {
        for (int i = 0; i < lant.length - 1; i++) {
            liniiConstelatii.add(new Corp[]{lant[i], lant[i + 1]});
        }
    }

    private void generazaCaleaLactee(int numarStele) {
        // Polul nord galactic este la RA = 12.85h, Dec = +27.13 grade
        double raPol = Math.toRadians(12.85 * 15.0);
        double decPol = Math.toRadians(27.13);
        double px = Math.cos(decPol) * Math.cos(raPol);
        double py = Math.sin(decPol);
        double pz = Math.cos(decPol) * Math.sin(raPol);

        for (int i = 0; i < numarStele; i++) {
            double lonGal = Math.random() * 2 * Math.PI;
            // Distributie gaussiana ingusta pe latitudinea galactica (banda Calei Lactee)
            double latGal = (Math.random() - 0.5) * (Math.random() - 0.5) * 0.75;

            // Construim un punct in planul galactic
            double x0 = Math.cos(latGal) * Math.cos(lonGal);
            double y0 = Math.sin(latGal);
            double z0 = Math.cos(latGal) * Math.sin(lonGal);

            // Aliniem axa Y cu polul galactic (px, py, pz)
            double angZ = Math.atan2(px, py);
            double x1 = x0 * Math.cos(angZ) + y0 * Math.sin(angZ);
            double y1 = -x0 * Math.sin(angZ) + y0 * Math.cos(angZ);

            double angX = Math.asin(pz);
            double yEq = y1 * Math.cos(angX) - z0 * Math.sin(angX);
            double zEq = y1 * Math.sin(angX) + z0 * Math.cos(angX);

            // Rotim in planul eclipticii (23.44 grade)
            double obliq = Math.toRadians(23.44);
            double r = 2800.0;
            double xFinal = x1 * r;
            double yFinal = -(yEq * Math.cos(obliq) - zEq * Math.sin(obliq)) * r;
            double zFinal = (yEq * Math.sin(obliq) + zEq * Math.cos(obliq)) * r;

            int lum = 70 + (int) (Math.random() * 110);
            Color col = new Color(lum, lum, Math.min(255, lum + 20));
            corpuri.add(new Corp(xFinal, yFinal, zFinal, 0.75, col));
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
                    raza, viteza, 0, inclinatie, null, null, culoare, null));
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
                    case KeyEvent.VK_PAGE_UP -> multiplicatorViteza = Math.min(10.0, multiplicatorViteza + 0.1);
                    case KeyEvent.VK_PAGE_DOWN -> multiplicatorViteza = Math.max(0.0, multiplicatorViteza - 0.1);
                    case KeyEvent.VK_SPACE -> multiplicatorViteza = (multiplicatorViteza == 0) ? 1.0 : 0.0;
                    case KeyEvent.VK_ESCAPE -> { if (esteFullScreen) toggleFullScreen(); }
                    case KeyEvent.VK_H -> arataPanouControl = !arataPanouControl;
                    case KeyEvent.VK_C -> arataConstelatii = !arataConstelatii;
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
            if (c.tip == STEA_FUNDAL || c.tip == TipCorp.ASTEROID) continue;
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
            double relX = (c.tip == STEA_FUNDAL) ? c.localX : c.localX - camX;
            double relY = (c.tip == STEA_FUNDAL) ? c.localY : c.localY - camY;
            double relZ = (c.tip == STEA_FUNDAL) ? c.localZ : c.localZ - camZ;
            double[] rot = rotesteCamera3D(relX, relY, relZ);
            c.x = rot[0];
            c.y = rot[1];
            c.z = rot[2];
        }
        List<Corp> ordineDesenare = new ArrayList<>(corpuri);
        ordineDesenare.sort(Comparator.comparingDouble((Corp c) -> c.z).reversed());
        for (Corp c : ordineDesenare) {
            if (DISTANTA_CAMERA + c.z <= 50) continue;
            double factorZoom = (c.tip == STEA_FUNDAL || c.tip == STEA_CONSTELATIE) ? 1.0 : zoom;
            double scala = (DISTANTA_CAMERA / (DISTANTA_CAMERA + c.z)) * factorZoom;
            c.ecranX = centruX + (int) (c.x * scala);
            c.ecranY = centruY + (int) (c.y * scala);
            c.razaEcran = Math.max(1, (int) (c.raza * scala));

            // Desenam liniile constelatiilor reale pe fundal (daca tasta C este activa)
            if (arataConstelatii) {
                g2d.setColor(new Color(65, 105, 150, 75));
                for (Corp[] pereche : liniiConstelatii) {
                    Corp s1 = pereche[0];
                    Corp s2 = pereche[1];
                    if (DISTANTA_CAMERA + s1.z <= 100 || DISTANTA_CAMERA + s2.z <= 100) continue;

                    double sc1 = DISTANTA_CAMERA / (DISTANTA_CAMERA + s1.z);
                    double sc2 = DISTANTA_CAMERA / (DISTANTA_CAMERA + s2.z);
                    int x1 = centruX + (int) (s1.x * sc1);
                    int y1 = centruY + (int) (s1.y * sc1);
                    int x2 = centruX + (int) (s2.x * sc2);
                    int y2 = centruY + (int) (s2.y * sc2);

                    g2d.drawLine(x1, y1, x2, y2);
                }
            }

            if (c.tip == STEA_CONSTELATIE && arataConstelatii && c.nume != null) {
                g2d.setColor(new Color(120, 160, 205, 155));
                g2d.setFont(new Font("SansSerif", Font.ITALIC, 10));
                g2d.drawString(c.nume, c.ecranX + 5, c.ecranY + 3);
            }
            if (c.tip == TipCorp.COMETA) {
                deseneazaCoadaCometei(g2d, c, camX, camY, camZ);
            }
            if (c.areInele) {
                deseneazaBandaInele3D(g2d, c, camX, camY, camZ, false);
            }
            if (c.tip == TipCorp.STEA_CENTRALA) {
                deseneazaSoareCuCoroana(g2d, c);
            } else if (c.tip == TipCorp.PLANETA || c.tip == TipCorp.SATELIT || c.tip == TipCorp.COMETA) {
                deseneazaCorpCuIluminare(g2d, c);
            } else {
                g2d.setColor(c.culoare);
                g2d.fillOval(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran, c.razaEcran * 2, c.razaEcran * 2);
            }
            if (c.areInele) {
                deseneazaBandaInele3D(g2d, c, camX, camY, camZ, true);
            }
            if (c.tip == TipCorp.ASTEROID || c.tip == STEA_FUNDAL) continue;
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

                // Doar efect sferic 3D pe margini, fara noapte, ca sa se vada textura clara
                double lumina = (c.tip == TipCorp.STEA_CENTRALA)
                        ? (0.80 + 0.30 * nz)
                        : (0.55 + 0.55 * nz);

                int alpha = 255;
                if (d2 > 0.96) {
                    alpha = (int) (255 * ((1.0 - d2) / 0.04));
                }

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
            double[] pInt1 = punctPeInel3D(planeta, rInt, t1);
            double[] pExt1 = punctPeInel3D(planeta, rExt, t1);
            double[] pExt2 = punctPeInel3D(planeta, rExt, t2);
            double[] pInt2 = punctPeInel3D(planeta, rInt, t2);
            double[] rotInt1 = rotesteCamera3D(planeta.localX + pInt1[0] - camX, planeta.localY + pInt1[1] - camY, planeta.localZ + pInt1[2] - camZ);
            double[] rotExt1 = rotesteCamera3D(planeta.localX + pExt1[0] - camX, planeta.localY + pExt1[1] - camY, planeta.localZ + pExt1[2] - camZ);
            double[] rotExt2 = rotesteCamera3D(planeta.localX + pExt2[0] - camX, planeta.localY + pExt2[1] - camY, planeta.localZ + pExt2[2] - camZ);
            double[] rotInt2 = rotesteCamera3D(planeta.localX + pInt2[0] - camX, planeta.localY + pInt2[1] - camY, planeta.localZ + pInt2[2] - camZ);
            double zMediuSegment = (rotInt1[2] + rotExt1[2] + rotExt2[2] + rotInt2[2]) * 0.25;
            boolean segmentEsteInFata = zMediuSegment < planeta.z;
            if (segmentEsteInFata != parteFata) continue;
            if (DISTANTA_CAMERA + zMediuSegment <= 50) continue;
            double midLocalX = (pInt1[0] + pExt2[0]) * 0.5;
            double midLocalY = (pInt1[1] + pExt2[1]) * 0.5;
            double midLocalZ = (pInt1[2] + pExt2[2]) * 0.5;
            double proiectiePeUmbra = midLocalX * sunToPlanetX + midLocalY * sunToPlanetY + midLocalZ * sunToPlanetZ;
            boolean inUmbraPlanetei = false;
            if (proiectiePeUmbra > 0) {
                double perpX = midLocalX - proiectiePeUmbra * sunToPlanetX;
                double perpY = midLocalY - proiectiePeUmbra * sunToPlanetY;
                double perpZ = midLocalZ - proiectiePeUmbra * sunToPlanetZ;
                if (Math.hypot(perpX, Math.hypot(perpY, perpZ)) < planeta.raza * 0.98) {
                    inUmbraPlanetei = true;
                }
            }
            double s1 = (DISTANTA_CAMERA / (DISTANTA_CAMERA + rotInt1[2])) * zoom;
            double s2 = (DISTANTA_CAMERA / (DISTANTA_CAMERA + rotExt1[2])) * zoom;
            double s3 = (DISTANTA_CAMERA / (DISTANTA_CAMERA + rotExt2[2])) * zoom;
            double s4 = (DISTANTA_CAMERA / (DISTANTA_CAMERA + rotInt2[2])) * zoom;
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
    private double[] punctPeInel3D(Corp planeta, double razaInel, double unghiT) {
        double x0 = razaInel * Math.cos(unghiT);
        double z0 = razaInel * Math.sin(unghiT);
        double xInc = x0 * Math.cos(planeta.inclinatieAxaRad);
        double yInc = -x0 * Math.sin(planeta.inclinatieAxaRad);
        return new double[]{xInc, yInc, z0};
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
        RadialGradientPaint coroana = new RadialGradientPaint(centru, Math.max(1, razaCoroana), fractiuni, culori);
        g2d.setPaint(coroana);
        g2d.fillOval(soare.ecranX - razaCoroana, soare.ecranY - razaCoroana, razaCoroana * 2, razaCoroana * 2);
// Daca textura Soarelui s-a incarcat, desenam suprafata texturata peste mijlocul coroanei
        if (soare.texturaImg != null && soare.razaEcran >= 4) {
            BufferedImage sferaSoare = randareSferaTexturata(soare);    //, new double[]{0, 0, -1}, false);
            g2d.drawImage(sferaSoare, soare.ecranX - soare.razaEcran, soare.ecranY - soare.razaEcran,
                    soare.razaEcran * 2, soare.razaEcran * 2, null);
        }
    }
    private boolean esteInEclipsa(Corp satelit) {
        if (satelit.tip != TipCorp.SATELIT || satelit.parinte == null) return false;
        Corp p = satelit.parinte;
        double distSoare = Math.hypot(p.localX, Math.hypot(p.localY, p.localZ));
        if (distSoare < 1.0) return false;
        double dirUmbraX = p.localX / distSoare;
        double dirUmbraY = p.localY / distSoare;
        double dirUmbraZ = p.localZ / distSoare;
        double relX = satelit.localX - p.localX;
        double relY = satelit.localY - p.localY;
        double relZ = satelit.localZ - p.localZ;
        double distInSpatelePlanetei = relX * dirUmbraX + relY * dirUmbraY + relZ * dirUmbraZ;
        if (distInSpatelePlanetei <= 0) return false;
        double perpX = relX - distInSpatelePlanetei * dirUmbraX;
        double perpY = relY - distInSpatelePlanetei * dirUmbraY;
        double perpZ = relZ - distInSpatelePlanetei * dirUmbraZ;
        return Math.hypot(perpX, Math.hypot(perpY, perpZ)) < p.raza;
    }
    private void deseneazaCorpCuIluminare(Graphics2D g2d, Corp c) {
        boolean inEclipsa = esteInEclipsa(c);
        if (c.razaEcran <= 2) {
            g2d.setColor(inEclipsa ? c.culoare.darker().darker() : c.culoare);
            g2d.fillOval(c.ecranX - c.razaEcran, c.ecranY - c.razaEcran, c.razaEcran * 2, c.razaEcran * 2);
            return;
        }
        double dist = Math.hypot(c.localX, Math.hypot(c.localY, c.localZ));
        if (dist < 0.001) return;
        double[] dirLumina = rotesteCamera3D(-c.localX / dist, -c.localY / dist, -c.localZ / dist);
// 1. Halou atmosferic exterior
        if (c.culoareAtmosfera != null && c.razaEcran >= 5 && !inEclipsa) {
            deseneazaHalouAtmosfera(g2d, c, dirLumina);
        }
// 2. Daca avem textura reala descarcata si planeta are cel putin 5px raza, randam sfera texturata 3D
        if (c.texturaImg != null && c.razaEcran >= 5) {
            BufferedImage sfera = randareSferaTexturata(c); //, dirLumina, inEclipsa);
            g2d.drawImage(sfera, c.ecranX - c.razaEcran, c.ecranY - c.razaEcran,
                    c.razaEcran * 2, c.razaEcran * 2, null);
            return;
        }
// 3. Fallback procedural 3D (pentru corpurile fara textura sau cat timp se descarca)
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
                (int) (c.culoare.getRed() * 0.07),
                (int) (c.culoare.getGreen() * 0.07),
                (int) (c.culoare.getBlue() * 0.09)
        );
        Point2D centruSfera = new Point2D.Float(c.ecranX, c.ecranY);
        Point2D punctFocus = new Point2D.Float(focusX, focusY);
        float[] fractiuni = {0.0f, 0.55f, 1.0f};
        Color[] culori = {highlight, c.culoare, noapte};
        g2d.setPaint(new RadialGradientPaint(centruSfera, razaLumina, punctFocus, fractiuni, culori, MultipleGradientPaint.CycleMethod.NO_CYCLE));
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
    private void deseneazaPanouControl(Graphics2D g2d) {
        int x = 15;
        int y = 15;
        int latime = 290;
        int inaltime = 232;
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
        deseneazaRandComanda(g2d, x + 14, randY + pas * 7, "Double-Click / ESC:", "Full Screen On / Off");
        deseneazaRandComanda(g2d, x + 14
                , randY + pas * 6, "Tasta H:", "Ascunde / Arata panou");
        g2d.setColor(new Color(130, 170, 210));
        g2d.setFont(new Font("SansSerif", Font.ITALIC, 11));
        g2d.drawString(statusTexturi, x + 14, randY + pas * 8 + 4);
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
                c.rotatieAxa += c.vitezaRotatieAxa * multiplicatorViteza;
            }
            repaint();
        }
    }
    private void toggleFullScreen() {
        Window fereastra = SwingUtilities.getWindowAncestor(this);
        if (!(fereastra instanceof JFrame frame)) return;

        esteFullScreen = !esteFullScreen;
        frame.dispose(); // Necesar in Swing pentru a schimba setUndecorated

        if (esteFullScreen) {
            dimensiuneAnterioara = frame.getBounds();
            frame.setUndecorated(true);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        } else {
            frame.setUndecorated(false);
            frame.setExtendedState(JFrame.NORMAL);
            if (dimensiuneAnterioara != null) {
                frame.setBounds(dimensiuneAnterioara);
            }
        }

        frame.setVisible(true);
        requestFocusInWindow();
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fereastra = new JFrame("Simulare Sistem Solar 3D - Java");
            fereastra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fereastra.setSize(1280, 900);
            fereastra.setLocationRelativeTo(null);
            fereastra.add(new SistemSolar3D18());
            fereastra.setVisible(true);
        });
    }
}