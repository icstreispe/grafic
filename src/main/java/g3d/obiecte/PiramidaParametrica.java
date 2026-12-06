package g3d.obiecte;


import java.util.ArrayList;
import java.util.List;

public class PiramidaParametrica implements Obiect3D {
    @Override
    public String getNume() {
        return "6. Piramida (din variabila t)";
    }

    @Override
    public List<Punct3D> genereazaPuncte() {
        List<Punct3D> puncte = new ArrayList<>();
        for (double t = 0; t < 1500; t += 0.05) {
            double x0 = Math.cos(t);
            double y0 = Math.cos(Math.sqrt(2) * t);
            double z0 = Math.cos(Math.sqrt(3) * t);

            // Folosim norma patrata (max) in planul XZ in loc de cerc
            double patratXZ = Math.max(Math.abs(x0), Math.abs(z0));
            double m = Math.max(patratXZ + (1 - y0) * 0.5, Math.abs(y0));

            double x = x0 / m;
            double y = y0 / m;
            double z = z0 / m;

            // Ingustam sectiunea patrata spre varf (y = -1)
            double factorPiramida = (1.0 + y) / 2.0;
            double maxXZ = Math.max(Math.abs(x), Math.abs(z));

            if (maxXZ > 0 && Math.abs(y) < 0.99) {
                x = (x / maxXZ) * factorPiramida;
                z = (z / maxXZ) * factorPiramida;
            }

            puncte.add(new Punct3D(x, y, z));
        }
        return puncte;
    }
}
