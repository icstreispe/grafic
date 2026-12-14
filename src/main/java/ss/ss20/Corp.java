package ss.ss20;

import com.fasterxml.jackson.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.awt.Color;
import java.awt.Point;
import java.awt.image.BufferedImage;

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
    private String nume;
    private String categorie;
    private TipCorp tip;

    // Elemente orbitale J2000.0
    private double semiaxaMare;
    private double excentricitate;
    private double inclinatieGrade;
    private double inclinatieRad;
    private double nodAscendentRad;
    private double nodAscendentGrade;
    private double argumentPeriheliuRad;
    private double argPeriheliuGrade;
    private double longitudineMedieJ2000;
    private double longMedieJ2000Grade;
    private double miscareZilnicaRad;
    private double perioadaZileReala;

    // Proprietati fizice si vizuale
    private double raza;
    private double vitezaRotatieAxa;
    private double rotatieAxa;
    private String distantaReala;
    private String perioadaOrbitala;
    private Color culoare;
    private Color culoareAtmosfera;
    @JsonIgnore
    private Corp parinte;


    // Textura
    private String fisierTextura;
    private String urlTextura;
    @JsonIgnore
    private volatile BufferedImage texturaImg;

    // Inele 3D
    private boolean areInele;
    private double inclinatieAxaRad;
    private double inelIntFactor;
    private double inelExtFactor;
    private Color culoareInel;

    // Coordonate calculate per cadru
    private double localX, localY, localZ;
    private double camX, camY, camZ;
    private int ecranX, ecranY, razaEcran;

    @JsonCreator
    public Corp(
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
        if (atmosferaHex != null) this.culoareAtmosfera = parseHex(atmosferaHex);
        this.parinteNume = parinteNume;
        this.fisierTextura = fisierTextura;
        this.urlTextura = urlTextura;
        this.inele = inele;
        this.perioadaZileReala = perioadaZileReala;
        this.miscareZilnicaRad = (perioadaZileReala != 0) ? (2.0 * Math.PI / perioadaZileReala) : 0;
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
        this.vitezaRotatieAxa = vitezaRotatieAxa;
        this.inclinatieGrade = inclinatieGrade;
        this.inclinatieRad = Math.toRadians(inclinatieGrade);
        this.nodAscendentRad = Math.toRadians(nodAscendentGrade);
        this.argumentPeriheliuRad = Math.toRadians(argPeriheliuGrade);
        this.longitudineMedieJ2000 = Math.toRadians(longMedieJ2000Grade);
        this.miscareZilnicaRad = (perioadaZileReala != 0) ? (2.0 * Math.PI / perioadaZileReala) : 0;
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
        this.localX = x;
        this.localY = y;
        this.localZ = z;
    }

    // --- CONFIGURARE ---

    public void seteazaTextura(String fisierLocal, String urlSursa) {
        this.fisierTextura = fisierLocal;
        this.urlTextura = urlSursa;
    }

    public void seteazaAtmosfera(Color culoareAtmosfera) {
        this.culoareAtmosfera = culoareAtmosfera;
    }

    public void seteazaImagineTextura(BufferedImage img) {
        this.texturaImg = img;
    }

    public void configureazaInele(double inclinatieAxaGrade, double factorInt, double factorExt, Color culoareInel) {
        this.areInele = true;
        this.inclinatieAxaRad = Math.toRadians(inclinatieAxaGrade);
        this.inelIntFactor = factorInt;
        this.inelExtFactor = factorExt;
        this.culoareInel = culoareInel;
    }

    // --- COMPORTAMENT (TELL, DON'T ASK) ---

    public void rotesteInJurulAxei(double directieTimp) {
        this.rotatieAxa += this.vitezaRotatieAxa * directieTimp;
    }

    public void actualizeazaPozitieLocala(double x, double y, double z) {
        this.localX = x;
        this.localY = y;
        this.localZ = z;
    }

    public void actualizeazaProiectie(double[] coordCamera, Point punctEcran, double scala) {
        this.camX = coordCamera[0];
        this.camY = coordCamera[1];
        this.camZ = coordCamera[2];
        this.ecranX = punctEcran.x;
        this.ecranY = punctEcran.y;
        this.razaEcran = Math.max(1, (int) (this.raza * scala));
    }

    // Adauga in Corp.java pentru deserializare directa Jackson:
    private String parinteNume;
    private InelConfig inele;

    public static class InelConfig {
        public double inclinatieAxaGrade;
        public double factorInt;
        public double factorExt;
        public String culoare;
    }

    public void setCuloare(String hex) {
        this.culoare = parseHex(hex);
    }

    public void setCuloareAtmosfera(String hex) {
        this.culoareAtmosfera = parseHex(hex);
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



    // Apelat o singura data dupa citirea din JSON pentru a lega parintele si a precalcula radianii
    public void initializeazaDupaJson(Corp parinteRezolvat, String bazaUrlTexturi) {
        this.parinte = parinteRezolvat;
        this.inclinatieRad = Math.toRadians(inclinatieGrade);
        this.nodAscendentRad = Math.toRadians(nodAscendentGrade);
        this.argumentPeriheliuRad = Math.toRadians(argPeriheliuGrade);
        this.longitudineMedieJ2000 = Math.toRadians(longMedieJ2000Grade);
        this.miscareZilnicaRad = (perioadaZileReala != 0) ? (2.0 * Math.PI / perioadaZileReala) : 0;

        if (fisierTextura != null && urlTextura != null && !urlTextura.startsWith("http")) {
            this.urlTextura = bazaUrlTexturi + urlTextura;
        }
        if (inele != null) {
            configureazaInele(
                    inele.inclinatieAxaGrade,
                    inele.factorInt,
                    inele.factorExt,
                    parseHex(inele.culoare)
            );
        }
    }
    @JsonIgnore
    public BufferedImage getTexturaImg() { return texturaImg; }

    @JsonIgnore
    public Corp getParinte() { return parinte; }

    @JsonIgnore
    public double[] getPozitieLocala() { return new double[]{localX, localY, localZ}; }

    @JsonIgnore
    public double[] getCoordonateCamera() { return new double[]{camX, camY, camZ}; }


    public boolean continePunctEcran(int mx, int my) {
        int razaClick = Math.max(12, razaEcran + 5);
        return Math.hypot(mx - ecranX, my - ecranY) <= razaClick;
    }

    public boolean esteMaiAproapeDecat(Corp altCorp) {
        return altCorp == null || this.camZ < altCorp.camZ;
    }

    public boolean esteSteaIndepartata() {
        return tip == TipCorp.STEA_FUNDAL || tip == TipCorp.STEA_CONSTELATIE;
    }

    public boolean esteSelectabil() {
        return !esteSteaIndepartata() && tip != TipCorp.ASTEROID;
    }

    public boolean areOrbitaVizibila(double zoom) {
        if (tip != TipCorp.PLANETA && tip != TipCorp.SATELIT && tip != TipCorp.COMETA) return false;
        return tip != TipCorp.SATELIT || zoom >= 1.3;
    }

    public boolean areEtichetaVizibila(double zoom) {
        if (nume == null) return false;
        return (tip == TipCorp.PLANETA || tip == TipCorp.COMETA) || (tip == TipCorp.SATELIT && zoom >= 1.4);
    }

    public boolean orbiteazaPe(Corp posibilParinte) {
        return this.parinte == posibilParinte;
    }

    @Override
    public String toString() {
        return (tip == TipCorp.SATELIT && parinte != null) ? (nume + " (" + parinte.getNume() + ")") : nume;
    }
}
