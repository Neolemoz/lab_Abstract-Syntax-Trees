import java.util.Map;

public interface Expr {
    void prettyPrint(StringBuilder sb);
    int eval(Map<String, Integer> bindings);
}
