package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Records a single sale transaction.
 *
 * Stores who bought it (customerName), what was bought (itemName),
 * how much (quantity), the total cost (amount), and when (timestamp).
 */
public class Transaction {

    // ── Fields ────────────────────────────────────────────────
    private String        module;        // "Fuel" / "Shop" / "Restaurant"
    private String        customerName;  // name entered by the customer
    private String        itemName;      // what was sold
    private double        quantity;      // litres for fuel, units for shop/restaurant
    private double        amount;        // total amount in PKR
    private LocalDateTime timestamp;     // date and time of sale

    // ── Constructor ───────────────────────────────────────────
    public Transaction(String module, String customerName,
                       String itemName, double quantity, double amount) {
        this.module       = module;
        this.customerName = customerName;
        this.itemName     = itemName;
        this.quantity     = quantity;
        this.amount       = amount;
        this.timestamp    = LocalDateTime.now();
    }

    // ── Getters ───────────────────────────────────────────────
    public String        getModule()       { return module; }
    public String        getCustomerName() { return customerName; }
    public String        getItemName()     { return itemName; }
    public double        getQuantity()     { return quantity; }
    public double        getAmount()       { return amount; }
    public LocalDateTime getTimestamp()    { return timestamp; }

    public String getFormattedTime() {
        return timestamp.format(DateTimeFormatter.ofPattern("hh:mm a"));
    }

    public String getFormattedDate() {
        return timestamp.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy"));
    }

    /** One-line summary including customer name and quantity. */
    public String getSummary() {
        return String.format("[%s] %s — %s x%.0f — PKR %.2f @ %s",
                module, customerName, itemName, quantity, amount, getFormattedTime());
    }

    @Override
    public String toString() { return getSummary(); }
}
