package gui;

import util.FileUtil;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class HomePanel extends JPanel {

    // ── Light theme palette ───────────────────────────────────
    private static final Color PAGE_BG    = new Color(248, 250, 252);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color CARD_HOVER = new Color(241, 245, 249);
    private static final Color FUEL_CLR   = new Color(217, 119,   6);
    private static final Color SHOP_CLR   = new Color(  5, 150, 105);
    private static final Color REST_CLR   = new Color(220,  38,  38);
    private static final Color BORDER     = new Color(209, 213, 219);
    private static final Color TEXT       = new Color( 17,  24,  39);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private MainDashboard dashboard;
    private JLabel        welcomeLabel;

    public HomePanel(MainDashboard dashboard) {
        this.dashboard = dashboard;
        buildLayout();
    }

    private void buildLayout() {
        setLayout(new BorderLayout());
        setBackground(PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(24, 50, 20, 50));

        // ── Header: logo LEFT + text RIGHT (compact horizontal row) ──
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Logo on the left
        ImageIcon logoIcon = FileUtil.loadLogo(80, 80);
        if (logoIcon != null) {
            JLabel logoLbl = new JLabel(logoIcon);
            logoLbl.setVerticalAlignment(SwingConstants.CENTER);
            header.add(logoLbl, BorderLayout.WEST);
        }

        // Text stack on the right (or center if no logo)
        JPanel textStack = new JPanel();
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.setOpaque(false);

        String titleText = (logoIcon != null) ? "FUEL & FEAST" : "⛽  FUEL & FEAST";
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(TEXT);

        JLabel sub = new JLabel("Your Complete Service Station");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(TEXT_MUTED);

        welcomeLabel = new JLabel("");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        welcomeLabel.setForeground(new Color(5, 150, 105));

        textStack.add(Box.createVerticalGlue());
        textStack.add(title);
        textStack.add(Box.createVerticalStrut(4));
        textStack.add(sub);
        textStack.add(Box.createVerticalStrut(4));
        textStack.add(welcomeLabel);
        textStack.add(Box.createVerticalGlue());

        header.add(textStack, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ── Cards ─────────────────────────────────────────────
        JPanel row = new JPanel(new GridLayout(1, 3, 24, 0));
        row.setOpaque(false);
        row.add(makeCard("⛽", "FUEL STATION", "Buy fuel quickly",
                         "Petrol · Diesel · Hi-Octane", FUEL_CLR, "USER_FUEL"));
        row.add(makeCard("🛒", "TUCK SHOP", "Browse snacks & drinks",
                         "Fresh items available", SHOP_CLR, "USER_SHOP"));
        row.add(makeCard("🍽", "RESTAURANT", "Order hot food",
                         "Track your orders live", REST_CLR, "USER_RESTAURANT"));
        add(row, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));

        JLabel footerText = new JLabel(
            "Fuel & Feast  •  Java Swing  •  OOP Project", SwingConstants.CENTER);
        footerText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerText.setForeground(new Color(209, 213, 219));

        JButton staffBtn = new JButton("Staff Login");
        staffBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        staffBtn.setBackground(PAGE_BG);
        staffBtn.setForeground(TEXT_MUTED);
        staffBtn.setFocusPainted(false);
        staffBtn.setBorderPainted(false);
        staffBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        staffBtn.addActionListener(e -> dashboard.showScreen("LOGIN"));

        footer.add(footerText, BorderLayout.CENTER);
        footer.add(staffBtn,   BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        // Refresh welcome label every time panel is shown
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                String name = dashboard.getCustomerName();
                welcomeLabel.setText("Welcome, " + name + "!  How can we help you today?");
            }
        });
    }

    private JPanel makeCard(String icon, String label, String line1, String line2,
                            Color accent, String screen) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 2, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLbl = new JLabel(label);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLbl.setForeground(accent);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel d1 = new JLabel(line1);
        d1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        d1.setForeground(TEXT_MUTED);
        d1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel d2 = new JLabel(line2);
        d2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        d2.setForeground(TEXT_MUTED);
        d2.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btn = new JButton("Open  →");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(accent);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(140, 38));
        btn.addActionListener(e -> dashboard.showScreen(screen));

        card.add(iconLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(d1); card.add(d2);
        card.add(Box.createVerticalStrut(20));
        card.add(btn);

        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { card.setBackground(CARD_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { card.setBackground(CARD_BG); }
            @Override public void mouseClicked(MouseEvent e) { dashboard.showScreen(screen); }
        });
        return card;
    }
}
