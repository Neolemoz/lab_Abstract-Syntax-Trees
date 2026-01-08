import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.Map;

class MainTest {

    // -------- PRETTY PRINT TESTS --------

    @Test
    void testPrettySingleNumber() throws Exception {
        assertEquals("261200", Main.prettyPrint("261200"));
        assertEquals("0", Main.prettyPrint("0"));
    }

    @Test
    void testPrettyPrecedence() throws Exception {
        assertEquals("((2*x)+6)", Main.prettyPrint("2*x+6"));
        assertEquals("(2+(x*6))", Main.prettyPrint("2+x*6"));
        assertEquals("(23+(45*6))", Main.prettyPrint("23 + 45*6")); // แก้ให้ถูกตามสเปก
    }

    @Test
    void testPrettyParentheses() throws Exception {
        assertEquals("((1+2)*3)", Main.prettyPrint("(1+2)*3"));
        assertEquals("(1+(2*(3+4)))", Main.prettyPrint("1+(2*(3+4))"));
    }

    // -------- EVAL TESTS (NUMERIC) --------

    @Test
    void testEvalNumericSameAsBefore() throws Exception {
        assertEquals(293, Main.evaluate("23 + 45*6"));
        assertEquals(3, Main.evaluate("8-3-2"));
        assertEquals(2, Main.evaluate("8/2/2"));
        assertEquals(9, Main.evaluate("(1+2)*3"));
        assertEquals(15, Main.evaluate("1+(2*(3+4))"));
        assertEquals(15, Main.evaluate("0012 + 3"));
    }

    // -------- EVAL TESTS (VARIABLE) --------

    @Test
    void testEvalWithVariableBinding() throws Exception {
        assertEquals(10, Main.eval("2*x+6", Map.of("x", 2))); // (2*2)+6=10
        assertEquals(14, Main.eval("2+x*6", Map.of("x", 2))); // 2+(2*6)=14
    }

    @Test
    void testUndefinedVariable() {
        assertThrows(RuntimeException.class, () -> Main.eval("x+1", Map.of()));
    }

    // -------- SYNTAX ERRORS --------

    @Test
    void testMissingOperatorBetweenNumbers() {
        assertThrows(SyntaxError.class, () -> Main.evaluate("2 3 + 4 * 6"));
    }

    @Test
    void testInvalidOrder() {
        assertThrows(SyntaxError.class, () -> Main.evaluate("2 3 +"));
    }

    @Test
    void testDoubleOperator() {
        assertThrows(SyntaxError.class, () -> Main.evaluate("1 + + 2"));
        assertThrows(SyntaxError.class, () -> Main.evaluate("1*/2"));
    }

    @Test
    void testInvalidCharacters() {
        assertThrows(SyntaxError.class, () -> Main.evaluate("abc + 1"));
        assertThrows(SyntaxError.class, () -> Main.evaluate("12 + 3a"));
        assertThrows(SyntaxError.class, () -> Main.evaluate("1.5 + 2"));
    }

    @Test
    void testUnaryMinusNotAllowed() {
        assertThrows(SyntaxError.class, () -> Main.evaluate("-3 + 2"));
    }

    @Test
    void testMissingRightParen() {
        assertThrows(SyntaxError.class, () -> Main.evaluate("(1+2"));
    }

    @Test
    void testExtraRightParen() {
        assertThrows(SyntaxError.class, () -> Main.evaluate("1+2)"));
    }

    @Test
    void testEmptyParentheses() {
        assertThrows(SyntaxError.class, () -> Main.evaluate("()"));
        assertThrows(SyntaxError.class, () -> Main.evaluate("( )"));
    }

    @Test
    void testTrailingOperator() {
        assertThrows(SyntaxError.class, () -> Main.evaluate("12 +"));
        assertThrows(SyntaxError.class, () -> Main.evaluate("12 + 3 *"));
    }

    // -------- ARITHMETIC ERRORS --------

    @Test
    void testDivideByZero() {
        assertThrows(ArithmeticException.class, () -> Main.evaluate("5 / 0"));
    }

    @Test
    void testModuloByZero() {
        assertThrows(ArithmeticException.class, () -> Main.evaluate("9 % 0"));
    }

    @Test
    void testDivideByZeroFromSubexpression() {
        assertThrows(ArithmeticException.class, () -> Main.evaluate("5/(3-3)"));
    }
}
