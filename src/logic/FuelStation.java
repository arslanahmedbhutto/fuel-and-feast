package logic;

import model.FuelItem;
import util.Transaction;
import exception.InsufficientStockException;
import java.util.ArrayList;

/**
 * ============================================================
 *  FuelStation.java
 *  Package : logic
 *  Step    : 7A — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Manages all fuel sales and tank inventory.
 *  Extends ServiceUnit.
 * ============================================================
 */
public class FuelStation extends ServiceUnit {

    // ── Fields ───────────────────────────────────────────────
    private ArrayList<FuelItem> fuelItems;
    private String lastSoldType;
    private double lastSoldLitres;
    private double lastSoldCost;

    // ── Constructor ──────────────────────────────────────────
    public FuelStation() {
        super("Fuel Station", "MGR-FUEL");
        fuelItems = new ArrayList<>();
        fuelItems.add(new FuelItem("Petrol",    290.0, 10000, 8000));
        fuelItems.add(new FuelItem("Diesel",    270.0, 15000, 12000));
        fuelItems.add(new FuelItem("Hi-Octane", 320.0,  5000,  4000));
    }

    // ── Public Business Methods ──────────────────────────────
    public double sellFuel(String type, double litres, String customerName) {
        FuelItem tank = findFuelItem(type);
        if (tank == null) throw new IllegalArgumentException("Unknown fuel type: " + type);
        if (litres > tank.getCurrentLevel()) {
            throw new InsufficientStockException(
                "Not enough " + type + ". Available: " + tank.getCurrentLevel() + " L",
                tank.getCurrentLevel());
        }
        tank.deduct(litres);
        double cost = litres * tank.getPricePerLitre();
        totalRevenue   += cost;
        lastSoldType    = type;
        lastSoldLitres  = litres;
        lastSoldCost    = cost;
        // Log transaction with customer name and litres purchased
        transactionLog.add(new Transaction("Fuel", customerName, type, litres, cost));
        return cost;
    }

    public void refillTank(String type, double litres) {
        FuelItem tank = findFuelItem(type);
        if (tank != null) tank.refill(litres);
    }

    public boolean checkLowAlert() {
        for (FuelItem tank : fuelItems) {
            if (tank.isLowAlert()) return true;
        }
        return false;
    }

    public double getFuelLevel(String type) {
        FuelItem tank = findFuelItem(type);
        return (tank != null) ? tank.getCurrentLevel() : 0;
    }

    public ArrayList<FuelItem> getFuelItems() { return fuelItems; }

    private FuelItem findFuelItem(String type) {
        for (FuelItem f : fuelItems) {
            if (f.getFuelType().equalsIgnoreCase(type)) return f;
        }
        return null;
    }

    // ── Abstract Method Overrides ────────────────────────────
    @Override
    public double processTransaction(String item, double qty) {
        return sellFuel(item, qty, "Staff");
    }

    @Override
    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         FUEL STATION RECEIPT           \n");
        sb.append("========================================\n");
        if (lastSoldType != null) {
            sb.append(String.format("  Fuel Type  : %s%n",       lastSoldType));
            sb.append(String.format("  Litres     : %.2f L%n",   lastSoldLitres));
            sb.append(String.format("  Amount     : PKR %.2f%n", lastSoldCost));
        } else {
            sb.append("  No sale recorded yet.\n");
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("  Total Revenue: PKR %.2f%n", totalRevenue));
        sb.append("========================================\n");
        return sb.toString();
    }

    @Override
    public void displayStatus() {
        System.out.println("=== Fuel Station Status ===");
        for (FuelItem tank : fuelItems) {
            System.out.println("  " + tank);
            if (tank.isLowAlert()) System.out.println("    ⚠ LOW FUEL ALERT");
        }
        System.out.printf("  Total Revenue: PKR %.2f%n", totalRevenue);
    }

}
