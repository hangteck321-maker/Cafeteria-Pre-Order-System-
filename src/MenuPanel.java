
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * The MenuPanel class shows the menu items in a table and lets the user choose
 * an item and its quantity.
 */
public class MenuPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ArrayList<MenuItem> menuList;
    private final DefaultTableModel menuModel;
    private final JTable menuTable;
    private final JLabel lblSelected;
    private final JSpinner spnQty;

    public MenuPanel(ArrayList<MenuItem> menuList) {
        this.menuList = menuList;

        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder("Menu"));

        menuModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Category", "Price (RM)", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        menuTable = new JTable(menuModel);
        lblSelected = new JLabel("Selected: none");
        spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));

        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        qtyPanel.add(new JLabel("Quantity:"));
        qtyPanel.add(spnQty);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        bottomPanel.add(lblSelected);
        bottomPanel.add(qtyPanel);

        add(new JScrollPane(menuTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Mouse event: click a row to show the selected item
        menuTable.addMouseListener(new RowClickListener());

        loadMenu();
    }

    // show menu items in the table
    private void loadMenu() {
        menuModel.setRowCount(0);
        for (MenuItem m : menuList) {
            menuModel.addRow(new Object[]{
                m.getItemID(), m.getName(), m.getCategory(),
                String.format("%.2f", m.getPrice()),
                m.isAvailable() ? "Yes" : "No"});
        }
    }

    // reload the table after the menu list is changed (Food Menu Management)
    public void refresh() {
        loadMenu();
        lblSelected.setText("Selected: none");
    }

    /**
     * @return The selected menu item, or null if nothing is selected.
     */
    public MenuItem getSelectedItem() {
        int row = menuTable.getSelectedRow();
        if (row == -1) {
            return null;
        }
        return menuList.get(row);
    }

    public int getQuantity() {
        return (Integer) spnQty.getValue();
    }

    public void resetQuantity() {
        spnQty.setValue(1);
    }

    public JTable getMenuTable() {
        return menuTable;
    }

    /**
     * Private inner class that handles the event when the user clicks a row in
     * the menu table.
     */
    private class RowClickListener extends MouseAdapter {

        @Override
        public void mouseClicked(MouseEvent e) {
            MenuItem item = getSelectedItem();
            if (item != null) {
                lblSelected.setText("Selected: " + item.getName()
                        + " - RM " + String.format("%.2f", item.getPrice()));
            }
        }
    }
}
