package ss.ss20;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

public class Motor3D {

    public double calculeazaZileJ2000(LocalDateTime data) {
        long secundeEpoch = data.toEpochSecond(ZoneOffset.UTC);
        long secundeJ2000 = LocalDateTime.of(2000, 1, 1, 12, 0).toEpochSecond(ZoneOffset.UTC);
        return (secundeEpoch - secundeJ2000) / 86400.0;
    }

    public void actualizeazaUnivers(List<Corp> corpuri, LocalDateTime data) {
        double zileJ2000 = calculeazaZileJ2000(data);

        for (Corp c : corpuri) {
            if (c.getTip() != TipCorp.SATELIT && !c.esteSteaIndepartata() && c.getTip() != TipCorp.STEA_CENTRALA) {
                actualizeazaPozitieKepler(c, zileJ2000);
            }
        }
        for (Corp c : corpuri) {
            if (c.getTip() == TipCorp.SATELIT) {
                actualizeazaPozitieKepler(c, zileJ2000);
            }
        }
    }

    public void actualizeazaPozitieKepler(Corp c, double zileJ2000) {
        double L = c.getLongitudineMedieJ2000() + c.getMiscareZilnicaRad() * zileJ2000;
        double M = (L - (c.getNodAscendentRad() + c.getArgumentPeriheliuRad())) % (2.0 * Math.PI);
        if (M < 0) M += 2.0 * Math.PI;

        double E = M;
        for (int iter = 0; iter < 6; iter++) {
            E = E - (E - c.getExcentricitate() * Math.sin(E) - M) / (1.0 - c.getExcentricitate() * Math.cos(E));
        }

        double[] pos = calculeazaPunctOrbita(c, E);
        c.actualizeazaPozitieLocala(pos[0], pos[1], pos[2]);
    }

    public double[] calculeazaPunctOrbita(Corp c, double t) {
        double a = c.getSemiaxaMare();
        double e = c.getExcentricitate();
        double b = a * Math.sqrt(1.0 - e * e);

        double xElipsa = a * (Math.cos(t) - e);
        double zElipsa = b * Math.sin(t);

        double xPeri = xElipsa * Math.cos(c.getArgumentPeriheliuRad()) - zElipsa * Math.sin(c.getArgumentPeriheliuRad());
        double zPeri = xElipsa * Math.sin(c.getArgumentPeriheliuRad()) + zElipsa * Math.cos(c.getArgumentPeriheliuRad());

        double xInc = xPeri * Math.cos(c.getInclinatieRad());
        double yInc = -xPeri * Math.sin(c.getInclinatieRad());

        double xFinal = xInc * Math.cos(c.getNodAscendentRad()) - zPeri * Math.sin(c.getNodAscendentRad());
        double zFinal = xInc * Math.sin(c.getNodAscendentRad()) + zPeri * Math.cos(c.getNodAscendentRad());

        Corp parinte = c.getParinte();
        if (parinte != null) {
            xFinal += parinte.getLocalX();
            yInc += parinte.getLocalY();
            zFinal += parinte.getLocalZ();
        }

        return new double[]{xFinal, yInc, zFinal};
    }

    public boolean esteInEclipsa(Corp satelit) {
        Corp p = satelit.getParinte();
        if (satelit.getTip() != TipCorp.SATELIT || p == null) return false;

        double distSoare = Math.hypot(p.getLocalX(), Math.hypot(p.getLocalY(), p.getLocalZ()));
        if (distSoare < 1.0) return false;

        double dirUmbraX = p.getLocalX() / distSoare;
        double dirUmbraY = p.getLocalY() / distSoare;
        double dirUmbraZ = p.getLocalZ() / distSoare;

        double relX = satelit.getLocalX() - p.getLocalX();
        double relY = satelit.getLocalY() - p.getLocalY();
        double relZ = satelit.getLocalZ() - p.getLocalZ();

        double distInSpate = relX * dirUmbraX + relY * dirUmbraY + relZ * dirUmbraZ;
        if (distInSpate <= 0) return false;

        double perp = Math.hypot(relX - distInSpate * dirUmbraX,
                Math.hypot(relY - distInSpate * dirUmbraY, relZ - distInSpate * dirUmbraZ));
        return perp < p.getRaza();
    }
}
