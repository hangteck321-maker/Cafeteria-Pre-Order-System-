import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

//saves a snapshot of the order details and successful payment.//
public class Receipt {
    private final Payment payment;
    private final String customerName;
    private final String pickupTime;
    private final String orderType;
    private final String[][] itemRows;
    private final String receiptText;

    public Receipt(Order order, Payment payment) {
        if (order == null || payment == null || order.getOrderID() != payment.getOrderID()) {
            throw new IllegalArgumentException("Payment does not match the order.");
        }
        this.payment = payment;
        customerName = order.getCustomerName();
        pickupTime = order.getPickupTime();
        orderType = order.getOrderType();

        // Copy the purchased items so a later menu price edit does not change the receipt.
        itemRows = new String[order.getItems().size()][3];
        StringBuilder text = new StringBuilder();
        text.append("CAFETERIA PRE-ORDER SYSTEM\n");
        text.append("PAYMENT RECEIPT\n");
        text.append("--------------------------------------\n");
        text.append("Order ID    : ").append(payment.getOrderID()).append("\n");
        text.append("Customer    : ").append(customerName).append("\n");
        text.append("Order type  : ").append(orderType).append("\n");
        text.append("Pickup time : ").append(pickupTime).append("\n");
        text.append("Paid at     : ").append(payment.getPaidAt()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        text.append("--------------------------------------\n");

        for (int i = 0; i < order.getItems().size(); i++) {
            OrderItem item = order.getItems().get(i);
            itemRows[i][0] = item.getItem().getName();
            itemRows[i][1] = String.valueOf(item.getQuantity());
            itemRows[i][2] = Payment.format(item.getSubtotal());
            text.append(itemRows[i][1]).append(" x ").append(itemRows[i][0]).append("\n");
            text.append("    ").append(itemRows[i][2]).append("\n");
        }

        text.append("--------------------------------------\n");
        text.append("Subtotal    : ").append(Payment.format(payment.getSubtotal())).append("\n");
        text.append("Tax (").append(Math.round(Order.TAX_RATE * 100)).append("%)    : ")
                .append(Payment.format(payment.getTax())).append("\n");
        text.append("Total       : ").append(Payment.format(payment.getTotal())).append("\n");
        text.append("Method      : ").append(payment.getMethod()).append("\n");
        text.append("Amount paid : ").append(Payment.format(payment.getAmountPaid())).append("\n");
        text.append("Change      : ").append(Payment.format(payment.getChange())).append("\n");
        text.append("Status      : PAID\n");
        text.append("--------------------------------------\n");
        text.append("Thank you!\n");

        receiptText = text.toString();
    }

    // Restore the exact receipt snapshot from payments.txt after restarting.
    Receipt(Payment payment, String customerName, String pickupTime, String orderType,
            String[][] itemRows, String receiptText) {
        this.payment = payment;
        this.customerName = customerName;
        this.pickupTime = pickupTime;
        this.orderType = orderType;
        this.itemRows = new String[itemRows.length][];
        for (int i = 0; i < itemRows.length; i++) {
            this.itemRows[i] = itemRows[i].clone();
        }
        this.receiptText = receiptText;
    }

    public Payment getPayment() { return payment; }
    public String getCustomerName() { return customerName; }
    public String getPickupTime() { return pickupTime; }
    public String getOrderType() { return orderType; }
    public String getReceiptText() { return receiptText; }

    public String[][] getItemRows() {
        String[][] copy = new String[itemRows.length][];
        for (int i = 0; i < itemRows.length; i++) {
            copy[i] = itemRows[i].clone();
        }
        return copy;
    }

    //Export an optional plain-text receipt chosen by the user.//
    public void saveTo(Path path) throws IOException {
        Files.writeString(path, receiptText, StandardCharsets.UTF_8);
    }
}
