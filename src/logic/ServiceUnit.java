package logic;

import util.Transaction;
import java.util.ArrayList;

/**
 * ============================================================
 *  ServiceUnit.java
 *  Package : logic
 *  Step    : 6 — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Abstract parent class for all 3 service units.
 *  Implements IReceiptPrintable.
 *
 *  OOP concepts: Abstraction, Inheritance, Encapsulation
 *
 *  Children: FuelStation, TuckShop, Restaurant
 * ============================================================
 */
public abstract class ServiceUnit implements IReceiptPrintable {

    // ── Protected Fields (inherited by all subclasses) ───────
    protected String               unitName;
    protected String               managerId;
    protected double               totalRevenue;
    protected ArrayList<Transaction> transactionLog;

    // ── Constructor ──────────────────────────────────────────
    public ServiceUnit(String unitName, String managerId) {
        this.unitName       = unitName;
        this.managerId      = managerId;
        this.totalRevenue   = 0;
        this.transactionLog = new ArrayList<>();
    }

    // ── Abstract Methods (children MUST implement) ───────────
    public abstract double processTransaction(String item, double qty);
    public abstract void   displayStatus();

    // generateReceipt() is abstract via IReceiptPrintable — children provide it

    // ── Concrete Methods (shared by all subclasses) ──────────
    public String               getUnitName()        { return unitName; }
    public String               getManagerId()       { return managerId; }
    public double               getTotalRevenue()    { return totalRevenue; }
    public ArrayList<Transaction> getTransactionLog() { return transactionLog; }

    // ── IReceiptPrintable: printReceipt() ────────────────────
    @Override
    public void printReceipt() {
        System.out.println(generateReceipt());
    }

}
