package col.v1;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.*;
import com.jme3.util.BufferUtils;
import java.util.List;

public class MapMeshBuilder {

    public static final float TILE_SIZE = TerrainSampler.TILE_SIZE;

    private final AssetManager assetManager;
    private final TerrainSampler sampler;
    private final List<ObjectRenderer> renderables;

    public MapMeshBuilder(AssetManager assetManager, WbsMapParser.MapData mapData, NifModelSpawner spawner) {
        this.assetManager = assetManager;
        this.sampler = new TerrainSampler(mapData);
        this.renderables = List.of(
            new TerrainRenderer(assetManager, sampler, spawner),
            new WaterRenderer(assetManager, sampler),
            new InfrastructureRenderer(assetManager, sampler),
            new ImprovementRenderer(sampler, spawner),
            new FeatureRenderer(sampler, spawner),
            new BonusRenderer(sampler, spawner),
            new CityRenderer(assetManager, sampler, spawner),
            new UnitRenderer(sampler, spawner)
        );
    }

    public Node buildCompleteMapNode() {
        Node root = new Node("WorldMapNode");
        renderables.stream().map(ObjectRenderer::build).forEach(root::attachChild);
        for (MapLayer layer : MapLayer.values()) {
            Spatial child = root.getChild(layer.nodeName);
            if (child != null && !layer.visibleByDefault) child.setCullHint(Spatial.CullHint.Always);
        }
        return root;
    }

    public float getCenterHeight(int x, int y) { return sampler.centerHeight(x, y); }

    public Geometry createHoverHighlightGeometry() {
        Mesh mesh = new Mesh();
        mesh.setMode(Mesh.Mode.LineLoop);
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(new Vector3f[4]));
        mesh.setBuffer(VertexBuffer.Type.Index, 2, BufferUtils.createShortBuffer(new short[]{0, 1, 2, 3}));
        Geometry highlight = new Geometry("HoverHighlight", mesh);
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", ColorRGBA.Yellow);
        mat.getAdditionalRenderState().setLineWidth(3.5f);
        highlight.setMaterial(mat);
        return highlight;
    }

    public void updateHoverHighlight(Geometry highlight, int x, int y) {
        Vector3f[] corners = {
            sampler.cornerPos(x, y + 1, 0.55f), sampler.cornerPos(x + 1, y + 1, 0.55f),
            sampler.cornerPos(x + 1, y, 0.55f), sampler.cornerPos(x, y, 0.55f)
        };
        highlight.getMesh().setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(corners));
        highlight.getMesh().updateBound();
    }
}
