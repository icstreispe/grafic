package grafice.d2;

public class MathParser {

    public static double evaluate(final String str, final double xValue) {
        return evaluate(str, xValue, 0.0);
    }

    public static double evaluate(final String rawStr, final double xValue, final double yValue) {
        final String str = preprocess(rawStr);

        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Caracter neașteptat: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (; ; ) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (; ; ) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    if (!eat(')')) throw new RuntimeException("Lipsește ')'");
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z') {
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = str.substring(startPos, this.pos);
                    if (func.equals("x")) {
                        x = xValue;
                    } else if (func.equals("y")) {
                        x = yValue;
                    } else if (func.equals("pi")) {
                        x = Math.PI;
                    } else if (func.equals("e")) {
                        x = Math.E;
                    } else {
                        x = parseFactor();
                        switch (func) {
                            case "sqrt": x = Math.sqrt(x); break;
                            case "sin":  x = Math.sin(x); break;
                            case "cos":  x = Math.cos(x); break;
                            case "tan":  x = Math.tan(x); break;
                            case "log":  x = Math.log10(x); break;
                            case "ln":   x = Math.log(x); break;
                            case "abs":  x = Math.abs(x); break;
                            case "exp":  x = Math.exp(x); break;
                            default:
                                throw new RuntimeException("Funcție necunoscută: " + func);
                        }
                    }
                } else {
                    throw new RuntimeException("Caracter neașteptat: " + (char) ch);
                }

                if (eat('^')) x = Math.pow(x, parseFactor());
                return x;
            }
        }.parse();
    }

    private static String preprocess(String s) {
        if (s == null) return "";
        s = s.toLowerCase().replaceAll("\\s+", "");
        s = s.replaceAll("(\\d)([xy(a-z])", "$1*$2");
        s = s.replaceAll("([xy)])([xy(0-9a-z])", "$1*$2");
        return s;
    }
}
