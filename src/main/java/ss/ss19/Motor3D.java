package ss.ss19;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class Motor3D {

    public static final double DISTANTA_CAMERA = 950.0;

    // Converteste o data calendaristica in zile scurse de la epoca astronomica J2000.0 (1 Ian 2000, 12:00 UTC)
    public static double calculeazaZileJ2000(LocalDateTime data) {
        long secundeEpoch = data.toEpochSecond(ZoneOffset.UTC);
        long secundeJ2000 = LocalDateTime.of(2000, 1, 1, 12, 0).toEpochSecond(ZoneOffset.UTC);
        return (secundeEpoch - secundeJ2000) / 86400.0;
    }

    // Calculeaza pozitia 3D reala a unui corp la un numar dat de zile J2000 (rezolvand ecuatia lui Kepler)
    public static void actualizeazaPozitieKepler(Corp c, double zileJ2000) {
        if (c.tip == TipCorp.STEA_CENTRALA || c.tip == TipCorp.STEA_FUNDAL || c.tip == TipCorp.STEA_CONSTELATIE) {
            return;
        }

        // 1. Longitudinea medie L la data curenta
        double L = c.longitudineMedieJ2000 + c.miscareZilnicaRad * zileJ2000;

        // 2. Anomalia medie M = L - (Omega + omega)
        double M = L - (c.nodAscendentRad + c.argumentPeriheliuRad);
        M = M % (2.0 * Math.PI);
        if (M < 0) M += 2.0 * Math.PI;

        // 3. Rezolvam numeric ecuatia lui Kepler: M = E - e * sin(E) prin metoda Newton-Raphson
        double E = M;
        for (int iter = 0; iter < 6; iter++) {
            E = E - (E - c.excentricitate * Math.sin(E) - M) / (1.0 - c.excentricitate * Math.cos(E));
        }
        c.unghiExcentricE = E;

        // 4. Calculam coordonatele 3D pe orbita la anomalia excentrica E
        double[] pos = calculeazaPunctOrbita(c, E);
        c.localX = pos[0];
        c.localY = pos[1];
        c.localZ = pos[2];
    }

    // Calculeaza un punct 3D pe orbita eliptica inclinata pentru un unghi excentric t
    public static double[] calculeazaPunctOrbita(Corp c, double t) {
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

    // Rotatia camerei in jurul celor doua axe din planul eclipticii (X si Z)
    public static double[] rotesteCamera3D(double x, double y, double z, double unghiPlanX, double unghiPlanZ) {
        double x1 = x * Math.cos(unghiPlanZ) - y * Math.sin(unghiPlanZ);
        double y1 = x * Math.sin(unghiPlanZ) + y * Math.cos(unghiPlanZ);

        double y2 = y1 * Math.cos(unghiPlanX) - z * Math.sin(unghiPlanX);
        double z2 = y1 * Math.sin(unghiPlanX) + z * Math.cos(unghiPlanX);

        return new double[]{x1, y2, z2};
    }

    public static double[] punctPeInel3D(Corp planeta, double razaInel, double unghiT) {
        double x0 = razaInel * Math.cos(unghiT);
        double z0 = razaInel * Math.sin(unghiT);
        double xInc = x0 * Math.cos(planeta.inclinatieAxaRad);
        double yInc = -x0 * Math.sin(planeta.inclinatieAxaRad);
        return new double[]{xInc, yInc, z0};
    }

    public static boolean esteInEclipsa(Corp satelit) {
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
}
