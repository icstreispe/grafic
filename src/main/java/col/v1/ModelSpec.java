package col.v1;

import com.jme3.math.ColorRGBA;

public interface ModelSpec {
    String name();
    ColorRGBA getColor();
    String getNifPath();
    float getScale();
    float getRotXDeg();
    default boolean isFeature() { return false; }
}
