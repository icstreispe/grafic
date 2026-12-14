package ss.ss20;

// StareVizualizare.java
public class StareVizualizare {
    private double zoom = 1.0;
    private double unghiPlanX = 0.45;
    private double unghiPlanZ = 0.0;

    private boolean arataPanouControl = true;
    private boolean arataConstelatii = true;
    private volatile String statusTexturi = "Se incarca texturile...";

    private Corp tintaImplicita;
    private Corp corpUrmarit;

    public void initializeazaTintaImplicita(Corp soare) {
        this.tintaImplicita = soare;
        this.corpUrmarit = soare;
    }

    public void rotesteCamera(int dx, int dy) {
        double directie = (Math.cos(unghiPlanX) >= 0) ? 1.0 : -1.0;
        unghiPlanZ += dx * 0.01 * directie;
        unghiPlanX += dy * 0.01;
    }

    public void aplicaZoom(int rotatieRotita) {
        double factor = (rotatieRotita < 0) ? 1.15 : (1.0 / 1.15);
        zoom = Math.max(0.15, Math.min(zoom * factor, 15.0));
    }

    public void focuseazaPe(Corp tinta) {
        if (tinta == null) return;
        this.corpUrmarit = tinta;

        if ((tinta.getTip() == TipCorp.PLANETA || tinta.getTip() == TipCorp.COMETA) && zoom < 2.8) {
            zoom = 3.8;
        } else if (tinta.getTip() == TipCorp.SATELIT && zoom < 5.0) {
            zoom = 6.5;
        }
    }

    public void revinoLaTintaImplicita() { focuseazaPe(tintaImplicita); }

    public void resetCamera() {
        zoom = 1.0;
        focuseazaPe(tintaImplicita);
    }

    public void togglePanouControl() { arataPanouControl = !arataPanouControl; }
    public void toggleConstelatii() { arataConstelatii = !arataConstelatii; }
    public void seteazaStatusTexturi(String status) { this.statusTexturi = status; }

    public double getZoom() { return zoom; }
    public double getUnghiPlanX() { return unghiPlanX; }
    public double getUnghiPlanZ() { return unghiPlanZ; }
    public boolean isArataPanouControl() { return arataPanouControl; }
    public boolean isArataConstelatii() { return arataConstelatii; }
    public String getStatusTexturi() { return statusTexturi; }
    public Corp getCorpUrmarit() { return corpUrmarit; }
}
