import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class AmazonPreprocess {

    public static void main(String[] args) throws Exception {

        String inputPath  = "data/Amazon.csv";
        String outputPath = "output/amazon_clean.csv";

        try (
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(inputPath), StandardCharsets.UTF_8)
            );
            BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(outputPath), StandardCharsets.UTF_8)
            )
        ) {
            
            String headerLine = reader.readLine();
            if (headerLine == null) throw new IllegalArgumentException("CSV is empty.");

            List<String> header = parseCsvLine(headerLine);
            Map<String, Integer> idx = new HashMap<>();
            for (int i = 0; i < header.size(); i++) idx.put(header.get(i).trim(), i);

            
            String qtyCol   = "Quantity";
            String priceCol = "UnitPrice";

            if (!idx.containsKey(qtyCol) || !idx.containsKey(priceCol)) {
                System.out.println("Columns found: " + header);
                throw new IllegalArgumentException("Could not find required columns: " + qtyCol + ", " + priceCol);
            }

            writer.write(headerLine + ",TotalSales");
            writer.newLine();

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                List<String> cols = parseCsvLine(line);
                while (cols.size() < header.size()) cols.add(""); 

                double quantity = parseDoubleSafe(cols.get(idx.get(qtyCol)));
                double price    = parseDoubleSafe(cols.get(idx.get(priceCol)));

                double totalSales = quantity * price;

                writer.write(line + "," + String.format(java.util.Locale.US, "%.2f", totalSales));
                writer.newLine();
            }

            System.out.println("Created: " + outputPath);
        }
    }

    
    private static List<String> parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"'); 
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out;
    }

    private static double parseDoubleSafe(String s) {
        if (s == null) return 0.0;
        s = s.trim().replace("\"", "");
        if (s.isEmpty()) return 0.0;
        try { return Double.parseDouble(s); }
        catch (NumberFormatException e) { return 0.0; }
    }
}
