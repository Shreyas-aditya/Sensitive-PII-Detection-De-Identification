import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.text.*;
import com.opencsv.*;
import java.util.Arrays;

public class code {

    // Aadhaar → exactly 12 digits (no spaces)
    private static final Pattern AADHAAR_PATTERN = Pattern.compile("^[2-9]{1}[0-9]{11}$");

    // PAN → strict 5 letters + 4 digits + 1 letter
    private static final Pattern PAN_PATTERN = Pattern.compile("^[A-Z]{5}[0-9]{4}[A-Z]{1}$");

    // Email → allow dots/underscores/plus
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter input CSV file path: ");
        String inputFile = sc.nextLine().trim();

        System.out.print("Enter valid output CSV file name: ");
        String validFile = sc.nextLine().trim();

        System.out.print("Enter invalid output CSV file name: ");
        String invalidFile = sc.nextLine().trim();

        List<String[]> validRows = new ArrayList<>();
        List<String[]> invalidRows = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(inputFile))) {
            String[] header = reader.readNext();
            if (header == null) {
                System.out.println("Empty file!");
                return;
            }

            validRows.add(header);

            // Add extra column for invalid file
            String[] invalidHeader = Arrays.copyOf(header, header.length + 1);
            invalidHeader[invalidHeader.length - 1] = "RejectionReason";
            invalidRows.add(invalidHeader);

            // 🔑 Detect required columns dynamically
            Integer aadhaarIdx = null, panIdx = null, emailIdx = null, creditIdx = null;
            for (int i = 0; i < header.length; i++) {
                String h = header[i].trim().toLowerCase();
                if (h.contains("aadhaar") || h.contains("aadhar"))
                    aadhaarIdx = i;
                else if (h.contains("pan"))
                    panIdx = i;
                else if (h.contains("email"))
                    emailIdx = i;
                else if (h.contains("credit"))
                    creditIdx = i;
            }

            if (aadhaarIdx == null || panIdx == null || emailIdx == null || creditIdx == null) {
                System.out.println("❌ Missing required columns in CSV!");
                return;
            }

            String[] row;
            Set<String> seen = new HashSet<>();

            while ((row = reader.readNext()) != null) {
                if (row.length < header.length) {
                    invalidRows.add(appendReason(row, "Missing columns", header.length));
                    continue;
                }

                String rowKey = String.join(",", row).trim();
                if (seen.contains(rowKey)) {
                    invalidRows.add(appendReason(row, "Duplicate row", header.length));
                    continue;
                }
                seen.add(rowKey);

                // Pick values dynamically
                String aadhaar = row[aadhaarIdx].trim().replace(" ", "");
                String pan = row[panIdx].trim();
                String email = row[emailIdx].trim();
                String credit = row[creditIdx].trim();

                List<String> reasons = new ArrayList<>();

                if (aadhaar.isEmpty())
                    reasons.add("Empty Aadhaar");
                else if (!isValidAadhaar(aadhaar))
                    reasons.add("Invalid Aadhaar");

                if (pan.isEmpty())
                    reasons.add("Empty PAN");
                else if (!isValidPAN(pan))
                    reasons.add("Invalid PAN");

                if (email.isEmpty())
                    reasons.add("Empty Email");
                else if (!isValidEmail(email))
                    reasons.add("Invalid Email");

                if (credit.isEmpty())
                    reasons.add("Empty Credit Card");
                else if (!isValidCredit(credit))
                    reasons.add("Invalid Credit Card");

                if (reasons.isEmpty()) {
                    validRows.add(row);
                } else {
                    System.out.println("❌ Invalid row: " + Arrays.toString(row));
                    invalidRows.add(appendReason(row, String.join(" | ", reasons), header.length));
                }
            }
        }

        // Write CSV outputs
        try (CSVWriter writer = new CSVWriter(new FileWriter(validFile))) {
            writer.writeAll(validRows);
        }
        try (CSVWriter writer = new CSVWriter(new FileWriter(invalidFile))) {
            writer.writeAll(invalidRows);
        }

        System.out.println("✅ Processing completed!");
        System.out.println("Valid data written to: " + validFile);
        System.out.println("Invalid data written to: " + invalidFile);
    }

    static String[] appendReason(String[] row, String reason, int headerLength) {
        String[] newRow = Arrays.copyOf(row, headerLength + 1);
        newRow[headerLength] = reason;
        return newRow;
    }

    static boolean isValidAadhaar(String a) {
        return AADHAAR_PATTERN.matcher(a).matches();
    }

    static boolean isValidPAN(String p) {
        return PAN_PATTERN.matcher(p).matches();
    }

    static boolean isValidEmail(String e) {
        return EMAIL_PATTERN.matcher(e).matches();
    }

    static boolean isValidCredit(String c) {
        String sanitized = c.replaceAll(" ", "");
        return sanitized.matches("\\d{16}"); // exactly 16 digits
    }

    static boolean isValidDOB(String dob) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd").parse(dob);
            return d.before(new Date());
        } catch (Exception e) {
            return false;
 }
}
}