import java.util.NoSuchElementException;

/**
 * Tokenizer for arithmetic expressions.
 * Tokens: numbers, identifiers, + - * / % ( )
 * Whitespace is ignored.
 * Unknown characters => LexicalError.
 */
public class ExprTokenizer implements Tokenizer {
    private final String src;
    private int pos;
    private String next;

    public ExprTokenizer(String src) {
        this.src = src;
        this.pos = 0;
        computeNext();
    }

    @Override
    public boolean hasNextToken() {
        return next != null;
    }

    @Override
    public String peek() {
        if (!hasNextToken()) throw new NoSuchElementException("no more tokens");
        return next;
    }

    @Override
    public String consume() {
        String r = peek();
        computeNext();
        return r;
    }

    private void computeNext() {
        while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++;

        if (pos >= src.length()) {
            next = null;
            return;
        }

        char c = src.charAt(pos);

        // number
        if (Character.isDigit(c)) {
            int start = pos;
            while (pos < src.length() && Character.isDigit(src.charAt(pos))) pos++;
            next = src.substring(start, pos);
            return;
        }

        // identifier (variable)
        if (Character.isLetter(c)) {
            int start = pos;
            pos++;
            while (pos < src.length()) {
                char ch = src.charAt(pos);
                if (Character.isLetterOrDigit(ch) || ch == '_') pos++;
                else break;
            }
            next = src.substring(start, pos);
            return;
        }

        // operators / parentheses
        if ("+-*/%()".indexOf(c) >= 0) {
            next = String.valueOf(c);
            pos++;
            return;
        }

        throw new LexicalError("unknown character: " + c);
    }
}
