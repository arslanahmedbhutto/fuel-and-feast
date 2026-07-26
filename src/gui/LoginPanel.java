package gui;

import util.FileUtil;
import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    // ── Light theme palette ───────────────────────────────────
    private static final Color PAGE_BG   = new Color(248, 250, 252);
    private static final Color CARD_BG   = Color.WHITE;
    private static final Color ACCENT    = new Color(217, 119,   6);  // amber-600
    private static final Color ADMIN_CLR = new Color( 79,  70, 229);  // indigo-600
    private static final Color BORDER    = new Color(209, 213, 219);
    private static final Color TEXT      = new Color( 17,  24,  39);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final String ADMIN_PASSWORD = "admin123";

    private MainDashboard dashboard;

    public LoginPanel(MainDashboard dashboard) {
        this.dashboard = dashboard;
        buildLayout();
    }

    private void buildLayout() {
        setLayout(new GridBagLayout());
        setBackground(PAGE_BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(50, 70, 50, 70)));

        // Logo — bigger for better visibility
        JLabel icon;
        ImageIcon logoIcon = FileUtil.loadLogo(130, 130);
        if (logoIcon != null) {
            icon = new JLabel(logoIcon, SwingConstants.CENTER);
        } else {
            icon = new JLabel("⛽", SwingConstants.CENTER);
            icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        }
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("FUEL & FEAST");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Your Complete Service Station");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton customerBtn = makeBtn("  Continue as Customer", ACCENT, Color.WHITE);
        customerBtn.addActionListener(e -> onCustomerLogin());

        JButton adminBtn = makeBtn("  Admin Login", ADMIN_CLR, Color.WHITE);
        adminBtn.addActionListener(e -> onAdminLogin());

        card.add(icon);
        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(sub);
        card.add(Box.createVerticalStrut(44));
        card.add(customerBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(adminBtn);

        add(card);
    }

    private void onCustomerLogin() {
        String name = JOptionPane.showInputDialog(
                this, "Please enter your name:", "Welcome!", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) name = "Guest";
        dashboard.setCustomerName(name.trim());
        dashboard.showScreen("HOME");
    }

    private void onAdminLogin() {
        JPasswordField pwd = new JPasswordField(20);
        int result = JOptionPane.showConfirmDialog(this,
            new Object[]{"Enter admin password:", pwd},
            "Admin Login", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String entered = new String(pwd.getPassword());
            if (entered.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please enter the admin password.", "Admin Login", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (ADMIN_PASSWORD.equals(entered)) {
                dashboard.showScreen("ADMIN_HOME");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Incorrect password.", "Admin Login", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JButton makeBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(290, 48));
        b.setPreferredSize(new Dimension(290, 48));
        return b;
    }
}
