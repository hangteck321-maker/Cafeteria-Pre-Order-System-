import java.awt.*;
import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class PaymentPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private final ArrayList<Order> orderList;
    private final HashMap<Integer, Receipt> receipts = new HashMap<>();

    private final JComboBox<Integer> cmbOrder = new JComboBox<>();
    private final JComboBox<String> cmbMethod = new JComboBox<>(
            new String[]{Payment.CASH, Payment.EWALLET});
    private final JTextField txtAmount = new JTextField(12);
    private final JLabel lblCustomer = new JLabel("-");
    private final JLabel lblType = new JLabel("-");
    private final JLabel lblPickup = new JLabel("-");
    private final JLabel lblSubtotal = new JLabel("RM 0.00");
    private final JLabel lblTax = new JLabel("RM 0.00");
    private final JLabel lblTotal = new JLabel("RM 0.00");
    private final JLabel lblChange = new JLabel("-");
    private final JLabel lblStatus = new JLabel("Select an order.");
    private final JButton btnPay = new JButton("Confirm Payment");
    private final JButton btnRefresh = new JButton("Refresh Orders");
    private final JButton btnSave = new JButton("Save Receipt");
    private final JTextArea txtReceipt = new JTextArea();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Item", "Qty", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private boolean refreshing;
    private boolean paymentFileAvailable = true;

    public PaymentPanel(ArrayList<Order> orderList) {
        if (orderList == null) {
            throw new IllegalArgumentException("Order list is required.");
        }
        this.orderList = orderList;

        setLayout(new BorderLayout(10, 10));
        setBorder(UIStyle.panelPadding());
        setBackground(UIStyle.BG_MAIN);

        JLabel title = new JLabel("Payment & Receipt", JLabel.CENTER);
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(UIStyle.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        // select an existing order and pay.
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setOpaque(false);

        JPanel selector = new JPanel(new BorderLayout(8, 0));
        selector.setOpaque(false);
        selector.add(label("Order ID:"), BorderLayout.WEST);
        selector.add(cmbOrder, BorderLayout.CENTER);
        selector.add(btnRefresh, BorderLayout.EAST);
        left.add(selector, BorderLayout.NORTH);

        JPanel summary = section("Order Summary");
        JPanel details = new JPanel(new GridLayout(3, 2, 4, 3));
        details.setOpaque(false);
        details.add(label("Customer:"));
        details.add(lblCustomer);
        details.add(label("Order type:"));
        details.add(lblType);
        details.add(label("Pickup time:"));
        details.add(lblPickup);
        summary.add(details, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setFont(UIStyle.BODY_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setBackground(UIStyle.ACCENT);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getColumnModel().getColumn(0).setPreferredWidth(180);
        table.getColumnModel().getColumn(1).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setColumnHeaderView(table.getTableHeader());
        tableScroll.setPreferredSize(new Dimension(320, 110));
        summary.add(tableScroll, BorderLayout.CENTER);
        left.add(summary, BorderLayout.CENTER);

        JPanel payment = section("Payment Details");
        JPanel fields = new JPanel(new GridLayout(6, 2, 6, 5));
        fields.setOpaque(false);
        fields.add(label("Subtotal:"));
        fields.add(lblSubtotal);
        fields.add(label("Tax (" + Math.round(Order.TAX_RATE * 100) + "%):"));
        fields.add(lblTax);
        fields.add(label("Total due:"));
        fields.add(lblTotal);
        fields.add(label("Payment method:"));
        fields.add(cmbMethod);
        fields.add(label("Amount paid (RM):"));
        fields.add(txtAmount);
        fields.add(label("Change:"));
        fields.add(lblChange);
        lblTotal.setFont(UIStyle.BODY_FONT.deriveFont(Font.BOLD));
        lblChange.setFont(UIStyle.BODY_FONT.deriveFont(Font.BOLD));
        payment.add(fields, BorderLayout.CENTER);
        styleButton(btnPay);
        payment.add(btnPay, BorderLayout.SOUTH);
        left.add(payment, BorderLayout.SOUTH);

        //receipt and optional file export.
        JPanel right = section("Receipt");
        txtReceipt.setEditable(false);
        txtReceipt.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtReceipt.setMargin(new Insets(8, 8, 8, 8));
        txtReceipt.setLineWrap(true);
        txtReceipt.setWrapStyleWord(true);
        right.add(new JScrollPane(txtReceipt), BorderLayout.CENTER);
        styleButton(btnSave);
        right.add(btnSave, BorderLayout.SOUTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 10, 0));
        content.setOpaque(false);
        content.add(left);
        content.add(right);
        add(content, BorderLayout.CENTER);

        lblStatus.setFont(UIStyle.BODY_FONT);
        lblStatus.setForeground(UIStyle.TEXT_DARK);
        add(lblStatus, BorderLayout.SOUTH);

        // Event handling: select order/method,refresh,click Pay,Enter,save.
        cmbOrder.addActionListener(e -> {
            if (!refreshing) {
                displayOrder();
            }
        });
        cmbMethod.addActionListener(e -> {
            if (!refreshing) {
                updatePaymentMethod();
            }
        });
        btnRefresh.addActionListener(e -> refreshOrders());
        btnPay.addActionListener(e -> processPayment());
        txtAmount.addActionListener(e -> {
            if (btnPay.isEnabled()) {
                processPayment();
            }
        });
        btnSave.addActionListener(e -> saveReceipt());

        refreshOrders();
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIStyle.BODY_FONT);
        label.setForeground(UIStyle.TEXT_DARK);
        return label;
    }

    private JPanel section(String title) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(title));
        return panel;
    }

    private void styleButton(JButton button) {
        button.setBackground(UIStyle.ACCENT);
        button.setForeground(Color.WHITE);
        button.setFont(UIStyle.BODY_FONT);
        button.setFocusPainted(false);
    }

    public void refreshOrders() {
        try {
            HashMap<Integer, Receipt> saved = PaymentFileHandler.load();
            receipts.clear();
            receipts.putAll(saved);
            // Do not reuse a paid order ID even if that archived order was deleted.
            for (int id : receipts.keySet()) {
                Order.reserveOrderID(id);
            }
            paymentFileAvailable = true;
        } catch (IOException ex) {
            paymentFileAvailable = false;
        }

        Integer previousID = (Integer) cmbOrder.getSelectedItem();
        refreshing = true;
        cmbOrder.removeAllItems();
        for (Order order : orderList) {
            if (!order.getItems().isEmpty()) {
                cmbOrder.addItem(order.getOrderID());
            }
        }
        if (previousID != null) {
            cmbOrder.setSelectedItem(previousID);
        }
        if (previousID == null && cmbOrder.getItemCount() > 0) {
            cmbOrder.setSelectedIndex(cmbOrder.getItemCount() - 1);
        }
        refreshing = false;
        displayOrder();
    }

    private Order getSelectedOrder() {
        Integer id = (Integer) cmbOrder.getSelectedItem();
        if (id != null) {
            for (Order order : orderList) {
                if (order.getOrderID() == id) {
                    return order;
                }
            }
        }
        return null;
    }

    private void displayOrder() {
        Order order = getSelectedOrder();
        model.setRowCount(0);
        lblCustomer.setText("-");
        lblType.setText("-");
        lblPickup.setText("-");
        lblSubtotal.setText("RM 0.00");
        lblTax.setText("RM 0.00");
        lblTotal.setText("RM 0.00");
        lblChange.setText("-");
        txtAmount.setText("");
        txtReceipt.setText("Receipt will appear after successful payment.");
        lblStatus.setForeground(UIStyle.TEXT_DARK);
        btnSave.setEnabled(false);

        if (order == null) {
            lblStatus.setText("No orders available. Place an order first.");
            updatePaymentMethod();
            return;
        }

        Receipt receipt = receipts.get(order.getOrderID());
        if (receipt != null) {
            // Display the original paid details,even if a menu price later changes.
            Payment paid = receipt.getPayment();
            lblCustomer.setText(receipt.getCustomerName());
            lblType.setText(receipt.getOrderType());
            lblPickup.setText(receipt.getPickupTime());
            for (String[] row : receipt.getItemRows()) {
                model.addRow(row);
            }
            lblSubtotal.setText(Payment.format(paid.getSubtotal()));
            lblTax.setText(Payment.format(paid.getTax()));
            lblTotal.setText(Payment.format(paid.getTotal()));
            cmbMethod.setSelectedItem(paid.getMethod());
            txtAmount.setText(paid.getAmountPaid().toPlainString());
            lblChange.setText(Payment.format(paid.getChange()));
            txtReceipt.setText(receipt.getReceiptText());
            txtReceipt.setCaretPosition(0);
            lblStatus.setText("Payment successful. Order #" + order.getOrderID() + " is PAID.");
            lblStatus.setForeground(new Color(26, 110, 64));
            btnSave.setEnabled(true);
        } else {
            lblCustomer.setText(order.getCustomerName());
            lblType.setText(order.getOrderType());
            lblPickup.setText(order.getPickupTime());
            for (OrderItem item : order.getItems()) {
                model.addRow(new Object[]{item.getItem().getName(), item.getQuantity(),
                    Payment.format(item.getSubtotal())});
            }
            lblSubtotal.setText(Payment.format(order.getSubtotal()));
            lblTax.setText(Payment.format(order.getTax()));
            lblTotal.setText(Payment.format(order.getTotal()));
            lblStatus.setText("Awaiting payment for order #" + order.getOrderID() + ".");
        }
        updatePaymentMethod();
    }

    private void updatePaymentMethod() {
        Order order = getSelectedOrder();
        boolean cancelled = order != null && "Cancelled".equalsIgnoreCase(order.getStatus());
        boolean unpaid = paymentFileAvailable && order != null
                && !isPaid(order.getOrderID()) && !cancelled;
        boolean cash = Payment.CASH.equals(cmbMethod.getSelectedItem());

        cmbMethod.setEnabled(unpaid);
        btnPay.setEnabled(unpaid);
        txtAmount.setEnabled(unpaid && cash);
        if (unpaid && !cash) {
            txtAmount.setText(Payment.money(order.getTotal()).toPlainString());
        } else if (order == null || (unpaid && cash)) {
            txtAmount.setText("");
        }
        if (!paymentFileAvailable) {
            lblStatus.setText("Cannot read payments.txt. Payments disabled; check the file and refresh.");
            lblStatus.setForeground(new Color(165, 36, 36));
        } else if (cancelled && !isPaid(order.getOrderID())) {
            lblStatus.setText("Cancelled orders cannot be paid.");
        }
    }

    private void processPayment() {
        try {
            if (!paymentFileAvailable) {
                throw new IllegalArgumentException("Payment records are unavailable. Refresh orders first.");
            }
            Order order = getSelectedOrder();
            if (order == null) {
                throw new IllegalArgumentException("Please select an order.");
            }
            if (isPaid(order.getOrderID())) {
                throw new IllegalArgumentException("This order has already been paid.");
            }

            Payment payment = new Payment(order,
                    (String) cmbMethod.getSelectedItem(), txtAmount.getText());
            Receipt receipt = new Receipt(order, payment);

            // Reload before saving to retain existing receipts and check for duplicates.
            HashMap<Integer, Receipt> updated = PaymentFileHandler.load();
            if (updated.containsKey(order.getOrderID())) {
                receipts.clear();
                receipts.putAll(updated);
                displayOrder();
                throw new IllegalArgumentException("This order has already been paid.");
            }
            updated.put(order.getOrderID(), receipt);

            // Save first. Never report PAID if the completed payment cannot be recorded.
            PaymentFileHandler.save(updated);
            receipts.clear();
            receipts.putAll(updated);
            displayOrder();
        } catch (IOException ex) {
            paymentFileAvailable = false;
            updatePaymentMethod();
            lblStatus.setText("Payment not confirmed: cannot save or read payments.txt. Refresh and retry.");
            lblStatus.setForeground(new Color(165, 36, 36));
        } catch (IllegalArgumentException ex) {
            lblStatus.setText("Payment unsuccessful: " + ex.getMessage());
            lblStatus.setForeground(new Color(165, 36, 36));
        }
    }

    private void saveReceipt() {
        Order order = getSelectedOrder();
        Receipt receipt = order == null ? null : getReceiptFor(order.getOrderID());
        if (receipt == null) {
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text receipt (*.txt)", "txt"));
        chooser.setSelectedFile(new File("receipt_" + order.getOrderID() + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getPath() + ".txt");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                "Replace the existing receipt file?", "Confirm Save",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            receipt.saveTo(file.toPath());
            JOptionPane.showMessageDialog(this, "Receipt saved successfully.",
                    "Receipt Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save receipt: " + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isPaid(int orderID) {
        return receipts.containsKey(orderID);
    }

    public Payment getPaymentFor(int orderID) {
        Receipt receipt = getReceiptFor(orderID);
        return receipt == null ? null : receipt.getPayment();
    }

    public Receipt getReceiptFor(int orderID) {
        return receipts.get(orderID);
    }
}
