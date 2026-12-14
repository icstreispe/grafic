package ss.ss22;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Univers {
    private final List<Corp> corpuri;
    private final List<SegmentConstelatie> liniiConstelatii;
    private final Corp steaCentrala;
    private final StareUnivers timp;
    private final Motor3D motorFizic;

    public Univers(List<Corp> corpuri, List<SegmentConstelatie> liniiConstelatii, Corp steaCentrala) {
        this.corpuri = Collections.unmodifiableList(corpuri);
        this.liniiConstelatii = Collections.unmodifiableList(liniiConstelatii);
        this.steaCentrala = steaCentrala;
        this.timp = new StareUnivers();
        this.motorFizic = new Motor3D();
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

    public void accelereazaTimp(double deltaZile) { timp.accelereazaTimp(deltaZile); }
    public void togglePauza() { timp.togglePauza(); }
    public void seteazaData(LocalDate data) { timp.seteazaData(data); }
    public void reseteazaLaPrezent() { timp.reseteazaLaPrezent(); }

    public Motor3D getMotorFizic() { return motorFizic; }
    public List<Corp> getCorpuri() { return corpuri; }
    public List<SegmentConstelatie> getLiniiConstelatii() { return liniiConstelatii; }
    public Corp getSteaCentrala() { return steaCentrala; }
    public LocalDateTime getDataCurenta() { return timp.getDataCurenta(); }
    public double getZilePeCadru() { return timp.getZilePeCadru(); }
    public boolean esteInPauza() { return timp.esteInPauza(); }
}
