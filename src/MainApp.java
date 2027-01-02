import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

// MainApp.java acts as main JFrame for CPOS, switching between modular JPanel screens using CardLayout 
public class MainApp extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final int MODULE_COUNT = 5;

    private final CardLayout cardLayout;
    private final JPanel contentCards;
    private final String[] moduleKeys;
    private final JPanel[] modulePanels;
    private final JButton[] navButtons;
    private final JLabel statusLabel;

    // food menu shared by Food Menu Management and Ordering
    private final ArrayList<MenuItem> menuList = new ArrayList<MenuItem>();

    private String currentUser;
    private String currentRole;

    // constructor
    public MainApp() {
        setTitle("Cafeteria Pre-Order System (CPOS)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        moduleKeys = new String[]{"LOGIN", "MENU", "ORDER", "PAYMENT", "ORDERS"};
        modulePanels = new JPanel[MODULE_COUNT];
        navButtons = new JButton[MODULE_COUNT];

        currentUser = "Guest";
        currentRole = " ";
        statusLabel = new JLabel("Guest | Screen: LOGIN");

        setJMenuBar(buildMenuBar());
        add(buildSideBar(), BorderLayout.WEST);

        contentCards.setBackground(UIStyle.BG_MAIN);
        registerModule("LOGIN", new LoginPanel(this));
        // Food menu is loaded from menu.txt (shared by Food Menu Management and Ordering)
        loadMenu();
        registerModule("MENU", new MenuForm(menuList));
        // Orders are loaded from orders.txt and shared by Ordering, Payment and Order Management
        ArrayList<Order> orderList = OrderFileManager.loadOrders();

        // Load saved payment IDs before creating the next order.
        PaymentPanel paymentPanel = new PaymentPanel(orderList);
        registerModule("ORDER", new OrderForm(menuList, orderList));
        registerModule("PAYMENT", paymentPanel);
        registerModule("ORDERS", new OrderManagementPanel(orderList));

        add(contentCards, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
        showCard("LOGIN");
    }

    // display regsitered module panel matching the given key
    public void showCard(String name) {
        int index = findModuleIndex(name);

        if (index == -1 || modulePanels[index] == null) {
            return;
        }

        // Refresh payment details
        // Refresh the menu in the ordering screen
        if (modulePanels[index] instanceof OrderForm orderForm) {
            orderForm.refreshMenu();
        }

        if (modulePanels[index] instanceof PaymentPanel paymentPanel) {
            paymentPanel.refreshOrders();
        }

        // Refresh the order management table
        if (modulePanels[index] instanceof OrderManagementPanel orderManagementPanel) {
            orderManagementPanel.refreshTable();
        }

        cardLayout.show(contentCards, moduleKeys[index]);
        highlightNav(moduleKeys[index]);
        updateStatusBar(moduleKeys[index]);
    }

    // registers or replaces a JPanel module under the given card key
    public void registerModule(String key, JPanel panel) {
        int index = findModuleIndex(key);
        if (index == -1) {
            return;
        }
        if (modulePanels[index] != null) {
            contentCards.remove(modulePanels[index]);
        }
        modulePanels[index] = panel;
        contentCards.add(panel, moduleKeys[index]);
        contentCards.revalidate();
        contentCards.repaint();
    }

    // update active user session in the status bar
    public void setActiveSession(String userId, String role) {
        currentUser = "User: " + userId;
        currentRole = role;

        String currentText = statusLabel.getText();
        String screenPart = "| Screen: LOGIN";
        int pipeIndex = currentText.indexOf("|");
        if (pipeIndex != -1) {
            screenPart = currentText.substring(pipeIndex).trim();
        }
        statusLabel.setText(currentUser + " (" + currentRole + ") " + screenPart);
    }

    // load the menu from menu.txt; if the file does not exist yet, use the sample menu
    private void loadMenu() {
        try {
            if (!MenuFileHandler.load(menuList)) {
                loadSampleMenu();
                MenuFileHandler.save(menuList);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "The menu file could not be read. The sample menu is used.",
                    "File Error", JOptionPane.ERROR_MESSAGE);
            menuList.clear();
            loadSampleMenu();
        }
    }

    private void loadSampleMenu() {
        menuList.add(new Food("F01", "Nasi Lemak", 5.50, true, true));
        menuList.add(new Food("F02", "Mee Goreng", 4.50, true, true));
        menuList.add(new Food("F03", "Roti Canai", 1.50, true, false));
        menuList.add(new Food("F04", "Nasi Goreng", 4.50, true, true));
        menuList.add(new Food("F05", "Bihun Goreng", 4.50, true, true));
        menuList.add(new Food("F06", "Ayam Goreng", 3.00, true, false));
        menuList.add(new Drink("D01", "Teh Tarik", 2.80, true, "Hot"));
        menuList.add(new Drink("D02", "Milo Ais", 3.00, true, "Cold"));
        menuList.add(new Drink("D03", "Air Mineral", 1.00, true, "Cold"));
        menuList.add(new Drink("D04", "Teh O Ais", 2.50, true, "Cold"));
        menuList.add(new Drink("D05", "Sirap Ais", 2.50, true, "Cold"));
    }

    private int findModuleIndex(String key) {
        for (int i = 0; i < moduleKeys.length; i++) {
            if (moduleKeys[i].equals(key)) {
                return i;
            }
        }
        return -1;

    }

    private void updateStatusBar(String screenName) {
        String userPart;
        if (currentRole == null || currentRole.isEmpty()) {
            userPart = currentUser;
        } else {
            userPart = currentUser + " (" + currentRole + ")";
        }
        statusLabel.setText(userPart + " | Screen: " + screenName);
    }

    private void resetNavColor() {
        for (int i = 0; i < navButtons.length; i++) {
            if (navButtons[i] != null) {
                navButtons[i].setBackground(UIStyle.SIDEBAR_BG);
            }
        }
    }

    private void highlightNav(String activeKey) {
        resetNavColor();

        if ("LOGIN".equals(activeKey) && navButtons[0] != null) {
            navButtons[0].setBackground(UIStyle.ACCENT);
        } else if ("MENU".equals(activeKey) && navButtons[1] != null) {
            navButtons[1].setBackground(UIStyle.ACCENT);
        } else if ("ORDER".equals(activeKey) && navButtons[2] != null) {
            navButtons[2].setBackground(UIStyle.ACCENT);
        } else if ("PAYMENT".equals(activeKey) && navButtons[3] != null) {
            navButtons[3].setBackground(UIStyle.ACCENT);
        } else if ("ORDERS".equals(activeKey) && navButtons[4] != null) {
            navButtons[4].setBackground(UIStyle.ACCENT);
        }
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem homeItem = new JMenuItem("Login / Home");
        homeItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, KeyEvent.CTRL_DOWN_MASK));
        homeItem.addActionListener(new NavigationListener("LOGIN"));

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(new ExitListener());

        fileMenu.add(homeItem);
        fileMenu.add(exitItem);

        JMenu navMenu = new JMenu("Modules");
        String[][] items = {
            {"Food Menu", "MENU"},
            {"Ordering", "ORDER"},
            {"Payment & Receipt", "PAYMENT"},
            {"Order Management", "ORDERS"}
        };

        for (int i = 0; i < items.length; i++) {
            JMenuItem mi = new JMenuItem(items[i][0]);
            mi.addActionListener(new NavigationListener(items[i][1]));
            navMenu.add(mi);

        }

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About CPOS");
        aboutItem.addActionListener(new AboutListener());
        helpMenu.add(aboutItem);

        bar.add(fileMenu);
        bar.add(navMenu);
        bar.add(helpMenu);
        return bar;
    }

    private JPanel buildSideBar() {
        JPanel sidebar = new JPanel(new GridLayout(MODULE_COUNT, 1, 0, 8));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        sidebar.setBorder(UIStyle.panelPadding());

        String[] labels = {
            "Login / Welcome",
            "Food Menu",
            "Ordering",
            "Payment & Receipt",
            "Order Management"
        };

        for (int i = 0; i < MODULE_COUNT; i++) {
            JButton btn = new JButton(labels[i]);
            btn.setForeground(Color.WHITE);
            btn.setBackground(UIStyle.SIDEBAR_BG);
            btn.setFont(UIStyle.BODY_FONT);
            btn.setFocusPainted(false);
            btn.addActionListener(new NavigationListener(moduleKeys[i]));
            navButtons[i] = btn;
            sidebar.add(btn);
        }
        return sidebar;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xDD, 0xD6, 0xEE)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        statusLabel.setFont(UIStyle.SUBTITLE_FONT);
        statusLabel.setForeground(UIStyle.TEXT_DARK);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private JPanel placeholderPanel(String label) {
        JPanel p = new JPanel(new GridLayout());
        p.setBackground(UIStyle.BG_MAIN);
        p.setBorder(BorderFactory.createTitledBorder("Module Placeholder"));
        JLabel lbl = new JLabel(label + " - waiting for JPanel integration");
        lbl.setFont(UIStyle.BODY_FONT);
        lbl.setForeground(UIStyle.TEXT_DARK);
        p.add(lbl);
        return p;
    }

    // private inner class for switching module cards
    private class NavigationListener implements ActionListener {

        private final String targetCard;

        public NavigationListener(String targetCard) {
            this.targetCard = targetCard;
        }

        public void actionPerformed(ActionEvent e) {
            showCard(targetCard);
        }
    }

    // private inner class for closing appplication window
    private class ExitListener implements ActionListener {

        public void actionPerformed(ActionEvent e) {
            dispose();
        }
    }

    // private inner class showing the project info dialog
    private class AboutListener implements ActionListener {

        public void actionPerformed(ActionEvent e) {
            JOptionPane.showMessageDialog(
                    MainApp.this,
                    "CPOS - Java Swing Mini Project");
        }
    }

    // entry point for the app
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    new MainApp().setVisible(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Failed to start UI: " + ex.getMessage());
                }
            }
        });
    }
}
