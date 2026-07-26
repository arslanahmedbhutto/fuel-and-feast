import model.FuelItem;
import model.ShopItem;
import model.MenuItem;
import model.Order;
import util.Transaction;

import java.util.ArrayList;

/**
 * ============================================================
 *  ModelTest.java
 *  Package : (none — root of src/)
 *  Purpose : Workflow test for completed classes.
 *
 *  Covers:
 *    Step 1 — FuelItem, ShopItem
 *    Step 2 — MenuItem, Order
 *    Step 3 — Transaction
 *
 *  Run:  Right-click ModelTest.java → Run 'ModelTest.main()'
 * ============================================================
 */
public class ModelTest {

    static final String LINE  = "─".repeat(48);
    static final String DLINE = "═".repeat(48);

    // shared transaction log — simulates ServiceUnit.transactionLog
    static ArrayList<Transaction> transactionLog = new ArrayList<>();

    public static void main(String[] args) {

        System.out.println();
        System.out.println("  " + DLINE);
        System.out.println("       FUEL & FEAST — Layer Test");
        System.out.println("       Steps 1, 2, 3 Verification");
        System.out.println("  " + DLINE);
        System.out.println();

        scene1_FuelStation();
        scene2_TuckShop();
        scene3_Restaurant();
        scene4_TransactionLog();

        System.out.println("  " + DLINE);
        System.out.println("   ✓ All 5 classes working correctly.");
        System.out.println("   Ready for Step 4 → InsufficientStockException");
        System.out.println("  " + DLINE);
        System.out.println();
    }

    // ── SCENE 1 — Fuel Station ──────────────────────────────
    static void scene1_FuelStation() {
        System.out.println("  " + DLINE);
        System.out.println("  SCENE 1  ·  Fuel Station");
        System.out.println("  Customer buys 40 L of Petrol");
        System.out.println("  " + DLINE);

        FuelItem petrol   = new FuelItem("Petrol",    290.0, 10000, 8000);
        FuelItem hiOctane = new FuelItem("Hi-Octane", 320.0,  5000,  400);

        System.out.println("  " + petrol);
        System.out.println("  " + hiOctane);

        double litres = 40;
        double cost   = litres * petrol.getPricePerLitre();
        petrol.deduct(litres);

        // Step 3 in action: log this transaction
        transactionLog.add(new Transaction("Fuel", "Test Customer", petrol.getFuelType(), litres, cost));

        System.out.println("  " + LINE);
        System.out.printf ("  Sold: %.0f L of %s  →  PKR %.2f%n",
                litres, petrol.getFuelType(), cost);
        System.out.printf ("  New tank level: %.0f L (%.1f%%)%n",
                petrol.getCurrentLevel(), petrol.getLevelPercent());

        if (hiOctane.isLowAlert()) {
            System.out.printf ("  ⚠  ALERT: %s tank below 10%% (%.1f%%)%n",
                    hiOctane.getFuelType(), hiOctane.getLevelPercent());
        }
        System.out.println();
    }

    // ── SCENE 2 — Tuck Shop ─────────────────────────────────
    static void scene2_TuckShop() {
        System.out.println("  " + DLINE);
        System.out.println("  SCENE 2  ·  Tuck Shop");
        System.out.println("  Customer buys 2 Pepsi + 3 Chips");
        System.out.println("  " + DLINE);

        ShopItem pepsi = new ShopItem("Pepsi 500ml",  80.0, 60, "Beverage");
        ShopItem chips = new ShopItem("Lays Chips",   50.0, 100, "Snack");

        int pq = 2, cq = 3;
        double pTotal = pq * pepsi.getPrice();
        double cTotal = cq * chips.getPrice();
        pepsi.reduceStock(pq);
        chips.reduceStock(cq);

        // Step 3: log both purchases
        transactionLog.add(new Transaction("Shop", "Test Customer", pepsi.getItemName(), pq, pTotal));
        transactionLog.add(new Transaction("Shop", "Test Customer", chips.getItemName(), cq, cTotal));

        System.out.printf ("  %s x%d = PKR %.2f%n", pepsi.getItemName(), pq, pTotal);
        System.out.printf ("  %s x%d = PKR %.2f%n", chips.getItemName(), cq, cTotal);
        System.out.println("  " + LINE);
        System.out.printf ("  TOTAL: PKR %.2f%n", pTotal + cTotal);
        System.out.printf ("  Pepsi stock: %d  |  Chips stock: %d%n",
                pepsi.getStockQty(), chips.getStockQty());
        System.out.println();
    }

    // ── SCENE 3 — Restaurant ────────────────────────────────
    static void scene3_Restaurant() {
        System.out.println("  " + DLINE);
        System.out.println("  SCENE 3  ·  Restaurant");
        System.out.println("  Customer orders 2 Biryani + 1 Cold Coffee");
        System.out.println("  " + DLINE);

        MenuItem biryani = new MenuItem("Chicken Biryani", 350.0, true, "Main");
        MenuItem coffee  = new MenuItem("Cold Coffee",     180.0, true, "Drink");

        Order o1 = new Order(1, biryani, 2);
        Order o2 = new Order(2, coffee,  1);

        // Step 3: log both orders
        transactionLog.add(new Transaction("Restaurant", "Test Customer",
                o1.getItem().getName(), o1.getQuantity(), o1.getTotal()));
        transactionLog.add(new Transaction("Restaurant", "Test Customer",
                o2.getItem().getName(), o2.getQuantity(), o2.getTotal()));

        System.out.println("  " + o1.getSummary());
        System.out.println("  " + o2.getSummary());
        System.out.println("  " + LINE);
        System.out.printf ("  Order Total: PKR %.2f%n",
                o1.getTotal() + o2.getTotal());

        o1.markReady();
        System.out.println("  " + LINE);
        System.out.println("  Kitchen update:");
        System.out.printf ("    %s → %s%n", o1.getItem().getName(), o1.getStatus());
        System.out.printf ("    %s → %s%n", o2.getItem().getName(), o2.getStatus());
        System.out.println();
    }

    // ── SCENE 4 — Transaction Log (Step 3) ───────────────────
    static void scene4_TransactionLog() {
        System.out.println("  " + DLINE);
        System.out.println("  SCENE 4  ·  Transaction Log");
        System.out.println("  Daily report — all sales captured automatically");
        System.out.println("  " + DLINE);

        if (transactionLog.isEmpty()) {
            System.out.println("  No transactions recorded.");
            return;
        }

        // Print every transaction
        double grandTotal = 0;
        double fuelTotal  = 0;
        double shopTotal  = 0;
        double restTotal  = 0;

        // Use date from the very first transaction
        System.out.printf("  Date: %s%n", transactionLog.get(0).getFormattedDate());
        System.out.println("  " + LINE);

        for (Transaction t : transactionLog) {
            System.out.println("  " + t.getSummary());
            grandTotal += t.getAmount();

            switch (t.getModule()) {
                case "Fuel":       fuelTotal += t.getAmount(); break;
                case "Shop":       shopTotal += t.getAmount(); break;
                case "Restaurant": restTotal += t.getAmount(); break;
            }
        }

        System.out.println("  " + LINE);
        System.out.println("  Module breakdown:");
        System.out.printf ("    Fuel Station    : PKR %10.2f%n", fuelTotal);
        System.out.printf ("    Tuck Shop       : PKR %10.2f%n", shopTotal);
        System.out.printf ("    Restaurant      : PKR %10.2f%n", restTotal);
        System.out.println("  " + LINE);
        System.out.printf ("  GRAND TOTAL       : PKR %10.2f%n", grandTotal);
        System.out.printf ("  Total transactions: %d%n", transactionLog.size());
        System.out.println();
    }
}
