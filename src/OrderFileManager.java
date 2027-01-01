
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Handles saving and loading CPOS orders to/from a text file.
 */
public class OrderFileManager {

    private static final String FILE_NAME = "orders.txt";

    /**
     * Save all orders to orders.txt
     */
    public static void saveOrders(ArrayList<Order> orderList) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Order order : orderList) {
                String safeName = sanitize(order.getCustomerName());
                String safePickup = sanitize(order.getPickupTime());
                String safeType = sanitize(order.getOrderType());
                String safeStatus = sanitize(order.getStatus());
                String safeNotes = sanitize(order.getNotes());

                // Build items string: id~name~category~price~available~qty;...
                StringBuilder itemsStr = new StringBuilder();
                for (int i = 0; i < order.getItems().size(); i++) {
                    OrderItem oi = order.getItems().get(i);
                    MenuItem m = oi.getItem();
                    itemsStr.append(sanitize(m.getItemID())).append("~")
                            .append(sanitize(m.getName())).append("~")
                            .append(sanitize(m.getCategory())).append("~")
                            .append(m.getPrice()).append("~")
                            .append(m.isAvailable()).append("~")
                            .append(oi.getQuantity());
                    if (i < order.getItems().size() - 1) {
                        itemsStr.append(";");
                    }
                }

                // Format: orderID|name|pickup|type|status|notes|items
                String line = order.getOrderID() + "|"
                        + safeName + "|"
                        + safePickup + "|"
                        + safeType + "|"
                        + safeStatus + "|"
                        + safeNotes + "|"
                        + itemsStr;

                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving orders: " + e.getMessage());
        }
    }

    /**
     * Load all orders from orders.txt
     */
    public static ArrayList<Order> loadOrders() {
        ArrayList<Order> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 7) {
                    continue;
                }

                Order order = new Order(Integer.parseInt(parts[0]));   // keep the saved order ID
                order.setCustomerName(parts[1]);
                order.setPickupTime(parts[2]);
                order.setOrderType(parts[3]);
                order.setStatus(parts[4]);
                order.setNotes(parts[5]);

                String itemsPart = parts[6];
                if (!itemsPart.isEmpty()) {
                    String[] itemTokens = itemsPart.split(";");
                    for (String token : itemTokens) {
                        String[] f = token.split("~", -1);
                        if (f.length == 6) {
                            MenuItem item = new MenuItem(
                                    f[0],
                                    f[1],
                                    f[2],
                                    Double.parseDouble(f[3]),
                                    Boolean.parseBoolean(f[4]));
                            int qty = Integer.parseInt(f[5]);
                            order.addItem(item, qty);
                        }
                    }
                }
                list.add(order);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading orders: " + e.getMessage());
        }
        return list;
    }

    // Remove delimiter characters and newlines to keep file format valid
    private static String sanitize(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("|", "/")
                .replace(";", ",")
                .replace("~", "-")
                .replace("\n", " ")
                .replace("\r", "");
    }
}
