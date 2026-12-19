package ss.ss23;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static ss.ss23.ConstanteUnivers.SECUNDE_IN_ZI;

public class Motor3D {

    public double calculeazaZileJ2000(LocalDateTime data) {
        long secundeEpoch = data.toEpochSecond(ZoneOffset.UTC);
        long secundeJ2000 = LocalDateTime.of(2000, 1, 1, 12, 0).toEpochSecond(ZoneOffset.UTC);
        return (secundeEpoch - secundeJ2000) / SECUNDE_IN_ZI;
    }

    public void actualizeazaUnivers(List<Corp> corpuri, LocalDateTime data) {
        double zileJ2000 = calculeazaZileJ2000(data);

        for (Corp c : corpuri) {
            if (c.getTip() != TipCorp.SATELIT && !c.esteSteaIndepartata() && c.getTip() != TipCorp.SOARE) {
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
        double anomalieMedie = calculeazaAnomalieMedie(c, zileJ2000);
        double anomalieExcentrica = rezolvaKepler(anomalieMedie, c.getExcentricitate());
        c.actualizeazaPozitieLocala(calculeazaPunctOrbita(c, anomalieExcentrica));
    }

    private double calculeazaAnomalieMedie(Corp c, double zileJ2000) {
        double L = c.getLongitudineMedieJ2000() + c.getMiscareZilnicaRad() * zileJ2000;
        double M = (L - (c.getNodAscendentRad() + c.getArgumentPeriheliuRad())) % (2.0 * Math.PI);
        return (M < 0) ? M + 2.0 * Math.PI : M;
    }

    private double rezolvaKepler(double M, double e) {
        double E = M;
        for (int iter = 0; iter < 6; iter++) {
            E -= (E - e * Math.sin(E) - M) / (1.0 - e * Math.cos(E));
        }
        return E;
    }

    public Punct3D calculeazaPunctOrbita(Corp c, double anomalie) {
        Punct3D rel = calculeazaPozitieRelativa(c, anomalie);
        if (c.getParinte() != null) {
            return rel.aduna(c.getParinte().getPozitieLocala());
        }
        return rel;
    }

    private Punct3D calculeazaPozitieRelativa(Corp c, double anomalieExcentrica) {
        double a = c.getSemiaxaMare();
        double e = c.getExcentricitate();
        double b = a * Math.sqrt(Math.max(0.0, 1.0 - e * e));

        double xOrb = a * (Math.cos(anomalieExcentrica) - e);
        double zOrb = b * Math.sin(anomalieExcentrica);

        double argP = c.getArgumentPeriheliuRad();
        double cosW = Math.cos(argP);
        double sinW = Math.sin(argP);
        double x1 = xOrb * cosW - zOrb * sinW;
        double z1 = xOrb * sinW + zOrb * cosW;

        double inc = c.getInclinatieRad();
        double cosI = Math.cos(inc);
        double sinI = Math.sin(inc);
        double y2 = -z1 * sinI;
        double z2 = z1 * cosI;

        double nod = c.getNodAscendentRad();
        double cosO = Math.cos(nod);
        double sinO = Math.sin(nod);
        double xFinal = x1 * cosO - z2 * sinO;
        double zFinal = x1 * sinO + z2 * cosO;

        return new Punct3D(xFinal, y2, zFinal);
    }

    public boolean esteInEclipsa(Corp c) {
        if (c.getTip() != TipCorp.SATELIT || c.getParinte() == null) return false;

        Punct3D posSatelit = c.getPozitieLocala();
        Punct3D posParinte = c.getParinte().getPozitieLocala();

        double distParinte = posParinte.lungime();
        if (distParinte < 1.0) return false;

        Punct3D dirSoareLaParinte = posParinte.normalizeaza();
        Punct3D relLaParinte = posSatelit.scade(posParinte);

        double proiectie = relLaParinte.produsScalar(dirSoareLaParinte);
        if (proiectie <= 0) return false;

        Punct3D compParalela = dirSoareLaParinte.inmulteste(proiectie);
        double distPerp = relLaParinte.scade(compParalela).lungime();

        return distPerp < c.getParinte().getRaza() * 0.95;
    }
}
