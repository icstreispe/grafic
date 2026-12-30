package col.v1;

import com.jme3.app.SimpleApplication;
import com.jme3.asset.plugins.ClasspathLocator;
import com.jme3.asset.plugins.FileLocator;
import com.jme3.font.BitmapText;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.system.AppSettings;

import java.util.List;

public class Colonization3DViewer extends SimpleApplication {

    public static final ColorRGBA GREEN = new ColorRGBA(0.11f, 0.28f, 0.08f, 1f);

    private static final String WBS_FILE = "Americas Gigantic - Historic, permanent (beta).ColonizationWBSave";
    private static final String DDS_FOLDER = "dds";
    public static final String ART_ROOT_MOD = "D:/SteamLibrary/steamapps/common/Civilization IV Colonization/Mods/WeThePeople/Assets/Art";
    public static final String ART_ROOT_GAME = "D:/SteamLibrary/steamapps/common/Civilization IV Colonization/Assets/Art";
    public static final String ROOT_MOD = "D:/SteamLibrary/steamapps/common/Civilization IV Colonization/Mods/WeThePeople";
    public static final String ROOT_GAME = "D:/SteamLibrary/steamapps/common/Civilization IV Colonization";
    public static final List<String> roots = List.of(ART_ROOT_MOD, ART_ROOT_GAME);

    private MapData mapData;
    private MapMeshBuilder meshBuilder;
    private RtsCameraController cameraController;
    private NifModelSpawner spawner;

    private Node worldMapNode;
    private Geometry hoverHighlight;
    private BitmapText hoverHudText;
    private BitmapText controlsHudText;

    public static void main(String[] args) {
        Colonization3DViewer app = new Colonization3DViewer();
        AppSettings settings = new AppSettings(true);
        settings.setTitle("WTP 3D Map Viewer");
        settings.setResolution(1600, 900);
        settings.setResizable(true);
        app.setSettings(settings);
        app.setShowSettings(false);
        app.start();
    }

    @Override
    public void simpleInitApp() {
        flyCam.setEnabled(false);
        inputManager.setCursorVisible(true);
        setDisplayStatView(false);
        viewPort.setBackgroundColor(new ColorRGBA(0.45f, 0.7f, 0.95f, 1.0f));
        cam.setFrustumFar(5000f);

        ensureShaderFiles();
        assetManager.registerLocator("shader_cache", FileLocator.class);
        assetManager.registerLocator(DDS_FOLDER, FileLocator.class);
        assetManager.registerLocator(ART_ROOT_MOD, FileLocator.class);
        assetManager.registerLocator(ART_ROOT_GAME, FileLocator.class);
        assetManager.registerLoader(CivNifLoader.class, "nif");

        spawner = new NifModelSpawner(assetManager, roots);
        setupLights();
        setupHud();
        reloadMap();
        cameraController = new RtsCameraController(cam, inputManager, mapData.width, mapData.height, MapMeshBuilder.TILE_SIZE);
        setupLayerHotkeys();
    }

    @Override
    public void reshape(int w, int h) {
        super.reshape(w, h);
        if (hoverHudText != null) hoverHudText.setLocalTranslation(15, h - 15, 0);
        if (controlsHudText != null) controlsHudText.setLocalTranslation(15, h - 42, 0);
    }

    private void reloadMap() {
        if (worldMapNode != null) rootNode.detachChild(worldMapNode);
        mapData = WbsMapParser.parse(WBS_FILE);
        meshBuilder = new MapMeshBuilder(assetManager, mapData, spawner);
        worldMapNode = meshBuilder.buildCompleteMapNode();
        rootNode.attachChild(worldMapNode);

        if (hoverHighlight == null) {
            hoverHighlight = meshBuilder.createHoverHighlightGeometry();
            rootNode.attachChild(hoverHighlight);
        }
    }

    private void setupLayerHotkeys() {
        for (MapLayer layer : MapLayer.values()) {
            inputManager.addMapping(layer.name(), new KeyTrigger(layer.keyCode));
        }
        inputManager.addMapping("ReloadMap", new KeyTrigger(KeyInput.KEY_F5));

        String[] allMappings = new String[MapLayer.values().length + 1];
        for (int i = 0; i < MapLayer.values().length; i++) allMappings[i] = MapLayer.values()[i].name();
        allMappings[allMappings.length - 1] = "ReloadMap";

        inputManager.addListener((ActionListener) (name, isPressed, tpf) -> {
            if (!isPressed) return;
            if ("ReloadMap".equals(name)) { reloadMap(); return; }
            toggleNodeVisibility(MapLayer.valueOf(name).nodeName);
        }, allMappings);
    }

    private void toggleNodeVisibility(String childName) {
        Spatial child = worldMapNode.getChild(childName);
        if (child != null) {
            boolean isVisible = child.getCullHint() != Spatial.CullHint.Always;
            child.setCullHint(isVisible ? Spatial.CullHint.Always : Spatial.CullHint.Inherit);
        }
    }

    private void setupLights() {
        AmbientLight ambient = new AmbientLight();
        ambient.setColor(new ColorRGBA(0.65f, 0.65f, 0.62f, 1f));   //ColorRGBA.White.mult(0.85f));
        rootNode.addLight(ambient);

        DirectionalLight sun = new DirectionalLight();
        sun.setDirection(new Vector3f(-0.4f, -1f, -0.3f).normalizeLocal());
        sun.setColor(new ColorRGBA(1.05f, 1.00f, 0.92f, 1f));//ColorRGBA.White.mult(0.95f));
        rootNode.addLight(sun);
    }

    private void setupHud() {
        guiFont = assetManager.loadFont("Interface/Fonts/Default.fnt");
        hoverHudText = new BitmapText(guiFont);
        hoverHudText.setSize(guiFont.getCharSet().getRenderedSize() * 1.15f);
        hoverHudText.setColor(ColorRGBA.White);
        hoverHudText.setLocalTranslation(15, settings.getHeight() - 15, 0);
        guiNode.attachChild(hoverHudText);

        controlsHudText = new BitmapText(guiFont);
        controlsHudText.setSize(guiFont.getCharSet().getRenderedSize() * 0.95f);
        controlsHudText.setColor(new ColorRGBA(0.95f, 0.95f, 0.75f, 1f));
        controlsHudText.setLocalTranslation(15, settings.getHeight() - 42, 0);
        controlsHudText.setText("[1] Paduri  [2] Rauri/Drumuri  [3] Resurse  [4] Europa  [5] Orase  [6] Unitati  [R] Reset  [F5] Reload");
        guiNode.attachChild(controlsHudText);
    }

    @Override
    public void simpleUpdate(float tpf) {
        Spatial terrainGroup = worldMapNode.getChild("TerrainGroup");
        Vector2f hovered = cameraController.getHoveredGridCoords(terrainGroup);

        if (hovered != null) {
            int x = (int) hovered.x, y = (int) hovered.y;
            Plot p = mapData.getPlot(x, y);
            if (p != null) {
                hoverHighlight.setCullHint(Spatial.CullHint.Inherit);
                meshBuilder.updateHoverHighlight(hoverHighlight, x, y);
                hoverHudText.setText(formatPlotInfo(p));
                return;
            }
        }
        hoverHighlight.setCullHint(Spatial.CullHint.Always);
        hoverHudText.setText("Plimba mouse-ul peste harta pentru detalii");
    }

    private String formatPlotInfo(Plot p) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Plot [%d, %d] | %s (%s)", p.x, p.y, p.terrain.name(), p.plotType.label));
        if (p.city != null) sb.append(String.format(" | Oras: %s (Pop %d)", p.city.name(), p.city.population()));
        if (!p.units.isEmpty()) sb.append(" | Unitati: ").append(p.units.size());
        if (p.feature != FeatureType.NONE) sb.append(" | ").append(p.feature.name());
        if (p.bonus != BonusType.NONE) sb.append(" | Resursa: ").append(p.bonus.name());
        if (p.improvement != ImprovementType.NONE) sb.append(" | ").append(p.improvement.name());
        if (p.route != RouteType.NONE) sb.append(" | ").append(p.route.name());
        if (p.europe != EuropeType.NONE) sb.append(" | ").append(p.europe.label);
        if (p.isNOfRiver || p.isWOfRiver) sb.append(" | Rau");
        return sb.toString();
    }

    private void ensureShaderFiles() {
//        try {
//            java.nio.file.Path dir = java.nio.file.Path.of("shader_cache", "MatDefs");
//            java.nio.file.Files.createDirectories(dir);
//            java.nio.file.Files.writeString(dir.resolve("CivTerrain.j3md"), """
//
//                """);
//            java.nio.file.Files.writeString(dir.resolve("CivTerrain.vert"), """
//
//                """);
//            java.nio.file.Files.writeString(dir.resolve("CivTerrain.frag"), """
//
//                """);
//        } catch (java.io.IOException e) {
//            throw new RuntimeException(e);
//        }
    }



}
