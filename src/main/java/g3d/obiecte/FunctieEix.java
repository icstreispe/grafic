package g3d.obiecte;

import java.util.ArrayList;
import java.util.List;

public class FunctieEix  implements Obiect3D {

    @Override
    public String getNume() {
        return "Functie e^ix";
    }

    @Override
    public List<Punct3D> genereazaPuncte() {
        var points = new ArrayList<Punct3D>();
        // 1. Generăm punctele funcției spațiale: f(t) = (t, cos(t), sin(t))
        // Trecem t de la -4*PI la 4*PI pentru a vedea mai multe spire
        for (double t = -4 * Math.PI; t <= 4 * Math.PI; t += 0.05) {
            double x = t * 0.1;       // Scalăm puțin axa X să încapă frumos
            double y = Math.cos(t);   // Partea reală
            double z = Math.sin(t);   // Partea imaginară
            points.add(new Punct3D(x, y, z));
        }
        return points;
    }
}
