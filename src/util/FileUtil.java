package util;

import javax.swing.ImageIcon;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Utility class for file I/O operations.
 *
 * - saveReceipt()  → saves customer receipt as a .txt file
 * - exportCSV()    → exports transaction data as a .csv file
 * - loadLogo()     → loads and scales the application logo image
 */
public class FileUtil {

    // Project root is one level above the src/ working directory
    private static final File PROJECT_ROOT =
            new File(System.getProperty("user.dir")).getParentFile();

    // ── Save customer receipt as .txt ─────────────────────────
    /**
     * Saves the receipt text to FuelAndFeast/receipts/CustomerName_timestamp.txt
     * Returns the absolute path of the saved file.
     */
    public static String saveReceipt(String customerName, String receiptText) throws IOException {
        Path dir = Paths.get(PROJECT_ROOT.getAbsolutePath(), "receipts");
        Files.createDirectories(dir); // create folder if it doesn't exist

        // Sanitise customer name for use in filename
        String safeName = customerName.replaceAll("[^a-zA-Z0-9_\\- ]", "").trim().replace(" ", "_");
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename  = safeName + "_" + timestamp + ".txt";

        Path file = dir.resolve(filename);
        Files.writeString(file, receiptText);
        return file.toAbsolutePath().toString();
    }

    // ── Export transactions as .csv ───────────────────────────
    /**
     * Exports a list of rows to FuelAndFeast/exports/moduleName_timestamp.csv
     * Returns the absolute path of the saved file.
     *
     * @param moduleName  e.g. "Fuel_Station", "Shop", "Restaurant"
     * @param headers     column header strings
     * @param rows        each row is a String[] of cell values
     */
    public static String exportCSV(String moduleName,
                                   String[] headers,
                                   List<String[]> rows) throws IOException {
        Path dir = Paths.get(PROJECT_ROOT.getAbsolutePath(), "exports");
        Files.createDirectories(dir);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename  = moduleName.toLowerCase().replace(" ", "_") + "_" + timestamp + ".csv";

        Path file = dir.resolve(filename);

        StringBuilder sb = new StringBuilder();

        // Header row
        sb.append(csvRow(headers)).append("\n");

        // Data rows
        for (String[] row : rows) {
            sb.append(csvRow(row)).append("\n");
        }

        Files.writeString(file, sb.toString());
        return file.toAbsolutePath().toString();
    }

    // ── Load application logo ─────────────────────────────────
    /**
     * Loads images/logo.png (relative to the src/ working directory),
     * scales it to the given dimensions, and returns an ImageIcon.
     * Returns null if the image cannot be found.
     */
    public static ImageIcon loadLogo(int width, int height) {
        try {
            // The image is inside src/images/ — same directory we run from
            File logoFile = new File(System.getProperty("user.dir"), "images/logo.png");
            if (!logoFile.exists()) return null;

            ImageIcon raw    = new ImageIcon(logoFile.getAbsolutePath());
            Image     scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null; // graceful fallback — callers show text instead
        }
    }

    // ── CSV helper ────────────────────────────────────────────
    /** Formats one CSV row, quoting cells that contain commas or quotes. */
    private static String csvRow(String[] cells) {
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) row.append(",");
            row.append(csvCell(cells[i]));
        }
        return row.toString();
    }

    /** Wraps a cell value in quotes if it contains a comma or quote. */
    private static String csvCell(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
