import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Loads stock movement records from a CSV file, prints an aligned report,
 * and optionally writes normalized CSV output to a specified file.
 */
public class Main {
    public static final String EXPECTED_HEADER = "movement_id,sku,direction,quantity,warehouse";

    public static List<StockMovement> load(String filePath) throws IOException {
        List<StockMovement> movements = new ArrayList<>();
        Map<String, Item> itemsBySku = new HashMap<>();
        Set<String> seenMovementIds = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null || header.trim().isEmpty()) {
                throw new IllegalArgumentException("Input file is empty");
            }

            // Remove UTF-8 BOM if the file was saved by a spreadsheet tool.
            String cleanedHeader = header.replace("\uFEFF", "").trim();
            if (!cleanedHeader.equals(EXPECTED_HEADER)) {
                throw new IllegalArgumentException(
                    "Unexpected header '" + cleanedHeader + "'. Expected '" + EXPECTED_HEADER + "'"
                );
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length != 5) {
                    throw new IllegalArgumentException(
                        "Invalid field count at line " + lineNumber + ": expected 5, found " + parts.length
                    );
                }

                String movementId = parts[0].trim();
                String sku = parts[1].trim();
                String directionText = parts[2].trim();
                String quantityText = parts[3].trim();
                String warehouse = parts[4].trim();

                if (!movementId.isEmpty() && !seenMovementIds.add(movementId)) {
                    throw new IllegalArgumentException(
                        "Duplicate movement_id '" + movementId + "' at line " + lineNumber
                    );
                }

                try {
                    Item item = itemsBySku.computeIfAbsent(sku, Item::new);
                    Direction direction = Direction.fromText(directionText);
                    int quantity = parseQuantity(quantityText);

                    StockMovement movement = new StockMovement(
                        movementId,
                        item,
                        direction,
                        quantity,
                        warehouse
                    );
                    movements.add(movement);
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException(
                        "Invalid data at line " + lineNumber + ": " + ex.getMessage(),
                        ex
                    );
                }
            }
        }

        if (movements.isEmpty()) {
            throw new IllegalArgumentException("Input contains no movement records");
        }

        return movements;
    }

    public static void writeCsv(String outputPath, List<StockMovement> movements) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(outputPath), StandardCharsets.UTF_8)) {
            writer.write(EXPECTED_HEADER);
            writer.newLine();
            for (StockMovement movement : movements) {
                writer.write(movement.toCsvRow());
                writer.newLine();
            }
        }
    }

    private static int parseQuantity(String quantityText) {
        if (quantityText.isEmpty()) {
            throw new IllegalArgumentException("Quantity must not be blank");
        }
        try {
            return Integer.parseInt(quantityText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                "Quantity '" + quantityText + "' is not a valid whole number",
                ex
            );
        }
    }

    private static void printReport(String sourcePath, List<StockMovement> movements) {
        Set<Item> uniqueItems = new HashSet<>();
        Set<String> warehouses = new TreeSet<>();
        int inCount = 0;
        int outCount = 0;

        int idWidth = "MOVEMENT_ID".length();
        int skuWidth = "SKU".length();
        int dirWidth = "DIRECTION".length();
        int qtyWidth = "QUANTITY".length();
        int whWidth = "WAREHOUSE".length();

        for (StockMovement movement : movements) {
            uniqueItems.add(movement.getItem());
            warehouses.add(movement.getWarehouse());
            if (movement.getDirection() == Direction.IN) {
                inCount++;
            } else {
                outCount++;
            }

            idWidth = Math.max(idWidth, movement.getMovementId().length());
            skuWidth = Math.max(skuWidth, movement.getItem().getSku().length());
            dirWidth = Math.max(dirWidth, movement.getDirection().name().length());
            qtyWidth = Math.max(qtyWidth, String.valueOf(movement.getQuantity()).length());
            whWidth = Math.max(whWidth, movement.getWarehouse().length());
        }

        int totalWidth = idWidth + skuWidth + dirWidth + qtyWidth + whWidth + 8;
        String border = repeat('=', totalWidth);
        String divider = repeat('-', totalWidth);
        String rowFormat = "%-" + idWidth + "s  %-" + skuWidth + "s  %-" + dirWidth
            + "s  %" + qtyWidth + "s  %-" + whWidth + "s%n";

        System.out.println("Stock Movements Report (Synthetic Practice Data)");
        System.out.println(border);
        System.out.printf("%-17s: %s%n", "Source file", sourcePath);
        System.out.printf("%-17s: %d%n", "Total movements", movements.size());
        System.out.printf("%-17s: %d%n", "Unique items", uniqueItems.size());
        System.out.printf("%-17s: %s%n", "Warehouses", String.join(", ", warehouses));
        System.out.printf("%-17s: in = %d, out = %d%n", "Direction counts", inCount, outCount);
        System.out.println();

        System.out.printf(rowFormat, "MOVEMENT_ID", "SKU", "DIRECTION", "QUANTITY", "WAREHOUSE");
        System.out.println(divider);
        for (StockMovement movement : movements) {
            System.out.printf(
                rowFormat,
                movement.getMovementId(),
                movement.getItem().getSku(),
                movement.getDirection().name().toLowerCase(),
                String.valueOf(movement.getQuantity()),
                movement.getWarehouse()
            );
        }
        System.out.println(divider);
        System.out.println("Total rows displayed: " + movements.size());
    }

    private static String repeat(char ch, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(ch);
        }
        return builder.toString();
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "practice-data.csv";
        String outputPath = args.length > 1 ? args[1] : null;

        try {
            List<StockMovement> movements = load(inputPath);
            printReport(inputPath, movements);

            if (outputPath != null) {
                writeCsv(outputPath, movements);
                System.out.println("Normalized CSV saved to: " + outputPath);
            }
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("ERROR: " + ex.getMessage());
            System.exit(1);
        }
    }
}
