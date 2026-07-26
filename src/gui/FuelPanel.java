package gui;

import logic.FuelStation;
import model.FuelItem;
import util.Transaction;
import util.FileUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FuelPanel extends JPanel {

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
    private JProgressBar      tankBar;
    private JTextArea         tankStatusArea;
    private DefaultTableModel salesModel;
    private JLabel            revenueLabel;

    public FuelPanel(MainDashboard dashboard, FuelStation station) {
        this.dashboard = dashboard;
        this.station   = station;
        buildLayout();
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentShown(java.awt.event.ComponentEvent e) {
                updateTankBar(); refreshTankStatus(); refreshSales();
            }
        });
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 0));
        setBackground(PAGE_BG);
        add(makeHeader(), BorderLayout.NORTH);

        // ── LEFT: tank controls ───────────────────────────────
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(PAGE_BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 12));

        form.add(fieldLabel("Select Tank"));
        fuelCombo = new JComboBox<>(new String[]{"Petrol", "Diesel", "Hi-Octane"});
        styleCombo(fuelCombo);
        fuelCombo.addActionListener(e -> updateTankBar());
        form.add(fuelCombo);
        form.add(vgap(14));

        form.add(fieldLabel("Selected Tank Level"));
        tankBar = new JProgressBar(0, 100);
        tankBar.setStringPainted(true);
        tankBar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tankBar.setForeground(ACCENT);
        tankBar.setBackground(new Color(229, 231, 235));
        tankBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        tankBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        tankBar.setBorderPainted(false);
        form.add(tankBar);
        form.add(vgap(18));

        JButton refillBtn = solidButton("Refill Tank", ACCENT, Color.WHITE);
        refillBtn.addActionListener(e -> onRefillClicked());
        form.add(refillBtn);
        form.add(vgap(24));

        form.add(fieldLabel("All Tanks"));
        tankStatusArea = new JTextArea(4, 22);
        tankStatusArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        tankStatusArea.setBackground(new Color(240, 253, 244));
        tankStatusArea.setForeground(new Color(21, 128, 61));
        tankStatusArea.setEditable(false);
        tankStatusArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(187, 247, 208)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        tankStatusArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        tankStatusArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(tankStatusArea);
        form.add(Box.createVerticalGlue());

        // ── RIGHT: sales history ──────────────────────────────
        salesModel = new DefaultTableModel(
                new String[]{"Time", "Customer", "Fuel Type", "Litres", "Amount (PKR)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable salesTable = new JTable(salesModel);
        styleTable(salesTable);
        JScrollPane salesScroll = new JScrollPane(salesTable);
        salesScroll.getViewport().setBackground(CARD_BG);
        salesScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel salesCard = new JPanel(new BorderLayout(0, 10));
        salesCard.setBackground(CARD_BG);
        salesCard.setBorder(BorderFactory.createEmptyBorder(16, 10, 0, 20));
        JLabel salesTitle = new JLabel("Sales History");
        salesTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        salesTitle.setForeground(ACCENT);
        salesCard.add(salesTitle, BorderLayout.NORTH);
        salesCard.add(salesScroll, BorderLayout.CENTER);

        revenueLabel = new JLabel("Total Revenue: PKR 0.00");
        revenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        revenueLabel.setForeground(new Color(22, 163, 74));

        JButton refreshBtn = ghostButton("Refresh");
        refreshBtn.addActionListener(e -> { refreshTankStatus(); refreshSales(); });

        JButton exportBtn = solidButton("Export CSV", new Color(22, 163, 74), Color.WHITE);
        exportBtn.addActionListener(e -> onExportCSV());

        JPanel bottomBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottomBtns.setOpaque(false);
        bottomBtns.add(refreshBtn);
        bottomBtns.add(exportBtn);

        JPanel bottomBar = new JPanel(new BorderLayout(12, 0));
        bottomBar.setBackground(new Color(241, 245, 249));
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        bottomBar.add(revenueLabel, BorderLayout.WEST);
        bottomBar.add(bottomBtns,   BorderLayout.EAST);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(CARD_BG);
        rightPanel.add(salesCard, BorderLayout.CENTER);
        rightPanel.add(bottomBar, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, form, rightPanel);
        split.setDividerLocation(340);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(new Color(229, 231, 235));
        add(split, BorderLayout.CENTER);

        updateTankBar(); refreshTankStatus(); refreshSales();
    }

    private void onRefillClicked() {
        String type  = (String) fuelCombo.getSelectedItem();
        String input = JOptionPane.showInputDialog(this,
            "Litres to add for " + type + ":", "Refill Tank", JOptionPane.PLAIN_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            double litres = Double.parseDouble(input.trim());
            if (litres <= 0) { showAlert("Must be greater than 0."); return; }
            station.refillTank(type, litres);
            updateTankBar(); refreshTankStatus();
            JOptionPane.showMessageDialog(this, "Refilled " + type + " by " + litres + " L.",
                "Refill Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) { showAlert("Invalid number."); }
    }

    private void updateTankBar() {
        String type = (String) fuelCombo.getSelectedItem();
        for (FuelItem f : station.getFuelItems()) {
            if (f.getFuelType().equals(type)) {
                int pct = (int) Math.round(f.getLevelPercent());
                tankBar.setValue(pct);
                tankBar.setString(type + "  " + pct + "%");
                tankBar.setForeground(pct < 20 ? new Color(220, 38, 38)
                    : pct < 50 ? new Color(234, 179, 8) : ACCENT);
                return;
            }
        }
    }

    private void refreshTankStatus() {
        StringBuilder sb = new StringBuilder();
        for (FuelItem f : station.getFuelItems())
            sb.append(String.format("%-10s  %.0f L  (%.0f%%)%s%n",
                f.getFuelType(), f.getCurrentLevel(), f.getLevelPercent(),
                f.isLowAlert() ? "  ⚠ LOW" : ""));
        tankStatusArea.setText(sb.toString());
    }

    private void refreshSales() {
        salesModel.setRowCount(0);
        for (Transaction t : station.getTransactionLog())
            salesModel.addRow(new Object[]{t.getFormattedTime(), t.getCustomerName(),
                t.getItemName(), String.format("%.2f L", t.getQuantity()),
                String.format("%.2f", t.getAmount())});
        revenueLabel.setText(String.format("Total Revenue: PKR %.2f", station.getTotalRevenue()));
    }

    private void onExportCSV() {
        if (station.getTransactionLog().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No transactions to export yet.",
                "Export CSV", JOptionPane.WARNING_MESSAGE); return;
        }
        try {
            String[] headers = {"Time", "Date", "Customer", "Fuel Type", "Litres", "Amount (PKR)"};
            java.util.List<String[]> rows = new java.util.ArrayList<>();
            for (Transaction t : station.getTransactionLog())
                rows.add(new String[]{t.getFormattedTime(), t.getFormattedDate(),
                    t.getCustomerName(), t.getItemName(),
                    String.format("%.2f", t.getQuantity()), String.format("%.2f", t.getAmount())});
            String path = FileUtil.exportCSV("Fuel_Station", headers, rows);
            JOptionPane.showMessageDialog(this, "Exported " + rows.size() + " record(s)!\n\n" + path,
                "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { showAlert("Export failed:\n" + ex.getMessage()); }
    }

    private void showAlert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Fuel Station", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout(12, 0));
        h.setBackground(ACCENT);
        h.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JButton back = new JButton("← Admin Home");
        back.setFont(new Font("Segoe UI", Font.BOLD, 12));
        back.setBackground(new Color(180, 96, 0));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false); back.setBorderPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> dashboard.showScreen("ADMIN_HOME"));
        JLabel title = new JLabel("⛽  Fuel Station — Operations & Sales");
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

    private void styleCombo(JComboBox<?> c) {
        c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c.setBackground(INPUT_BG); c.setForeground(TEXT);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setBackground(CARD_BG); t.setForeground(TEXT);
        t.setGridColor(new Color(229, 231, 235));
        t.setRowHeight(30);
        t.setSelectionBackground(new Color(254, 243, 199));
        t.setSelectionForeground(TEXT);
        t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.getColumnModel().getColumn(0).setPreferredWidth(90);
        t.getColumnModel().getColumn(1).setPreferredWidth(110);
        t.getColumnModel().getColumn(2).setPreferredWidth(100);
        t.getColumnModel().getColumn(3).setPreferredWidth(80);
        t.getColumnModel().getColumn(4).setPreferredWidth(110);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(255, 251, 235));
        t.getTableHeader().setForeground(ACCENT);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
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
        b.setBackground(INPUT_BG); b.setForeground(TEXT_MUTED);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private Component vgap(int h) { return Box.createVerticalStrut(h); }
}
