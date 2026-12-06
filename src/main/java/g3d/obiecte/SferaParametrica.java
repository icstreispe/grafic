package g3d.obiecte;

import java.util.ArrayList;
import java.util.List;

// --- OBIECTUL 2: Sfera generata din variabila 't' ---
public class SferaParametrica implements Obiect3D {
    @Override
    public String getNume() {
        return "2. Sfera (din variabila t)";
    }

    @Override
    public List<Punct3D> genereazaPuncte() {
        List<Punct3D> puncte = new ArrayList<>();
        for (double t = 0; t < 1500; t += 0.05) {
            double x0 = Math.cos(t);
            double y0 = Math.cos(Math.sqrt(2) * t);
            double z0 = Math.cos(Math.sqrt(3) * t);

            // Impartim la lungimea vectorului (norma euclidiana) in loc de max
            double lungime = Math.sqrt(x0 * x0 + y0 * y0 + z0 * z0);
            puncte.add(new Punct3D(x0 / lungime, y0 / lungime, z0 / lungime));
        }
        return puncte;
    }
}
