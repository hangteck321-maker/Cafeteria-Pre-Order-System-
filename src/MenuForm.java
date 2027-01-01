
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * The MenuForm class lets the staff add, update and delete the food and drink
 * items. The changes are saved to menu.txt It is a JPanel that MainApp shows
 * with CardLayout.
 */
public class MenuForm extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ArrayList<MenuItem> menuList;   // shared with the ordering form

    private final JLabel lblTitle;
    private final DefaultTableModel tableModel;
    private final JTable menuTable;
    private JTextField txtName;
    private JTextField txtPrice;
    private JComboBox<String> cmbCategory;
    private JComboBox<String> cmbDetails;
    private JCheckBox chkAvailable;
    private JPanel formPanel;
    private JPanel buttonPanel;
    private final JPanel bottomPanel;
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    public MenuForm(ArrayList<MenuItem> menuList) {
        this.menuList = menuList;

        setLayout(new BorderLayout(10, 10));
        setBorder(UIStyle.panelPadding());

        lblTitle = new JLabel("Food Menu Management", JLabel.CENTER);
        lblTitle.setFont(new Font(OrderForm.FONT_NAME, Font.BOLD, 20));
        lblTitle.setForeground(OrderForm.TITLE_COLOR);

        // Menu table
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Category", "Price (RM)", "Available", "Details"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        menuTable = new JTable(tableModel);
        menuTable.addMouseListener(new TableMouseListener());   // Mouse event
        menuTable.addKeyListener(new TableKeyListener());       // Keyboard event

        buildFormPanel();
        buildButtonPanel();

        bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(lblTitle, BorderLayout.NORTH);
        add(new JScrollPane(menuTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadTable();
        updateDetailsChoices();
        applyStyle();
    }

    /**
     * The buildFormPanel method builds the panel for the item details.
     */
    private void buildFormPanel() {
        txtName = new JTextField();
        txtPrice = new JTextField();
        cmbCategory = new JComboBox<>(new String[]{"Food", "Drink"});
        cmbDetails = new JComboBox<>();
        chkAvailable = new JCheckBox("Available", true);

        cmbCategory.addActionListener(new CategoryListener());

        formPanel = new JPanel(new GridLayout(3, 4, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Item Details"));
        formPanel.add(new JLabel("Item Name:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(cmbCategory);
        formPanel.add(new JLabel("Price (RM):"));
        formPanel.add(txtPrice);
        formPanel.add(new JLabel("Details:"));
        formPanel.add(cmbDetails);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(chkAvailable);
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));
    }

    /**
     * The buildButtonPanel method builds the button panel.
     */
    private void buildButtonPanel() {
        btnAdd = new JButton("Add Item");
        btnUpdate = new JButton("Update Item");
        btnDelete = new JButton("Delete Item");
        btnClear = new JButton("Clear");

        ButtonListener listener = new ButtonListener();
        btnAdd.addActionListener(listener);
        btnUpdate.addActionListener(listener);
        btnDelete.addActionListener(listener);
        btnClear.addActionListener(listener);

        buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
    }

    private void applyStyle() {
        setBackground(OrderForm.BG_COLOR);
        formPanel.setBackground(OrderForm.BG_COLOR);
        buttonPanel.setBackground(OrderForm.BG_COLOR);
        bottomPanel.setBackground(OrderForm.BG_COLOR);
        chkAvailable.setOpaque(false);

        styleButton(btnAdd, UIStyle.ACCENT);
        styleButton(btnUpdate, UIStyle.ACCENT);
        styleButton(btnDelete, new Color(200, 70, 60));
        styleButton(btnClear, new Color(110, 110, 110));

        menuTable.getTableHeader().setBackground(OrderForm.HEADER_COLOR);
        menuTable.getTableHeader().setForeground(Color.WHITE);
    }

    private void styleButton(JButton b, Color color) {
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }

    // show all the menu items in the table
    private void loadTable() {
        tableModel.setRowCount(0);
        for (MenuItem m : menuList) {
            tableModel.addRow(new Object[]{
                m.getItemID(), m.getName(), m.getCategory(),
                String.format("%.2f", m.getPrice()),
                m.isAvailable() ? "Yes" : "No",
                m.getDetails()});
        }
    }

    // the Details choices depend on the category
    private void updateDetailsChoices() {
        cmbDetails.removeAllItems();
        if ("Food".equals(cmbCategory.getSelectedItem())) {
            cmbDetails.addItem("Not spicy");
            cmbDetails.addItem("Spicy");
        } else {
            cmbDetails.addItem("Cold");
            cmbDetails.addItem("Hot");
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtPrice.setText("");
        cmbCategory.setSelectedIndex(0);
        updateDetailsChoices();
        chkAvailable.setSelected(true);
        menuTable.clearSelection();
    }

    // read the form and create a Food or Drink object
    private MenuItem readForm(String id) {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Please enter the item name.");
        }
        if (name.contains("|")) {
            throw new IllegalArgumentException("The item name cannot contain the | character.");
        }

        double price;
        try {
            price = Double.parseDouble(txtPrice.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Price must be a number, for example 3.50");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be more than 0.");
        }

        boolean available = chkAvailable.isSelected();
        String detail = (String) cmbDetails.getSelectedItem();
        if ("Food".equals(cmbCategory.getSelectedItem())) {
            return new Food(id, name, price, available, "Spicy".equals(detail));
        }
        return new Drink(id, name, price, available, detail);
    }

    // make a new ID such as F07 or D06 that is not used yet
    private String newID() {
        String prefix = "D";
        if ("Food".equals(cmbCategory.getSelectedItem())) {
            prefix = "F";
        }
        int n = 1;
        while (idExists(prefix + String.format("%02d", n))) {
            n++;
        }
        return prefix + String.format("%02d", n);
    }

    private boolean idExists(String id) {
        for (MenuItem m : menuList) {
            if (m.getItemID().equals(id)) {
                return true;
            }
        }
        return false;
    }

    // the same name cannot be used twice (skipRow is the row being updated, or -1)
    private void checkDuplicateName(String name, int skipRow) {
        for (int i = 0; i < menuList.size(); i++) {
            if (i != skipRow && menuList.get(i).getName().equalsIgnoreCase(name)) {
                throw new IllegalArgumentException(name + " is already in the menu.");
            }
        }
    }

    private void saveMenu() {
        try {
            MenuFileHandler.save(menuList);
        } catch (IOException ex) {
            showError("The menu could not be saved: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void addItem() {
        try {
            MenuItem item = readForm(newID());
            checkDuplicateName(item.getName(), -1);
            menuList.add(item);
            saveMenu();
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, item.getName() + " was added to the menu.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateItem() {
        try {
            int row = menuTable.getSelectedRow();
            if (row == -1) {
                throw new IllegalArgumentException("Please select an item in the table to update.");
            }
            MenuItem old = menuList.get(row);
            String id = old.getItemID();
            if (!old.getCategory().equals(cmbCategory.getSelectedItem())) {
                id = newID();   // the category changed, so the item gets a new ID
            }
            MenuItem item = readForm(id);
            checkDuplicateName(item.getName(), row);
            menuList.set(row, item);
            saveMenu();
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, item.getName() + " was updated.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteItem() {
        try {
            int row = menuTable.getSelectedRow();
            if (row == -1) {
                throw new IllegalArgumentException("Please select an item in the table to delete.");
            }
            String name = menuList.get(row).getName();
            int choice = JOptionPane.showConfirmDialog(this, "Delete " + name + " from the menu?",
                    "Confirm", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                menuList.remove(row);
                saveMenu();
                loadTable();
                clearForm();
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Private inner class that handles the events of the buttons.
     */
    private class ButtonListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            Object source = e.getSource();
            if (source == btnAdd) {
                addItem();
            } else if (source == btnUpdate) {
                updateItem();
            } else if (source == btnDelete) {
                deleteItem();
            } else if (source == btnClear) {
                clearForm();
            }
        }
    }

    /**
     * Private inner class that changes the Details choices when the user picks
     * a different category.
     */
    private class CategoryListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            updateDetailsChoices();
        }
    }

    /**
     * Private inner class that handles the event when the user clicks a row.
     * The item is shown in the form.
     */
    private class TableMouseListener extends MouseAdapter {

        @Override
        public void mouseClicked(MouseEvent e) {
            int row = menuTable.getSelectedRow();
            if (row != -1) {
                MenuItem item = menuList.get(row);
                txtName.setText(item.getName());
                txtPrice.setText(String.format("%.2f", item.getPrice()));
                cmbCategory.setSelectedItem(item.getCategory());
                cmbDetails.setSelectedItem(item.getDetails());
                chkAvailable.setSelected(item.isAvailable());
            }
        }
    }

    /**
     * Private inner class that handles the event when the user presses the
     * Delete key in the table.
     */
    private class TableKeyListener extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                deleteItem();
            }
        }
    }
}
