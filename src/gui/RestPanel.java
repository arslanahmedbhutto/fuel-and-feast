package gui;

import logic.Restaurant;
import util.Transaction;
import util.FileUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RestPanel extends JPanel {

    // ── Light theme palette ───────────────────────────────────
    private static final Color ACCENT     = new Color(220,  38,  38);  // red-600
    private static final Color PAGE_BG    = new Color(248, 250, 252);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color INPUT_BG   = new Color(249, 250, 251);
    private static final Color BORDER     = new Color(209, 213, 219);
    private static final Color TEXT       = new Color( 17,  24,  39);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private MainDashboard     dashboard;
    private Restaurant        rest;
    private DefaultTableModel tableModel;
    private JLabel            revenueLabel;

    public RestPanel(MainDashboard dashboard, Restaurant rest) {
        this.dashboard = dashboard;
        this.rest      = rest;
        buildLayout();
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentShown(java.awt.event.ComponentEvent e) { refreshTable(); }
        });
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 0));
        setBackground(PAGE_BG);
        add(makeHeader(), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Time", "Customer", "Item Ordered", "Qty", "Amount (PKR)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable salesTable = new JTable(tableModel);
        styleTable(salesTable);
        JScrollPane scroll = new JScrollPane(salesTable);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel tableCard = new JPanel(new BorderLayout(0, 10));
        tableCard.setBackground(CARD_BG);
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        JLabel tableTitle = new JLabel("Sales History");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableTitle.setForeground(ACCENT);
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(scroll,     BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        revenueLabel = new JLabel("Total Revenue: PKR 0.00");
        revenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        revenueLabel.setForeground(new Color(22, 163, 74));

        JButton refreshBtn = ghostButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTable());

        JButton exportBtn = solidButton("Export CSV", new Color(22, 163, 74), Color.WHITE);
        exportBtn.addActionListener(e -> onExportCSV());

        JPanel bottomBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottomBtns.setOpaque(false);
        bottomBtns.add(refreshBtn); bottomBtns.add(exportBtn);

        JPanel bottomBar = new JPanel(new BorderLayout(16, 0));
        bottomBar.setBackground(new Color(241, 245, 249));
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        bottomBar.add(revenueLabel, BorderLayout.WEST);
        bottomBar.add(bottomBtns,   BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);

        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Transaction t : rest.getTransactionLog())
            tableModel.addRow(new Object[]{t.getFormattedTime(), t.getCustomerName(),
                t.getItemName(), (int) t.getQuantity(), String.format("%.2f", t.getAmount())});
        revenueLabel.setText(String.format("Total Revenue: PKR %.2f", rest.getTotalRevenue()));
    }

    private void onExportCSV() {
        if (rest.getTransactionLog().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No transactions to export yet.",
                "Export CSV", JOptionPane.WARNING_MESSAGE); return;
        }
        try {
            String[] headers = {"Time", "Date", "Customer", "Item Ordered", "Qty", "Amount (PKR)"};
            java.util.List<String[]> rows = new java.util.ArrayList<>();
            for (Transaction t : rest.getTransactionLog())
                rows.add(new String[]{t.getFormattedTime(), t.getFormattedDate(),
                    t.getCustomerName(), t.getItemName(),
                    String.valueOf((int) t.getQuantity()), String.format("%.2f", t.getAmount())});
            String path = FileUtil.exportCSV("Restaurant", headers, rows);
            JOptionPane.showMessageDialog(this, "Exported " + rows.size() + " record(s)!\n\n" + path,
                "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout(12, 0));
        h.setBackground(ACCENT);
        h.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JButton back = new JButton("← Admin Home");
        back.setFont(new Font("Segoe UI", Font.BOLD, 12));
        back.setBackground(new Color(185, 28, 28));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false); back.setBorderPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> { refreshTable(); dashboard.showScreen("ADMIN_HOME"); });
        JLabel title = new JLabel("🍽  Restaurant — Sales Overview");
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
        t.setSelectionBackground(new Color(254, 226, 226));
        t.setSelectionForeground(TEXT);
        t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.getColumnModel().getColumn(0).setPreferredWidth(90);
        t.getColumnModel().getColumn(1).setPreferredWidth(120);
        t.getColumnModel().getColumn(2).setPreferredWidth(200);
        t.getColumnModel().getColumn(3).setPreferredWidth(50);
        t.getColumnModel().getColumn(4).setPreferredWidth(120);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(255, 241, 242));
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
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(INPUT_BG); b.setForeground(TEXT_MUTED);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}
