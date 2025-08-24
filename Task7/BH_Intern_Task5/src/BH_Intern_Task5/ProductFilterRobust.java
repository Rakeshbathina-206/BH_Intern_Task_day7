package BH_Intern_Task5;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ProductFilterRobust {

    public static void main(String[] args) {
        String inputFile  = "products.csv";
        String outputFile = "expensive_products.csv";
        String errorFile  = "product_errors.log";
        double threshold  = 1000.0;

        if (args.length >= 1) inputFile  = args[0];
        if (args.length >= 2) outputFile = args[1];
        if (args.length >= 3) errorFile  = args[2];
        if (args.length >= 4) {
            try { threshold = Double.parseDouble(args[3]); }
            catch (NumberFormatException e) {
                System.err.println("Invalid threshold argument. Using default: " + threshold);
            }
        }

        final String splitRegex = ",(?=(?:[^\"]*\"[^\"]*\")*$)";

        // try-with-resources ensures streams are closed automatically
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile));
             BufferedWriter bwOut = new BufferedWriter(new FileWriter(outputFile));
             BufferedWriter bwErr = new BufferedWriter(new FileWriter(errorFile))) {

            String header = br.readLine();
            if (header == null) {
                System.err.println("Input file is empty.");
                return;
            }
            bwOut.write(header);
            bwOut.newLine();

            String line;
            int lineNum = 1; // header counted as line 1
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty()) continue;

                try {
                    processLine(line, splitRegex, threshold, bwOut);
                } catch (InvalidProductDataException ex) {
                    // Write details to error log, continue processing next lines
                    bwErr.write("Line " + lineNum + ": " + ex.getMessage() + " -> " + ex.getLine());
                    bwErr.newLine();
                }
            }

            System.out.println("Processing complete. Output: " + outputFile + "  Errors: " + errorFile);

        } catch (FileNotFoundException fnf) {
            System.err.println("I/O error: input file not found -> " + inputFile);
        } catch (IOException ioe) {
            System.err.println("I/O error while reading/writing files: " + ioe.getMessage());
        }
    }

    private static void processLine(String line, String splitRegex, double threshold, BufferedWriter bwOut)
            throws InvalidProductDataException, IOException {

        String[] parts = line.split(splitRegex, 2);
        if (parts.length < 2) {
            throw new InvalidProductDataException("Missing price or malformed CSV", line);
        }

        String name = unquote(parts[0].trim());
        String priceStr = unquote(parts[1].trim());

        // clean thousands separators and whitespace
        priceStr = priceStr.replaceAll("\\s+", "").replaceAll(",", "");

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException nfe) {
            throw new InvalidProductDataException("Invalid price format", line);
        }

        if (price > threshold) {
            bwOut.write(escapeIfNeeded(name) + "," + price);
            bwOut.newLine();
        }
    }

    private static String unquote(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private static String escapeIfNeeded(String s) {
        if (s == null) return "";
        boolean need = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        if (!need) return s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
