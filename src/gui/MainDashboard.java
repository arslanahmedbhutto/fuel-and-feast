package gui;

import logic.FuelStation;
import logic.TuckShop;
import logic.Restaurant;
import javax.swing.*;
import java.awt.*;

/**
 * ============================================================
 *  MainDashboard.java
 *  Package : gui
 *  Step    : 8A — STATUS: ✅ COMPLETE
 * ============================================================
 *  Main JFrame. Owns one instance of each logic class.
 *  Uses CardLayout to switch between panels.
 * ============================================================
 */
public class MainDashboard extends JFrame {

    // ── Fields ───────────────────────────────────────────────
    private CardLayout  cardLayout;
    private JPanel      mainPanel;
    private FuelStation fuelStation;
    private TuckShop    tuckShop;
    private Restaurant  restaurant;
    private String      customerName = "Guest"; // set when customer logs in

    // ── Constructor ──────────────────────────────────────────
    public MainDashboard() {
        fuelStation = new FuelStation();
        tuckShop    = new TuckShop();
        restaurant  = new Restaurant();

        setTitle("Fuel & Feast — Service Station");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);

        initPanels();
        add(mainPanel);
        setVisible(true);
    }

    // ── Public Methods ───────────────────────────────────────
    public void showScreen(String name) {
        cardLayout.show(mainPanel, name);
    }

    public String getCustomerName()            { return customerName; }
    public void   setCustomerName(String name) { this.customerName = name; }

    // ── Private Helpers ──────────────────────────────────────
    private void initPanels() {
        // Entry point
        mainPanel.add(new LoginPanel(this),                    "LOGIN");
        // Customer panels
        mainPanel.add(new HomePanel(this),                     "HOME");
        mainPanel.add(new UserFuelPanel(this, fuelStation),    "USER_FUEL");
        mainPanel.add(new UserShopPanel(this, tuckShop),       "USER_SHOP");
        mainPanel.add(new UserRestPanel(this, restaurant),     "USER_RESTAURANT");
        // Admin panels
        mainPanel.add(new AdminHomePanel(this, fuelStation, tuckShop, restaurant), "ADMIN_HOME");
        mainPanel.add(new FuelPanel(this, fuelStation),        "FUEL");
        mainPanel.add(new ShopPanel(this, tuckShop),           "SHOP");
        mainPanel.add(new RestPanel(this, restaurant),         "RESTAURANT");
    }

    // ── Entry Point ──────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainDashboard::new);
    }
}
