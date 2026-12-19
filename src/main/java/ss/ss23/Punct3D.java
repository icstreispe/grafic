package ss.ss23;

public record Punct3D(double x, double y, double z) {

    public static final Punct3D ZERO = new Punct3D(0, 0, 0);

    public Punct3D aduna(Punct3D alt) {
        return new Punct3D(this.x + alt.x, this.y + alt.y, this.z + alt.z);
    }

    public Punct3D scade(Punct3D alt) {
        return new Punct3D(this.x - alt.x, this.y - alt.y, this.z - alt.z);
    }

    public Punct3D inmulteste(double scalar) {
        return new Punct3D(this.x * scalar, this.y * scalar, this.z * scalar);
    }

    public Punct3D mijloc(Punct3D alt) {
        return new Punct3D(
                (this.x + alt.x) * 0.5,
                (this.y + alt.y) * 0.5,
                (this.z + alt.z) * 0.5
        );
    }

    public double lungime() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public Punct3D normalizeaza() {
        double len = lungime();
        return (len > 1e-9) ? new Punct3D(x / len, y / len, z / len) : ZERO;
    }

    public double produsScalar(Punct3D alt) {
        return this.x * alt.x + this.y * alt.y + this.z * alt.z;
    }

    public Punct3D produsVectorial(Punct3D alt) {
        return new Punct3D(
                this.y * alt.z - this.z * alt.y,
                this.z * alt.x - this.x * alt.z,
                this.x * alt.y - this.y * alt.x
        );
    }
}
