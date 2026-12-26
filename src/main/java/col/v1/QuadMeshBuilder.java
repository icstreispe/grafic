package col.v1;

import com.jme3.material.Material;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;
import com.jme3.util.BufferUtils;

import java.util.ArrayList;
import java.util.List;

public class QuadMeshBuilder {
    private final List<Vector3f> verts = new ArrayList<>();
    private final List<Vector2f> uvs = new ArrayList<>();
    private final List<Vector3f> normals = new ArrayList<>();
    private final List<Integer> indices = new ArrayList<>();

    public QuadMeshBuilder addQuad(Vector3f v00, Vector3f v01, Vector3f v10, Vector3f v11, float uvMax) {
        int base = verts.size();
        verts.addAll(List.of(v00, v01, v10, v11));
        uvs.addAll(List.of(new Vector2f(0, uvMax), new Vector2f(0, 0), new Vector2f(uvMax, uvMax), new Vector2f(uvMax, 0)));
        normals.addAll(List.of(Vector3f.UNIT_Y, Vector3f.UNIT_Y, Vector3f.UNIT_Y, Vector3f.UNIT_Y));
        indices.addAll(List.of(base, base + 1, base + 2, base + 2, base + 1, base + 3));
        return this;
    }

    public Geometry buildGeometry(String name, Material mat) {
        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(verts.toArray(new Vector3f[0])));
        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(uvs.toArray(new Vector2f[0])));
        mesh.setBuffer(VertexBuffer.Type.Normal, 3, BufferUtils.createFloatBuffer(normals.toArray(new Vector3f[0])));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(indices.stream().mapToInt(i -> i).toArray()));
        mesh.updateBound();

        Geometry geom = new Geometry(name, mesh);
        geom.setMaterial(mat);
        return geom;
    }
}
