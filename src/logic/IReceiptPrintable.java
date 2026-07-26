package logic;

/**
 * ============================================================
 *  IReceiptPrintable.java
 *  Package : logic
 *  Step    : 5 — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Interface — pure contract, no fields, no method bodies.
 *  Every class that 'implements' this MUST provide:
 *    - printReceipt()
 *    - generateReceipt()
 * ============================================================
 */
public interface IReceiptPrintable {

    void   printReceipt();
    String generateReceipt();

}
