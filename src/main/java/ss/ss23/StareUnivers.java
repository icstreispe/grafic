package ss.ss23;// StareUnivers.java

import java.time.LocalDate;
import java.time.LocalDateTime;

import static ss.ss23.ConstanteUnivers.*;

public class StareUnivers {
    private LocalDateTime dataCurenta = LocalDateTime.now();
    private double zilePeCadru = PAS_TIMP_IMPLICIT_ZILE;

    public void accelereazaTimp(double deltaZile) {
        zilePeCadru = Math.max(PAS_TIMP_MIN_ZILE, Math.min(PAS_TIMP_MAX_ZILE, zilePeCadru + deltaZile));
    }

    public void togglePauza() {
        zilePeCadru = (zilePeCadru == 0) ?PAS_TIMP_IMPLICIT_ZILE : 0.0;
    }

    public void seteazaData(LocalDate dataNoua) {
        if (dataNoua != null) this.dataCurenta = dataNoua.atTime(12, 0);
    }

    public void reseteazaLaPrezent() {
        this.dataCurenta = LocalDateTime.now();
    }

    public boolean avanseazaCadru() {
        if (zilePeCadru == 0) return false;
        dataCurenta = dataCurenta.plusSeconds((long) (zilePeCadru * SECUNDE_IN_ZI));
        return true;
    }

    public LocalDateTime getDataCurenta() {
        return dataCurenta;
    }

    public double getZilePeCadru() {
        return zilePeCadru;
    }

    public boolean esteInPauza() {
        return zilePeCadru == 0;
    }

    public String getStatusViteza() {
        if (esteInPauza()) {
            return "PAUZA";
        }
        String semn = (zilePeCadru > 0) ? "+" : "";
        return String.format("%s%.2f zile/cadru", semn, zilePeCadru);
    }
}
