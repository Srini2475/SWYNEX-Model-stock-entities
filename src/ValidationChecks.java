import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Standalone validation checks using practice-data.csv and clearly labeled synthetic inputs.
 * Run from the project root after compiling: java -cp out ValidationChecks
 */
public class ValidationChecks {
    private static final Path TEST_DIR = Paths.get("test-data");
    private static final String HEADER = Main.EXPECTED_HEADER;

    private static final int STATUS_WIDTH = 6;
    private static final int NAME_WIDTH = 27;
    private static final String ROW_FORMAT = "%-" + STATUS_WIDTH + "s  %-" + NAME_WIDTH + "s  %s%n";
    private static final int RULE_WIDTH = 96;

    public static void main(String[] args) throws IOException {
        Files.createDirectories(TEST_DIR);

        System.out.println("Validation Run Report (Synthetic Practice & Test Inputs)");
        System.out.println(repeat('=', RULE_WIDTH));
        System.out.printf(ROW_FORMAT, "STATUS", "TEST CASE", "OBSERVED RESULT");
        System.out.println(repeat('-', RULE_WIDTH));

        int total = 7;
        int passed = 0;

        // T01: Normal supplied input
        passed += runNormalInputCheck();

        // T02: Empty input (header only)
        Path emptyFile = writeTestFile(
            "synthetic-empty-input.csv",
            HEADER
        );
        passed += runRejectionCheck(
            "T02 Empty input",
            emptyFile,
            "no movement records"
        );

        // T03: Constraint violation - quantity is 0
        Path zeroQtyFile = writeTestFile(
            "synthetic-zero-quantity.csv",
            HEADER,
            "MOVEMENT-TEST-001,SKU-TEST,in,0,WH-TEST"
        );
        passed += runRejectionCheck(
            "T03 Zero quantity",
            zeroQtyFile,
            "greater than zero"
        );

        // T04: Missing required value - blank SKU
        Path blankSkuFile = writeTestFile(
            "synthetic-blank-sku.csv",
            HEADER,
            "MOVEMENT-TEST-002,,in,5,WH-TEST"
        );
        passed += runRejectionCheck(
            "T04 Blank SKU",
            blankSkuFile,
            "SKU must not be blank"
        );

        // T05: Duplicate movement_id
        Path duplicateIdFile = writeTestFile(
            "synthetic-duplicate-id.csv",
            HEADER,
            "MOVEMENT-TEST-003,SKU-TEST,in,4,WH-A",
            "MOVEMENT-TEST-003,SKU-TEST,out,2,WH-A"
        );
        passed += runRejectionCheck(
            "T05 Duplicate movement_id",
            duplicateIdFile,
            "Duplicate movement_id"
        );

        // T06: Invalid direction value
        Path badDirectionFile = writeTestFile(
            "synthetic-invalid-direction.csv",
            HEADER,
            "MOVEMENT-TEST-004,SKU-TEST,transfer,3,WH-A"
        );
        passed += runRejectionCheck(
            "T06 Invalid direction",
            badDirectionFile,
            "Invalid direction"
        );

        // T07: Item identity equality and reuse
        passed += runItemIdentityCheck();

        System.out.println(repeat('-', RULE_WIDTH));
        System.out.println("Validation summary: " + passed + "/" + total + " passed.");
        if (passed != total) {
            System.exit(1);
        }
    }

    private static int runNormalInputCheck() {
        String testName = "T01 Normal input";
        try {
            List<StockMovement> movements = Main.load("practice-data.csv");
            Set<Item> uniqueItems = new HashSet<>();
            for (StockMovement movement : movements) {
                uniqueItems.add(movement.getItem());
            }

            boolean ok = movements.size() == 24
                && uniqueItems.size() == 8
                && movements.get(0).getMovementId().equals("MOVEMENT-0001");

            return report(
                testName,
                ok,
                "Loaded " + movements.size() + " records with " + uniqueItems.size()
                    + " unique items; first ID=" + movements.get(0).getMovementId()
            );
        } catch (IOException | IllegalArgumentException ex) {
            return report(testName, false, "Unexpected error: " + ex.getMessage());
        }
    }

    private static int runRejectionCheck(String testName, Path filePath, String expectedFragment) {
        try {
            List<StockMovement> movements = Main.load(filePath.toString());
            return report(
                testName,
                false,
                "Expected rejection, but loaded " + movements.size() + " records"
            );
        } catch (IllegalArgumentException ex) {
            boolean ok = ex.getMessage().contains(expectedFragment);
            return report(testName, ok, "Rejected: " + ex.getMessage());
        } catch (IOException ex) {
            return report(testName, false, "I/O error: " + ex.getMessage());
        }
    }

    private static int runItemIdentityCheck() {
        String testName = "T07 Item identity and reuse";
        try {
            Item first = new Item("SKU-001");
            Item second = new Item("SKU-001");
            List<StockMovement> movements = Main.load("practice-data.csv");

            // MOVEMENT-0001 (index 0) and MOVEMENT-0009 (index 8) both use SKU-001.
            boolean sameInstance = movements.get(0).getItem() == movements.get(8).getItem();
            boolean equalsWorks = first.equals(second) && first.hashCode() == second.hashCode();
            boolean ok = equalsWorks && sameInstance;

            return report(
                testName,
                ok,
                "equals/hashCode match=" + equalsWorks
                    + ", shared Item instance for SKU-001=" + sameInstance
            );
        } catch (IOException | IllegalArgumentException ex) {
            return report(testName, false, "Unexpected error: " + ex.getMessage());
        }
    }

    private static Path writeTestFile(String fileName, String... lines) throws IOException {
        Path filePath = TEST_DIR.resolve(fileName);
        Files.write(filePath, Arrays.asList(lines), StandardCharsets.UTF_8);
        return filePath;
    }

    private static int report(String testName, boolean passed, String observed) {
        String status = passed ? "PASS" : "FAIL";
        System.out.printf(ROW_FORMAT, status, testName, observed);
        return passed ? 1 : 0;
    }

    private static String repeat(char ch, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(ch);
        }
        return builder.toString();
    }
}
