package ss.ss19;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class Corp {
    public String nume;
    public String categorie;
    public TipCorp tip;

    // Elemente orbitale J2000.0 (pentru calculul pozitiilor reale la orice data calendaristica)
    public double semiaxaMare;          // Raza vizuala in simulare
    public double excentricitate;       // e
    public double inclinatieGrade;
    public double inclinatieRad;        // i
    public double nodAscendentRad;      // Omega
    public double argumentPeriheliuRad; // omega
    public double longitudineMedieJ2000;// L0 (radiani la 1 Ianuarie 2000, 12:00 TT)
    public double miscareZilnicaRad;    // n (radiani / zi)

    // Proprietati fizice si vizuale
    public double raza;
    public double vitezaRotatieAxa;
    public double rotatieAxa;
    public String distantaReala;
    public String perioadaOrbitala;
    public Color culoare;
    public Color culoareAtmosfera;
    public Corp parinte;

    // Textura reala
    public String fisierTextura;
    public String urlTextura;
    public volatile BufferedImage texturaImg;

    // Inele 3D
    public boolean areInele;
    public double inclinatieAxaRad;
    public double inelIntFactor;
    public double inelExtFactor;
    public Color culoareInel;

    // Coordonate calculate la fiecare cadru
    public double unghiExcentricE;
    public double localX, localY, localZ;
    public double x, y, z;
    public int ecranX, ecranY, razaEcran;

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
        this.tip = TipCorp.STEA_FUNDAL;
        this.localX = x;
        this.localY = y;
        this.localZ = z;
        this.raza = raza;
        this.culoare = culoare;
    }

    public void seteazaTextura(String fisierLocal, String urlSursa) {
        this.fisierTextura = fisierLocal;
        this.urlTextura = urlSursa;
    }

    public void configureazaInele(double inclinatieAxaGrade, double factorInt, double factorExt, Color culoareInel) {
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
