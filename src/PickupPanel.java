
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.*;

/**
 * The PickupPanel class gets the customer name, order type (dine-in or
 * takeaway), pickup time (takeaway only) and notes.
 */
public class PickupPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextField txtName;
    private final JComboBox<String> cmbPickup;
    private final JRadioButton rdoDineIn;
    private final JRadioButton rdoTakeaway;
    private final JTextArea txtNotes;

    public PickupPanel() {
        setLayout(new GridLayout(2, 4, 5, 5));
        setBorder(BorderFactory.createTitledBorder("Order Details"));

        txtName = new JTextField();
        cmbPickup = new JComboBox<>(new String[]{
            "-- Select Time --", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM",
            "12:00 PM", "12:30 PM", "1:00 PM", "1:30 PM", "2:00 PM", "2:30 PM", "3:00 PM"});
        txtNotes = new JTextArea(2, 15);

        // Group the radio buttons.
        rdoDineIn = new JRadioButton("Dine-in", true);
        rdoTakeaway = new JRadioButton("Takeaway");
        rdoDineIn.setOpaque(false);
        rdoTakeaway.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rdoDineIn);
        bg.add(rdoTakeaway);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typePanel.add(rdoDineIn);
        typePanel.add(rdoTakeaway);

        add(new JLabel("Customer Name:"));
        add(txtName);
        add(new JLabel("Pickup Time:"));
        add(cmbPickup);
        add(new JLabel("Order Type:"));
        add(typePanel);
        add(new JLabel("Notes:"));
        add(new JScrollPane(txtNotes));

        // Keyboard event: press Enter in the name field to go to order type
        txtName.addKeyListener(new NameKeyListener());

        // Pickup time is only for takeaway, so it is disabled for dine-in
        cmbPickup.setEnabled(false);
        OrderTypeListener typeListener = new OrderTypeListener();
        rdoDineIn.addActionListener(typeListener);
        rdoTakeaway.addActionListener(typeListener);
    }

    public String getCustomerName() {
        return txtName.getText().trim();
    }

    public boolean isTimeSelected() {
        return cmbPickup.getSelectedIndex() != 0;
    }

    public String getPickupTime() {
        if (rdoTakeaway.isSelected()) {
            return (String) cmbPickup.getSelectedItem();
        }
        return "N/A";   // dine-in has no pickup time
    }

    public String getOrderType() {
        if (rdoTakeaway.isSelected()) {
            return "Takeaway";
        }
        return "Dine-in";
    }

    public String getNotes() {
        return txtNotes.getText().trim();
    }

    public void clearFields() {
        txtName.setText("");
        txtNotes.setText("");
        cmbPickup.setSelectedIndex(0);
        rdoDineIn.setSelected(true);
        cmbPickup.setEnabled(false);
    }

    /**
     * Private inner class that handles the event when the user presses a key in
     * the name field.
     */
    private class NameKeyListener extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                rdoDineIn.requestFocus();
            }
        }
    }

    /**
     * Private inner class that handles the event when the user picks Dine-in or
     * Takeaway. The pickup time is only for takeaway.
     */
    private class OrderTypeListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            if (rdoTakeaway.isSelected()) {
                cmbPickup.setEnabled(true);
            } else {
                cmbPickup.setSelectedIndex(0);
                cmbPickup.setEnabled(false);
            }
        }
    }
}
