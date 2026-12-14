package ss.ss20;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.awt.Color;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UniversBuilder {

    public static class ConfigUnivers {
        public String bazaUrlTexturi;
        public int numarSteleCaleaLactee;
        public List<Corp> corpuri;
        public List<ConfigCentura> centuri;
        public List<ConfigConstelatie> constelatii;
        public List<ConfigStea> steleIzolate;
    }

    public static class ConfigCentura {
        public int numarObiecte;
        public double distMin, distMax, dispersieGrade, excentricitateMax, perioadaMedieZile;
        public boolean esteKuiper;
    }

    public static class ConfigStea {
        public String id, nume;
        public double raOre, decGrade, magnitudine;
        public String culoare;
    }

    public static class ConfigConstelatie {
        public String numeConstelatie;
        public List<ConfigStea> stele;
        public List<List<String>> lanturi;
    }

    public Univers construiesteDinJson(String caleResursa) {
        try {
            ObjectMapper mapper = new ObjectMapper()
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);



            ConfigUnivers cfg = citesteConfig(mapper, caleResursa);
            List<Corp> toateCorpurile = new ArrayList<>();
            List<SegmentConstelatie> liniiConstelatii = new ArrayList<>();
            Map<String, Corp> indexCorpuri = new HashMap<>();

            Corp soare = null;
            for (Corp c : cfg.corpuri) {
                Corp parinte = (c.getParinteNume() != null) ? indexCorpuri.get(c.getParinteNume()) : null;
                c.initializeazaDupaJson(parinte, cfg.bazaUrlTexturi);
                toateCorpurile.add(c);
                indexCorpuri.put(c.getNume(), c);
                if (c.getTip() == TipCorp.STEA_CENTRALA) soare = c;
            }

            for (ConfigCentura centura : cfg.centuri) {
                toateCorpurile.addAll(genereazaCentura(centura));
            }

            for (ConfigConstelatie constelatie : cfg.constelatii) {
                Map<String, Corp> steleMap = new HashMap<>();
                for (ConfigStea s : constelatie.stele) {
                    Corp stea = creeazaSteaReala(s);
                    toateCorpurile.add(stea);
                    steleMap.put(s.id, stea);
                }
                for (List<String> lant : constelatie.lanturi) {
                    for (int i = 0; i < lant.size() - 1; i++) {
                        Corp s1 = steleMap.get(lant.get(i));
                        Corp s2 = steleMap.get(lant.get(i + 1));
                        if (s1 != null && s2 != null) liniiConstelatii.add(new SegmentConstelatie(s1, s2));
                    }
                }
            }

            for (ConfigStea s : cfg.steleIzolate) {
                toateCorpurile.add(creeazaSteaReala(s));
            }

            toateCorpurile.addAll(genereazaCaleaLactee(cfg.numarSteleCaleaLactee));

            return new Univers(toateCorpurile, liniiConstelatii, soare);
        } catch (Exception e) {
            throw new RuntimeException("Eroare la incarcarea univers.json: " + e.getMessage(), e);
        }
    }

    private ConfigUnivers citesteConfig(ObjectMapper mapper, String cale) throws Exception {
        File fisier = new File(cale);
        if (fisier.exists()) return mapper.readValue(fisier, ConfigUnivers.class);

        try (InputStream is = getClass().getResourceAsStream("/" + cale)) {
            if (is == null) throw new RuntimeException("Nu s-a gasit fisierul: " + cale);
            return mapper.readValue(is, ConfigUnivers.class);
        }
    }

    private List<Corp> genereazaCentura(ConfigCentura cfg) {
        List<Corp> centura = new ArrayList<>(cfg.numarObiecte);
        for (int i = 0; i < cfg.numarObiecte; i++) {
            double semiaxa = cfg.distMin + Math.random() * (cfg.distMax - cfg.distMin);
            double excentricitate = Math.random() * cfg.excentricitateMax;
            double inclinatie = (Math.random() - 0.5) * cfg.dispersieGrade;
            double raza = cfg.esteKuiper ? (0.8 + Math.random() * 1.3) : (0.7 + Math.random() * 1.1);
            double perioada = cfg.perioadaMedieZile * Math.pow(semiaxa / ((cfg.distMin + cfg.distMax) * 0.5), 1.5);

            int baza = 100 + (int) (Math.random() * 80);
            Color culoare = cfg.esteKuiper
                    ? new Color(baza - 15, baza, Math.min(255, baza + 30))
                    : new Color(baza, baza - 6, baza - 12);

            centura.add(new Corp(null, null, TipCorp.ASTEROID, semiaxa, excentricitate,
                    raza, perioada, 0, inclinatie, Math.random() * 360, Math.random() * 360, Math.random() * 360,
                    null, null, culoare, null));
        }
        return centura;
    }

    private Corp creeazaSteaReala(ConfigStea s) {
        double raRad = Math.toRadians(s.raOre * 15.0);
        double decRad = Math.toRadians(s.decGrade);
        double r = 2800.0;

        double xEq = r * Math.cos(decRad) * Math.cos(raRad);
        double yEq = r * Math.sin(decRad);
        double zEq = r * Math.cos(decRad) * Math.sin(raRad);

        double obliq = Math.toRadians(23.44);
        double yEcl = -(yEq * Math.cos(obliq) - zEq * Math.sin(obliq));
        double zEcl = yEq * Math.sin(obliq) + zEq * Math.cos(obliq);

        double razaStea = Math.max(1.2, Math.min(3.6, 2.6 - s.magnitudine * 0.45));
        Color col = (s.culoare != null && !s.culoare.isBlank()) ? Color.decode(s.culoare) : Color.WHITE;

        return new Corp(s.nume, TipCorp.STEA_CONSTELATIE, xEq, yEcl, zEcl, razaStea, col);
    }

    private List<Corp> genereazaCaleaLactee(int numarStele) {
        List<Corp> steleGalactice = new ArrayList<>(numarStele);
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
            double zFinal = (yEq * Math.sin(obliq) + zEq * Math.cos(angX)) * r;

            int lum = 70 + (int) (Math.random() * 110);
            steleGalactice.add(new Corp(xFinal, yFinal, zFinal, 0.75, new Color(lum, lum, Math.min(255, lum + 20))));
        }
        return steleGalactice;
    }
}
