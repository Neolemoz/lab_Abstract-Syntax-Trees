import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Lab12: AST-based interpreter
 *
 * Output format (ออกแบบเอง):
 * - Valid: original  ==>  pretty  ==>  result
 * - Syntax error: print message + original line
 * - Arithmetic error: print message + original line
 * - Runtime error (e.g., undefined variable): print message + original line
 */
public class Main {

    public static void main(String[] args) {
        String inputFile  = (args.length >= 1) ? args[0] : "input.txt";
        String outputFile = (args.length >= 2) ? args[1] : "output.txt";

        Path inPath = Paths.get(inputFile);
        Path outPath = Paths.get(outputFile);

        // ถ้าจะเดโมตัวแปร: ใส่ค่า x ตายตัวได้ (ปรับได้ตามต้องการ)
        // ถ้าไม่อยากเดโมตัวแปร ให้ปล่อยว่าง Map.of()
        Map<String, Integer> bindings = new HashMap<>();
        // bindings.put("x", 2);

        try (BufferedReader reader = Files.newBufferedReader(inPath, StandardCharsets.UTF_8);
             BufferedWriter writer = Files.newBufferedWriter(outPath, StandardCharsets.UTF_8)) {

            String line;
            int lineNo = 0;

            while ((line = reader.readLine()) != null) {
                lineNo++;
                String original = line;
                if (original.trim().isEmpty()) continue;

                try {
                    Expr ast = parseAst(original);

                    StringBuilder sb = new StringBuilder();
                    ast.prettyPrint(sb);
                    String pretty = sb.toString();

                    int result = ast.eval(bindings);

                    writer.write(original + " ==> " + pretty + " ==> " + result);
                    writer.newLine();

                } catch (SyntaxError e) {
                    System.out.println("[Line " + lineNo + "] SyntaxError: " + e.getMessage());
                    System.out.println("  " + original);

                } catch (ArithmeticException e) {
                    System.out.println("[Line " + lineNo + "] ArithmeticError: " + e.getMessage());
                    System.out.println("  " + original);

                } catch (RuntimeException e) {
                    System.out.println("[Line " + lineNo + "] RuntimeError: " + e.getMessage());
                    System.out.println("  " + original);
                }
            }

        } catch (IOException e) {
            System.out.println("I/O error: " + e.getMessage());
        } catch (Exception e) {
            // ควรแทบไม่เข้ามาแล้ว เพราะเราจับรายบรรทัดหมด
            System.out.println("Unexpected error: " + e.getMessage());
        }
    }

    /** Parse one expression line into an AST. */
    static Expr parseAst(String expr) throws SyntaxError {
        try {
            ExprTokenizer tkz = new ExprTokenizer(expr);
            ExprParser parser = new ExprParser(tkz);
            return parser.parse();
        } catch (LexicalError e) {
            throw new SyntaxError(e.getMessage());
        }
    }

    /** Fully-parenthesized pretty print for an expression line (unevaluated). */
    static String prettyPrint(String expr) throws SyntaxError {
        Expr ast = parseAst(expr);
        StringBuilder sb = new StringBuilder();
        ast.prettyPrint(sb);
        return sb.toString();
    }

    /** Evaluate an expression line with bindings (for variables). */
    static int eval(String expr, Map<String, Integer> bindings) throws SyntaxError {
        Expr ast = parseAst(expr);
        return ast.eval(bindings);
    }

    /** Convenience: numeric-only evaluation. */
    static int evaluate(String expr) throws SyntaxError {
        return eval(expr, Map.of());
    }
}
