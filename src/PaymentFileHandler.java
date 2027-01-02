import java.io.*;
import java.math.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public final class PaymentFileHandler {
    private static final Path FILE = Path.of("payments.txt").toAbsolutePath();

    private PaymentFileHandler() {}

    // Read previous payment records when the system opens.
    public static HashMap<Integer, Receipt> load() throws IOException {
        HashMap<Integer, Receipt> receipts = new HashMap<>();
        if (Files.notExists(FILE)) return receipts;

        Properties data = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(FILE)) {
            data.load(reader);
            if (!"1".equals(get(data, "version")))
                throw new IllegalArgumentException("Invalid file version.");

            String ids = get(data, "orderIds");
            if (ids.isEmpty()) return receipts;

            for (String value : ids.split(",", -1)) {
                int id = Integer.parseInt(value);
                String key = id + ".";
                Payment payment = new Payment(id, get(data, key + "method"),
                        money(data, key + "subtotal"), money(data, key + "tax"),
                        money(data, key + "total"), money(data, key + "amountPaid"),
                        LocalDateTime.parse(get(data, key + "paidAt")));

                int count = Integer.parseInt(get(data, key + "itemCount"));
                if (count <= 0 || count > data.size() / 3)
                    throw new IllegalArgumentException("Invalid item count.");

                String[][] rows = new String[count][3];
                for (int i = 0; i < count; i++)
                    for (int j = 0; j < 3; j++)
                        rows[i][j] = get(data, key + "item." + i + "." + j);

                Receipt receipt = new Receipt(payment, get(data, key + "customer"),
                        get(data, key + "pickup"), get(data, key + "orderType"),
                        rows, get(data, key + "receiptText"));
                if (receipts.put(id, receipt) != null)
                    throw new IllegalArgumentException("Duplicate order ID.");
            }
            return receipts;
        } catch (RuntimeException e) {
            throw new IOException("Invalid payment records in payments.txt.", e);
        }
    }

    // Save all completed payments and their receipts.
    public static void save(Map<Integer, Receipt> receipts) throws IOException {
        Properties data = new Properties();
        data.setProperty("version", "1");
        StringJoiner ids = new StringJoiner(",");

        for (Receipt receipt : receipts.values()) {
            Payment p = receipt.getPayment();
            ids.add(String.valueOf(p.getOrderID()));
            String key = p.getOrderID() + ".";
            data.setProperty(key + "method", p.getMethod());
            data.setProperty(key + "subtotal", p.getSubtotal().toPlainString());
            data.setProperty(key + "tax", p.getTax().toPlainString());
            data.setProperty(key + "total", p.getTotal().toPlainString());
            data.setProperty(key + "amountPaid", p.getAmountPaid().toPlainString());
            data.setProperty(key + "paidAt", p.getPaidAt().toString());
            data.setProperty(key + "customer", String.valueOf(receipt.getCustomerName()));
            data.setProperty(key + "pickup", String.valueOf(receipt.getPickupTime()));
            data.setProperty(key + "orderType", String.valueOf(receipt.getOrderType()));
            data.setProperty(key + "receiptText", receipt.getReceiptText());

            String[][] rows = receipt.getItemRows();
            data.setProperty(key + "itemCount", String.valueOf(rows.length));
            for (int i = 0; i < rows.length; i++)
                for (int j = 0; j < 3; j++)
                    data.setProperty(key + "item." + i + "." + j, rows[i][j]);
        }

        data.setProperty("orderIds", ids.toString());
        writeFile(data);
    }

    // Write to a temporary file first to protect the previous records.
    private static void writeFile(Properties data) throws IOException {
        Path temp = Files.createTempFile(FILE.getParent(), "payments-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
                data.store(writer, "CPOS saved payment receipts");
            }
            try {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    // Get a required value from the payment file.
    private static String get(Properties data, String key) {
        String value = data.getProperty(key);
        if (value == null) throw new IllegalArgumentException("Missing field: " + key);
        return value;
    }

    private static BigDecimal money(Properties data, String key) {
        return new BigDecimal(get(data, key)).setScale(2, RoundingMode.UNNECESSARY);
    }
}
