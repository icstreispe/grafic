package grafice.d2.v5;

import java.awt.Color;

public class MathFunction {
    private final String name;
    private final String expression;
    private final Color color;

    public MathFunction(String name, String expression, Color color) {
        this.name = name;
        this.expression = expression != null ? expression.trim() : "";
        this.color = color;
    }

    public String getName() { return name; }
    public String getExpression() { return expression; }
    public Color getColor() { return color; }
    public boolean isValid() { return !expression.isEmpty(); }
}
