package ss.ss19;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.function.Consumer;

public class UniversBuilder {

    // Populeaza listele cu planete, sateliti, centuri de asteroizi si constelatii reale J2000
    public static Corp construiesteUnivers(List<Corp> corpuri, List<Corp[]> liniiConstelatii) {
        genereazaCerReal(corpuri, liniiConstelatii);

        String bazaUrl = "https://solarsystemscope.com";

        // Date orbitale reale la epoca J2000.0 (NASA JPL):
        // semiaxaVizuala, excentricitate, razaVizuala, perioadaZile, rotatieAxa, inclinatie, nodAscendent, argPeriheliu, longMedieJ2000
        Corp soare = new Corp("Soare", "Stea (Tip G2V)", TipCorp.STEA_CENTRALA, 0, 0, 28, 0, 0.008,
                0, 0, 0, 0, "0 UA (Centru)", "230 mil. ani (galactic)", Color.YELLOW, null);
        soare.seteazaTextura("sun.jpg", bazaUrl + "2k_sun.jpg");

        Corp mercur = new Corp("Mercur", "Planeta telurica", TipCorp.PLANETA, 65, 0.2056, 4, 87.969, 0.005,
                7.005, 48.331, 29.124, 252.251, "0.39 UA (57.9 mil. km)", "88 zile", new Color(165, 160, 155), null);
        mercur.seteazaTextura("mercury.jpg", bazaUrl + "2k_mercury.jpg");

        Corp venus = new Corp("Venus", "Planeta telurica", TipCorp.PLANETA, 95, 0.0068, 7, 224.701, -0.003,
                3.395, 76.680, 54.884, 181.979, "0.72 UA (108.2 mil. km)", "225 zile", new Color(245, 190, 95), null);
        venus.culoareAtmosfera = new Color(255, 215, 130);
        venus.seteazaTextura("venus.jpg", bazaUrl + "2k_venus_atmosphere.jpg");

        Corp pamant = new Corp("Pamant", "Planeta telurica", TipCorp.PLANETA, 140, 0.0167, 8, 365.256, 0.035,
                0.000, -11.260, 114.207, 100.464, "1.00 UA (149.6 mil. km)", "365.25 zile", new Color(65, 135, 235), null);
        pamant.culoareAtmosfera = new Color(110, 195, 255);
        pamant.seteazaTextura("earth.jpg", bazaUrl + "2k_earth_daymap.jpg");

        Corp marte = new Corp("Marte", "Planeta telurica", TipCorp.PLANETA, 190, 0.0934, 6, 686.980, 0.033,
                1.850, 49.558, 286.502, 355.453, "1.52 UA (227.9 mil. km)", "687 zile", new Color(205, 75, 50), null);
        marte.culoareAtmosfera = new Color(235, 120, 85);
        marte.seteazaTextura("mars.jpg", bazaUrl + "2k_mars.jpg");

        Corp ceres = new Corp("Ceres", "Planeta pitica (Centura)", TipCorp.PLANETA, 226, 0.0758, 2.5, 1681.6, 0.04,
                10.593, 80.305, 73.597, 95.989, "2.77 UA (414 mil. km)", "4.6 ani", new Color(165, 160, 155), null);

        Corp jupiter = new Corp("Jupiter", "Gigant gazos", TipCorp.PLANETA, 275, 0.0489, 18, 4332.589, 0.075,
                1.303, 100.464, 273.867, 34.404, "5.20 UA (778.5 mil. km)", "11.86 ani", new Color(224, 158, 92), null);
        jupiter.culoareAtmosfera = new Color(240, 185, 125);
        jupiter.seteazaTextura("jupiter.jpg", bazaUrl + "2k_jupiter.jpg");

        Corp saturn = new Corp("Saturn", "Gigant gazos", TipCorp.PLANETA, 360, 0.0565, 15, 10759.22, 0.068,
                2.485, 113.665, 339.392, 49.944, "9.58 UA (1.43 mld. km)", "29.45 ani", new Color(232, 198, 132), null);
        saturn.culoareAtmosfera = new Color(245, 215, 155);
        saturn.configureazaInele(26.7, 1.35, 2.35, new Color(225, 200, 150, 175));
        saturn.seteazaTextura("saturn.jpg", bazaUrl + "2k_saturn.jpg");

        Corp uranus = new Corp("Uranus", "Gigant de gheata", TipCorp.PLANETA, 440, 0.0457, 11, 30688.5, -0.05,
                0.773, 74.006, 96.998, 313.232, "19.20 UA (2.87 mld. km)", "84 ani", new Color(115, 205, 225), null);
        uranus.culoareAtmosfera = new Color(155, 235, 250);
        uranus.configureazaInele(97.8, 1.55, 1.85, new Color(160, 215, 235, 110));
        uranus.seteazaTextura("uranus.jpg", bazaUrl + "2k_uranus.jpg");

        Corp neptun = new Corp("Neptun", "Gigant de gheata", TipCorp.PLANETA, 505, 0.0113, 11, 60182.0, 0.052,
                1.770, 131.784, 272.846, 304.880, "30.05 UA (4.50 mld. km)", "164.8 ani", new Color(55, 105, 235), null);
        neptun.culoareAtmosfera = new Color(95, 155, 255);
        neptun.seteazaTextura("neptun.jpg", bazaUrl + "2k_neptune.jpg");

        Corp pluto = new Corp("Pluto", "Planeta pitica (Kuiper)", TipCorp.PLANETA, 565, 0.2488, 3.5, 90560.0, 0.015,
                17.160, 110.299, 113.834, 238.928, "39.48 UA (5.91 mld. km)", "248 ani", new Color(195, 175, 155), null);

        Corp eris = new Corp("Eris", "Planeta pitica (Dispersat)", TipCorp.PLANETA, 650, 0.4407, 3.4, 203830.0, 0.02,
                44.040, 35.951, 151.639, 205.989, "67.78 UA (10.1 mld. km)", "558 ani", new Color(215, 225, 240), null);

        // Cometa Halley (ultimul periheliu: 9 Feb 1986, perioada 75.32 ani = 27510 zile)
        Corp halley = new Corp("Cometa Halley", "Cometa periodica", TipCorp.COMETA, 310, 0.92, 3.0, 27510.0, 0.03,
                18.0, 58.42, 111.33, 38.38, "0.59 - 35.1 UA", "75.3 ani", new Color(180, 240, 255), null);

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

        // Centura principala de asteroizi & Centura Kuiper
        genereazaCentura(corpuri, 420, 208, 248, 14.0, 0.14, 1550, false);
        genereazaCentura(corpuri, 550, 530, 640, 30.0, 0.18, 95000, true);

        // Sateliti naturali
        Corp luna = new Corp("Luna", "Satelit natural", TipCorp.SATELIT, 18, 0.0549, 2.5, 27.322, 0.01,
                5.145, 125.08, 318.15, 135.27, "384,400 km (de Pamant)", "27.3 zile", new Color(195, 195, 200), pamant);
        luna.seteazaTextura("moon.jpg", bazaUrl + "2k_moon.jpg");
        corpuri.add(luna);

        corpuri.add(new Corp("Io", "Satelit galileean", TipCorp.SATELIT, 25, 0.0041, 2.2, 1.769, 0.02,
                0.05, 43.97, 84.12, 106.0, "421,700 km (de Jupiter)", "1.77 zile", new Color(240, 215, 110), jupiter));
        corpuri.add(new Corp("Europa", "Satelit galileean", TipCorp.SATELIT, 31, 0.009, 2.0, 3.551, 0.02,
                0.47, 219.10, 88.97, 175.7, "671,000 km (de Jupiter)", "3.55 zile", new Color(220, 215, 205), jupiter));
        corpuri.add(new Corp("Ganymede", "Satelit galileean", TipCorp.SATELIT, 38, 0.0013, 3.2, 7.155, 0.02,
                0.20, 63.55, 192.41, 120.5, "1,070,400 km (de Jupiter)", "7.15 zile", new Color(175, 165, 155), jupiter));
        corpuri.add(new Corp("Callisto", "Satelit galileean", TipCorp.SATELIT, 45, 0.0074, 2.8, 16.689, 0.02,
                0.19, 298.84, 52.64, 84.4, "1,882,700 km (de Jupiter)", "16.69 zile", new Color(145, 135, 125), jupiter));

        Corp titan = new Corp("Titan", "Satelit major", TipCorp.SATELIT, 38, 0.0288, 3.0, 15.945, 0.02,
                26.7, 28.06, 180.53, 15.2, "1,221,870 km (de Saturn)", "15.95 zile", new Color(235, 175, 80), saturn);
        titan.culoareAtmosfera = new Color(255, 195, 95);
        corpuri.add(titan);

        corpuri.add(new Corp("Enceladus", "Satelit inghetat", TipCorp.SATELIT, 29, 0.0047, 1.8, 1.370, 0.02,
                26.7, 330.6, 0.0, 198.0, "238,000 km (de Saturn)", "1.37 zile", new Color(240, 248, 255), saturn));
        corpuri.add(new Corp("Triton", "Satelit retrograd", TipCorp.SATELIT, 24, 0.000, 2.6, -5.877, 0.02,
                23.0, 177.6, 0.0, 296.0, "354,760 km (de Neptun)", "5.88 zile (retrograd)", new Color(195, 215, 235), neptun));

        return soare;
    }

    private static void genereazaCentura(List<Corp> corpuri, int numarObiecte, double distMin, double distMax,
                                        double dispersieGrade, double excentricitateMax,
                                        double perioadaMedieZile, boolean esteKuiper) {
        for (int i = 0; i < numarObiecte; i++) {
            double semiaxa = distMin + Math.random() * (distMax - distMin);
            double excentricitate = Math.random() * excentricitateMax;
            double inclinatie = (Math.random() - 0.5) * dispersieGrade;
            double raza = esteKuiper ? (0.8 + Math.random() * 1.3) : (0.7 + Math.random() * 1.1);
            double perioada = perioadaMedieZile * Math.pow(semiaxa / ((distMin + distMax) * 0.5), 1.5);

            int baza = 100 + (int) (Math.random() * 80);
            Color culoare = esteKuiper
                    ? new Color(baza - 15, baza, Math.min(255, baza + 30))
                    : new Color(baza, baza - 6, baza - 12);

            corpuri.add(new Corp(null, null, TipCorp.ASTEROID, semiaxa, excentricitate,
                    raza, perioada, 0, inclinatie, Math.random() * 360, Math.random() * 360, Math.random() * 360,
                    null, null, culoare, null));
        }
    }

    // --- CONSTELATII REALE & CALEA LACTEE ---

    private static void genereazaCerReal(List<Corp> corpuri, List<Corp[]> liniiConstelatii) {
        // ORION
        Corp betelgeuse = adaugaSteaReala(corpuri, "Betelgeuse", 5.919, 7.407, 0.45, new Color(255, 190, 140));
        Corp rigel      = adaugaSteaReala(corpuri, "Rigel", 5.242, -8.201, 0.18, new Color(185, 215, 255));
        Corp bellatrix  = adaugaSteaReala(corpuri, null, 5.418, 6.349, 1.64, new Color(200, 220, 255));
        Corp saiph      = adaugaSteaReala(corpuri, null, 5.795, -9.669, 2.07, new Color(200, 220, 255));
        Corp alnitak    = adaugaSteaReala(corpuri, null, 5.679, -1.942, 1.74, new Color(195, 220, 255));
        Corp alnilam    = adaugaSteaReala(corpuri, null, 5.603, -1.201, 1.69, new Color(195, 220, 255));
        Corp mintaka    = adaugaSteaReala(corpuri, null, 5.533, -0.299, 2.25, new Color(195, 220, 255));
        leagaStele(liniiConstelatii, betelgeuse, bellatrix, mintaka, alnilam, alnitak, saiph, rigel, mintaka);
        leagaStele(liniiConstelatii, betelgeuse, alnitak);
// CANIS MAJOR (Sirius)
        Corp sirius = adaugaSteaReala(corpuri, "Sirius", 6.752, -16.716, -1.46, new Color(210, 230, 255));
        Corp adhara = adaugaSteaReala(corpuri, null, 6.977, -28.972, 1.50, new Color(200, 220, 255));
        Corp wezen  = adaugaSteaReala(corpuri, null, 7.139, -26.393, 1.83, new Color(255, 245, 210));
        Corp mirzam = adaugaSteaReala(corpuri, null, 6.378, -17.955, 1.98, new Color(200, 220, 255));
        leagaStele(liniiConstelatii, mirzam, sirius, wezen, adhara);
// URSA MARE
        Corp dubhe  = adaugaSteaReala(corpuri, "Ursa Mare", 11.062, 61.751, 1.81, new Color(255, 220, 175));
        Corp merak  = adaugaSteaReala(corpuri, null, 11.030, 56.382, 2.34, new Color(235, 242, 255));
        Corp phecda = adaugaSteaReala(corpuri, null, 11.897, 53.694, 2.41, new Color(235, 242, 255));
        Corp megrez = adaugaSteaReala(corpuri, null, 12.257, 57.032, 3.32, new Color(235, 242, 255));
        Corp alioth = adaugaSteaReala(corpuri, null, 12.900, 55.959, 1.76, new Color(235, 242, 255));
        Corp mizar  = adaugaSteaReala(corpuri, null, 13.398, 54.925, 2.23, new Color(235, 242, 255));
        Corp alkaid = adaugaSteaReala(corpuri, null, 13.792, 49.313, 1.85, new Color(200, 220, 255));
        leagaStele(liniiConstelatii, dubhe, merak, phecda, megrez, dubhe);
        leagaStele(liniiConstelatii, megrez, alioth, mizar, alkaid);
// URSA MICA (Polaris)
        Corp polaris = adaugaSteaReala(corpuri, "Polaris", 2.530, 89.264, 1.97, new Color(255, 245, 215));
        Corp yildun  = adaugaSteaReala(corpuri, null, 17.536, 86.586, 4.35, new Color(235, 242, 255));
        Corp kochab  = adaugaSteaReala(corpuri, null, 14.845, 74.155, 2.07, new Color(255, 200, 150));
        Corp pherkad = adaugaSteaReala(corpuri, null, 15.345, 71.834, 3.00, new Color(235, 242, 255));
        leagaStele(liniiConstelatii, polaris, yildun, kochab, pherkad, yildun);
// CASSIOPEIA
        Corp schedar = adaugaSteaReala(corpuri, "Cassiopeia", 0.675, 56.537, 2.24, new Color(255, 210, 165));
        Corp caph    = adaugaSteaReala(corpuri, null, 0.152, 59.149, 2.28, new Color(255, 245, 220));
        Corp gammaC  = adaugaSteaReala(corpuri, null, 0.945, 60.716, 2.15, new Color(195, 220, 255));
        Corp ruchbah = adaugaSteaReala(corpuri, null, 1.430, 60.235, 2.68, new Color(235, 242, 255));
        Corp segin   = adaugaSteaReala(corpuri, null, 1.906, 63.670, 3.35, new Color(200, 220, 255));
        leagaStele(liniiConstelatii, caph, schedar, gammaC, ruchbah, segin);
// ZODIACALE (pe planul eclipticii)
        Corp aldebaran = adaugaSteaReala(corpuri, "Aldebaran (Taur)", 4.598, 16.509, 0.87, new Color(255, 185, 130));
        Corp elnath    = adaugaSteaReala(corpuri, null, 5.438, 28.607, 1.65, new Color(200, 220, 255));
        Corp zetaTau   = adaugaSteaReala(corpuri, null, 5.627, 21.142, 2.97, new Color(200, 220, 255));
        adaugaSteaReala(corpuri, "Pleiadele", 3.790, 24.105, 1.60, new Color(185, 215, 255));
        leagaStele(liniiConstelatii, elnath, aldebaran, zetaTau);
        Corp castor = adaugaSteaReala(corpuri, "Castor", 7.576, 31.888, 1.58, new Color(235, 242, 255));
        Corp pollux = adaugaSteaReala(corpuri, "Pollux (Gemeni)", 7.755, 28.026, 1.16, new Color(255, 215, 170));
        Corp alhena = adaugaSteaReala(corpuri, null, 6.628, 16.399, 1.93, new Color(235, 242, 255));
        leagaStele(liniiConstelatii, castor, pollux, alhena);
        Corp regulus  = adaugaSteaReala(corpuri, "Regulus (Leu)", 10.139, 11.967, 1.36, new Color(200, 220, 255));
        Corp algieba  = adaugaSteaReala(corpuri, null, 10.332, 19.841, 2.01, new Color(255, 215, 165));
        Corp denebola = adaugaSteaReala(corpuri, null, 11.817, 14.572, 2.14, new Color(235, 242, 255));
        leagaStele(liniiConstelatii, regulus, algieba, denebola, regulus);
        Corp antares  = adaugaSteaReala(corpuri, "Antares (Scorpion)", 16.490, -26.432, 1.06, new Color(255, 145, 110));
        Corp graffias = adaugaSteaReala(corpuri, null, 16.090, -19.805, 2.56, new Color(200, 220, 255));
        Corp shaula   = adaugaSteaReala(corpuri, null, 17.560, -37.103, 1.62, new Color(195, 220, 255));
        leagaStele(liniiConstelatii, graffias, antares, shaula);
// TRIUNGHIUL DE VARA & CRUCEA SUDULUI
        Corp vega   = adaugaSteaReala(corpuri, "Vega (Lira)", 18.615, 38.783, 0.03, new Color(210, 230, 255));
        Corp deneb  = adaugaSteaReala(corpuri, "Deneb (Lebada)", 20.690, 45.280, 1.25, new Color(225, 238, 255));
        Corp altair = adaugaSteaReala(corpuri, "Altair (Vulturul)", 19.846, 8.868, 0.76, new Color(235, 242, 255));
        leagaStele(liniiConstelatii, vega, deneb, altair, vega);
        Corp acrux  = adaugaSteaReala(corpuri, "Crucea Sudului", 12.443, -63.099, 0.77, new Color(195, 220, 255));
        Corp gacrux = adaugaSteaReala(corpuri, null, 12.519, -57.113, 1.59, new Color(255, 175, 130));
        Corp mimosa = adaugaSteaReala(corpuri, null, 12.795, -59.688, 1.25, new Color(195, 220, 255));
        Corp imai   = adaugaSteaReala(corpuri, null, 12.252, -58.748, 2.79, new Color(200, 220, 255));
        leagaStele(liniiConstelatii, acrux, gacrux);
        leagaStele(liniiConstelatii, mimosa, imai);
        adaugaSteaReala(corpuri, "Canopus", 6.399, -52.695, -0.74, new Color(245, 248, 255));
        adaugaSteaReala(corpuri, "Arcturus", 14.261, 19.182, -0.05, new Color(255, 205, 155));
        adaugaSteaReala(corpuri, "Capella", 5.278, 45.997, 0.08, new Color(255, 235, 185));
        adaugaSteaReala(corpuri, "Spica (Fecioara)", 13.419, -11.161, 0.98, new Color(195, 220, 255));
        generazaCaleaLactee(corpuri, 650);
    }
    private static Corp adaugaSteaReala(List corpuri, String nume, double raOre, double decGrade, double magnitudine, Color culoare) {
        double raRad = Math.toRadians(raOre * 15.0);
        double decRad = Math.toRadians(decGrade);
        double r = 2800.0;
        double xEq = r * Math.cos(decRad) * Math.cos(raRad);
        double yEq = r * Math.sin(decRad);
        double zEq = r * Math.cos(decRad) * Math.sin(raRad);
        double obliq = Math.toRadians(23.44);
        double yEcl = -(yEq * Math.cos(obliq) - zEq * Math.sin(obliq));
        double zEcl = yEq * Math.sin(obliq) + zEq * Math.cos(obliq);
        double razaStea = Math.max(1.2, Math.min(3.6, 2.6 - magnitudine * 0.45));
        Corp stea = new Corp(xEq, yEcl, zEcl, razaStea, culoare);
        stea.nume = nume;
        stea.tip = TipCorp.STEA_CONSTELATIE;
        corpuri.add(stea);
        return stea;
    }
    private static void leagaStele(List<Corp[]> linii, Corp... lant) {
        for (int i = 0; i < lant.length - 1; i++) {
            linii.add(new Corp[]{lant[i], lant[i + 1]});
        }
    }
    private static void generazaCaleaLactee(List corpuri, int numarStele) {
        double raPol = Math.toRadians(12.85 * 15.0);
        double decPol = Math.toRadians(27.13);
        double px = Math.cos(decPol) * Math.cos(raPol);
        double py = Math.sin(decPol);
        double pz = Math.cos(decPol) * Math.sin(raPol);
        for (int i = 0; i < numarStele; i++) {
            double lonGal = Math.random() * 2 * Math.PI;
            double latGal = (Math.random() - 0.5) * (Math.random() - 0.5) * 0.75;
            double x0 = Math.cos(latGal) * Math.cos(lonGal);
            double y0 = Math.sin(latGal);
            double z0 = Math.cos(latGal) * Math.sin(lonGal);
            double angZ = Math.atan2(px, py);
            double x1 = x0 * Math.cos(angZ) + y0 * Math.sin(angZ);
            double y1 = -x0 * Math.sin(angZ) + y0 * Math.cos(angZ);
            double angX = Math.asin(pz);
            double yEq = y1 * Math.cos(angX) - z0 * Math.sin(angX);
            double zEq = y1 * Math.sin(angX) + z0 * Math.cos(angX);
            double obliq = Math.toRadians(23.44);
            double r = 2800.0;
            double xFinal = x1 * r;
            double yFinal = -(yEq * Math.cos(obliq) - zEq * Math.sin(obliq)) * r;
            double zFinal = (yEq * Math.sin(obliq) + zEq * Math.cos(obliq)) * r;
            int lum = 70 + (int) (Math.random() * 110);
            corpuri.add(new Corp(xFinal, yFinal, zFinal, 0.75, new Color(lum, lum, Math.min(255, lum + 20))));
        }
    }
    // --- INCARCARE TEXTURI IN FUNDAL ---
    public static void incarcaTexturiAsincron(List<Corp> corpuri, Consumer onStatusUpdate) {
        new Thread(() -> {
            File folderCache = new File("texturi");
            if (!folderCache.exists()) folderCache.mkdirs();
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
                        if (img != null) ImageIO.write(img, "jpg", fisierLocal);
                    }
                    if (img != null) {
                        c.texturaImg = redimensioneaza(img, 512, 256);
                        incarcate++;
                        onStatusUpdate.accept(String.format("Texturi HD: %d/%d", incarcate, total));
                    }
                } catch (Exception ignored) {
                }
            }
            onStatusUpdate.accept(incarcate > 0
                    ? String.format("Texturi HD active (%d/%d)", incarcate, total)
                    : "Mod procedural 3D (offline)");
        }, "Loader-Texturi").start();
    }
    private static BufferedImage redimensioneaza(BufferedImage src, int w, int h) {
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return dst;
    }
}