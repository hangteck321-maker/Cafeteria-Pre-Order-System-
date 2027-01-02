import java.util.ArrayList;

public class Order {

    public static final double TAX_RATE = 0.06;   // 6% tax (change here if your group uses another rate)

    private static int counter = 1000;

    // Reserve IDs of already-paid orders, including archived orders.
    static void reserveOrderID(int orderID) {
        counter = Math.max(counter, orderID);
    }

    private final int orderID;
    private String customerName;
    private String pickupTime;
    private String orderType;
    private String notes;
    private String status;
    private final ArrayList<OrderItem> items = new ArrayList<>();

    public Order() {
        orderID = ++counter;
        status = "Pending";
    }

    // used when an order is loaded from the file, so it keeps its old ID
    public Order(int orderID) {
        this.orderID = orderID;
        status = "Pending";
        if (orderID > counter) {
            counter = orderID;   // the next new order gets a bigger ID
        }
    }

    // add item; if the same item is already in the cart, increase its quantity
    public void addItem(MenuItem item, int qty) {
        for (OrderItem oi : items) {
            if (oi.getItem().getItemID().equals(item.getItemID())) {
                oi.setQuantity(oi.getQuantity() + qty);
                return;
            }
        }
        items.add(new OrderItem(item, qty));
    }

    public void removeItem(int index) {
        items.remove(index);
    }

    public void clearItems() {
        items.clear();
    }

    // total price of all items before tax
    public double getSubtotal() {
        double subtotal = 0;
        for (OrderItem oi : items) {
            subtotal += oi.getSubtotal();
        }
        return subtotal;
    }

    public double getTax() {
        return getSubtotal() * TAX_RATE;
    }

    // final amount to pay (subtotal + tax)
    public double getTotal() {
        return getSubtotal() + getTax();
    }

    public int getOrderID() {
        return orderID;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getPickupTime() {
        return pickupTime;
    }

    public void setPickupTime(String pickupTime) {
        this.pickupTime = pickupTime;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ArrayList<OrderItem> getItems() {
        return items;
    }
}
