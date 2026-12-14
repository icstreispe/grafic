package ss;

import java.awt.*;

// Clasa interna pentru a defini fiecare planeta
public class Planeta {
    String nume;
    double distanta;
    double raza;
    double vitezaUnghiulara;
    double unghi;
    Color culoare;

    // Coordonatele 3D calculate la fiecare cadru
    double x, y, z;

    Planeta(String nume, int distanta, int raza, double vitezaUnghiulara, Color culoare) {
        this.nume = nume;
        this.distanta = distanta;
        this.raza = raza;
        this.vitezaUnghiulara = vitezaUnghiulara;
        this.culoare = culoare;
        this.unghi = Math.random() * 2 * Math.PI; // Pozitie initiala aleatorie
    }

    int getDistanta (){
        return (int) distanta;
    }

    int getRaza (){
        return (int) raza;
    }


    Planeta(String nume, double distanta, double raza, double vitezaUnghiulara, Color culoare) {
        this.nume = nume;
        this.distanta = distanta;
        this.raza = raza;
        this.vitezaUnghiulara = vitezaUnghiulara;
        this.culoare = culoare;
        this.unghi = Math.random() * 2 * Math.PI;
    }
}