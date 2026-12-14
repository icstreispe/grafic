package ss.ss22;

import java.awt.*;
import java.time.format.DateTimeFormatter;

public class RandatorHUD {

    public static final int PANOU_INFO_LATIME = 290;
    public static final int PANOU_INFO_INALTIME = 205;
    private static final DateTimeFormatter FORMAT_DATA = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    private final Univers univers;
    private final StareVizualizare viz;

    public RandatorHUD(Univers univers, StareVizualizare viz) {
        this.univers = univers;
        this.viz = viz;
    }

    public void deseneaza(Graphics2D g2d, int latimeEcran) {
        if (viz.isArataPanouControl()) {
            deseneazaPanouControl(g2d);
        } else {
            g2d.setColor(new Color(150, 170, 190, 160));
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2d.drawString("Data: " + univers.getDataCurenta().format(FORMAT_DATA) + "  |  Apasa [H] pentru panou", 15, 25);
        }
        deseneazaPanouInfoCorp(g2d, latimeEcran);
    }

    private void deseneazaPanouControl(Graphics2D g2d) {
        int x = 15, y = 15, latime = 305, inaltime = 292;

        g2d.setColor(new Color(15, 20, 30, 205));
        g2d.fillRoundRect(x, y, latime, inaltime, 12, 12);
        g2d.setColor(new Color(100, 140, 180, 120));
        g2d.drawRoundRect(x, y, latime, inaltime, 12, 12);

        g2d.setColor(new Color(255, 220, 110));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Data: " + univers.getDataCurenta().format(FORMAT_DATA), x + 14, y + 25);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.setColor(univers.esteInPauza() ? new Color(255, 120, 100) : new Color(0, 255, 180));
        String stareTimp = univers.esteInPauza() ? "PAUZA" : String.format("Pas: %.2f zile/cadru", univers.getZilePeCadru());
        g2d.drawString(String.format("%s  |  Zoom: %.2fx", stareTimp, viz.getZoom()), x + 14, y + 47);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        int randY = y + 74;
        int pas = 19;

        deseneazaRandComanda(g2d, x + 14, randY, "Left-Click + Drag:", "Rotire orbitala 3D");
        deseneazaRandComanda(g2d, x + 14, randY + pas, "Left-Click corp:", "Urmarire (Focus)");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 2, "Right-Drag / Click:", "Rotire ecran / Soare");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 3, "Right-Click:", "Revenire la Soare");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 4, "Double-Click / ESC:", "Full Screen On / Off");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 5, "Rotita mouse:", "Zoom In / Out");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 6, "PageUp / PageDown:", "Timp inainte / inapoi");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 7, "Tasta D / Tasta T:", "Alege data / Azi");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 8, "Tasta C / Tasta H:", "Constelatii / Ascunde HUD");
        deseneazaRandComanda(g2d, x + 14, randY + pas * 9, "Space / Tasta R:", "Pauza / Reset complet");

        g2d.setColor(new Color(130, 170, 210));
        g2d.setFont(new Font("SansSerif", Font.ITALIC, 11));
        g2d.drawString(viz.getStatusTexturi(), x + 14, randY + pas * 9 + 6);
    }

    private void deseneazaRandComanda(Graphics2D g2d, int x, int y, String tasta, String descriere) {
        g2d.setColor(new Color(140, 195, 255));
        g2d.drawString(tasta, x, y);
        g2d.setColor(new Color(200, 210, 220));
        g2d.drawString(descriere, x + 132, y);
    }

    private void deseneazaPanouInfoCorp(Graphics2D g2d, int latimeEcran) {
        Corp tinta = viz.getCorpUrmarit();
        if (tinta == null) return;

        int x = latimeEcran - PANOU_INFO_LATIME - 15;
        int y = 15;

        g2d.setColor(new Color(15, 20, 30, 205));
        g2d.fillRoundRect(x, y, PANOU_INFO_LATIME, PANOU_INFO_INALTIME, 12, 12);
        g2d.setColor(new Color(0, 220, 170, 120));
        g2d.drawRoundRect(x, y, PANOU_INFO_LATIME, PANOU_INFO_INALTIME, 12, 12);

        g2d.setColor(tinta.getCuloare());
        g2d.fillOval(x + 14, y + 48, 13, 13);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2d.drawString(tinta.getNume(), x + 34, y + 60);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.setColor(new Color(180, 200, 220));
        int randY = y + 84;
        int pas = 21;

        g2d.drawString("Tip: " + tinta.getCategorie(), x + 14, randY);
        g2d.drawString("Distanta: " + tinta.getDistantaReala(), x + 14, randY + pas);
        g2d.drawString("Perioada orbitala: " + tinta.getPerioadaOrbitala(), x + 14, randY + pas * 2);
        g2d.drawString(String.format("Excentricitate: %.3f | Inclinatie: %.2f°",
                tinta.getExcentricitate(), tinta.getInclinatieGrade()), x + 14, randY + pas * 3);

        long nrSateliti = univers.numaraSatelitiPentru(tinta);
        String infoExtra = (nrSateliti > 0)
                ? "Sateliti simulati: " + nrSateliti
                : (tinta.getParinte() != null ? "Orbiteaza: " + tinta.getParinte().getNume() : "Sateliti simulati: 0");
        g2d.setColor(new Color(0, 255, 180));
        g2d.drawString(infoExtra, x + 14, randY + pas * 4);
    }
}
