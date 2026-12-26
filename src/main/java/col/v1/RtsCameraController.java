package col.v1;

import com.jme3.collision.CollisionResults;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.*;
import com.jme3.math.Ray;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Spatial;

public class RtsCameraController {

    private final Camera cam;
    private final InputManager inputManager;
    private final int mapWidth;
    private final int mapHeight;
    private final float tileSize;

    private Vector3f mapTarget;
    private float camDistance;
    private float camYaw;
    private float camPitch;

    private boolean isRightDragging = false;
    private boolean isLeftDragging = false;
    private Vector2f lastMousePos = new Vector2f();

    public RtsCameraController(Camera cam, InputManager inputManager, int mapWidth, int mapHeight, float tileSize) {
        this.cam = cam;
        this.inputManager = inputManager;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.tileSize = tileSize;
        setupInputs();
        reset();
    }

    private void setupInputs() {
        inputManager.addMapping("RightClick", new MouseButtonTrigger(MouseInput.BUTTON_RIGHT));
        inputManager.addMapping("LeftClick", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        inputManager.addMapping("ResetCam", new KeyTrigger(KeyInput.KEY_R), new KeyTrigger(KeyInput.KEY_SPACE));
        inputManager.addMapping("WheelUp", new MouseAxisTrigger(MouseInput.AXIS_WHEEL, false));
        inputManager.addMapping("WheelDown", new MouseAxisTrigger(MouseInput.AXIS_WHEEL, true));
        inputManager.addMapping("MouseMove",
                new MouseAxisTrigger(MouseInput.AXIS_X, false), new MouseAxisTrigger(MouseInput.AXIS_X, true),
                new MouseAxisTrigger(MouseInput.AXIS_Y, false), new MouseAxisTrigger(MouseInput.AXIS_Y, true));

        inputManager.addListener((ActionListener) (name, isPressed, tpf) -> {
            if (name.equals("RightClick")) {
                isRightDragging = isPressed;
                if (isPressed) lastMousePos.set(inputManager.getCursorPosition());
            } else if (name.equals("LeftClick")) {
                isLeftDragging = isPressed;
                if (isPressed) lastMousePos.set(inputManager.getCursorPosition());
            } else if (name.equals("ResetCam") && isPressed) {
                reset();
            }
        }, "RightClick", "LeftClick", "ResetCam");

        inputManager.addListener((AnalogListener) (name, value, tpf) -> {
            if (name.equals("WheelUp")) {
                zoom(-value);
            } else if (name.equals("WheelDown")) {
                zoom(value);
            } else if (name.equals("MouseMove")) {
                onMouseMoved();
            }
        }, "WheelUp", "WheelDown", "MouseMove");
    }

    private void onMouseMoved() {
        Vector2f currentPos = inputManager.getCursorPosition();
        float dx = currentPos.x - lastMousePos.x;
        float dy = currentPos.y - lastMousePos.y;
        lastMousePos.set(currentPos);

        if (dx == 0 && dy == 0) return;

        if (isLeftDragging) {
            pan(dx, dy);
        } else if (isRightDragging) {
            rotate(dx, dy);
        }
    }

    private void pan(float dx, float dy) {
        // Viteza de deplasare proporțională cu nivelul de zoom
        float speed = camDistance * 0.0018f;

        // Direcția înainte/înapoi și stânga/dreapta în funcție de rotația camerei
        Vector3f forward = new Vector3f((float) Math.sin(camYaw), 0, (float) Math.cos(camYaw));
        Vector3f right = new Vector3f((float) Math.cos(camYaw), 0, (float) -Math.sin(camYaw));

        // Când tragi mouse-ul în jos (dy < 0), aduce partea din sus/față spre tine
        mapTarget.subtractLocal(right.mult(dx * speed));
        mapTarget.addLocal(forward.mult(dy * speed));

        clampTarget();
        updateCamera();
    }

    private void rotate(float dx, float dy) {
        camYaw -= dx * 0.005f;
        camPitch = Math.max(0.35f, Math.min(1.45f, camPitch - dy * 0.005f));
        updateCamera();
    }

    private void zoom(float delta) {
        float step = Math.max(12f, camDistance * 0.08f * Math.abs(delta));
        camDistance = delta < 0
                ? Math.max(40f, camDistance - step)
                : Math.min(1100f, camDistance + step);
        updateCamera();
    }

    private void clampTarget() {
        float maxX = mapWidth * tileSize;
        float maxZ = mapHeight * tileSize;
        mapTarget.x = Math.max(0f, Math.min(maxX, mapTarget.x));
        mapTarget.z = Math.max(0f, Math.min(maxZ, mapTarget.z));
    }

    public void reset() {
        mapTarget = new Vector3f((mapWidth * tileSize) / 2f, 0f, (mapHeight * tileSize) / 2f);
        camDistance = 520f;
        camYaw = 0f;
        camPitch = 0.95f;
        updateCamera();
    }

    private void updateCamera() {
        float hDist = camDistance * (float) Math.cos(camPitch);
        float vDist = camDistance * (float) Math.sin(camPitch);

        float camX = mapTarget.x + hDist * (float) Math.sin(camYaw);
        float camZ = mapTarget.z + hDist * (float) Math.cos(camYaw);
        float camY = mapTarget.y + vDist;

        cam.setLocation(new Vector3f(camX, camY, camZ));
        cam.lookAt(mapTarget, Vector3f.UNIT_Y);
    }

    // Calculează ce celulă (x, y) se află sub cursorul mouse-ului pentru Hover
    public Vector2f getHoveredGridCoords(Spatial terrainGroup) {
        if (terrainGroup == null) return null;

        Vector3f origin = cam.getWorldCoordinates(inputManager.getCursorPosition(), 0f);
        Vector3f farPoint = cam.getWorldCoordinates(inputManager.getCursorPosition(), 1f);
        Vector3f dir = farPoint.subtractLocal(origin).normalizeLocal();

        Ray ray = new Ray(origin, dir);
        CollisionResults results = new CollisionResults();
        terrainGroup.collideWith(ray, results);

        if (results.size() > 0) {
            Vector3f hit = results.getClosestCollision().getContactPoint();
            int gx = (int) Math.floor(hit.x / tileSize);
            int zGrid = (int) Math.floor(hit.z / tileSize);
            int gy = (mapHeight - 1) - zGrid;

            if (gx >= 0 && gx < mapWidth && gy >= 0 && gy < mapHeight) {
                return new Vector2f(gx, gy);
            }
        }
        return null;
    }
}