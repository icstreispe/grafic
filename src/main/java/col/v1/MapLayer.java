package col.v1;

import com.jme3.input.KeyInput;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MapLayer {
    FEATURES("FeaturesGroup", KeyInput.KEY_1, "Paduri", true),
    RIVERS("SmallRivers", KeyInput.KEY_2, "Rauri", true),
    ROUTES("RoutesGroup", KeyInput.KEY_2, "Drumuri", true),
    BONUSES("BonusesGroup", KeyInput.KEY_3, "Resurse", true),
    EUROPE("EuropeZones", KeyInput.KEY_4, "Europa", false),
    CITIES("CitiesGroup", KeyInput.KEY_5, "Orase", true),
    UNITS("UnitsGroup", KeyInput.KEY_6, "Unitati", true),

    GRID("MapGridLines", KeyInput.KEY_7, "Grila", false);

    public final String nodeName;
    public final int keyCode;
    public final String label;
    public final boolean visibleByDefault;
}
