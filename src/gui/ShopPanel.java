package gui;

import logic.TuckShop;
import model.ShopItem;
import util.Transaction;
import util.FileUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ShopPanel extends JPanel {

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
    private JTable            inventoryTable;
    private DefaultTableModel inventoryModel;
    private DefaultTableModel salesModel;
    private JLabel            revenueLabel;

    public ShopPanel(MainDashboard dashboard, TuckShop shop) {
        this.dashboard = dashboard;
        this.shop      = shop;
        buildLayout();
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentShown(java.awt.event.ComponentEvent e) {
                refreshInventory(); refreshSales();
            }
        });
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 0));
        setBackground(PAGE_BG);
        add(makeHeader(), BorderLayout.NORTH);

        // ── LEFT: inventory + restock ─────────────────────────
        inventoryModel = new DefaultTableModel(
                new String[]{"Item", "Category", "Price (PKR)", "Stock"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        inventoryTable = new JTable(inventoryModel);
        styleTable(inventoryTable);
        JScrollPane inventoryScroll = new JScrollPane(inventoryTable);
        inventoryScroll.getViewport().setBackground(CARD_BG);
        inventoryScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        actionBar.setBackground(new Color(241, 245, 249));
        actionBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));

        JButton restockBtn = solidButton("Restock Selected Item", new Color(79, 70, 229), Color.WHITE);
        restockBtn.setPreferredSize(new Dimension(220, 34));
        restockBtn.addActionListener(e -> onRestockClicked());
        actionBar.add(restockBtn);

        JPanel left = new JPanel(new BorderLayout(0, 0));
        left.setBackground(CARD_BG);
        left.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 8));
        JLabel invTitle = new JLabel("Inventory");
        invTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        invTitle.setForeground(ACCENT);
        invTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        left.add(invTitle, BorderLayout.NORTH);
        left.add(inventoryScroll, BorderLayout.CENTER);
        left.add(actionBar, BorderLayout.SOUTH);

        // ── RIGHT: sales history ──────────────────────────────
        salesModel = new DefaultTableModel(
                new String[]{"Time", "Customer", "Item Sold", "Qty", "Amount (PKR)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable salesTable = new JTable(salesModel);
        styleTable(salesTable);
        JScrollPane salesScroll = new JScrollPane(salesTable);
        salesScroll.getViewport().setBackground(CARD_BG);
        salesScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        revenueLabel = new JLabel("Total Revenue: PKR 0.00");
        revenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        revenueLabel.setForeground(new Color(22, 163, 74));

        JButton refreshBtn = ghostButton("Refresh");
        refreshBtn.addActionListener(e -> { refreshInventory(); refreshSales(); });

        JButton exportBtn = solidButton("Export CSV", new Color(22, 163, 74), Color.WHITE);
        exportBtn.addActionListener(e -> onExportCSV());

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        rightBtns.add(refreshBtn); rightBtns.add(exportBtn);

        JPanel salesBottom = new JPanel(new BorderLayout(10, 0));
        salesBottom.setBackground(new Color(241, 245, 249));
        salesBottom.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        salesBottom.add(revenueLabel, BorderLayout.WEST);
        salesBottom.add(rightBtns,    BorderLayout.EAST);

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setBackground(CARD_BG);
        right.setBorder(BorderFactory.createEmptyBorder(16, 8, 0, 16));
        JLabel salesTitle = new JLabel("Sales History");
        salesTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        salesTitle.setForeground(ACCENT);
        right.add(salesTitle, BorderLayout.NORTH);
        right.add(salesScroll, BorderLayout.CENTER);
        right.add(salesBottom, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(480);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(new Color(229, 231, 235));
        add(split, BorderLayout.CENTER);

        refreshInventory(); refreshSales();
    }

    private void onRestockClicked() {
        int row = inventoryTable.getSelectedRow();
        if (row < 0) { showAlert("Select an item from the inventory table first."); return; }
        String name         = (String) inventoryModel.getValueAt(row, 0);
        int    currentStock = (int)    inventoryModel.getValueAt(row, 3);
        String input = JOptionPane.showInputDialog(this,
            "Restocking: " + name + "\nCurrent stock: " + currentStock + " units\n\nUnits to add:",
            "Restock Item", JOptionPane.PLAIN_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            int qty = Integer.parseInt(input.trim());
            if (qty <= 0) { showAlert("Must be greater than 0."); return; }
            shop.addStock(name, qty);
            refreshInventory();
            JOptionPane.showMessageDialog(this,
                "Restocked " + name + " by " + qty + " units.\nNew stock: " + (currentStock + qty),
                "Restock Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) { showAlert("Please enter a valid number."); }
    }

    private void refreshInventory() {
        inventoryModel.setRowCount(0);
        for (ShopItem item : shop.getInventory())
            inventoryModel.addRow(new Object[]{item.getItemName(), item.getCategory(),
                String.format("%.2f", item.getPrice()), item.getStockQty()});
    }

    private void refreshSales() {
        salesModel.setRowCount(0);
        for (Transaction t : shop.getTransactionLog())
            salesModel.addRow(new Object[]{t.getFormattedTime(), t.getCustomerName(),
                t.getItemName(), (int) t.getQuantity(), String.format("%.2f", t.getAmount())});
        revenueLabel.setText(String.format("Total Revenue: PKR %.2f", shop.getTotalRevenue()));
    }

    private void onExportCSV() {
        if (shop.getTransactionLog().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No transactions to export yet.",
                "Export CSV", JOptionPane.WARNING_MESSAGE); return;
        }
        try {
            String[] headers = {"Time", "Date", "Customer", "Item Sold", "Qty", "Amount (PKR)"};
            java.util.List<String[]> rows = new java.util.ArrayList<>();
            for (Transaction t : shop.getTransactionLog())
                rows.add(new String[]{t.getFormattedTime(), t.getFormattedDate(),
                    t.getCustomerName(), t.getItemName(),
                    String.valueOf((int) t.getQuantity()), String.format("%.2f", t.getAmount())});
            String path = FileUtil.exportCSV("Tuck_Shop", headers, rows);
            JOptionPane.showMessageDialog(this, "Exported " + rows.size() + " record(s)!\n\n" + path,
                "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { showAlert("Export failed:\n" + ex.getMessage()); }
    }

    private void showAlert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Tuck Shop", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout(12, 0));
        h.setBackground(ACCENT);
        h.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JButton back = new JButton("← Admin Home");
        back.setFont(new Font("Segoe UI", Font.BOLD, 12));
        back.setBackground(new Color(4, 120, 84));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false); back.setBorderPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> dashboard.showScreen("ADMIN_HOME"));
        JLabel title = new JLabel("🛒  Tuck Shop — Inventory & Sales");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        h.add(back, BorderLayout.WEST);
        h.add(title, BorderLayout.CENTER);
        return h;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setBackground(CARD_BG); t.setForeground(TEXT);
        t.setGridColor(new Color(229, 231, 235));
        t.setRowHeight(30);
        t.setSelectionBackground(new Color(209, 250, 229));
        t.setSelectionForeground(TEXT);
        t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(240, 253, 244));
        t.getTableHeader().setForeground(ACCENT);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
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
        b.setBackground(INPUT_BG); b.setForeground(TEXT_MUTED);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}
