package ss.ss21;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.awt.Point;

@RequiredArgsConstructor
public class Proiector3D {

    private static final double DISTANTA_FOCALA = 850.0;
    private static final double Z_NEAR = 8.0;
    private static final Point IN_AFARA_ECRANULUI = new Point(-10000, -10000);

    private final StareVizualizare viz;

    private int centruX;
    private int centruY;
    private Punct3D tintaCamera = Punct3D.ZERO;

    @Getter private double unghiPitch = 0.55;
    @Getter private double unghiRoll = 0.0;

    private double cosPitch, sinPitch;
    private double cosRoll, sinRoll;

    public void pregatesteCadru(int latime, int inaltime) {
        this.centruX = latime / 2;
        this.centruY = inaltime / 2;
        this.tintaCamera = determinaTintaCamera();
        this.unghiPitch = viz.getUnghiPitch();
        this.unghiRoll = viz.getUnghiRoll();
        recalculeazaTrigonometrie();
    }

    private Punct3D determinaTintaCamera() {
        Corp urmarit = viz.getCorpUrmarit();
        return (urmarit != null) ? urmarit.getPozitieLocala() : Punct3D.ZERO;
    }

    private void recalculeazaTrigonometrie() {
        this.cosPitch = Math.cos(unghiPitch);
        this.sinPitch = Math.sin(unghiPitch);
        this.cosRoll = Math.cos(unghiRoll);
        this.sinRoll = Math.sin(unghiRoll);
    }

    public boolean esteVizibil(double camZ) {
        return camZ > Z_NEAR;
    }

    public Punct3D rotesteFataDeCamera(Punct3D punct) {
        Punct3D rel = punct.scade(tintaCamera);
        Punct3D rotit = rotesteDirectie(rel);
        double distCamera = DISTANTA_FOCALA / Math.max(0.05, viz.getZoom());
        return new Punct3D(rotit.x(), rotit.y(), rotit.z() + distCamera);
    }

    public Punct3D rotesteDirectie(Punct3D dir) {
        Punct3D dupaPitch = aplicaPitch(dir);
        return aplicaRoll(dupaPitch);
    }

    private Punct3D aplicaPitch(Punct3D p) {
        return new Punct3D(
                p.x(),
                p.y() * cosPitch - p.z() * sinPitch,
                p.y() * sinPitch + p.z() * cosPitch
        );
    }

    private Punct3D aplicaRoll(Punct3D p) {
        return new Punct3D(
                p.x() * cosRoll - p.y() * sinRoll,
                p.x() * sinRoll + p.y() * cosRoll,
                p.z()
        );
    }

    public Punct3D rotesteInversDirectie(Punct3D dir) {
        Punct3D faraRoll = aplicaRollInvers(dir);
        return aplicaPitchInvers(faraRoll);
    }

    private Punct3D aplicaRollInvers(Punct3D p) {
        return new Punct3D(
                p.x() * cosRoll + p.y() * sinRoll,
                -p.x() * sinRoll + p.y() * cosRoll,
                p.z()
        );
    }

    private Punct3D aplicaPitchInvers(Punct3D p) {
        return new Punct3D(
                p.x(),
                p.y() * cosPitch + p.z() * sinPitch,
                -p.y() * sinPitch + p.z() * cosPitch
        );
    }

    public Point proiecteazaPeEcran(Punct3D camPos, boolean aplicPerspectiva) {
        if (!aplicPerspectiva || camPos.z() <= Z_NEAR) {
            return new Point(
                    centruX + (int) Math.round(camPos.x()),
                    centruY + (int) Math.round(camPos.y())
            );
        }
        double factor = DISTANTA_FOCALA / camPos.z();
        return new Point(
                centruX + (int) Math.round(camPos.x() * factor),
                centruY + (int) Math.round(camPos.y() * factor)
        );
    }

    public void proiecteazaCorp(Corp c) {
        if (c.esteSteaIndepartata()) {
            proiecteazaSteaInfinit(c);
            return;
        }

        Punct3D cam = rotesteFataDeCamera(c.getPozitieLocala());
        c.setCoordonateCamera(cam);

        if (!esteVizibil(cam.z())) {
            c.actualizeazaProiectieEcran(IN_AFARA_ECRANULUI, 0);
            return;
        }

        Point ecran = proiecteazaPeEcran(cam, true);
        int razaEcran = calculeazaRazaEcran(c, cam.z());
        c.actualizeazaProiectieEcran(ecran, razaEcran);
    }

    private void proiecteazaSteaInfinit(Corp stea) {
        Punct3D dirCam = rotesteDirectie(stea.getPozitieLocala());
        stea.setCoordonateCamera(dirCam);

        if (!esteVizibil(dirCam.z())) {
            stea.actualizeazaProiectieEcran(IN_AFARA_ECRANULUI, 0);
            return;
        }

        Point ecran = proiecteazaPeEcran(dirCam, true);
        int razaEcran = (stea.getTip() == TipCorp.STEA_CONSTELATIE)
                ? Math.max(2, (int) Math.round(stea.getRaza()))
                : 1;
        stea.actualizeazaProiectieEcran(ecran, razaEcran);
    }

    private int calculeazaRazaEcran(Corp c, double camZ) {
        double factor = DISTANTA_FOCALA / camZ;
        int raza = Math.max(1, (int) Math.round(c.getRaza() * factor));
        if (c.getTip() == TipCorp.ASTEROID || c.getTip() == TipCorp.STEA_FUNDAL) {
            return Math.max(1, Math.min(raza, 3));
        }
        return raza;
    }

    public Punct3D punctPeInel3D(Corp planeta, double razaInel, double unghi) {
        double lx = razaInel * Math.cos(unghi);
        double lz = razaInel * Math.sin(unghi);
        double inc = planeta.getInclinatieAxaRad();
        return new Punct3D(lx * Math.cos(inc), lx * Math.sin(inc), lz);
    }

    public void setUnghiPitch(double unghiPitch) {
        this.unghiPitch = unghiPitch;
        recalculeazaTrigonometrie();
    }

    public void setUnghiRoll(double unghiRoll) {
        this.unghiRoll = unghiRoll;
        recalculeazaTrigonometrie();
    }
}
