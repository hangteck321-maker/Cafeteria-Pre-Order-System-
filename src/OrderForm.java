
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.*;

/**
 * The OrderForm class creates the ordering screen for CPOS. It is built from
 * the MenuPanel, CartPanel and PickupPanel classes.
 */
public class OrderForm extends JFrame {

    // Colours and font 
    public static final String FONT_NAME = "Times New Roman";
    public static final Color BG_COLOR = new Color(119, 184, 237);
    public static final Color HEADER_COLOR = new Color(194, 85, 85);
    public static final Color TITLE_COLOR = new Color(125, 6, 30);

    private final ArrayList<Order> orderList = new ArrayList<>();   // placed orders 
    private Order currentOrder = new Order();

    private final MenuPanel menuPanel;      // Menu panel
    private final CartPanel cartPanel;      // Cart panel
    private final PickupPanel pickupPanel;  // Order details panel
    private JPanel buttonPanel;             // To hold the buttons
    private JButton btnAdd;                 // To add an item to the cart
    private JButton btnRemove;              // To remove an item from the cart
    private JButton btnClear;               // To clear the cart
    private JButton btnPlace;               // To place the order
    private JButton btnClose;               // To close the form

    public OrderForm(ArrayList<MenuItem> menuList) {
        setTitle("CPOS - Place Order");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Create the title
        JLabel lblTitle = new JLabel("Cafeteria Pre-Ordering System", JLabel.CENTER);
        lblTitle.setFont(new Font(FONT_NAME, Font.BOLD, 20));
        lblTitle.setForeground(TITLE_COLOR);

        // Create the custom panels
        menuPanel = new MenuPanel(menuList);
        cartPanel = new CartPanel();
        pickupPanel = new PickupPanel();

        // Create the button panel
        buildButtonPanel();

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.add(menuPanel);
        centerPanel.add(cartPanel);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(pickupPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Add the components to the content pane
        add(lblTitle, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Mouse event: double-click a menu row to add it to the cart
        menuPanel.getMenuTable().addMouseListener(new MenuDoubleClickListener());

        applyStyle();
    }

    /**
     * The buildButtonPanel method builds the button panel.
     */
    private void buildButtonPanel() {
        buttonPanel = new JPanel(new FlowLayout());

        btnAdd = new JButton("Add to Cart");
        btnRemove = new JButton("Remove Item");
        btnClear = new JButton("Clear Cart");
        btnPlace = new JButton("Place Order");
        btnClose = new JButton("Close");

        // Register the action listeners
        btnAdd.addActionListener(new AddButtonListener());
        btnRemove.addActionListener(new RemoveButtonListener());
        btnClear.addActionListener(new ClearButtonListener());
        btnPlace.addActionListener(new PlaceButtonListener());
        btnClose.addActionListener(new CloseButtonListener());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnRemove);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnPlace);
        buttonPanel.add(btnClose);
    }

    private void applyStyle() {
        getContentPane().setBackground(BG_COLOR);
        setPanelColor(getContentPane(), BG_COLOR);

        styleButton(btnAdd, new Color(46, 139, 87));
        styleButton(btnPlace, new Color(46, 139, 87));
        styleButton(btnRemove, new Color(200, 70, 60));
        styleButton(btnClear, new Color(200, 70, 60));
        styleButton(btnClose, new Color(110, 110, 110));

        menuPanel.getMenuTable().getTableHeader().setBackground(HEADER_COLOR);
        menuPanel.getMenuTable().getTableHeader().setForeground(Color.WHITE);
        cartPanel.getCartTable().getTableHeader().setBackground(HEADER_COLOR);
        cartPanel.getCartTable().getTableHeader().setForeground(Color.WHITE);
    }

    private void styleButton(JButton b, Color color) {
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }

    // set the background of every panel inside the container
    private void setPanelColor(Container c, Color bg) {
        for (Component comp : c.getComponents()) {
            if (comp instanceof JPanel) {
                comp.setBackground(bg);
            }
            if (comp instanceof Container container) {
                setPanelColor(container, bg);
            }
        }
    }

    private void addToCart() {
        try {
            MenuItem item = menuPanel.getSelectedItem();
            if (item == null) {
                throw new IllegalArgumentException("Please select an item from the menu.");
            }
            if (!item.isAvailable()) {
                throw new ItemUnavailableException(item.getName() + " is not available.");
            }
            int qty = menuPanel.getQuantity();
            if (qty <= 0) {
                throw new IllegalArgumentException("Quantity must be more than 0.");
            }
            currentOrder.addItem(item, qty);
            cartPanel.refresh(currentOrder);
        } catch (ItemUnavailableException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Item Unavailable", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeFromCart() {
        try {
            int row = cartPanel.getSelectedRow();
            if (row == -1) {
                throw new IllegalArgumentException("Please select an item in the cart to remove.");
            }
            currentOrder.removeItem(row);
            cartPanel.refresh(currentOrder);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearCart() {
        int choice = JOptionPane.showConfirmDialog(this, "Clear all items from the cart?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            currentOrder.clearItems();
            cartPanel.refresh(currentOrder);
        }
    }

    private void placeOrder() {
        try {
            String name = pickupPanel.getCustomerName();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Please enter the customer name.");
            }
            if (currentOrder.getItems().isEmpty()) {
                throw new IllegalArgumentException("Cart is empty. Please add at least one item.");
            }
            if (!pickupPanel.isTimeSelected()) {
                throw new IllegalArgumentException("Please select a pickup time.");
            }

            currentOrder.setCustomerName(name);
            currentOrder.setPickupTime(pickupPanel.getPickupTime());
            currentOrder.setOrderType(pickupPanel.getOrderType());
            currentOrder.setNotes(pickupPanel.getNotes());
            orderList.add(currentOrder);

            String message = """
                    Order placed successfully!
                    Order ID: %d
                    Order Type: %s
                    Pickup Time: %s
                    Subtotal: RM %.2f
                    Tax (%d%%): RM %.2f
                    Total: RM %.2f""".formatted(currentOrder.getOrderID(),
                    currentOrder.getOrderType(), currentOrder.getPickupTime(),
                    currentOrder.getSubtotal(), Math.round(Order.TAX_RATE * 100),
                    currentOrder.getTax(), currentOrder.getTotal());
            JOptionPane.showMessageDialog(this, message,
                    "Order Confirmation", JOptionPane.INFORMATION_MESSAGE);

            // start a new order
            currentOrder = new Order();
            pickupPanel.clearFields();
            menuPanel.resetQuantity();
            cartPanel.refresh(currentOrder);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Members 4 and 5 can use this to get the placed orders
    public ArrayList<Order> getOrderList() {
        return orderList;
    }

    /**
     * Private inner class that handles the event when the user clicks the Add
     * to Cart button.
     */
    private class AddButtonListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            addToCart();
        }
    }

    /**
     * Private inner class that handles the event when the user clicks the
     * Remove Item button.
     */
    private class RemoveButtonListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            removeFromCart();
        }
    }

    /**
     * Private inner class that handles the event when the user clicks the Clear
     * Cart button.
     */
    private class ClearButtonListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            clearCart();
        }
    }

    /**
     * Private inner class that handles the event when the user clicks the Place
     * Order button.
     */
    private class PlaceButtonListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            placeOrder();
        }
    }

    /**
     * Private inner class that handles the event when the user clicks the Close
     * button.
     */
    private class CloseButtonListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            dispose();
        }
    }

    /**
     * Private inner class that handles the event when the user double-clicks a
     * row in the menu table.
     */
    private class MenuDoubleClickListener extends MouseAdapter {

        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == 2) {
                addToCart();
            }
        }
    }

    // for testing OrderForm on its own
    public static void main(String[] args) {
        ArrayList<MenuItem> menu = new ArrayList<>();
        menu.add(new MenuItem("F01", "Nasi Lemak", "Food", 5.50, true));
        menu.add(new MenuItem("F02", "Mee Goreng", "Food", 4.50, true));
        menu.add(new MenuItem("F03", "Roti Canai", "Food", 1.50, true));
        menu.add(new MenuItem("F04", "Nasi Goreng", "Food", 4.50, true));
        menu.add(new MenuItem("F05", "Bihun Goreng", "Food", 4.50, true));
        menu.add(new MenuItem("F06", "Ayam Goreng", "Food", 3.00, true));
        menu.add(new MenuItem("D01", "Teh Tarik", "Drink", 2.80, true));
        menu.add(new MenuItem("D02", "Milo Ais", "Drink", 3.00, true));
        menu.add(new MenuItem("D03", "Air Mineral", "Drink", 1.00, true));
        menu.add(new MenuItem("D04", "Teh O Ais", "Drink", 2.50, true));
        menu.add(new MenuItem("D05", "Sirap Ais", "Drink", 2.50, true));

        SwingUtilities.invokeLater(() -> new OrderForm(menu).setVisible(true));
    }
}
