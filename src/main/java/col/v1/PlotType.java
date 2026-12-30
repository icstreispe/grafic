package col.v1;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum PlotType {
    PEAK(0, "Munte"),
    HILLS(1, "Deal"),
    LAND(2, "Campie"),
    OCEAN(3, "Ocean");

    private static final Map<Integer, PlotType> BY_CODE = Arrays.stream(values())
        .collect(Collectors.toUnmodifiableMap(t -> t.code, Function.identity()));

    public final int code;
    public final String label;

    PlotType(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static PlotType fromCode(int code) {
        return BY_CODE.getOrDefault(code, LAND);
    }
}
