package ss.ss23;

public final class ConstanteUnivers {

    private ConstanteUnivers() {}

    // Astronomie & Timp
    public static final double PAS_TIMP_IMPLICIT_ZILE = 0.01;
    public static final double PAS_TIMP_MIN_ZILE = -30.0;
    public static final double PAS_TIMP_MAX_ZILE = 30.0;
    public static final double SECUNDE_IN_ZI = 86400.0;
    public static final double OBLICITATE_ECLIPTICA_GRADE = 23.44;
    public static final double RAZA_SFERA_CELESTA = 2800.0;
    public static final double UNITATI_PER_UA = 140.0;
    public static final double KM_PER_UA = 149_597_870.7;
    public static final double DISTANTA_MAX_COADA_UA = 3.0;

    // Proiectie & Camera 3D
    public static final double DISTANTA_FOCALA = 850.0;
    public static final double Z_NEAR_CORPURI = 8.0;
    public static final double Z_NEAR_INELE = 25.0;
    public static final double SENSIBILITATE_ROTATIE = 0.007;
    public static final double ZOOM_MIN = 0.05;
    public static final double ZOOM_MAX = 25.0;
    public static final double FACTOR_ZOOM_IN = 1.12;
    public static final double FACTOR_ZOOM_OUT = 0.89;
    public static final int RAZA_MAX_PARTICULA_FUNDAL = 2;

    // LOD & Praguri Vizuale
    public static final int RAZA_MIN_TEXTURA_3D = 6;
    public static final int RAZA_MIN_ATMOSFERA = 12;
    public static final double ZOOM_MIN_ORBITA_SATELIT = 1.3;
    public static final double ZOOM_MIN_ETICHETA_SATELIT = 1.4;

    // Layout HUD (partajat intre SistemSolar3D si RandatorHUD)
    public static final int HUD_MARGINE = 16;
    public static final int HUD_SPATIU_VERTICAL = 8;
    public static final int HUD_PANOU_INFO_LATIME = 290;
    public static final int HUD_COMBO_Y = 24;
    public static final int HUD_COMBO_INALTIME = 28;
    public static final int HUD_PANOU_INFO_Y = HUD_COMBO_Y + HUD_COMBO_INALTIME + HUD_SPATIU_VERTICAL;

    public static int calculeazaHudDreaptaX(int latimeEcran) {
        return latimeEcran - HUD_PANOU_INFO_LATIME - HUD_MARGINE;
    }

    public static double unitatiLaUA(double distUnitati, double unitatiPerUA) {
        return distUnitati / Math.max(1e-6, unitatiPerUA);
    }

    public static double uaLaMilioaneKm(double ua) {
        return (ua * KM_PER_UA) / 1_000_000.0;
    }

    public static double calculeazaIntensitateCoadaCometa(double distUnitati) {
        double distMaxima = DISTANTA_MAX_COADA_UA * UNITATI_PER_UA;
        return Math.max(0.0, Math.min(1.0, distMaxima / Math.max(1.0, distUnitati)));
    }

    public static double calculeazaContributieCoadaSoare(double distUnitati) {
        double distReferinta = DISTANTA_MAX_COADA_UA * UNITATI_PER_UA;
        double d = Math.max(1.0, distUnitati);
        return Math.min(1.5, (distReferinta * distReferinta) / (d * d));
    }
}
