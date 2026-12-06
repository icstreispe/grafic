package g3d.obiecte;

import java.util.ArrayList;
import java.util.List;

public class Piramida2Parametrica implements Obiect3D {
    @Override
    public String getNume() {
        return "6. Piramida (baza jos, varf sus)";
    }

    @Override
    public List<Punct3D> genereazaPuncte() {
        List<Punct3D> puncte = new ArrayList<>();
        for (double t = 0; t < 1500; t += 0.05) {
            double x0 = Math.cos(t);
            double y0 = Math.cos(Math.sqrt(2) * t);
            double z0 = Math.cos(Math.sqrt(3) * t);

            // 1. Generam cubul perfect [-1, 1]^3
            double m = Math.max(Math.abs(x0), Math.max(Math.abs(y0), Math.abs(z0)));
            double cx = x0 / m;
            double cy = y0 / m;
            double cz = z0 / m;

            // 2. Transformam cubul in piramida:
            // Cand cy = 1 (jos), factorul este 1.0 -> baza ramane un patrat plin [-1, 1]
            // Cand cy = -1 (sus), factorul este 0.0 -> fata de sus colapseaza intr-un singur punct (varful)
            double factor = (cy + 1.0) / 2.0;

            double x = cx * factor;
            double y = cy;
            double z = cz * factor;

            puncte.add(new Punct3D(x, y, z));
        }
        return puncte;
    }
}
