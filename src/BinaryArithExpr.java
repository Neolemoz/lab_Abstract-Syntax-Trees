import java.util.Map;

public record BinaryArithExpr(Expr left, String op, Expr right) implements Expr {

    @Override
    public void prettyPrint(StringBuilder sb) {
        sb.append("(");
        left.prettyPrint(sb);
        sb.append(op);
        right.prettyPrint(sb);
        sb.append(")");
    }

    @Override
    public int eval(Map<String, Integer> bindings) {
        int lv = left.eval(bindings);
        int rv = right.eval(bindings);

        return switch (op) {
            case "+" -> lv + rv;
            case "-" -> lv - rv;
            case "*" -> lv * rv;
            case "/" -> lv / rv;   // ArithmeticException if rv == 0
            case "%" -> lv % rv;   // ArithmeticException if rv == 0
            default -> throw new RuntimeException("unknown operator: " + op);
        };
    }
}
