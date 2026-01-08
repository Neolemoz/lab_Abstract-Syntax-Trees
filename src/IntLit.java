import java.util.Map;

public record IntLit(int val) implements Expr {
    @Override
    public void prettyPrint(StringBuilder sb) {
        sb.append(val);
    }

    @Override
    public int eval(Map<String, Integer> bindings) {
        return val;
    }
}
