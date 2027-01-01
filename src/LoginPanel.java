
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * LoginPanel provides a simple login screen for CPOS and updates MainApp
 * session state before switching to the next module.
 */
public class LoginPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private final MainApp mainApp;
    private final JTextField userField;
    private final JPasswordField passwordField;
    private final JComboBox<String> roleCombo;
    private final JButton loginButton;
    private final JButton clearButton;

    public LoginPanel(MainApp mainApp) {
        this.mainApp = mainApp;
        setLayout(new GridBagLayout());
        setBackground(UIStyle.BG_MAIN);
        setBorder(UIStyle.panelPadding());

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(420, 320));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDD, 0xD6, 0xEE)),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(Color.WHITE);
        JLabel title = new JLabel("CPOS Login");
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(UIStyle.TEXT_DARK);
        JLabel subtitle = new JLabel("Cafeteria Pre-Order System");
        subtitle.setFont(UIStyle.SUBTITLE_FONT);
        subtitle.setForeground(Color.GRAY);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        userField = new JTextField(16);
        userField.setFont(UIStyle.BODY_FONT);

        passwordField = new JPasswordField(16);
        passwordField.setFont(UIStyle.BODY_FONT);

        String[] roles = {"Student", "Staff", "Admin"};
        roleCombo = new JComboBox<String>(roles);
        roleCombo.setFont(UIStyle.BODY_FONT);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        form.add(label("User ID"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        form.add(label("Password"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        form.add(label("Role"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(roleCombo, gbc);

        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setBackground(Color.WHITE);
        GridBagConstraints bgbc = new GridBagConstraints();
        bgbc.insets = new Insets(4, 4, 4, 4);

        loginButton = new JButton("Login");
        loginButton.setFont(UIStyle.BODY_FONT);
        loginButton.setBackground(UIStyle.ACCENT);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(new LoginActionListener());

        clearButton = new JButton("Clear");
        clearButton.setFont(UIStyle.BODY_FONT);
        clearButton.addActionListener(new ClearActionListener());

        buttons.add(loginButton, bgbc);
        buttons.add(clearButton, bgbc);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        add(card);
    }

    private JLabel label(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIStyle.BODY_FONT);
        lbl.setForeground(UIStyle.TEXT_DARK);
        return lbl;
    }

    private class LoginActionListener implements ActionListener {

        public void actionPerformed(ActionEvent e) {
            String userId = userField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String role = (String) roleCombo.getSelectedItem();

            if (userId.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(
                        LoginPanel.this,
                        "Please enter User ID and Password.",
                        "Login Required",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (mainApp != null) {
                mainApp.setActiveSession(userId, role);
                if ("Admin".equals(role)) {
                    mainApp.showCard("MENU");
                } else {
                    mainApp.showCard("ORDER");
                }
            }
        }
    }

    private class ClearActionListener implements ActionListener {

        public void actionPerformed(ActionEvent e) {
            userField.setText("");
            passwordField.setText("");
            roleCombo.setSelectedIndex(0);
            userField.requestFocusInWindow();
        }
    }
}
