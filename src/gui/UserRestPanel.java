package gui;

import logic.Restaurant;
import model.MenuItem;
import model.Order;
import util.FileUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class UserRestPanel extends JPanel {

    // ── Light theme palette ───────────────────────────────────
    private static final Color ACCENT     = new Color(220,  38,  38);  // red-600
    private static final Color PAGE_BG    = new Color(248, 250, 252);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color INPUT_BG   = new Color(249, 250, 251);
    private static final Color BORDER     = new Color(209, 213, 219);
    private static final Color TEXT       = new Color( 17,  24,  39);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color GREEN      = new Color( 74, 222, 128);

    private MainDashboard dashboard;
    private Restaurant    rest;

    private List<MenuItem>           displayedMenu;
    private JList<String>            menuList;
    private JTable                   cartTable;
    private DefaultTableModel        cartModel;
    private JLabel                   cartTotalLabel;
    private JTextField               qtyField;
    private DefaultListModel<String> myOrderModel;
    private JList<String>            myOrderList;
    private JTextArea                receiptArea;

    private final LinkedHashMap<String, Integer> cartItems = new LinkedHashMap<>();
    private final LinkedHashMap<Integer, Integer> countdown = new LinkedHashMap<>();
    private final LinkedHashMap<Integer, String>  summaries = new LinkedHashMap<>();
    private final List<Integer>                   delivered = new ArrayList<>();

    private javax.swing.Timer tickTimer;

    public UserRestPanel(MainDashboard dashboard, Restaurant rest) {
        this.dashboard = dashboard;
        this.rest      = rest;
        buildLayout();
        tickTimer = new javax.swing.Timer(1000, e -> tick());
        tickTimer.start();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 0));
        setBackground(PAGE_BG);
        add(makeHeader(), BorderLayout.NORTH);

        // ── LEFT: menu browser + add-to-cart bar ─────────────
        displayedMenu = new ArrayList<>();
        DefaultListModel<String> menuModel = new DefaultListModel<>();
        for (MenuItem m : rest.getMenu()) {
            if (m.isAvailable()) {
                displayedMenu.add(m);
                menuModel.addElement(String.format("%-24s  PKR %.0f   [%s]",
                    m.getName(), m.getPrice(), m.getCategory()));
            }
        }
        menuList = new JList<>(menuModel);
        styleList(menuList, ACCENT);
        JScrollPane menuScroll = new JScrollPane(menuList);
        menuScroll.getViewport().setBackground(CARD_BG);
        menuScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        // BorderLayout so Qty + button are always visible — never wraps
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

        JPanel leftPanel = new JPanel(new BorderLayout(0, 0));
        leftPanel.setBackground(CARD_BG);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 0, 8));
        JLabel menuTitle = new JLabel("🍽  Menu");
        menuTitle.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        menuTitle.setForeground(ACCENT);
        menuTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        leftPanel.add(menuTitle, BorderLayout.NORTH);
        leftPanel.add(menuScroll, BorderLayout.CENTER);
        leftPanel.add(addBar, BorderLayout.SOUTH);

        // ── RIGHT-TOP: cart ───────────────────────────────────
        cartModel = new DefaultTableModel(new String[]{"Dish", "Qty", "Subtotal (PKR)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        styleTable(cartTable);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.getViewport().setBackground(CARD_BG);
        cartScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        cartTotalLabel = new JLabel("Cart is empty");
        cartTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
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
        JButton placeBtn = solidButton("Place Order", new Color(22, 163, 74), Color.WHITE);
        placeBtn.setPreferredSize(new Dimension(140, 30));
        placeBtn.addActionListener(e -> onPlaceOrder());
        cartBtns.add(removeBtn); cartBtns.add(placeBtn);
        cartActionBar.add(cartBtns, BorderLayout.EAST);

        JPanel cartPanel = new JPanel(new BorderLayout(0, 0));
        cartPanel.setBackground(CARD_BG);
        cartPanel.setBorder(BorderFactory.createEmptyBorder(14, 8, 0, 14));
        JLabel cartTitle = new JLabel("🛒  Your Cart");
        cartTitle.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        cartTitle.setForeground(ACCENT);
        cartTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        cartPanel.add(cartTitle, BorderLayout.NORTH);
        cartPanel.add(cartScroll, BorderLayout.CENTER);
        cartPanel.add(cartActionBar, BorderLayout.SOUTH);

        // ── RIGHT-BOTTOM: my orders ───────────────────────────
        myOrderModel = new DefaultListModel<>();
        myOrderList  = new JList<>(myOrderModel);
        styleList(myOrderList, new Color(79, 70, 229));
        JScrollPane orderScroll = new JScrollPane(myOrderList);
        orderScroll.getViewport().setBackground(CARD_BG);
        orderScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel ordersPanel = new JPanel(new BorderLayout(0, 0));
        ordersPanel.setBackground(CARD_BG);
        ordersPanel.setBorder(BorderFactory.createEmptyBorder(10, 8, 0, 14));
        JLabel ordersTitle = new JLabel("My Orders");
        ordersTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        ordersTitle.setForeground(ACCENT);
        ordersTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        ordersPanel.add(ordersTitle, BorderLayout.NORTH);
        ordersPanel.add(orderScroll, BorderLayout.CENTER);

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, cartPanel, ordersPanel);
        rightSplit.setDividerLocation(260);
        rightSplit.setDividerSize(1);
        rightSplit.setBorder(null);
        rightSplit.setBackground(new Color(229, 231, 235));

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightSplit);
        mainSplit.setResizeWeight(0.42);
        mainSplit.setDividerLocation(0.42);
        mainSplit.setDividerSize(1);
        mainSplit.setBorder(null);
        mainSplit.setBackground(new Color(229, 231, 235));
        add(mainSplit, BorderLayout.CENTER);

        // ── SOUTH: receipt ────────────────────────────────────
        receiptArea = new JTextArea(4, 0);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setBackground(new Color(17, 24, 39));
        receiptArea.setForeground(GREEN);
        receiptArea.setEditable(false);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        receiptArea.setText("Your order confirmation will appear here.");

        JPanel receiptWrap = new JPanel(new BorderLayout());
        receiptWrap.setBackground(new Color(241, 245, 249));
        receiptWrap.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));

        JLabel rLbl = new JLabel("  Order Confirmation");
        rLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rLbl.setForeground(TEXT_MUTED);
        rLbl.setBorder(BorderFactory.createEmptyBorder(5, 10, 2, 0));

        JButton saveBtn = ghostButton("Save Bill");
        saveBtn.addActionListener(e -> onSaveBill());

        receiptWrap.add(rLbl, BorderLayout.NORTH);
        receiptWrap.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        receiptWrap.add(saveBtn, BorderLayout.SOUTH);
        receiptWrap.setPreferredSize(new Dimension(0, 130));
        add(receiptWrap, BorderLayout.SOUTH);
    }

    private void onAddToCart() {
        int row = menuList.getSelectedIndex();
        if (row < 0) { showAlert("Select a dish from the menu first."); return; }
        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
            if (qty <= 0) { showAlert("Quantity must be greater than 0."); return; }
        } catch (NumberFormatException ex) { showAlert("Please enter a valid quantity."); return; }
        String name    = displayedMenu.get(row).getName();
        int    current = cartItems.getOrDefault(name, 0);
        cartItems.put(name, current + qty);
        refreshCartTable();
        qtyField.setText("");
    }

    private void onRemoveFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) { showAlert("Select a dish in the cart to remove."); return; }
        cartItems.remove((String) cartModel.getValueAt(row, 0));
        refreshCartTable();
    }

    private void onPlaceOrder() {
        if (cartItems.isEmpty()) { showAlert("Your cart is empty."); return; }
        String customer = dashboard.getCustomerName();
        StringBuilder confirmText = new StringBuilder();
        confirmText.append("========================================\n");
        confirmText.append("        ORDERS PLACED — PREPARING       \n");
        confirmText.append("========================================\n");
        confirmText.append(String.format("  Customer   : %s%n", customer));
        confirmText.append("----------------------------------------\n");

        for (Map.Entry<String, Integer> entry : new LinkedHashMap<>(cartItems).entrySet()) {
            String name = entry.getKey();
            int    qty  = entry.getValue();
            try {
                rest.placeOrder(name, qty, customer);
                List<Order> active   = rest.getActiveOrders();
                Order       newOrder = active.get(active.size() - 1);
                int         id       = newOrder.getOrderId();
                String summary = String.format("#%d  %s x%d  PKR %.2f",
                    id, name, qty, newOrder.getTotal());
                summaries.put(id, summary);
                countdown.put(id, 30);
                confirmText.append(String.format("  %s%n", summary));
            } catch (IllegalArgumentException ex) {
                confirmText.append("  ✗ " + name + " — not available\n");
            }
        }
        confirmText.append("========================================\n");
        confirmText.append("  Status : ⏱ PENDING (ready in 30s)\n");
        confirmText.append("  Your food is being prepared!\n");
        confirmText.append("========================================\n");

        cartItems.clear();
        refreshCartTable();
        refreshMyOrders();
        receiptArea.setText(confirmText.toString());
    }

    private void tick() {
        if (countdown.isEmpty()) return;
        List<Integer> toDeliver = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : countdown.entrySet()) {
            int secs = entry.getValue() - 1;
            if (secs <= 0) toDeliver.add(entry.getKey());
            else entry.setValue(secs);
        }
        for (int id : toDeliver) {
            countdown.remove(id);
            rest.completeOrder(id);
            delivered.add(id);
            receiptArea.setText(
                "========================================\n" +
                "       ORDER DELIVERED!  ✓              \n" +
                "========================================\n" +
                "  " + summaries.get(id) + "\n" +
                "  Status : ✓ DELIVERED\n" +
                "========================================\n" +
                "  Your order is ready. Enjoy your meal!\n" +
                "========================================\n");
        }
        refreshMyOrders();
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        double total = 0;
        for (Map.Entry<String, Integer> entry : cartItems.entrySet()) {
            MenuItem item = rest.findMenuItem(entry.getKey());
            if (item != null) {
                double sub = item.getPrice() * entry.getValue();
                total += sub;
                cartModel.addRow(new Object[]{entry.getKey(), entry.getValue(), String.format("%.2f", sub)});
            }
        }
        cartTotalLabel.setText(cartItems.isEmpty() ? "Cart is empty"
            : String.format("Cart Total: PKR %.2f", total));
    }

    private void refreshMyOrders() {
        myOrderModel.clear();
        for (Map.Entry<Integer, Integer> entry : countdown.entrySet())
            myOrderModel.addElement(String.format("⏱ %2ds  |  %s  |  PENDING",
                entry.getValue(), summaries.get(entry.getKey())));
        for (int id : delivered)
            myOrderModel.addElement(String.format("✓       |  %s  |  DELIVERED", summaries.get(id)));
    }

    private void onSaveBill() {
        String text = receiptArea.getText().trim();
        if (text.equals("Your order confirmation will appear here.")) {
            showAlert("Please place an order first."); return;
        }
        try {
            String path = FileUtil.saveReceipt(dashboard.getCustomerName(), text);
            JOptionPane.showMessageDialog(this, "Bill saved!\n\n" + path, "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { showAlert("Could not save bill:\n" + ex.getMessage()); }
    }

    private void showAlert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Restaurant", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout(12, 0));
        h.setBackground(ACCENT);
        h.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JButton back = new JButton("← Home");
        back.setFont(new Font("Segoe UI", Font.BOLD, 12));
        back.setBackground(new Color(185, 28, 28));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false); back.setBorderPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> dashboard.showScreen("HOME"));
        JLabel title = new JLabel("🍽  Restaurant");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        h.add(back, BorderLayout.WEST);
        h.add(title, BorderLayout.CENTER);
        return h;
    }

    private void styleList(JList<String> list, Color selBg) {
        list.setFont(new Font("Monospaced", Font.PLAIN, 13));
        list.setBackground(CARD_BG);
        list.setForeground(TEXT);
        list.setSelectionBackground(selBg);
        list.setSelectionForeground(Color.WHITE);
        list.setFixedCellHeight(30);
        list.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setBackground(CARD_BG);
        t.setForeground(TEXT);
        t.setGridColor(new Color(229, 231, 235));
        t.setRowHeight(28);
        t.setSelectionBackground(ACCENT);
        t.setSelectionForeground(Color.WHITE);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBackground(new Color(255, 241, 242));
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
