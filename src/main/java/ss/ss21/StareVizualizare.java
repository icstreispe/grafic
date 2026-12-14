package ss.ss21;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class StareVizualizare {

    private static final double SENSIBILITATE_ROTATIE = 0.007;

    private double unghiPitch = 0.55;
    private double unghiRoll = 0.0;
    private double zoom = 1.0;

    private Corp corpUrmarit = null;
    private Corp corpSelectat = null;
    private Corp tintaImplicita = null;

    private boolean arataConstelatii = true;
    private boolean arataPanouControl = false;
    private String statusTexturi = "";

    public void initializeazaTintaImplicita(List<Corp> corpuri) {
        if (corpuri == null || corpuri.isEmpty()) {
            this.tintaImplicita = null;
            this.corpUrmarit = null;
            this.corpSelectat = null;
            return;
        }
        this.tintaImplicita = gasesteSteaCentrala(corpuri);
        revinoLaTintaImplicita();
    }

    private Corp gasesteSteaCentrala(List<Corp> corpuri) {
        return corpuri.stream()
                .filter(c -> c.getTip() == TipCorp.STEA_CENTRALA)
                .findFirst()
                .orElse(corpuri.get(0));
    }

    public void focuseazaPe(Corp corp) {
        if (corp == null) return;
        this.corpUrmarit = corp;
        this.corpSelectat = corp;
    }

    public void revinoLaTintaImplicita() {
        this.corpUrmarit = this.tintaImplicita;
        this.corpSelectat = this.tintaImplicita;
    }

    public void resetCamera() {
        this.unghiPitch = 0.55;
        this.unghiRoll = 0.0;
        this.zoom = 1.0;
        revinoLaTintaImplicita();
    }

    public void rotesteCamera(int deltaPixeliX, int deltaPixeliY) {
        this.unghiRoll += deltaPixeliX * SENSIBILITATE_ROTATIE;
        this.unghiPitch += deltaPixeliY * SENSIBILITATE_ROTATIE;
    }

    public void aplicaZoom(int wheelRotation) {
        double factor = (wheelRotation < 0) ? 1.12 : 0.89;
        setZoom(this.zoom * factor);
    }

    public void setZoom(double zoom) {
        this.zoom = Math.max(0.05, Math.min(25.0, zoom));
    }

    public void togglePanouControl() {
        this.arataPanouControl = !this.arataPanouControl;
    }

    public void toggleConstelatii() {
        this.arataConstelatii = !this.arataConstelatii;
    }

    public void seteazaStatusTexturi(String status) {
        this.statusTexturi = (status != null) ? status : "";
    }
}
