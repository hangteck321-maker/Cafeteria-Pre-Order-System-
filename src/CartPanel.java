
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * The CartPanel class shows the items in the cart with the subtotal, tax and
 * total.
 */
public class CartPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel cartModel;
    private final JTable cartTable;
    private final JLabel lblSubtotal;
    private final JLabel lblTax;
    private final JLabel lblTotal;

    public CartPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder("Cart"));

        cartModel = new DefaultTableModel(
                new String[]{"Item", "Qty", "Subtotal (RM)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        cartTable = new JTable(cartModel);

        lblSubtotal = new JLabel("Subtotal: RM 0.00");
        lblTax = new JLabel(taxText() + "0.00");
        lblTotal = new JLabel("Total: RM 0.00");
        lblTotal.setFont(new Font(OrderForm.FONT_NAME, Font.BOLD, 14));

        JPanel totalPanel = new JPanel(new GridLayout(3, 1));
        totalPanel.add(lblSubtotal);
        totalPanel.add(lblTax);
        totalPanel.add(lblTotal);

        add(new JScrollPane(cartTable), BorderLayout.CENTER);
        add(totalPanel, BorderLayout.SOUTH);
    }

    private static String taxText() {
        return "Tax (" + Math.round(Order.TAX_RATE * 100) + "%): RM ";
    }

    /**
     * Shows the items and amounts of the given order.
     *
     * @param order The current order.
     */
    public void refresh(Order order) {
        cartModel.setRowCount(0);
        for (OrderItem oi : order.getItems()) {
            cartModel.addRow(new Object[]{
                oi.getItem().getName(), oi.getQuantity(),
                String.format("%.2f", oi.getSubtotal())});
        }
        lblSubtotal.setText("Subtotal: RM " + String.format("%.2f", order.getSubtotal()));
        lblTax.setText(taxText() + String.format("%.2f", order.getTax()));
        lblTotal.setText("Total: RM " + String.format("%.2f", order.getTotal()));
    }

    public int getSelectedRow() {
        return cartTable.getSelectedRow();
    }

    public JTable getCartTable() {
        return cartTable;
    }
}
