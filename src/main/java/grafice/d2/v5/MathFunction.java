package grafice.d2.v5;

import java.awt.Color;

public class MathFunction {
    private final String name;
    private final String expression;
    private final String normalizedExpr;
    private final boolean implicit;
    private final Color color;

    public MathFunction(String name, String expression, Color color) {
        this.name = name;
        this.expression = expression != null ? expression.trim() : "";
        this.color = color;
        this.implicit = detectImplicit(this.expression);
        this.normalizedExpr = normalize(this.expression);
    }

    private static boolean detectImplicit(String expr) {
        if (expr.isEmpty()) return false;
        String clean = expr.toLowerCase().replaceAll("sin|cos|tan|sqrt|abs|log|ln|exp", "");
        return clean.contains("y") || clean.contains("=");
    }

    private static String normalize(String expr) {
        if (expr.contains("=")) {
            String[] parts = expr.split("=");
            if (parts.length == 2) {
                return "(" + parts[0] + ") - (" + parts[1] + ")";
            }
        }
        return expr;
    }

    public String getName() { return name; }
    public String getExpression() { return expression; }
    public String getNormalizedExpr() { return normalizedExpr; }
    public boolean isImplicit() { return implicit; }
    public Color getColor() { return color; }
    public boolean isValid() { return !expression.isEmpty(); }
}
