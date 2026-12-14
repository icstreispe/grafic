package ss.ss22;

public final class ConstanteUnivers {

    private ConstanteUnivers() {}

    // Astronomie & Timp
    public static final double PAS_TIMP_IMPLICIT_ZILE = 0.1;
    public static final double PAS_TIMP_MIN_ZILE = -30.0;
    public static final double PAS_TIMP_MAX_ZILE = 30.0;
    public static final double SECUNDE_IN_ZI = 86400.0;
    public static final double OBLICITATE_ECLIPTICA_GRADE = 23.44;
    public static final double RAZA_SFERA_CELESTA = 2800.0;

    // Proiectie & Camera 3D
    public static final double DISTANTA_FOCALA = 850.0;
    public static final double Z_NEAR_CORPURI = 8.0;
    public static final double Z_NEAR_INELE = 25.0;
    public static final double SENSIBILITATE_ROTATIE = 0.007;
    public static final double ZOOM_MIN = 0.05;
    public static final double ZOOM_MAX = 25.0;
    public static final double FACTOR_ZOOM_IN = 1.12;
    public static final double FACTOR_ZOOM_OUT = 0.89;
}
