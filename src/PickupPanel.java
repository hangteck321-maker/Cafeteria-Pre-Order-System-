
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.*;

/**
 * The PickupPanel class gets the customer name, pickup time, order type
 * (dine-in or takeaway) and notes.
 */
public class PickupPanel extends JPanel {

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
            "12:00 PM", "12:30 PM", "1:00 PM", "1:30 PM", "2:00 PM"});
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

        // Keyboard event: press Enter in the name field to go to pickup time
        txtName.addKeyListener(new NameKeyListener());
    }

    public String getCustomerName() {
        return txtName.getText().trim();
    }

    public boolean isTimeSelected() {
        return cmbPickup.getSelectedIndex() != 0;
    }

    public String getPickupTime() {
        return (String) cmbPickup.getSelectedItem();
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
    }

    /**
     * Private inner class that handles the event when the user presses a key in
     * the name field.
     */
    private class NameKeyListener extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                cmbPickup.requestFocus();
            }
        }
    }
}
