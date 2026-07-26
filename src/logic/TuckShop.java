package logic;

import model.ShopItem;
import util.Transaction;
import exception.InsufficientStockException;
import java.util.ArrayList;

/**
 * ============================================================
 *  TuckShop.java
 *  Package : logic
 *  Step    : 7B — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Manages snack and beverage inventory and sales.
 *  Extends ServiceUnit.
 * ============================================================
 */
public class TuckShop extends ServiceUnit {

    // ── Fields ───────────────────────────────────────────────
    private ArrayList<ShopItem> inventory;
    private ArrayList<String>   billItems;
    private double              billTotal;

    // ── Constructor ──────────────────────────────────────────
    public TuckShop() {
        super("Tuck Shop", "MGR-SHOP");
        inventory = new ArrayList<>();
        billItems = new ArrayList<>();
        billTotal = 0;
        inventory.add(new ShopItem("Lays Chips (Small)", 50,  100, "Snack"));
        inventory.add(new ShopItem("Pepsi 500ml",        80,  60,  "Beverage"));
        inventory.add(new ShopItem("Water Bottle 1L",    60,  80,  "Beverage"));
        inventory.add(new ShopItem("Chocolate Bar",      120, 40,  "Snack"));
        inventory.add(new ShopItem("Biscuits Pack",      40,  70,  "Snack"));
        inventory.add(new ShopItem("Energy Drink",       150, 30,  "Beverage"));
    }

    // ── Public Business Methods ──────────────────────────────
    public double sellItem(String name, int qty, String customerName) {
        ShopItem item = findItem(name);
        if (item == null) throw new IllegalArgumentException("Item not found: " + name);
        if (qty > item.getStockQty()) {
            throw new InsufficientStockException(
                "Not enough stock for " + name + ". Available: " + item.getStockQty(),
                item.getStockQty());
        }
        item.reduceStock(qty);
        double cost = qty * item.getPrice();
        totalRevenue += cost;
        billTotal    += cost;
        billItems.add(String.format("%s x%d = PKR %.2f", name, qty, cost));
        // Log transaction with customer name and quantity sold
        transactionLog.add(new Transaction("Shop", customerName, name, qty, cost));
        return cost;
    }

    public void addStock(String name, int qty) {
        ShopItem item = findItem(name);
        if (item != null) item.addStock(qty);
    }

    public ArrayList<ShopItem> getInventory() { return inventory; }

    public ShopItem findItem(String name) {
        for (ShopItem s : inventory) {
            if (s.getItemName().equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    public void clearBill() {
        billItems.clear();
        billTotal = 0;
    }

    // ── Abstract Method Overrides ────────────────────────────
    @Override
    public double processTransaction(String item, double qty) {
        return sellItem(item, (int) qty, "Staff");
    }

    @Override
    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("           TUCK SHOP RECEIPT            \n");
        sb.append("========================================\n");
        if (billItems.isEmpty()) {
            sb.append("  No items in current bill.\n");
        } else {
            for (String line : billItems) sb.append("  ").append(line).append("\n");
            sb.append("----------------------------------------\n");
            sb.append(String.format("  Bill Total : PKR %.2f%n", billTotal));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("  Total Revenue: PKR %.2f%n", totalRevenue));
        sb.append("========================================\n");
        return sb.toString();
    }

    @Override
    public void displayStatus() {
        System.out.println("=== Tuck Shop Inventory ===");
        for (ShopItem item : inventory) {
            System.out.println("  " + item);
            if (!item.isInStock()) System.out.println("    ⚠ OUT OF STOCK");
        }
        System.out.printf("  Total Revenue: PKR %.2f%n", totalRevenue);
    }

}
