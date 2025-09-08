import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

class Root {
    int x;
    String y;
    int base;
}

public class LagrangeInterpolation {
    public static void main(String[] args) throws Exception {
        // Step 1: Read JSON file into a string
        String jsonData = new String(Files.readAllBytes(Paths.get("roots.json")));

        // Step 2: Parse JSON into array of Root objects
        Gson gson = new Gson();
        Root[] roots = gson.fromJson(jsonData, Root[].class);

        // Step 3: Extract decoded values
        List<Integer> xs = new ArrayList<>();
        List<Integer> ys = new ArrayList<>();
        for (Root r : roots) {
            int yDecoded = Integer.parseInt(r.y, r.base);
            xs.add(r.x);
            ys.add(yDecoded);
            System.out.println("Decoded: x = " + r.x + ", y = " + yDecoded);
        }

        // Step 4: Apply Lagrange interpolation at x=0 (constant term c)
        double c = lagrangeAtZero(xs, ys);
        System.out.println("\nConstant term (c) = " + c);
    }

    // Lagrange interpolation at x = 0
    static double lagrangeAtZero(List<Integer> xs, List<Integer> ys) {
        int n = xs.size();
        double result = 0.0;

        for (int i = 0; i < n; i++) {
            double term = ys.get(i);
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    term *= (0 - xs.get(j)) / (double)(xs.get(i) - xs.get(j));
                }
            }
            result += term;
        }

        return result;
    }
}
