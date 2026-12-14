package ss.ss20;// StareUnivers.java
import java.time.LocalDate;
import java.time.LocalDateTime;

public class StareUnivers {
    private LocalDateTime dataCurenta = LocalDateTime.now();
    private double zilePeCadru = 0.25;

    public void accelereazaTimp(double deltaZile) {
        zilePeCadru = Math.max(-30.0, Math.min(30.0, zilePeCadru + deltaZile));
    }

    public void togglePauza() {
        zilePeCadru = (zilePeCadru == 0) ? 0.25 : 0.0;
    }

    public void seteazaData(LocalDate dataNoua) {
        if (dataNoua != null) this.dataCurenta = dataNoua.atTime(12, 0);
    }

    public void reseteazaLaPrezent() {
        this.dataCurenta = LocalDateTime.now();
    }

    public boolean avanseazaCadru() {
        if (zilePeCadru == 0) return false;
        dataCurenta = dataCurenta.plusSeconds((long) (zilePeCadru * 86400.0));
        return true;
    }

    public LocalDateTime getDataCurenta() { return dataCurenta; }
    public double getZilePeCadru() { return zilePeCadru; }
    public boolean esteInPauza() { return zilePeCadru == 0; }
}
