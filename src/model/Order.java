package model;

/**
 * ============================================================
 *  Order.java
 *  Package : model
 *  Step    : 2B — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Represents ONE customer order at the Restaurant.
 *
 *  KEY CONCEPT — Object Reference:
 *      Order has a field 'private MenuItem item' which means
 *      it stores a REFERENCE to a real MenuItem object.
 *      Use order.getItem().getName() to reach inside the object.
 *
 *  Order Status Lifecycle:  PENDING → READY
 *
 *  REQUIRES MenuItem.java to exist first.
 * ============================================================
 */
public class Order {

    // ── Fields (private) ─────────────────────────────────────
    private int      orderId;
    private MenuItem item;       // ← object reference to MenuItem
    private int      quantity;
    private String   status;

    // ── Constructor ──────────────────────────────────────────
    public Order(int orderId, MenuItem item, int quantity) {
        this.orderId  = orderId;
        this.item     = item;
        this.quantity = quantity;
        this.status   = "PENDING";   // every order starts as PENDING
    }

    // ── Getters ──────────────────────────────────────────────
    public int      getOrderId()  { return orderId; }
    public MenuItem getItem()     { return item; }
    public int      getQuantity() { return quantity; }
    public String   getStatus()   { return status; }

    // ── Setter (with validation) ─────────────────────────────
    public void setStatus(String status) {
        if (status.equals("PENDING") || status.equals("READY") || status.equals("DELIVERED")) {
            this.status = status;
        }
    }

    // ── Helper Methods ───────────────────────────────────────
    /** Marks this order as READY (chef finished cooking) */
    public void markReady() {
        this.status = "READY";
    }

    /** Marks this order as DELIVERED (auto-called after 30s on user side) */
    public void markDelivered() {
        this.status = "DELIVERED";
    }

    /** Returns total cost = price × quantity */
    public double getTotal() {
        return item.getPrice() * quantity;
    }

    /** One-line summary for the order queue */
    public String getSummary() {
        return String.format("#%d | %s x%d | PKR %.2f | %s",
                orderId, item.getName(), quantity, getTotal(), status);
    }

    /** Returns true if order is still pending */
    public boolean isPending() {
        return status.equals("PENDING");
    }

    /** Returns true if order is ready to serve */
    public boolean isReady() {
        return status.equals("READY");
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
