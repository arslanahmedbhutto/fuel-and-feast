package exception;

/**
 * ============================================================
 *  InsufficientStockException.java
 *  Package : exception
 *  Step    : 4 — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Thrown when a sale fails because stock or fuel is too low.
 *  Extends RuntimeException → does NOT need 'throws' declaration.
 *  Carries the available quantity for precise error messages.
 * ============================================================
 */
public class InsufficientStockException extends RuntimeException {

    // ── Fields ───────────────────────────────────────────────
    private double availableQty;

    // ── Constructor ──────────────────────────────────────────
    public InsufficientStockException(String message, double availableQty) {
        super(message);
        this.availableQty = availableQty;
    }

    // ── Getter ───────────────────────────────────────────────
    public double getAvailableQty() {
        return availableQty;
    }

}
