package ss;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Corp {
    TipCorp tip;
    String nume;
    String categorie;
    double distanta;
    double raza;
    double vitezaMedie;
    double vitezaUnghiulara;
    double vitezaRotatieAxa;
    double rotatieAxa;
    double unghi;           // Anomalia excentrica
    Color culoare;
    Color culoareAtmosfera; // Daca nu e null, deseneaza halou atmosferic
    Corp parinte;
    StilTextura textura = StilTextura.SIMPLU;

    double inclinatieGrade;
    double inclinatieRad;   // Inclinarea orbitei (in radiani)
    double nodAscendentRad; // Directia in care este inclinata orbita
    double semiaxaMare;     // 'a' - raza medie a orbitei
    double excentricitate;  // 'e' - intre 0 (cerc) si <1 (elipsa alungita)
    double argumentPeriheliuRad; // Orientarea axei lungi a elipsei

    String distantaReala;
    String perioadaOrbitala;

    // Proprietati pentru inele 3D (banda intre razaInterioara si razaExterioara)
    boolean areInele; // Bifa optionala pentru inele planetare (ex. Saturn)
    double inclinatieAxaRad;
    double inelIntFactor;
    double inelExtFactor;
    Color culoareInel;

    double localX, localY, localZ;
    double x, y, z;

    // Coordonate pe ecran (salvate ca sa stim pe ce corp am dat click)
    int ecranX, ecranY, razaEcran;


    //        // Textura reala (harta ecuirectangulara)
        String fisierTextura;
        String urlTextura;
        volatile BufferedImage texturaImg;

    Corp(String nume, TipCorp tip, double semiaxaMare, double excentricitate, double raza,
         double vitezaMedie, double inclinatieGrade, Color culoare, Corp parinte) {
        this.nume = nume;
        this.tip = tip;
        this.semiaxaMare = semiaxaMare;
        this.excentricitate = excentricitate;
        this.raza = raza;
        this.vitezaMedie = vitezaMedie;
        this.inclinatieRad = Math.toRadians(inclinatieGrade);
        this.nodAscendentRad = Math.random() * 2 * Math.PI;
        this.argumentPeriheliuRad = Math.random() * 2 * Math.PI;
        this.culoare = culoare;
        this.parinte = parinte;
        this.unghi = Math.random() * 2 * Math.PI;
    }

    Corp(String nume, String categorie, TipCorp tip, double semiaxaMare, double excentricitate,
         double raza, double vitezaMedie, double inclinatieGrade,
         String distantaReala, String perioadaOrbitala, Color culoare, Corp parinte) {
        this.nume = nume;
        this.categorie = categorie;
        this.tip = tip;
        this.semiaxaMare = semiaxaMare;
        this.excentricitate = excentricitate;
        this.raza = raza;
        this.vitezaMedie = vitezaMedie;
        this.inclinatieGrade = inclinatieGrade;
        this.inclinatieRad = Math.toRadians(inclinatieGrade);
        this.nodAscendentRad = Math.random() * 2 * Math.PI;
        this.argumentPeriheliuRad = Math.random() * 2 * Math.PI;
        this.distantaReala = distantaReala;
        this.perioadaOrbitala = perioadaOrbitala;
        this.culoare = culoare;
        this.parinte = parinte;
        this.unghi = Math.random() * 2 * Math.PI;
    }

    // Constructor pentru corpuri care orbiteaza sau sunt in sistem
    Corp(String nume, TipCorp tip, double distanta, double raza, double vitezaUnghiulara, Color culoare, Corp parinte) {
        this.nume = nume;
        this.tip = tip;
        this.distanta = distanta;
        this.raza = raza;
        this.vitezaUnghiulara = vitezaUnghiulara;
        this.culoare = culoare;
        this.parinte = parinte;
        this.unghi = Math.random() * 2 * Math.PI;
    }

    Corp(String nume, TipCorp tip, double distanta, double raza, double vitezaUnghiulara,
         double inclinatieGrade, Color culoare, Corp parinte) {
        this.nume = nume;
        this.tip = tip;
        this.distanta = distanta;
        this.raza = raza;
        this.vitezaUnghiulara = vitezaUnghiulara;
        this.inclinatieRad = Math.toRadians(inclinatieGrade);
        this.nodAscendentRad = Math.random() * 2 * Math.PI; // Orientare spatiala variata
        this.culoare = culoare;
        this.parinte = parinte;
        this.unghi = Math.random() * 2 * Math.PI;
    }

    // Constructor rapid pentru stelele fixe de pe fundal
    Corp(double x, double y, double z, double raza, Color culoare) {
        this.tip = TipCorp.STEA_FUNDAL;
        this.localX = x;
        this.localY = y;
        this.localZ = z;
        this.raza = raza;
        this.culoare = culoare;
    }


        Corp(String nume, String categorie, TipCorp tip, double semiaxaMare, double excentricitate,
             double raza, double vitezaMedie, double vitezaRotatieAxa, double inclinatieGrade,
             String distantaReala, String perioadaOrbitala, Color culoare, Corp parinte) {
            this.nume = nume;
            this.categorie = categorie;
            this.tip = tip;
            this.semiaxaMare = semiaxaMare;
            this.excentricitate = excentricitate;
            this.raza = raza;
            this.vitezaMedie = vitezaMedie;
            this.vitezaRotatieAxa = vitezaRotatieAxa;
            this.inclinatieGrade = inclinatieGrade;
            this.inclinatieRad = Math.toRadians(inclinatieGrade);
            this.nodAscendentRad = Math.random() * 2 * Math.PI;
            this.argumentPeriheliuRad = Math.random() * 2 * Math.PI;
            this.distantaReala = distantaReala;
            this.perioadaOrbitala = perioadaOrbitala;
            this.culoare = culoare;
            this.parinte = parinte;
            this.unghi = Math.random() * 2 * Math.PI;
            this.rotatieAxa = Math.random() * 2 * Math.PI;
        }

    void seteazaTextura(String fisierLocal, String urlSursa) {
            this.fisierTextura = fisierLocal;
            this.urlTextura = urlSursa;
        }

    void configureazaInele(double inclinatieAxaGrade, double factorInt, double factorExt, Color culoareInel) {
        this.areInele = true;
        this.inclinatieAxaRad = Math.toRadians(inclinatieAxaGrade);
        this.inelIntFactor = factorInt;
        this.inelExtFactor = factorExt;
        this.culoareInel = culoareInel;
    }

    @Override
    public String toString() {
        if (tip == TipCorp.SATELIT && parinte != null) {
            return nume + " (" + parinte.nume + ")";
        }
        return nume;
    }
}