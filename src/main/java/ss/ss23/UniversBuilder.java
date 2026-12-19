package ss.ss23;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.awt.*;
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
        public List<Corp> steleIzolate;
    }

    public static class ConfigConstelatie {
        public String numeConstelatie;
        public List<Corp> stele;
        public List<List<String>> lanturi;
    }

    public static class ConfigCentura {
        public int numarObiecte;
        public double distMin, distMax, dispersieGrade, excentricitateMax, perioadaMedieZile;
        public boolean esteKuiper;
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
                if (c.getTip() == TipCorp.SOARE) soare = c;
            }

            for (ConfigCentura centura : cfg.centuri) {
                toateCorpurile.addAll(genereazaCentura(centura));
            }

            for (ConfigConstelatie constelatie : cfg.constelatii) {
                Map<String, Corp> steleMap = new HashMap<>();
                for (Corp stea : constelatie.stele) {
                    toateCorpurile.add(stea);
                    if (stea.getId() != null) {
                        steleMap.put(stea.getId(), stea);
                    }
                }
                for (List<String> lant : constelatie.lanturi) {
                    for (int i = 0; i < lant.size() - 1; i++) {
                        Corp s1 = steleMap.get(lant.get(i));
                        Corp s2 = steleMap.get(lant.get(i + 1));
                        if (s1 != null && s2 != null) {
                            liniiConstelatii.add(new SegmentConstelatie(s1, s2));
                        }
                    }
                }
            }

            toateCorpurile.addAll(cfg.steleIzolate);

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


    private List<Corp> genereazaCaleaLactee(int numarStele) {
        List<Corp> steleFundal = new ArrayList<>(numarStele * 2);
        double r = 2800.0;

        adaugaSteleSferaUniforma(steleFundal, numarStele, r);
        adaugaBandaCaleaLactee(steleFundal, numarStele, r);

        return steleFundal;
    }

    private void adaugaSteleSferaUniforma(List<Corp> lista, int numar, double r) {
        for (int i = 0; i < numar; i++) {
            double lon = Math.random() * 2.0 * Math.PI;
            double sinLat = 2.0 * Math.random() - 1.0;
            double cosLat = Math.sqrt(Math.max(0.0, 1.0 - sinLat * sinLat));

            double x = r * cosLat * Math.cos(lon);
            double y = r * sinLat;
            double z = r * cosLat * Math.sin(lon);

            int lum = 75 + (int) (Math.random() * 125);
            Color col = (i % 7 == 0)
                    ? new Color(Math.min(255, lum + 25), lum + 5, Math.max(0, lum - 20))
                    : new Color(lum, lum, Math.min(255, lum + 25));

            lista.add(new Corp(x, y, z, 0.75, col));
        }
    }

    private void adaugaBandaCaleaLactee(List<Corp> lista, int numar, double r) {
        double raPol = Math.toRadians(12.85 * 15.0);
        double decPol = Math.toRadians(27.13);
        double px = Math.cos(decPol) * Math.cos(raPol);
        double py = Math.sin(decPol);
        double pz = Math.cos(decPol) * Math.sin(raPol);
        double obliq = Math.toRadians(23.44);

        for (int i = 0; i < numar; i++) {
            double lonGal = Math.random() * 2.0 * Math.PI;
            double latGal = (Math.random() - 0.5) * (Math.random() - 0.5) * 0.65;

            double x0 = Math.cos(latGal) * Math.cos(lonGal);
            double y0 = Math.sin(latGal);
            double z0 = Math.cos(latGal) * Math.sin(lonGal);

            double angZ = Math.atan2(px, py);
            double x1 = x0 * Math.cos(angZ) + y0 * Math.sin(angZ);
            double y1 = -x0 * Math.sin(angZ) + y0 * Math.cos(angZ);

            double angX = Math.asin(pz);
            double yEq = y1 * Math.cos(angX) - z0 * Math.sin(angX);
            double zEq = y1 * Math.sin(angX) + z0 * Math.cos(angX);

            double xFinal = x1 * r;
            double yFinal = -(yEq * Math.cos(obliq) - zEq * Math.sin(obliq)) * r;
            double zFinal = (yEq * Math.sin(obliq) + zEq * Math.cos(obliq)) * r;

            int lum = 65 + (int) (Math.random() * 115);
            lista.add(new Corp(xFinal, yFinal, zFinal, 0.75, new Color(lum, lum, Math.min(255, lum + 25))));
        }
    }

}
