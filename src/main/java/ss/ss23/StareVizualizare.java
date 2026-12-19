package ss.ss23;

import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static ss.ss23.ConstanteUnivers.*;

@Getter
@Setter
public class StareVizualizare {

    private static final Punct3D AXA_VERTICALA_LUME = new Punct3D(0, 1, 0);

    private Punct3D axaDreapta;
    private Punct3D axaSus;
    private Punct3D axaInainte;
    private double zoom = 1.0;

    private Corp corpUrmarit = null;
    private Corp corpSelectat = null;
    private Corp tintaImplicita = null;

    private boolean arataConstelatii = true;
    private boolean arataPanouControl = true;
    private String statusTexturi = "";

    private final Proiector3D proiector = new Proiector3D(this);
    private final List<Rectangle> eticheteDesenate = new ArrayList<>();

    public StareVizualizare() {
        resetOrientareCamera();
    }

    public void pregatesteCadru(int latime, int inaltime) {
        this.eticheteDesenate.clear();
        this.proiector.pregatesteCadru(latime, inaltime);
    }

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
                .filter(c -> c.getTip() == TipCorp.SOARE)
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
        resetOrientareCamera();
        this.zoom = 1.0;
        revinoLaTintaImplicita();
    }

    private void resetOrientareCamera() {
        this.axaDreapta = new Punct3D(1, 0, 0);
        this.axaSus = new Punct3D(0, 1, 0);
        this.axaInainte = new Punct3D(0, 0, 1);
        rotesteVertical(0.50);
    }

    public void rotesteCamera(int deltaPixeliX, int deltaPixeliY) {
        rotesteInJurulAxeiLume(deltaPixeliX * ConstanteUnivers.SENSIBILITATE_ROTATIE);
        rotesteVertical(deltaPixeliY * ConstanteUnivers.SENSIBILITATE_ROTATIE);
        ortonormalizeazaAxe();
    }

    private void rotesteInJurulAxeiLume(double unghi) {
        this.axaDreapta = rotesteVectorPeAxa(this.axaDreapta, AXA_VERTICALA_LUME, unghi);
        this.axaSus = rotesteVectorPeAxa(this.axaSus, AXA_VERTICALA_LUME, unghi);
        this.axaInainte = rotesteVectorPeAxa(this.axaInainte, AXA_VERTICALA_LUME, unghi);
    }

    private void rotesteVertical(double unghi) {
        double cos = Math.cos(unghi);
        double sin = Math.sin(unghi);
        Punct3D nouaSus = axaSus.inmulteste(cos).scade(axaInainte.inmulteste(sin));
        Punct3D nouaInainte = axaInainte.inmulteste(cos).aduna(axaSus.inmulteste(sin));
        this.axaSus = nouaSus;
        this.axaInainte = nouaInainte;
    }

    private Punct3D rotesteVectorPeAxa(Punct3D v, Punct3D axa, double unghi) {
        double cos = Math.cos(unghi);
        double sin = Math.sin(unghi);
        Punct3D termen1 = v.inmulteste(cos);
        Punct3D termen2 = axa.produsVectorial(v).inmulteste(sin);
        Punct3D termen3 = axa.inmulteste(axa.produsScalar(v) * (1.0 - cos));
        return termen1.aduna(termen2).aduna(termen3);
    }

    private void rotesteOrizontal(double unghi) {
        double cos = Math.cos(unghi);
        double sin = Math.sin(unghi);
        Punct3D nouaDreapta = axaDreapta.inmulteste(cos).aduna(axaInainte.inmulteste(sin));
        Punct3D nouaInainte = axaInainte.inmulteste(cos).scade(axaDreapta.inmulteste(sin));
        this.axaDreapta = nouaDreapta;
        this.axaInainte = nouaInainte;
    }

    public void rotesteRoll(int deltaPixeliX) {
        double unghi = deltaPixeliX * SENSIBILITATE_ROTATIE;
        double cos = Math.cos(unghi);
        double sin = Math.sin(unghi);
        Punct3D nouaDreapta = axaDreapta.inmulteste(cos).aduna(axaSus.inmulteste(sin));
        Punct3D nouaSus = axaSus.inmulteste(cos).scade(axaDreapta.inmulteste(sin));
        this.axaDreapta = nouaDreapta;
        this.axaSus = nouaSus;
        ortonormalizeazaAxe();
    }

    private void ortonormalizeazaAxe() {
        this.axaInainte = this.axaInainte.normalizeaza();
        this.axaDreapta = this.axaSus.produsVectorial(this.axaInainte).normalizeaza();
        this.axaSus = this.axaInainte.produsVectorial(this.axaDreapta).normalizeaza();
    }

    public void aplicaZoom(int wheelRotation) {
        double factor = (wheelRotation < 0) ? FACTOR_ZOOM_IN : FACTOR_ZOOM_OUT;
        setZoom(this.zoom * factor);
    }

    public void setZoom(double zoom) {
        this.zoom = Math.max(ZOOM_MIN, Math.min(ZOOM_MAX, zoom));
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

    public boolean isFocus (Corp c){
        return c == corpUrmarit;
    }
}
