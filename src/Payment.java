import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Locale;

public class Payment {
    public static final String CASH = "Cash";
    public static final String EWALLET = "E-Wallet";

    private final int orderID;
    private final String method;
    private final BigDecimal subtotal;
    private final BigDecimal tax;
    private final BigDecimal total;
    private final BigDecimal amountPaid;
    private final BigDecimal change;
    private final LocalDateTime paidAt;

    public Payment(Order order, String method, String amountText) {
        if (order == null || order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Please select a valid order.");
        }
        if ("Cancelled".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalArgumentException("Cancelled orders cannot be paid.");
        }
        if (!Double.isFinite(order.getTotal()) || order.getTotal() < 0) {
            throw new IllegalArgumentException("Invalid order total.");
        }

        orderID = order.getOrderID();
        this.method = method;
        subtotal = money(order.getSubtotal());
        tax = money(order.getTax());
        total = money(order.getTotal());

        if (CASH.equals(method)) {
            String input = amountText == null ? "" : amountText.trim();
            // Accept a non-negative cash amount with at most two decimal places.
            if (!input.matches("[0-9]+(\\.[0-9]{1,2})?")) {
                throw new IllegalArgumentException("Enter a valid cash amount (e.g. 20.00).");
            }
            amountPaid = new BigDecimal(input).setScale(2);
            if (amountPaid.compareTo(total) < 0) {
                throw new IllegalArgumentException("Insufficient payment. Total due: " + format(total));
            }
        } else if (EWALLET.equals(method)) {
            
            amountPaid = total;
        } else {
            throw new IllegalArgumentException("Please select a payment method.");
        }

        change = amountPaid.subtract(total);
        paidAt = LocalDateTime.now();
    }

    // Restore a completed payment from the saved receipt, not from current menu prices.
    Payment(int orderID, String method, BigDecimal subtotal, BigDecimal tax,
            BigDecimal total, BigDecimal amountPaid, LocalDateTime paidAt) {
        if (orderID <= 0 || (!CASH.equals(method) && !EWALLET.equals(method))
                || subtotal.signum() < 0 || tax.signum() < 0 || total.signum() < 0
                || amountPaid.compareTo(total) < 0
                || (EWALLET.equals(method) && amountPaid.compareTo(total) != 0)) {
            throw new IllegalArgumentException("Invalid saved payment.");
        }
        this.orderID = orderID;
        this.method = method;
        this.subtotal = subtotal;
        this.tax = tax;
        this.total = total;
        this.amountPaid = amountPaid;
        this.change = amountPaid.subtract(total);
        this.paidAt = paidAt;
    }

    // Round to two decimal places before comparing and calculating cash change.
    public static BigDecimal money(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    public static String format(BigDecimal value) {
        return String.format(Locale.US, "RM %.2f", value);
    }

    public static String format(double value) {
        return format(money(value));
    }

    public int getOrderID() { return orderID; }
    public String getMethod() { return method; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTax() { return tax; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public BigDecimal getChange() { return change; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
