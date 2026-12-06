package g3d.obiecte;

import g3d.obiecte.Obiect3D;
import g3d.obiecte.Punct3D;

import java.util.ArrayList;
import java.util.List;

public class Con2Parametric implements Obiect3D {
    @Override
    public String getNume() {
        return "5. Con (baza jos, varf sus)";
    }

    @Override
    public List<Punct3D> genereazaPuncte() {
        List<Punct3D> puncte = new ArrayList<>();
        for (double t = 0; t < 1500; t += 0.05) {
            double x0 = Math.cos(t);
            double y0 = Math.cos(Math.sqrt(2) * t);
            double z0 = Math.cos(Math.sqrt(3) * t);

            // 1. Generam cilindrul perfect (raza 1 in plan XZ, inaltime [-1, 1] pe Y)
            double razaXZ = Math.sqrt(x0 * x0 + z0 * z0);
            double m = Math.max(razaXZ, Math.abs(y0));
            double cx = x0 / m;
            double cy = y0 / m;
            double cz = z0 / m;

            // 2. Transformam cilindrul in con:
            // Jos (cy = 1): factor = 1.0 -> discul de baza ramane plin dedesubt
            // Sus (cy = -1): factor = 0.0 -> capacul de sus devine varful conului
            double factor = (cy + 1.0) / 2.0;

            double x = cx * factor;
            double y = cy;
            double z = cz * factor;

            puncte.add(new Punct3D(x, y, z));
        }
        return puncte;
    }
}
