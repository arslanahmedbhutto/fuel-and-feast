package model;

/**
 * ============================================================
 *  FuelItem.java
 *  Package : model
 *  Step    : 1A — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Represents ONE type of fuel stored in a tank.
 *  OOP concept demonstrated: ENCAPSULATION
 * ============================================================
 */
public class FuelItem {

    // ── Fields (private — encapsulation) ─────────────────────
    private String fuelType;
    private double pricePerLitre;
    private double tankCapacity;
    private double currentLevel;

    // ── Constructor ──────────────────────────────────────────
    public FuelItem(String fuelType, double pricePerLitre,
                    double tankCapacity, double currentLevel) {
        this.fuelType      = fuelType;
        this.pricePerLitre = pricePerLitre;
        this.tankCapacity  = tankCapacity;
        this.currentLevel  = currentLevel;
    }

    // ── Getters ──────────────────────────────────────────────
    public String getFuelType()      { return fuelType; }
    public double getPricePerLitre() { return pricePerLitre; }
    public double getTankCapacity()  { return tankCapacity; }
    public double getCurrentLevel()  { return currentLevel; }

    // ── Setters (with validation) ────────────────────────────
    public void setPricePerLitre(double pricePerLitre) {
        if (pricePerLitre > 0) this.pricePerLitre = pricePerLitre;
    }
    public void setCurrentLevel(double level) {
        if (level >= 0 && level <= tankCapacity) this.currentLevel = level;
    }

    // ── Helper Methods ───────────────────────────────────────
    /** Returns fill % (0.0 to 100.0) */
    public double getLevelPercent() {
        return (currentLevel / tankCapacity) * 100;
    }

    /** Returns true if tank is below 10% — triggers low-fuel alert */
    public boolean isLowAlert() {
        return getLevelPercent() < 10;
    }

    /** Subtracts litres after a sale */
    public void deduct(double litres) {
        this.currentLevel -= litres;
    }

    /** Adds litres during a refill, capped at tankCapacity */
    public void refill(double litres) {
        double newLevel = this.currentLevel + litres;
        this.currentLevel = (newLevel <= tankCapacity) ? newLevel : tankCapacity;
    }

    @Override
    public String toString() {
        return String.format("%-10s | Level: %.1f L (%.1f%%)  | PKR %.1f/L",
                fuelType, currentLevel, getLevelPercent(), pricePerLitre);
    }
}
