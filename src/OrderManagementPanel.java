
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Member 5: Order Management & File Handling Panel. Uses JPanel (not JFrame) so
 * Member 1 can plug it into CardLayout.
 */
public class OrderManagementPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ArrayList<Order> orderList;
    private final ArrayList<Order> displayedOrders = new ArrayList<>();

    private final DefaultTableModel tableModel;
    private final JTable orderTable;
    private final JTextField txtSearch;
    private final JComboBox<String> cmbFilterStatus;
    private final JComboBox<String> cmbUpdateStatus;

    private static final String[] STATUS_OPTIONS = {
        "Pending", "Preparing", "Ready", "Completed", "Cancelled"
    };

    public OrderManagementPanel(ArrayList<Order> orderList) {
        this.orderList = orderList;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(240, 244, 248));

        // 1. NORTH: Title + Search & Filter Bar
        JLabel lblTitle = new JLabel("Order Management", JLabel.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setForeground(new Color(40, 55, 71));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setOpaque(false);

        txtSearch = new JTextField(16);
        cmbFilterStatus = new JComboBox<>(new String[]{
            "All", "Pending", "Preparing", "Ready", "Completed", "Cancelled"
        });
        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");

        filterPanel.add(new JLabel("Search (ID / Name):"));
        filterPanel.add(txtSearch);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(cmbFilterStatus);
        filterPanel.add(btnSearch);
        filterPanel.add(btnReset);

        JPanel northPanel = new JPanel(new BorderLayout(5, 5));
        northPanel.setOpaque(false);
        northPanel.add(lblTitle, BorderLayout.NORTH);
        northPanel.add(filterPanel, BorderLayout.SOUTH);

        // 2. CENTER: Orders Table
        tableModel = new DefaultTableModel(
                new String[]{"Order ID", "Customer", "Pickup Time", "Type", "Total (RM)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        orderTable = new JTable(tableModel);
        orderTable.setRowHeight(24);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.getTableHeader().setBackground(new Color(52, 73, 94));
        orderTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(orderTable);

        // 3. SOUTH: Action Controls
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        actionPanel.setOpaque(false);

        cmbUpdateStatus = new JComboBox<>(STATUS_OPTIONS);
        JButton btnView = new JButton("View Details");
        JButton btnUpdate = new JButton("Update Status");
        JButton btnDelete = new JButton("Delete Order");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnSave = new JButton("Save to File");

        styleButton(btnView, new Color(41, 128, 185));
        styleButton(btnUpdate, new Color(39, 174, 96));
        styleButton(btnDelete, new Color(192, 57, 43));
        styleButton(btnRefresh, new Color(127, 140, 141));
        styleButton(btnSave, new Color(142, 68, 173));

        actionPanel.add(btnView);
        actionPanel.add(new JLabel("New Status:"));
        actionPanel.add(cmbUpdateStatus);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnRefresh);
        actionPanel.add(btnSave);

        add(northPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);

        // Event Listeners
        btnSearch.addActionListener(e -> refreshTable());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbFilterStatus.setSelectedIndex(0);
            refreshTable();
        });
        cmbFilterStatus.addActionListener(e -> refreshTable());
        btnView.addActionListener(e -> viewOrderDetails());
        btnUpdate.addActionListener(e -> updateOrderStatus());
        btnDelete.addActionListener(e -> deleteOrder());
        btnRefresh.addActionListener(e -> refreshTable());
        btnSave.addActionListener(e -> {
            OrderFileManager.saveOrders(orderList);
            JOptionPane.showMessageDialog(this, "Orders saved to orders.txt!",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        });

        refreshTable();
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
    }

    /**
     * Refresh the table based on search keyword and status filter. Member 1 can
     * also call this when switching to this CardLayout panel.
     */
    public void refreshTable() {
        tableModel.setRowCount(0);
        displayedOrders.clear();

        String keyword = txtSearch.getText().trim().toLowerCase();
        String selectedStatus = (String) cmbFilterStatus.getSelectedItem();

        for (Order o : orderList) {
            boolean matchesStatus = "All".equals(selectedStatus)
                    || selectedStatus.equalsIgnoreCase(o.getStatus());

            String idStr = String.valueOf(o.getOrderID());
            String nameStr = o.getCustomerName() == null ? "" : o.getCustomerName().toLowerCase();
            boolean matchesKeyword = keyword.isEmpty()
                    || idStr.contains(keyword)
                    || nameStr.contains(keyword);

            if (matchesStatus && matchesKeyword) {
                displayedOrders.add(o);
                tableModel.addRow(new Object[]{
                    o.getOrderID(),
                    o.getCustomerName(),
                    o.getPickupTime(),
                    o.getOrderType(),
                    String.format("%.2f", o.getTotal()),
                    o.getStatus()
                });
            }
        }
    }

    private Order getSelectedOrder() {
        int row = orderTable.getSelectedRow();
        if (row == -1 || row >= displayedOrders.size()) {
            JOptionPane.showMessageDialog(this, "Please select an order first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return displayedOrders.get(row);
    }

    private void viewOrderDetails() {
        Order o = getSelectedOrder();
        if (o == null) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(o.getOrderID()).append("\n");
        sb.append("Customer: ").append(o.getCustomerName()).append("\n");
        sb.append("Pickup Time: ").append(o.getPickupTime()).append("\n");
        sb.append("Order Type: ").append(o.getOrderType()).append("\n");
        sb.append("Status: ").append(o.getStatus()).append("\n");
        sb.append("Notes: ").append(o.getNotes() == null || o.getNotes().isEmpty() ? "-" : o.getNotes()).append("\n");
        sb.append("\n--- Items ---\n");
        for (OrderItem oi : o.getItems()) {
            sb.append(String.format("%s x%d = RM %.2f\n",
                    oi.getItem().getName(), oi.getQuantity(), oi.getSubtotal()));
        }
        sb.append(String.format("\nSubtotal: RM %.2f\nTax: RM %.2f\nTotal: RM %.2f",
                o.getSubtotal(), o.getTax(), o.getTotal()));

        JOptionPane.showMessageDialog(this, sb.toString(),
                "Order Details #" + o.getOrderID(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateOrderStatus() {
        Order o = getSelectedOrder();
        if (o == null) {
            return;
        }

        String newStatus = (String) cmbUpdateStatus.getSelectedItem();
        o.setStatus(newStatus);
        OrderFileManager.saveOrders(orderList);
        refreshTable();

        JOptionPane.showMessageDialog(this,
                "Order #" + o.getOrderID() + " updated to " + newStatus + ".",
                "Status Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteOrder() {
        Order o = getSelectedOrder();
        if (o == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete Order #" + o.getOrderID() + " (" + o.getCustomerName() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            orderList.remove(o);
            OrderFileManager.saveOrders(orderList);
            refreshTable();
        }
    }

    // For standalone testing only (Member 1 will NOT use this main)
    public static void main(String[] args) {
        ArrayList<Order> testOrders = OrderFileManager.loadOrders();

        // Add sample orders if orders.txt is empty
        if (testOrders.isEmpty()) {
            Order o1 = new Order();
            o1.setCustomerName("Ali");
            o1.setPickupTime("12:00 PM");
            o1.setOrderType("Takeaway");
            o1.setNotes("Less spicy");
            o1.addItem(new MenuItem("F01", "Nasi Lemak", "Food", 5.50, true), 2);
            o1.addItem(new MenuItem("D01", "Teh Tarik", "Drink", 2.80, true), 1);
            testOrders.add(o1);

            OrderFileManager.saveOrders(testOrders);
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test - Member 5 Order Management");
            frame.setSize(850, 500);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.add(new OrderManagementPanel(testOrders));
            frame.setVisible(true);
        });
    }
}
