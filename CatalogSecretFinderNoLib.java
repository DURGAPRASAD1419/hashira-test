import java.nio.file.*;
import java.util.*;

public class CatalogSecretFinderNoLib {

    public static void main(String[] args) throws Exception {
        // Read JSON file as plain text
        String jsonText = new String(Files.readAllBytes(Paths.get("input.json")), "UTF-8");

        // Extract "keys" object
        String keysJson = extractObject(jsonText, "\"keys\"");
        int n = Integer.parseInt(getValueFromJson(keysJson, "\"n\"").trim());
        int k = Integer.parseInt(getValueFromJson(keysJson, "\"k\"").trim());

        // Store points
        List<long[]> points = new ArrayList<>();

        for (int i = 1; i <= n; i++) {
            String rootJson = extractObject(jsonText, "\"" + i + "\"");
            if (rootJson == null) continue; // skip if missing

            String baseStr = getValueFromJson(rootJson, "\"base\"");
            String valueStr = getValueFromJson(rootJson, "\"value\"");
            if (baseStr == null || valueStr == null) continue;

            int base = Integer.parseInt(baseStr.trim());
            long y = new java.math.BigInteger(valueStr.trim(), base).longValue(); // handle large bases safely
            points.add(new long[]{i, y});
        }

        // Take only first k points for interpolation
        List<long[]> selected = points.subList(0, k);

        // Calculate C using Lagrange interpolation at x=0
        long C = lagrangeInterpolationAtZero(selected);

        System.out.println("Decoded Points:");
        for (long[] p : selected) {
            System.out.println("x=" + p[0] + ", y=" + p[1]);
        }
        System.out.println("\nSecret (C) = " + C);
    }

    // Lagrange interpolation at x = 0
    private static long lagrangeInterpolationAtZero(List<long[]> pts) {
        double result = 0;
        for (int i = 0; i < pts.size(); i++) {
            double term = pts.get(i)[1];
            for (int j = 0; j < pts.size(); j++) {
                if (i != j) {
                    term *= (0.0 - pts.get(j)[0]) / (pts.get(i)[0] - pts.get(j)[0]);
                }
            }
            result += term;
        }
        return Math.round(result);
    }

    // Extracts {...} after a given key
    private static String extractObject(String json, String key) {
        int start = json.indexOf(key);
        if (start == -1) return null;
        int braceStart = json.indexOf("{", start);
        if (braceStart == -1) return null;
        int braceCount = 0;
        for (int i = braceStart; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') braceCount++;
            else if (c == '}') braceCount--;
            if (braceCount == 0) {
                return json.substring(braceStart, i + 1);
            }
        }
        return null;
    }

    // Extracts value after a given key inside a JSON object
    private static String getValueFromJson(String json, String key) {
        if (json == null) return null;
        int start = json.indexOf(key);
        if (start == -1) return null;
        int colon = json.indexOf(":", start);
        if (colon == -1) return null;
        int comma = json.indexOf(",", colon);
        int brace = json.indexOf("}", colon);
        int end = (comma == -1) ? brace : Math.min(comma, brace);
        return json.substring(colon + 1, end).replaceAll("[\"\\s]", "").trim();
    }
}
