package model;

/**
 * ============================================================
 *  ShopItem.java
 *  Package : model
 *  Step    : 1B — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Represents ONE product in the Tuck Shop inventory.
 *  OOP concept demonstrated: ENCAPSULATION
 * ============================================================
 */
public class ShopItem {

    // ── Fields (private) ─────────────────────────────────────
    private String itemName;
    private double price;
    private int    stockQty;
    private String category;

    // ── Constructor ──────────────────────────────────────────
    public ShopItem(String itemName, double price,
                    int stockQty, String category) {
        this.itemName  = itemName;
        this.price     = price;
        this.stockQty  = stockQty;
        this.category  = category;
    }

    // ── Getters ──────────────────────────────────────────────
    public String getItemName() { return itemName; }
    public double getPrice()    { return price; }
    public int    getStockQty() { return stockQty; }
    public String getCategory() { return category; }

    // ── Setters (with validation) ────────────────────────────
    public void setPrice(double price) {
        if (price > 0) this.price = price;
    }
    public void setStockQty(int stockQty) {
        if (stockQty >= 0) this.stockQty = stockQty;
    }

    // ── Helper Methods ───────────────────────────────────────
    /** Returns true if at least 1 unit is available */
    public boolean isInStock() {
        return stockQty > 0;
    }

    /** Reduces stock after a sale */
    public void reduceStock(int qty) {
        if (qty > 0) this.stockQty -= qty;
    }

    /** Increases stock during restock */
    public void addStock(int qty) {
        if (qty > 0) this.stockQty += qty;
    }

    /** Returns price as "PKR 80.00" format */
    public String getFormattedPrice() {
        return String.format("PKR %.2f", price);
    }

    @Override
    public String toString() {
        return String.format("%-20s | %-10s | PKR %-7.2f | Stock: %d",
                itemName, category, price, stockQty);
    }
}
