package ss.ss20;

import java.awt.Point;

public class Proiector3D {

    public static final double DISTANTA_CAMERA = 950.0;

    private final StareVizualizare viz;
    private int centruX;
    private int centruY;
    private double camX;
    private double camY;
    private double camZ;

    public Proiector3D(StareVizualizare viz) {
        this.viz = viz;
    }

    public void pregatesteCadru(int latimeEcran, int inaltimeEcran) {
        this.centruX = latimeEcran / 2;
        this.centruY = inaltimeEcran / 2;

        Corp tinta = viz.getCorpUrmarit();
        this.camX = (tinta != null) ? tinta.getLocalX() : 0;
        this.camY = (tinta != null) ? tinta.getLocalY() : 0;
        this.camZ = (tinta != null) ? tinta.getLocalZ() : 0;
    }

    public void proiecteazaCorp(Corp c) {
        double[] rot = c.esteSteaIndepartata()
                ? rotesteDirectie(c.getLocalX(), c.getLocalY(), c.getLocalZ())
                : rotesteFataDeCamera(c.getLocalX(), c.getLocalY(), c.getLocalZ());

        boolean aplicaZoom = !c.esteSteaIndepartata();
        double scala = calculeazaScala(rot[2], aplicaZoom);
        Point pt = proiecteazaPeEcran(rot, aplicaZoom);

        c.actualizeazaProiectie(rot, pt, scala);
    }

    public double[] rotesteFataDeCamera(double worldX, double worldY, double worldZ) {
        return rotesteDirectie(worldX - camX, worldY - camY, worldZ - camZ);
    }

    public double[] rotesteDirectie(double dx, double dy, double dz) {
        double unghiZ = viz.getUnghiPlanZ();
        double unghiX = viz.getUnghiPlanX();

        double x1 = dx * Math.cos(unghiZ) - dy * Math.sin(unghiZ);
        double y1 = dx * Math.sin(unghiZ) + dy * Math.cos(unghiZ);

        double y2 = y1 * Math.cos(unghiX) - dz * Math.sin(unghiX);
        double z2 = y1 * Math.sin(unghiX) + dz * Math.cos(unghiX);

        return new double[]{x1, y2, z2};
    }

    public Point proiecteazaPeEcran(double[] coordCamera, boolean aplicaZoom) {
        double scala = calculeazaScala(coordCamera[2], aplicaZoom);
        return new Point(
                centruX + (int) (coordCamera[0] * scala),
                centruY + (int) (coordCamera[1] * scala)
        );
    }

    public double calculeazaScala(double zCamera, boolean aplicaZoom) {
        double factorZoom = aplicaZoom ? viz.getZoom() : 1.0;
        return (DISTANTA_CAMERA / (DISTANTA_CAMERA + zCamera)) * factorZoom;
    }

    public boolean esteVizibil(double zCamera) {
        return DISTANTA_CAMERA + zCamera > 50;
    }

    public double[] punctPeInel3D(Corp planeta, double razaInel, double unghiT) {
        double x0 = razaInel * Math.cos(unghiT);
        double z0 = razaInel * Math.sin(unghiT);
        double xInc = x0 * Math.cos(planeta.getInclinatieAxaRad());
        double yInc = -x0 * Math.sin(planeta.getInclinatieAxaRad());
        return new double[]{xInc, yInc, z0};
    }
}
