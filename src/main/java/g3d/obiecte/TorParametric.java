package g3d.obiecte;


import java.util.ArrayList;
import java.util.List;

// --- OBIECTUL 3: Tor (Colac) generat din variabila 't' ---
public class TorParametric implements Obiect3D {
    @Override
    public String getNume() {
        return "3. Tor / Colac (din variabila t)";
    }

    @Override
    public List<Punct3D> genereazaPuncte() {
        List<Punct3D> puncte = new ArrayList<>();
        double R = 0.7; // Raza mare
        double r = 0.3; // Raza mica
        for (double t = 0; t < 1500; t += 0.05) {
            double u = t;
            double v = Math.sqrt(2) * t;

            double x = (R + r * Math.cos(v)) * Math.cos(u);
            double y = (R + r * Math.cos(v)) * Math.sin(u);
            double z = r * Math.sin(v);
            puncte.add(new Punct3D(x, y, z));
        }
        return puncte;
    }
}
