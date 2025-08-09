import java.io.File;
import java.io.FileNotFoundException;
import java.math.BigInteger;
import java.util.*;

public class Main {
    public static void main(String[] args) throws FileNotFoundException {
        // Read JSON file into a single string
        String json = new Scanner(new File("input.json"))
                .useDelimiter("\\Z").next()
                .replaceAll("[\\n\\r]", "") // remove line breaks
                .trim();

        // Remove curly braces for easier parsing
        json = json.substring(1, json.length() - 1).trim();

        // Store n and k
        int n = 0, k = 0;

        // Store decoded points
        List<BigInteger> xList = new ArrayList<>();
        List<BigInteger> yList = new ArrayList<>();

        // Split top-level by "},"
        String[] entries = json.split("\\},");
        for (String entry : entries) {
            entry = entry.trim();
            if (!entry.endsWith("}")) entry += "}";

            // If it's the "keys" object
            if (entry.startsWith("\"keys\"")) {
                String[] parts = entry.split(",");
                for (String p : parts) {
                    p = p.replaceAll("[{}\\\" ]", "");
                    String[] kv = p.split(":");
                    if (kv[0].equals("n")) n = Integer.parseInt(kv[1]);
                    else if (kv[0].equals("k")) k = Integer.parseInt(kv[1]);
                }
            }
            // Otherwise it's a root entry
            else {
                String[] firstSplit = entry.split(":\\s*\\{");
                String keyStr = firstSplit[0].replaceAll("\"", "").trim();
                int key = Integer.parseInt(keyStr);

                String body = firstSplit[1].replaceAll("[{}\\\"]", "").trim();
                String[] parts = body.split(",");
                int base = 0;
                String value = "";
                for (String p : parts) {
                    String[] kv = p.split(":");
                    if (kv[0].trim().equals("base")) base = Integer.parseInt(kv[1].trim());
                    else if (kv[0].trim().equals("value")) value = kv[1].trim();
                }

                BigInteger x = BigInteger.valueOf(key);
                BigInteger y = new BigInteger(value, base);

                if (xList.size() < k) { // only take first k points
                    xList.add(x);
                    yList.add(y);
                }
            }
        }

        // Solve polynomial
        BigInteger[] coeffs = solvePolynomial(xList, yList);

        // Output constant term
        System.out.println(coeffs[0]);
    }

    // Gaussian elimination for polynomial coefficients
    private static BigInteger[] solvePolynomial(List<BigInteger> x, List<BigInteger> y) {
        int k = x.size();
        BigInteger[][] mat = new BigInteger[k][k + 1];

        // Build Vandermonde matrix
        for (int i = 0; i < k; i++) {
            BigInteger xi = BigInteger.ONE;
            for (int j = 0; j < k; j++) {
                mat[i][j] = xi;
                xi = xi.multiply(x.get(i));
            }
            mat[i][k] = y.get(i);
        }

        // Gaussian elimination
        for (int i = 0; i < k; i++) {
            BigInteger pivot = mat[i][i];
            for (int j = i; j <= k; j++) {
                mat[i][j] = mat[i][j].divide(pivot);
            }
            for (int r = i + 1; r < k; r++) {
                BigInteger factor = mat[r][i];
                for (int c = i; c <= k; c++) {
                    mat[r][c] = mat[r][c].subtract(factor.multiply(mat[i][c]));
                }
            }
        }

        // Back substitution
        BigInteger[] sol = new BigInteger[k];
        for (int i = k - 1; i >= 0; i--) {
            sol[i] = mat[i][k];
            for (int j = i + 1; j < k; j++) {
                sol[i] = sol[i].subtract(mat[i][j].multiply(sol[j]));
            }
        }
        return sol;
    }
}
