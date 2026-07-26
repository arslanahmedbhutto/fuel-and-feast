package model;

/**
 * ============================================================
 *  MenuItem.java
 *  Package : model
 *  Step    : 2A — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Represents ONE dish on the Restaurant menu.
 *  WRITE THIS BEFORE Order.java — Order holds a MenuItem field.
 *  OOP concept demonstrated: ENCAPSULATION
 * ============================================================
 */
public class MenuItem {

    // ── Fields (private) ─────────────────────────────────────
    private String  name;
    private double  price;
    private boolean available;
    private String  category;

    // ── Constructor ──────────────────────────────────────────
    public MenuItem(String name, double price,
                    boolean available, String category) {
        this.name      = name;
        this.price     = price;
        this.available = available;
        this.category  = category;
    }

    // ── Getters ──────────────────────────────────────────────
    public String  getName()     { return name; }
    public double  getPrice()    { return price; }
    public boolean isAvailable() { return available; }
    public String  getCategory() { return category; }

    // ── Setters ──────────────────────────────────────────────
    public void setPrice(double price) {
        if (price > 0) this.price = price;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }

    // ── Helper Methods ───────────────────────────────────────
    /** Returns price as "PKR 350.00" format */
    public String getFormattedPrice() {
        return String.format("PKR %.2f", price);
    }

    /** Flips availability on/off */
    public void toggleAvailability() {
        this.available = !this.available;
    }

    /** Returns "Available" or "Not Available" as text */
    public String getAvailabilityStatus() {
        return available ? "Available" : "Not Available";
    }

    @Override
    public String toString() {
        return String.format("%-22s | %-6s | PKR %-7.2f | %s",
                name, category, price, getAvailabilityStatus());
    }
}
