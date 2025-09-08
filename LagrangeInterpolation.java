import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.math.*;
import java.util.*;

public class LagrangeInterpolation {
    public static void main(String[] args) throws Exception {
        // Step 1: Read JSON file (ensure roots.json is in the same directory)
        String jsonData = new String(Files.readAllBytes(Paths.get("roots.json")));

        // Step 2: Parse JSON
        JsonObject jsonObject = JsonParser.parseString(jsonData).getAsJsonObject();

        // Extract keys (n = total roots, k = threshold)
        JsonObject keys = jsonObject.getAsJsonObject("keys");
        int n = keys.get("n").getAsInt();
        int k = keys.get("k").getAsInt();

        System.out.println("n = " + n + ", k = " + k);

        // Step 3: Extract roots (x, y)
        List<Integer> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (String rootKey : jsonObject.keySet()) {
            if (rootKey.equals("keys")) continue;

            int x = Integer.parseInt(rootKey);
            JsonObject rootObj = jsonObject.getAsJsonObject(rootKey);

            int base = Integer.parseInt(rootObj.get("base").getAsString());
            String value = rootObj.get("value").getAsString();

            BigInteger y = new BigInteger(value, base); // decode to BigInteger
            xs.add(x);
            ys.add(y);

            System.out.println("Decoded root: x=" + x + ", y=" + y);
        }

        // Step 4: Take only first k roots
        List<Integer> xsSelected = xs.subList(0, k);
        List<BigInteger> ysSelected = ys.subList(0, k);

        // Step 5: Lagrange interpolation at x=0
        BigDecimal c = lagrangeAtZero(xsSelected, ysSelected);

        // Optional: Force integer output if exact
        try {
            c = c.setScale(0, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            // If it's not exactly an integer, keep as decimal
        }

        System.out.println("\nConstant term (c) = " + c.toPlainString());
    }

    static BigDecimal lagrangeAtZero(List<Integer> xs, List<BigInteger> ys) {
        int n = xs.size();
        BigDecimal result = BigDecimal.ZERO;
        MathContext mc = new MathContext(50); // high precision to avoid rounding errors

        for (int i = 0; i < n; i++) {
            BigDecimal term = new BigDecimal(ys.get(i));
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    BigDecimal numerator = BigDecimal.valueOf(-xs.get(j));
                    BigDecimal denominator = BigDecimal.valueOf(xs.get(i) - xs.get(j));
                    term = term.multiply(numerator.divide(denominator, mc), mc);
                }
            }
            result = result.add(term, mc);
        }
        return result;
    }
}
