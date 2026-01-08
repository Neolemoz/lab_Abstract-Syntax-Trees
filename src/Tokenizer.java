public interface Tokenizer {
    boolean hasNextToken();
    String peek();
    String consume();

    default boolean peek(String s) {
        return hasNextToken() && peek().equals(s);
    }

    default void consume(String s) throws SyntaxError {
        if (peek(s)) consume();
        else throw new SyntaxError("'" + s + "' expected");
    }
}
