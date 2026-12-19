package ss.ss23;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static ss.ss23.ConstanteUnivers.UNITATI_PER_UA;

@Getter
public class Univers {
    private final List<Corp> corpuri;
    private final List<SegmentConstelatie> liniiConstelatii;
    private final List<Corp> sori;
    private final double unitatiPerUA;
    private final StareUnivers timp;
    private final Motor3D motorFizic;

    public Univers(List<Corp> corpuri, List<SegmentConstelatie> liniiConstelatii, Corp steaCentrala) {
        this(corpuri, liniiConstelatii, determinaUnitatiPerUA(corpuri));
    }

    public Univers(List<Corp> corpuri, List<SegmentConstelatie> liniiConstelatii, double unitatiPerUA) {
        this.corpuri = Collections.unmodifiableList(corpuri);
        this.liniiConstelatii = Collections.unmodifiableList(liniiConstelatii);
        this.sori = corpuri.stream().filter(Corp::esteSoare).toList();
        this.unitatiPerUA = unitatiPerUA;
        this.timp = new StareUnivers();
        this.motorFizic = new Motor3D();
    }

    private static double determinaUnitatiPerUA(List<Corp> corpuri) {
        return corpuri.stream()
                .filter(c -> "Pamant".equalsIgnoreCase(c.getNume()) && c.getSemiaxaMare() > 0)
                .mapToDouble(Corp::getSemiaxaMare)
                .findFirst()
                .orElse(UNITATI_PER_UA);
    }

    public Corp getSoarePrincipal() {
        return sori.isEmpty() ? null : sori.getFirst();
    }

    public Corp getSoare() {
        return getSoarePrincipal();
    }

    public Corp getCelMaiApropiatSoare(Corp tinta) {
        if (tinta == null || sori.isEmpty()) return null;
        return sori.stream()
                .min(Comparator.comparingDouble(s -> s.getPozitieLocala().scade(tinta.getPozitieLocala()).lungime()))
                .orElse(null);
    }

    public void actualizeazaLaDataCurenta() {
        motorFizic.actualizeazaUnivers(corpuri, timp.getDataCurenta());
    }

    public boolean avanseazaTimp() {
        if (!timp.avanseazaCadru()) return false;
        double directieTimp = Math.signum(timp.getZilePeCadru());
        for (Corp c : corpuri) {
            c.rotesteInJurulAxei(directieTimp);
        }
        return true;
    }

    public Corp gasesteCorpLaCoordonate(int mx, int my) {
        Corp gasit = null;
        for (Corp c : getCorpuriSelectabile()) {
            if (c.continePunctEcran(mx, my) && c.esteMaiAproapeDecat(gasit)) {
                gasit = c;
            }
        }
        return gasit;
    }

    public List<Corp> getCorpuriSelectabile() {
        return corpuri.stream().filter(Corp::esteSelectabil).collect(Collectors.toList());
    }

    public long numaraSatelitiPentru(Corp parinte) {
        return corpuri.stream().filter(c -> c.orbiteazaPe(parinte)).count();
    }

    public Corp gasesteCorpDupaNume(String nume) {
        if (nume == null || corpuri == null) return null;
        return corpuri.stream()
                .filter(c -> nume.equalsIgnoreCase(c.getNume()))
                .findFirst()
                .orElse(null);
    }

    public void accelereazaTimp(double deltaZile) { timp.accelereazaTimp(deltaZile); }
    public void togglePauza() { timp.togglePauza(); }
    public void seteazaData(LocalDate data) { timp.seteazaData(data); }
    public void reseteazaLaPrezent() { timp.reseteazaLaPrezent(); }
    public LocalDateTime getDataCurenta() { return timp.getDataCurenta(); }
    public double getZilePeCadru() { return timp.getZilePeCadru(); }
    public boolean esteInPauza() { return timp.esteInPauza(); }
}

