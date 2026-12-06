package g3d.obiecte;

import java.util.ArrayList;
import java.util.List;

public class ConParametric implements Obiect3D {
    @Override
    public String getNume() {
        return "5. Con (din variabila t)";
    }

    @Override
    public List<Punct3D> genereazaPuncte() {
        List<Punct3D> puncte = new ArrayList<>();
        for (double t = 0; t < 1500; t += 0.05) {
            double x0 = Math.cos(t);
            double y0 = Math.cos(Math.sqrt(2) * t);
            double z0 = Math.cos(Math.sqrt(3) * t);

            double razaXZ = Math.sqrt(x0 * x0 + z0 * z0);
            
            // Proiectam pe suprafata conica (baza jos la y = 1, varful sus la y = -1)
            double m = Math.max(razaXZ + (1 - y0) * 0.5, Math.abs(y0));
            double x = x0 / m;
            double y = y0 / m;
            double z = z0 / m;

            // Ajustam raza in functie de inaltimea y pentru a inchide varful
            double factorCon = (1.0 + y) / 2.0;
            double lungimeCurenta = Math.sqrt(x * x + z * z);
            
            if (lungimeCurenta > 0 && Math.abs(y) < 0.999) {
                x = (x / lungimeCurenta) * factorCon;
                z = (z / lungimeCurenta) * factorCon;
            }

            puncte.add(new Punct3D(x, y, z));
        }
        return puncte;
    }
}
