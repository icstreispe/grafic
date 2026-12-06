package g3d.obiecte;

import java.util.ArrayList;
import java.util.List;

public class CilindruParametric implements Obiect3D {
    @Override
    public String getNume() {
        return "4. Cilindru (din variabila t)";
    }

    @Override
    public List<Punct3D> genereazaPuncte() {
        List<Punct3D> puncte = new ArrayList<>();
        for (double t = 0; t < 1500; t += 0.05) {
            double x0 = Math.cos(t);
            double y0 = Math.cos(Math.sqrt(2) * t);
            double z0 = Math.cos(Math.sqrt(3) * t);

            // Raza in planul orizontal (XZ) si inaltimea pe axa Y
            double razaXZ = Math.sqrt(x0 * x0 + z0 * z0);
            double m = Math.max(razaXZ, Math.abs(y0));

            puncte.add(new Punct3D(x0 / m, y0 / m, z0 / m));
        }
        return puncte;
    }
}
