package gui;

import logic.FuelStation;
import logic.TuckShop;
import logic.Restaurant;
import util.FileUtil;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminHomePanel extends JPanel {

    // ── Light theme palette ───────────────────────────────────
    private static final Color PAGE_BG    = new Color(248, 250, 252);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color CARD_HOVER = new Color(241, 245, 249);
    private static final Color FUEL_CLR   = new Color(217, 119,   6);
    private static final Color SHOP_CLR   = new Color(  5, 150, 105);
    private static final Color REST_CLR   = new Color(220,  38,  38);
    private static final Color ADMIN_CLR  = new Color( 79,  70, 229);
    private static final Color BORDER     = new Color(209, 213, 219);
    private static final Color TEXT       = new Color( 17,  24,  39);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private MainDashboard dashboard;
    private FuelStation   fuelStation;
    private TuckShop      tuckShop;
    private Restaurant    restaurant;

    private JLabel fuelStatLabel;
    private JLabel shopStatLabel;
    private JLabel restStatLabel;
    private JLabel totalStatLabel;

    public AdminHomePanel(MainDashboard dashboard,
                          FuelStation fuelStation,
                          TuckShop tuckShop,
                          Restaurant restaurant) {
        this.dashboard   = dashboard;
        this.fuelStation = fuelStation;
        this.tuckShop    = tuckShop;
        this.restaurant  = restaurant;
        buildLayout();

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { refreshStats(); }
        });
    }

    private void buildLayout() {
        setLayout(new BorderLayout());
        setBackground(PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 50, 12, 50));

        // ── Header: logo LEFT + text RIGHT (compact horizontal row) ──
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        ImageIcon logoIcon = FileUtil.loadLogo(80, 80);
        if (logoIcon != null) {
            JLabel logoLbl = new JLabel(logoIcon);
            logoLbl.setVerticalAlignment(SwingConstants.CENTER);
            header.add(logoLbl, BorderLayout.WEST);
        }

        JPanel textStack = new JPanel();
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.setOpaque(false);

        JLabel badge = new JLabel("ADMIN PANEL");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(ADMIN_CLR);

        String titleText = (logoIcon != null) ? "FUEL & FEAST" : "⛽  FUEL & FEAST";
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(TEXT);

        JLabel sub = new JLabel("Staff Management Console");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(TEXT_MUTED);

        textStack.add(Box.createVerticalGlue());
        textStack.add(badge);
        textStack.add(Box.createVerticalStrut(2));
        textStack.add(title);
        textStack.add(Box.createVerticalStrut(4));
        textStack.add(sub);
        textStack.add(Box.createVerticalGlue());

        header.add(textStack, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ── Module cards ──────────────────────────────────────
        JPanel cards = new JPanel(new GridLayout(1, 3, 20, 0));
        cards.setOpaque(false);
        cards.add(makeCard("⛽", "FUEL STATION", "Refill tanks",          "Monitor fuel levels",       FUEL_CLR, "FUEL"));
        cards.add(makeCard("🛒", "TUCK SHOP",    "Restock inventory",     "View sales history",        SHOP_CLR, "SHOP"));
        cards.add(makeCard("🍽", "RESTAURANT",   "View restaurant sales", "Orders auto-delivered",     REST_CLR, "RESTAURANT"));
        add(cards, BorderLayout.CENTER);

        // ── South: stats + logout ─────────────────────────────
        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        south.add(makeSummaryPanel(), BorderLayout.CENTER);
        south.add(makeLogoutRow(),    BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
    }

    private JPanel makeSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)));

        JLabel summaryTitle = new JLabel("Sales Summary");
        summaryTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        summaryTitle.setForeground(ADMIN_CLR);
        panel.add(summaryTitle, BorderLayout.NORTH);

        JPanel rows = new JPanel(new GridLayout(4, 1, 0, 4));
        rows.setBackground(CARD_BG);
        rows.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        fuelStatLabel  = statLabel(FUEL_CLR);
        shopStatLabel  = statLabel(SHOP_CLR);
        restStatLabel  = statLabel(REST_CLR);
        totalStatLabel = statLabel(ADMIN_CLR);

        rows.add(fuelStatLabel);
        rows.add(shopStatLabel);
        rows.add(restStatLabel);
        rows.add(totalStatLabel);

        panel.add(rows, BorderLayout.CENTER);
        refreshStats();
        return panel;
    }

    private void refreshStats() {
        int    fuelTx  = fuelStation.getTransactionLog().size();
        int    shopTx  = tuckShop.getTransactionLog().size();
        int    restTx  = restaurant.getTransactionLog().size();
        double fuelRev = fuelStation.getTotalRevenue();
        double shopRev = tuckShop.getTotalRevenue();
        double restRev = restaurant.getTotalRevenue();
        double total   = fuelRev + shopRev + restRev;

        fuelStatLabel.setText(String.format(
            "  Fuel Station    %3d transactions    PKR %,.2f", fuelTx, fuelRev));
        shopStatLabel.setText(String.format(
            "  Tuck Shop       %3d transactions    PKR %,.2f", shopTx, shopRev));
        restStatLabel.setText(String.format(
            "  Restaurant      %3d orders          PKR %,.2f", restTx, restRev));
        totalStatLabel.setText(String.format(
            "  TOTAL REVENUE                       PKR %,.2f", total));
    }

    private JLabel statLabel(Color clr) {
        JLabel l = new JLabel();
        l.setFont(new Font("Monospaced", Font.PLAIN, 12));
        l.setForeground(clr);
        return l;
    }

    private JPanel makeLogoutRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JButton logout = new JButton("← Logout");
        logout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logout.setBackground(new Color(241, 245, 249));
        logout.setForeground(TEXT_MUTED);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createLineBorder(BORDER));
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> dashboard.showScreen("LOGIN"));

        row.add(logout, BorderLayout.WEST);
        return row;
    }

    private JPanel makeCard(String icon, String label, String line1, String line2,
                            Color accent, String screen) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 2, true),
            BorderFactory.createEmptyBorder(24, 22, 24, 22)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLbl = new JLabel(label);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLbl.setForeground(accent);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btn = new JButton("Manage  →");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(accent);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(130, 34));
        btn.addActionListener(e -> dashboard.showScreen(screen));

        JLabel d1lbl = new JLabel(line1);
        d1lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        d1lbl.setForeground(TEXT_MUTED);
        d1lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel d2lbl = new JLabel(line2);
        d2lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        d2lbl.setForeground(TEXT_MUTED);
        d2lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.removeAll();
        card.add(iconLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(d1lbl);
        card.add(d2lbl);
        card.add(Box.createVerticalStrut(16));
        card.add(btn);

        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { card.setBackground(CARD_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { card.setBackground(CARD_BG); }
            @Override public void mouseClicked(MouseEvent e) { dashboard.showScreen(screen); }
        });
        return card;
    }
}
