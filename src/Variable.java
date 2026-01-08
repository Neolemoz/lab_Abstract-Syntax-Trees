import java.util.Map;

public record Variable(String name) implements Expr {
    @Override
    public void prettyPrint(StringBuilder sb) {
        sb.append(name);
    }

    @Override
    public int eval(Map<String, Integer> bindings) {
        if (bindings != null && bindings.containsKey(name)) {
            return bindings.get(name);
        }
        throw new RuntimeException("undefined variable: " + name);
    }
}
