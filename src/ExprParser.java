/**
 * Recursive-descent parser for reassociated grammar:
 *
 * E -> T ((+|-) T)*
 * T -> F ((*|/|%) F)*
 * F -> n | x | ( E )
 *
 * - Precedence: * / % before +-
 * - Left associativity: via while loops
 * - No unary minus
 */
public class ExprParser {
    private final Tokenizer tkz;

    public ExprParser(Tokenizer tkz) {
        this.tkz = tkz;
    }

    /** Parse full expression and ensure no leftover tokens. */
    public Expr parse() throws SyntaxError {
        Expr e = parseE();
        if (tkz.hasNextToken()) {
            throw new SyntaxError("unexpected token: " + tkz.peek());
        }
        return e;
    }

    // E -> T ((+|-) T)*
    private Expr parseE() throws SyntaxError {
        Expr e = parseT();
        while (tkz.hasNextToken() && (tkz.peek("+") || tkz.peek("-"))) {
            String op = tkz.consume();
            Expr r = parseT();
            e = new BinaryArithExpr(e, op, r);
        }
        return e;
    }

    // T -> F ((*|/|%) F)*
    private Expr parseT() throws SyntaxError {
        Expr e = parseF();
        while (tkz.hasNextToken() && (tkz.peek("*") || tkz.peek("/") || tkz.peek("%"))) {
            String op = tkz.consume();
            Expr r = parseF();
            e = new BinaryArithExpr(e, op, r);
        }
        return e;
    }

    // F -> n | x | (E)
    private Expr parseF() throws SyntaxError {
        if (!tkz.hasNextToken()) throw new SyntaxError("number, identifier, or '(' expected");

        String tok = tkz.peek();

        if (isNumber(tok)) {
            tkz.consume();
            return new IntLit(Integer.parseInt(tok));
        }

        if (isIdentifier(tok)) {
            tkz.consume();
            return new Variable(tok);
        }

        if (tkz.peek("(")) {
            tkz.consume("(");
            Expr e = parseE();
            tkz.consume(")");
            return e;
        }

        throw new SyntaxError("number, identifier, or '(' expected, got: " + tok);
    }

    private boolean isNumber(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) return false;
        }
        return true;
    }

    private boolean isIdentifier(String s) {
        if (s == null || s.isEmpty()) return false;
        if (!Character.isLetter(s.charAt(0))) return false;
        for (int i = 1; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') return false;
        }
        return true;
    }
}
