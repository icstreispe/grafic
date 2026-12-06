package g3d.obiecte;


import java.util.ArrayList;
import java.util.List;

// --- OBIECTUL 1: Cubul generat din variabila 't' ---
public class CubParametric implements Obiect3D {
    @Override
    public String getNume() {
        return "1. Cub (6 fete din variabila t)";
    }

    @Override
    public List<Punct3D> genereazaPuncte() {
        List<Punct3D> puncte = new ArrayList<>();
        for (double t = 0; t < 1500; t += 0.05) {
            double x0 = Math.cos(t);
            double y0 = Math.cos(Math.sqrt(2) * t);
            double z0 = Math.cos(Math.sqrt(3) * t);

            double m = Math.max(Math.abs(x0), Math.max(Math.abs(y0), Math.abs(z0)));
            puncte.add(new Punct3D(x0 / m, y0 / m, z0 / m));
        }
        return puncte;
    }
}
