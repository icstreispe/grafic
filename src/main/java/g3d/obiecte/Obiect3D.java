package g3d.obiecte;


import java.util.List;

// 2. Interfata pentru orice obiect 3D generat dintr-o singura variabila
public interface Obiect3D {
    String getNume();

    List<Punct3D> genereazaPuncte();
}
