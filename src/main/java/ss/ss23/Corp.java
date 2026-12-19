package ss.ss23;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.awt.image.BufferedImage;

import static ss.ss23.ConstanteUnivers.*;

@Setter
@Getter
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.NONE,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        creatorVisibility = JsonAutoDetect.Visibility.PUBLIC_ONLY
)
public class Corp {
    private String id;
    private String nume;
    private String categorie;
    private TipCorp tip;

    private double semiaxaMare;
    private double excentricitate;
    private double inclinatieRad;
    private double nodAscendentRad;
    private double argumentPeriheliuRad;
    private double longitudineMedieJ2000;
    private double perioadaZileReala;

    private double raza;
    private double vitezaRotatieAxa;
    private double rotatieAxa;
    private String distantaReala;
    private String perioadaOrbitala;
    private Color culoare;
    private Color culoareAtmosfera;

    private String parinteNume;

    @JsonIgnore
    private Corp parinte;

    private String fisierTextura;
    private String urlTextura;

    @JsonIgnore
    private volatile BufferedImage texturaImg;

    private boolean areInele;
    private double inclinatieAxaRad;
    private double inelIntFactor;
    private double inelExtFactor;
    private Color culoareInel;

    @JsonIgnore
    private Punct3D pozitieLocala = Punct3D.ZERO;

    @JsonIgnore
    private Punct3D coordonateCamera = Punct3D.ZERO;

    @JsonIgnore
    private Point pozitieEcran = new Point(-10000, -10000);

    @JsonIgnore
    private int razaEcran = 0;

    @JsonCreator
    public Corp(
            @JsonProperty("id") String id,
            @JsonProperty("nume") String nume,
            @JsonProperty("categorie") String categorie,
            @JsonProperty("tip") TipCorp tip,
            @JsonProperty("semiaxaMare") double semiaxaMare,
            @JsonProperty("excentricitate") double excentricitate,
            @JsonProperty("raza") double raza,
            @JsonProperty("perioadaZileReala") double perioadaZileReala,
            @JsonProperty("vitezaRotatieAxa") double vitezaRotatieAxa,
            @JsonProperty("inclinatieGrade") double inclinatieGrade,
            @JsonProperty("nodAscendentGrade") double nodAscendentGrade,
            @JsonProperty("argPeriheliuGrade") double argPeriheliuGrade,
            @JsonProperty("longMedieJ2000Grade") double longMedieJ2000Grade,
            @JsonProperty("inclinatieAxaGrade") double inclinatieAxaGrade,
            @JsonProperty("raOre") Double raOre,
            @JsonProperty("decGrade") Double decGrade,
            @JsonProperty("magnitudine") Double magnitudine,
            @JsonProperty("distantaReala") String distantaReala,
            @JsonProperty("perioadaOrbitala") String perioadaOrbitala,
            @JsonProperty("culoare") String culoareHex,
            @JsonProperty("culoareAtmosfera") String atmosferaHex,
            @JsonProperty("parinteNume") String parinteNume,
            @JsonProperty("fisierTextura") String fisierTextura,
            @JsonProperty("urlTextura") String urlTextura,
            @JsonProperty("inele") InelConfig inele
    ) {
        this(nume, categorie, tip, semiaxaMare, excentricitate, raza, perioadaZileReala, vitezaRotatieAxa,
                inclinatieGrade, nodAscendentGrade, argPeriheliuGrade, longMedieJ2000Grade,
                distantaReala, perioadaOrbitala, parseHex(culoareHex), null);
        this.id = id;
        this.inclinatieAxaRad = Math.toRadians(inclinatieAxaGrade);
        if (atmosferaHex != null) this.culoareAtmosfera = parseHex(atmosferaHex);
        this.parinteNume = parinteNume;
        this.fisierTextura = fisierTextura;
        this.urlTextura = urlTextura;
        if (inele != null) {
            configureazaInele(inele.inclinatieAxaGrade, inele.factorInt, inele.factorExt, parseHex(inele.culoare));
        }
        if (raOre != null && decGrade != null) {
            seteazaPozitieCelesta(raOre, decGrade, magnitudine != null ? magnitudine : 2.0);
        }
    }

    public Corp(String nume, String categorie, TipCorp tip, double semiaxaMare, double excentricitate,
                double raza, double perioadaZileReala, double vitezaRotatieAxa,
                double inclinatieGrade, double nodAscendentGrade, double argPeriheliuGrade, double longMedieJ2000Grade,
                String distantaReala, String perioadaOrbitala, Color culoare, Corp parinte) {
        this.nume = nume;
        this.categorie = categorie;
        this.tip = tip;
        this.semiaxaMare = semiaxaMare;
        this.excentricitate = excentricitate;
        this.raza = raza;
        this.perioadaZileReala = perioadaZileReala;
        this.vitezaRotatieAxa = vitezaRotatieAxa;
        this.inclinatieRad = Math.toRadians(inclinatieGrade);
        this.nodAscendentRad = Math.toRadians(nodAscendentGrade);
        this.argumentPeriheliuRad = Math.toRadians(argPeriheliuGrade);
        this.longitudineMedieJ2000 = Math.toRadians(longMedieJ2000Grade);
        this.distantaReala = distantaReala;
        this.perioadaOrbitala = perioadaOrbitala;
        this.culoare = culoare;
        this.parinte = parinte;
        this.rotatieAxa = Math.random() * 2 * Math.PI;
    }

    public Corp(double x, double y, double z, double raza, Color culoare) {
        this(null, TipCorp.STEA_FUNDAL, x, y, z, raza, culoare);
    }

    public Corp(String nume, TipCorp tip, double x, double y, double z, double raza, Color culoare) {
        this(nume, null, tip, 0, 0, raza, 0, 0, 0, 0, 0, 0, null, null, culoare, null);
        this.pozitieLocala = new Punct3D(x, y, z);
    }

    public void seteazaPozitieCelesta(double raOre, double decGrade, double magnitudine) {
        if (this.tip == null) this.tip = TipCorp.STEA_CONSTELATIE;
        double raRad = Math.toRadians(raOre * 15.0);
        double decRad = Math.toRadians(decGrade);

        double xEq = RAZA_SFERA_CELESTA * Math.cos(decRad) * Math.cos(raRad);
        double yEq = RAZA_SFERA_CELESTA * Math.sin(decRad);
        double zEq = RAZA_SFERA_CELESTA * Math.cos(decRad) * Math.sin(raRad);

        double obliq = Math.toRadians(OBLICITATE_ECLIPTICA_GRADE);
        double yEcl = -(yEq * Math.cos(obliq) - zEq * Math.sin(obliq));
        double zEcl = yEq * Math.sin(obliq) + zEq * Math.cos(obliq);

        this.pozitieLocala = new Punct3D(xEq, yEcl, zEcl);
        this.raza = Math.max(1.2, Math.min(3.6, 2.6 - magnitudine * 0.45));
        if (this.culoare == null) this.culoare = Color.WHITE;
    }

    public void initializeazaDupaJson(Corp parinteRezolvat, String bazaUrlTexturi) {
        this.parinte = parinteRezolvat;
        if (fisierTextura != null && urlTextura != null && !urlTextura.startsWith("http")) {
            this.urlTextura = bazaUrlTexturi + urlTextura;
        }
    }

    public double getMiscareZilnicaRad() {
        return (perioadaZileReala != 0) ? (2.0 * Math.PI / perioadaZileReala) : 0.0;
    }

    public double getInclinatieGrade() {
        return Math.toDegrees(inclinatieRad);
    }

    public void configureazaInele(double inclinatieAxaGrade, double factorInt, double factorExt, Color culoareInel) {
        this.areInele = true;
        this.inclinatieAxaRad = Math.toRadians(inclinatieAxaGrade);
        this.inelIntFactor = factorInt;
        this.inelExtFactor = factorExt;
        this.culoareInel = culoareInel;
    }

    public void actualizeazaProiectieEcran(Point pozitieEcran, int razaEcran) {
        this.pozitieEcran = pozitieEcran;
        this.razaEcran = razaEcran;
    }

    public void actualizeazaProiectieEcran(int ecranX, int ecranY, int razaEcran) {
        this.pozitieEcran = new Point(ecranX, ecranY);
        this.razaEcran = razaEcran;
    }

    public void rotesteInJurulAxei(double directieTimp) {
        this.rotatieAxa += this.vitezaRotatieAxa * directieTimp;
    }

    public void actualizeazaPozitieLocala(Punct3D pos) {
        this.pozitieLocala = pos;
    }

    public void seteazaImagineTextura(BufferedImage img) {
        this.texturaImg = img;
    }

    @JsonIgnore public int getEcranX() { return pozitieEcran.x; }
    @JsonIgnore public int getEcranY() { return pozitieEcran.y; }
    @JsonIgnore public double getCamZ() { return coordonateCamera.z(); }

    public boolean continePunctEcran(int mx, int my) {
        int razaClick = Math.max(12, razaEcran + 5);
        return pozitieEcran.distance(mx, my) <= razaClick;
    }

    public boolean esteMaiAproapeDecat(Corp altCorp) {
        return altCorp == null || this.coordonateCamera.z() < altCorp.coordonateCamera.z();
    }

    public boolean esteSteaIndepartata() {
        return tip == TipCorp.STEA_FUNDAL || tip == TipCorp.STEA_CONSTELATIE;
    }

    public boolean esteSelectabil() {
        return !esteSteaIndepartata() && tip != TipCorp.ASTEROID;
    }

    public boolean areOrbitaVizibila(double zoom) {
        if (tip != TipCorp.PLANETA && tip != TipCorp.SATELIT && tip != TipCorp.COMETA) return false;
        return tip != TipCorp.SATELIT || zoom >= ZOOM_MIN_ORBITA_SATELIT;
    }

    public boolean areEtichetaVizibila(double zoom) {
        if (nume == null) return false;
        return (tip == TipCorp.PLANETA || tip == TipCorp.COMETA) || (tip == TipCorp.SATELIT && zoom >= ZOOM_MIN_ETICHETA_SATELIT);
    }

    public boolean orbiteazaPe(Corp posibilParinte) {
        return this.parinte == posibilParinte;
    }

    private static Color parseHex(String hex) {
        if (hex == null || hex.isBlank()) return Color.WHITE;
        String clean = hex.startsWith("#") ? hex.substring(1) : hex;
        int r = Integer.parseInt(clean.substring(0, 2), 16);
        int g = Integer.parseInt(clean.substring(2, 4), 16);
        int b = Integer.parseInt(clean.substring(4, 6), 16);
        int a = (clean.length() >= 8) ? Integer.parseInt(clean.substring(6, 8), 16) : 255;
        return new Color(r, g, b, a);
    }
    @Override
    public String toString() {
        return (tip == TipCorp.SATELIT && parinte != null) ? (nume + " (" + parinte.getNume() + ")") : nume;
    }
    public static class InelConfig {
        public double inclinatieAxaGrade;
        public double factorInt;
        public double factorExt;
        public String culoare;
    }
    public boolean esteSoare() {
        return tip == TipCorp.SOARE;
    }
}