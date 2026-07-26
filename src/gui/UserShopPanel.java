package gui;

import logic.TuckShop;
import model.ShopItem;
import util.FileUtil;
import exception.InsufficientStockException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class UserShopPanel extends JPanel {

    // ── Light theme palette ───────────────────────────────────
    private static final Color ACCENT     = new Color(  5, 150, 105);  // emerald-600
    private static final Color PAGE_BG    = new Color(248, 250, 252);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color INPUT_BG   = new Color(249, 250, 251);
    private static final Color BORDER     = new Color(209, 213, 219);
    private static final Color TEXT       = new Color( 17,  24,  39);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private MainDashboard     dashboard;
    private TuckShop          shop;
    private JTable            browseTable;
    private DefaultTableModel browseModel;
    private JTextField        qtyField;
    private JTable            cartTable;
    private DefaultTableModel cartModel;
    private JLabel            cartTotalLabel;
    private JTextArea         receiptArea;

    private final LinkedHashMap<String, Integer> cartItems = new LinkedHashMap<>();

    public UserShopPanel(MainDashboard dashboard, TuckShop shop) {
        this.dashboard = dashboard;
        this.shop      = shop;
        buildLayout();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 0));
        setBackground(PAGE_BG);
        add(makeHeader(), BorderLayout.NORTH);

        // ── LEFT: browse items ────────────────────────────────
        browseModel = new DefaultTableModel(new String[]{"Item", "Category", "Price (PKR)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        browseTable = new JTable(browseModel);
        styleTable(browseTable);
        JScrollPane browseScroll = new JScrollPane(browseTable);
        browseScroll.getViewport().setBackground(CARD_BG);
        browseScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        // Use BorderLayout so Qty label+field always show — never wraps
        JPanel addBar = new JPanel(new BorderLayout(8, 0));
        addBar.setBackground(new Color(241, 245, 249));
        addBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JLabel qtyLbl = new JLabel("Qty:");
        qtyLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        qtyLbl.setForeground(TEXT_MUTED);

        qtyField = new JTextField(5);
        styleField(qtyField);
        qtyField.setPreferredSize(new Dimension(80, 34));

        JPanel qtySection = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        qtySection.setOpaque(false);
        qtySection.add(qtyLbl);
        qtySection.add(qtyField);

        JButton addBtn = solidButton("Add to Cart", ACCENT, Color.WHITE);
        addBtn.addActionListener(e -> onAddToCart());

        addBar.add(qtySection, BorderLayout.WEST);
        addBar.add(addBtn,     BorderLayout.EAST);

        JPanel left = new JPanel(new BorderLayout(0, 0));
        left.setBackground(CARD_BG);
        left.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 8));

        JLabel browseTitle = new JLabel("Available Items");
        browseTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        browseTitle.setForeground(ACCENT);
        browseTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        left.add(browseTitle, BorderLayout.NORTH);
        left.add(browseScroll, BorderLayout.CENTER);
        left.add(addBar, BorderLayout.SOUTH);

        // ── RIGHT: cart ───────────────────────────────────────
        cartModel = new DefaultTableModel(new String[]{"Item", "Qty", "Subtotal (PKR)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        styleTable(cartTable);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.getViewport().setBackground(CARD_BG);
        cartScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        cartTotalLabel = new JLabel("Cart is empty");
        cartTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cartTotalLabel.setForeground(ACCENT);

        JPanel cartActionBar = new JPanel(new BorderLayout(10, 0));
        cartActionBar.setBackground(new Color(241, 245, 249));
        cartActionBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        cartActionBar.add(cartTotalLabel, BorderLayout.WEST);

        JPanel cartBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        cartBtns.setOpaque(false);
        JButton removeBtn = solidButton("Remove", new Color(220, 38, 38), Color.WHITE);
        removeBtn.setPreferredSize(new Dimension(110, 30));
        removeBtn.addActionListener(e -> onRemoveFromCart());
        JButton checkoutBtn = solidButton("Checkout", new Color(22, 163, 74), Color.WHITE);
        checkoutBtn.setPreferredSize(new Dimension(130, 30));
        checkoutBtn.addActionListener(e -> onCheckout());
        cartBtns.add(removeBtn); cartBtns.add(checkoutBtn);
        cartActionBar.add(cartBtns, BorderLayout.EAST);

        JPanel right = new JPanel(new BorderLayout(0, 0));
        right.setBackground(CARD_BG);
        right.setBorder(BorderFactory.createEmptyBorder(16, 8, 0, 16));

        JLabel cartTitle = new JLabel("Your Cart");
        cartTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cartTitle.setForeground(ACCENT);
        cartTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        right.add(cartTitle, BorderLayout.NORTH);
        right.add(cartScroll, BorderLayout.CENTER);
        right.add(cartActionBar, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.5);   // left and right grow equally on resize
        split.setDividerLocation(0.50);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(new Color(229, 231, 235));
        add(split, BorderLayout.CENTER);

        // ── SOUTH: receipt ────────────────────────────────────
        receiptArea = new JTextArea(5, 0);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setBackground(new Color(17, 24, 39));
        receiptArea.setForeground(new Color(74, 222, 128));
        receiptArea.setEditable(false);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        receiptArea.setText("Your receipt will appear here after checkout.");

        JPanel receiptWrap = new JPanel(new BorderLayout());
        receiptWrap.setBackground(new Color(241, 245, 249));
        receiptWrap.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));

        JLabel rLbl = new JLabel("  Receipt");
        rLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rLbl.setForeground(TEXT_MUTED);
        rLbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 2, 0));

        JButton saveBtn = ghostButton("Save Bill");
        saveBtn.addActionListener(e -> onSaveBill());

        receiptWrap.add(rLbl, BorderLayout.NORTH);
        receiptWrap.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        receiptWrap.add(saveBtn, BorderLayout.SOUTH);
        receiptWrap.setPreferredSize(new Dimension(0, 150));
        add(receiptWrap, BorderLayout.SOUTH);

        refreshBrowseTable();
    }

    private void onAddToCart() {
        int row = browseTable.getSelectedRow();
        if (row < 0) { showAlert("Select an item from the list first."); return; }
        String name = (String) browseModel.getValueAt(row, 0);
        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
            if (qty <= 0) { showAlert("Quantity must be greater than 0."); return; }
        } catch (NumberFormatException ex) { showAlert("Please enter a valid quantity."); return; }
        ShopItem item   = shop.findItem(name);
        int cartQty     = cartItems.getOrDefault(name, 0);
        int totalWanted = cartQty + qty;
        if (item != null && totalWanted > item.getStockQty()) {
            showAlert("Only " + item.getStockQty() + " in stock. You already have " + cartQty + " in cart.");
            return;
        }
        cartItems.put(name, totalWanted);
        refreshCartTable();
        qtyField.setText("");
    }

    private void onRemoveFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) { showAlert("Select a cart item to remove."); return; }
        cartItems.remove((String) cartModel.getValueAt(row, 0));
        refreshCartTable();
    }

    private void onCheckout() {
        if (cartItems.isEmpty()) { showAlert("Your cart is empty."); return; }
        String customer = dashboard.getCustomerName();
        StringBuilder receipt = new StringBuilder();
        receipt.append("========================================\n");
        receipt.append("          TUCK SHOP RECEIPT             \n");
        receipt.append("========================================\n");
        receipt.append(String.format("  Customer   : %s%n", customer));
        receipt.append("----------------------------------------\n");
        double grandTotal = 0;
        boolean anySold   = false;
        for (Map.Entry<String, Integer> entry : new LinkedHashMap<>(cartItems).entrySet()) {
            String name = entry.getKey();
            int    qty  = entry.getValue();
            try {
                double cost = shop.sellItem(name, qty, customer);
                receipt.append(String.format("  %-20s x%-3d  PKR %.2f%n", name, qty, cost));
                grandTotal += cost;
                cartItems.remove(name);
                anySold = true;
            } catch (InsufficientStockException ex) {
                showAlert(name + " is out of stock. Removed from cart.");
                cartItems.remove(name);
            }
        }
        if (anySold) {
            receipt.append("----------------------------------------\n");
            receipt.append(String.format("  Total       : PKR %.2f%n", grandTotal));
            receipt.append("========================================\n");
            receipt.append("  Thank you for shopping with us!\n");
            receipt.append("========================================\n");
            receiptArea.setText(receipt.toString());
        }
        refreshCartTable();
        refreshBrowseTable();
    }

    private void onSaveBill() {
        String text = receiptArea.getText().trim();
        if (text.equals("Your receipt will appear here after checkout.")) {
            showAlert("Please complete a checkout first."); return;
        }
        try {
            String path = FileUtil.saveReceipt(dashboard.getCustomerName(), text);
            JOptionPane.showMessageDialog(this, "Bill saved!\n\n" + path, "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { showAlert("Could not save bill:\n" + ex.getMessage()); }
    }

    private void refreshBrowseTable() {
        browseModel.setRowCount(0);
        for (ShopItem item : shop.getInventory()) {
            if (item.getStockQty() > 0)
                browseModel.addRow(new Object[]{item.getItemName(), item.getCategory(),
                    String.format("%.2f", item.getPrice())});
        }
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        double total = 0;
        for (Map.Entry<String, Integer> entry : cartItems.entrySet()) {
            ShopItem item = shop.findItem(entry.getKey());
            if (item != null) {
                double sub = item.getPrice() * entry.getValue();
                total += sub;
                cartModel.addRow(new Object[]{entry.getKey(), entry.getValue(), String.format("%.2f", sub)});
            }
        }
        cartTotalLabel.setText(cartItems.isEmpty() ? "Cart is empty"
            : String.format("Cart Total: PKR %.2f", total));
    }

    private void showAlert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Tuck Shop", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout(12, 0));
        h.setBackground(ACCENT);
        h.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JButton back = new JButton("← Home");
        back.setFont(new Font("Segoe UI", Font.BOLD, 12));
        back.setBackground(new Color(4, 120, 84));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false); back.setBorderPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> dashboard.showScreen("HOME"));
        JLabel title = new JLabel("🛒  Tuck Shop");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        h.add(back, BorderLayout.WEST);
        h.add(title, BorderLayout.CENTER);
        return h;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setBackground(CARD_BG);
        t.setForeground(TEXT);
        t.setGridColor(new Color(229, 231, 235));
        t.setRowHeight(30);
        t.setSelectionBackground(ACCENT);
        t.setSelectionForeground(Color.WHITE);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(240, 253, 244));
        t.getTableHeader().setForeground(ACCENT);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(INPUT_BG);
        f.setForeground(TEXT);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private JButton solidButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
}
