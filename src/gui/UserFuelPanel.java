package gui;

import logic.FuelStation;
import model.FuelItem;
import util.FileUtil;
import exception.InsufficientStockException;
import javax.swing.*;
import java.awt.*;

public class UserFuelPanel extends JPanel {

    // ── Light theme palette ───────────────────────────────────
    private static final Color ACCENT     = new Color(217, 119,   6);  // amber-600
    private static final Color PAGE_BG    = new Color(248, 250, 252);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color INPUT_BG   = new Color(249, 250, 251);
    private static final Color BORDER     = new Color(209, 213, 219);
    private static final Color TEXT       = new Color( 17,  24,  39);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private MainDashboard     dashboard;
    private FuelStation       station;
    private JComboBox<String> fuelCombo;
    private JTextField        qtyField;
    private JLabel            selectedPriceLabel;
    private JTextArea         receiptArea;

    public UserFuelPanel(MainDashboard dashboard, FuelStation station) {
        this.dashboard = dashboard;
        this.station   = station;
        buildLayout();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 0));
        setBackground(PAGE_BG);
        add(makeHeader(), BorderLayout.NORTH);

        // ── LEFT: form ────────────────────────────────────────
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(PAGE_BG);
        form.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 16));

        form.add(fieldLabel("Select Fuel Type"));
        fuelCombo = new JComboBox<>(new String[]{"Petrol", "Diesel", "Hi-Octane"});
        styleCombo(fuelCombo);
        fuelCombo.addActionListener(e -> updateSelectedPrice());
        form.add(fuelCombo);
        form.add(vgap(6));

        selectedPriceLabel = new JLabel();
        selectedPriceLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        selectedPriceLabel.setForeground(ACCENT);
        selectedPriceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(selectedPriceLabel);
        form.add(vgap(16));

        form.add(fieldLabel("Litres to Purchase"));
        qtyField = new JTextField();
        styleField(qtyField);
        form.add(qtyField);
        form.add(vgap(22));

        JButton buyBtn = solidButton("Buy Fuel", ACCENT, Color.WHITE);
        buyBtn.addActionListener(e -> onBuyClicked());
        form.add(buyBtn);
        form.add(Box.createVerticalGlue());

        // ── RIGHT: price board + receipt ──────────────────────
        JPanel rightPanel = new JPanel(new BorderLayout(0, 12));
        rightPanel.setBackground(CARD_BG);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 20));
        rightPanel.add(makePriceBoard(), BorderLayout.NORTH);

        JLabel receiptTitle = new JLabel("Your Receipt");
        receiptTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        receiptTitle.setForeground(TEXT_MUTED);
        receiptTitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 6, 0));

        receiptArea = new JTextArea("Your receipt will appear here after purchase.");
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setBackground(new Color(17, 24, 39));
        receiptArea.setForeground(new Color(74, 222, 128));
        receiptArea.setEditable(false);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JButton saveBtn = ghostButton("Save Bill");
        saveBtn.addActionListener(e -> onSaveBill());

        JPanel receiptCard = new JPanel(new BorderLayout(0, 0));
        receiptCard.setBackground(CARD_BG);
        receiptCard.add(receiptTitle,                 BorderLayout.NORTH);
        receiptCard.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        receiptCard.add(saveBtn,                      BorderLayout.SOUTH);

        rightPanel.add(receiptCard, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, form, rightPanel);
        split.setDividerLocation(330);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(new Color(229, 231, 235));
        add(split, BorderLayout.CENTER);

        updateSelectedPrice();
    }

    private JPanel makePriceBoard() {
        JPanel board = new JPanel();
        board.setLayout(new BoxLayout(board, BoxLayout.Y_AXIS));
        board.setBackground(new Color(255, 251, 235));  // warm amber-50
        board.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT, 1, true),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        JLabel boardTitle = new JLabel("Today's Fuel Prices");
        boardTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boardTitle.setForeground(ACCENT);
        boardTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        board.add(boardTitle);
        board.add(vgap(8));

        for (FuelItem f : station.getFuelItems()) {
            JLabel row = new JLabel(String.format(
                "⛽  %-12s   PKR %.2f / litre", f.getFuelType(), f.getPricePerLitre()));
            row.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            row.setForeground(TEXT);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            board.add(row);
            board.add(vgap(3));
        }
        return board;
    }

    private void updateSelectedPrice() {
        String selected = (String) fuelCombo.getSelectedItem();
        for (FuelItem f : station.getFuelItems()) {
            if (f.getFuelType().equals(selected)) {
                selectedPriceLabel.setText(String.format("PKR %.2f per litre", f.getPricePerLitre()));
                return;
            }
        }
    }

    private void onBuyClicked() {
        try {
            String type     = (String) fuelCombo.getSelectedItem();
            double qty      = Double.parseDouble(qtyField.getText().trim());
            if (qty <= 0) { showAlert("Litres must be greater than 0."); return; }
            String customer = dashboard.getCustomerName();
            double cost     = station.sellFuel(type, qty, customer);
            receiptArea.setText(
                "========================================\n" +
                "         FUEL STATION RECEIPT           \n" +
                "========================================\n" +
                String.format("  Customer   : %s%n",         customer) +
                String.format("  Fuel Type  : %s%n",         type) +
                String.format("  Litres     : %.2f L%n",     qty) +
                String.format("  Rate       : PKR %.2f/L%n", cost / qty) +
                String.format("  Amount     : PKR %.2f%n",   cost) +
                "========================================\n" +
                "  Thank you for fueling with us!\n" +
                "========================================\n");
            qtyField.setText("");
        } catch (NumberFormatException ex) {
            showAlert("Please enter a valid number of litres.");
        } catch (InsufficientStockException ex) {
            showAlert("Insufficient fuel!\nAvailable: " + ex.getAvailableQty() + " L");
        }
    }

    private void onSaveBill() {
        String text = receiptArea.getText().trim();
        if (text.equals("Your receipt will appear here after purchase.")) {
            showAlert("Please make a purchase first — no receipt to save yet.");
            return;
        }
        try {
            String path = FileUtil.saveReceipt(dashboard.getCustomerName(), text);
            JOptionPane.showMessageDialog(this, "Bill saved!\n\n" + path, "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { showAlert("Could not save bill:\n" + ex.getMessage()); }
    }

    private void showAlert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Fuel Station", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout(12, 0));
        h.setBackground(ACCENT);
        h.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JButton back = new JButton("← Home");
        back.setFont(new Font("Segoe UI", Font.BOLD, 12));
        back.setBackground(new Color(180, 96, 0));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false); back.setBorderPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> dashboard.showScreen("HOME"));
        JLabel title = new JLabel("⛽  Fuel Station");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        h.add(back, BorderLayout.WEST);
        h.add(title, BorderLayout.CENTER);
        return h;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(TEXT_MUTED);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBackground(INPUT_BG);
        f.setForeground(TEXT);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleCombo(JComboBox<?> c) {
        c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c.setBackground(INPUT_BG);
        c.setForeground(TEXT);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    private JButton solidButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    private JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(new Color(241, 245, 249));
        b.setForeground(TEXT_MUTED);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private Component vgap(int h) { return Box.createVerticalStrut(h); }
}
