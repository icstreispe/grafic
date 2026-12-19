package ss.ss23;


import lombok.RequiredArgsConstructor;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@RequiredArgsConstructor
public class RandatorHUD {

    private static final DateTimeFormatter FORMAT_DATA = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm", Locale.forLanguageTag("ro"));
    private static final int PADDING_STANGA = 14;
    private static final int INALTIME_RAND_INFO = 17;
    private static final int INALTIME_RAND_COMANDA = 18;
    public static final int PANOU_INFO_LATIME = 290;

    private static final double UNITATI_PER_UA = 140.0;
    private static final double KM_PER_UA = 149_597_870.7;

    private final Univers univers;
    private final StareVizualizare viz;
    private final Graphics2D g2d;

    public void deseneaza(int latime, int inaltime) {
            if (!viz.isArataPanouControl()) {
                deseneazaBadgeMinim(latime);
                return;
            }
            deseneazaPanouControl(inaltime);
            deseneazaPanouInfoCorp(latime);
    }

    private void deseneazaBadgeMinim(int latime) {
        g2d.setColor(new Color(18, 22, 34, 190));
        g2d.fillRoundRect(latime - 155, 14, 140, 28, 10, 10);
        g2d.setColor(new Color(150, 175, 220));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString("Apasa [H] pt. Meniu", latime - 144, 32);
    }

    private void deseneazaPanouControl(int inaltimeEcran) {
        String[][] comenzi = {
                {"Left-Click + Drag:", "Rotire orbitala 3D"},
                {"Left-Click corp:", "Urmarire (Focus)"},
                {"Right-Drag / Click:", "Rotire ecran / Soare"},
                {"Scroll / +/-:", "Zoom (" + String.format("%.2fx", viz.getZoom()) + ")"},
                {"PageUp / PageDown:", "Viteza timp"},
                {"Space / R:", "Pauza / Reset camera"},
                {"C / H:", "Constelatii / Ascunde HUD"}
        };

        int latimePanou = 285;
        int inaltimePanou = 98 + comenzi.length * INALTIME_RAND_COMANDA;
        int x = 16;
        int y = inaltimeEcran - inaltimePanou - 16;

        deseneazaFundalPanou(x, y, latimePanou, inaltimePanou);

        g2d.setColor(new Color(110, 220, 255));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("SIMULATOR SISTEM SOLAR 3D", x + PADDING_STANGA, y + 24);


        g2d.setColor(new Color(235, 240, 250));
        g2d.setFont(new Font("Monospaced", Font.BOLD, 12));
        g2d.drawString("Data: " + univers.getTimp().getDataCurenta().format(FORMAT_DATA), x + PADDING_STANGA, y + 46);

        g2d.setColor(univers.getTimp().esteInPauza() ? new Color(255, 110, 110) : new Color(110, 245, 170));
        g2d.drawString("Timp: " + univers.getTimp().getStatusViteza(), x + PADDING_STANGA, y + 64);

        int bazaY = y + 88;
        for (int i = 0; i < comenzi.length; i++) {
            deseneazaRandComanda(x, bazaY, i, comenzi[i][0], comenzi[i][1]);
        }

        String statusTexturi = viz.getStatusTexturi();
        if (statusTexturi != null && !statusTexturi.isEmpty()) {
            g2d.setColor(new Color(130, 165, 210));
            g2d.setFont(new Font("SansSerif", Font.ITALIC, 11));
            g2d.drawString(statusTexturi, x + PADDING_STANGA, y + inaltimePanou - 10);
        }
    }

    private void deseneazaPanouInfoCorp(int latimeEcran) {
        Corp tinta = (viz.getCorpSelectat() != null) ? viz.getCorpSelectat() : viz.getCorpUrmarit();
        if (tinta == null) return;

        java.util.List<String> randuri = new java.util.ArrayList<>();
        randuri.add("Tip: " + tinta.getCategorie());
        if (tinta.getDistantaReala() != null) randuri.add("Distanta: " + tinta.getDistantaReala());
        if (tinta.getPerioadaOrbitala() != null) randuri.add("Perioada: " + tinta.getPerioadaOrbitala());
        randuri.add("Inclinatie: " + String.format("%.2f°", tinta.getInclinatieGrade()));

        // Afiseaza distanta live fata de fiecare soare din sistem (1, 2 sau 3+ sori)
        for (Corp soare : univers.getSori()) {
            if (soare != tinta) {
                randuri.add("Dist. " + soare.getNume() + ": " + formateazaDistantaLive(tinta, soare));
            }
        }

        // Afiseaza distanta fata de Pamant doar daca Pamantul exista in acest sistem
        Corp pamant = univers.gasesteCorpDupaNume("Pamant");
        if (pamant != null && pamant != tinta) {
            randuri.add("Dist. Pamant: " + formateazaDistantaLive(tinta, pamant));
        }

        int latimePanou = ConstanteUnivers.HUD_PANOU_INFO_LATIME;
        int inaltimePanou = 54 + randuri.size() * INALTIME_RAND_INFO;
        int x = ConstanteUnivers.calculeazaHudDreaptaX(latimeEcran);
        int y = ConstanteUnivers.HUD_PANOU_INFO_Y;

        deseneazaFundalPanou(x, y, latimePanou, inaltimePanou);

        g2d.setColor(tinta.getCuloare());
        g2d.fillOval(x + PADDING_STANGA, y + 15, 14, 14);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2d.drawString(tinta.getNume().toUpperCase(), x + 36, y + 27);

        g2d.setColor(new Color(200, 210, 225));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));

        int bazaY = y + 48;
        for (int i = 0; i < randuri.size(); i++) {
            deseneazaRandInfo(x, bazaY, i, randuri.get(i));
        }
    }

    private String formateazaDistantaLive(Corp tinta, Corp referinta) {
        if (tinta == null || referinta == null || tinta == referinta) return "0.00 UA";
        double distUnitati = tinta.getPozitieLocala().scade(referinta.getPozitieLocala()).lungime();
        double ua = ConstanteUnivers.unitatiLaUA(distUnitati, univers.getUnitatiPerUA());
        double milKm = ConstanteUnivers.uaLaMilioaneKm(ua);
        return String.format("%.2f UA (%.1f mil. km)", ua, milKm);
    }

    private void deseneazaFundalPanou(int x, int y, int latime, int inaltime) {
        g2d.setColor(new Color(14, 18, 28, 205));
        g2d.fillRoundRect(x, y, latime, inaltime, 14, 14);
        g2d.setColor(new Color(65, 85, 125, 160));
        g2d.setStroke(new BasicStroke(1.2f));
        g2d.drawRoundRect(x, y, latime, inaltime, 14, 14);
    }

    private void deseneazaRandInfo(int x, int bazaY, int indexRand, String text) {
        g2d.drawString(text, x + PADDING_STANGA, bazaY + indexRand * INALTIME_RAND_INFO);
    }

    private void deseneazaRandComanda(int x, int bazaY, int indexRand, String tasta, String descriere) {
        int y = bazaY + indexRand * INALTIME_RAND_COMANDA;
        g2d.setColor(new Color(145, 195, 245));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString(tasta, x + PADDING_STANGA, y);

        g2d.setColor(new Color(195, 205, 220));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2d.drawString(descriere, x + 132, y);
    }
}
