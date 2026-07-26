package logic;

import model.MenuItem;
import model.Order;
import util.Transaction;
import java.util.ArrayList;

/**
 * ============================================================
 *  Restaurant.java
 *  Package : logic
 *  Step    : 7C — STATUS: ✅ COMPLETE
 * ============================================================
 *
 *  Manages the restaurant menu and order queue.
 *  Extends ServiceUnit.
 * ============================================================
 */
public class Restaurant extends ServiceUnit {

    // ── Fields ───────────────────────────────────────────────
    private ArrayList<MenuItem> menu;
    private ArrayList<Order>    activeOrders;
    private ArrayList<Order>    completedOrders;
    private int                 orderCounter;

    // ── Constructor ──────────────────────────────────────────
    public Restaurant() {
        super("Restaurant", "MGR-REST");
        menu            = new ArrayList<>();
        activeOrders    = new ArrayList<>();
        completedOrders = new ArrayList<>();
        orderCounter    = 1;
        menu.add(new MenuItem("Chicken Biryani",    350, true, "Main"));
        menu.add(new MenuItem("Daal Chawal",        200, true, "Main"));
        menu.add(new MenuItem("Chicken Burger",     280, true, "Snack"));
        menu.add(new MenuItem("Paratha + Omelette", 150, true, "Main"));
        menu.add(new MenuItem("French Fries",       120, true, "Snack"));
        menu.add(new MenuItem("Cold Coffee",        180, true, "Drink"));
    }

    // ── Public Business Methods ──────────────────────────────
    public void placeOrder(String itemName, int qty, String customerName) {
        MenuItem item = findMenuItem(itemName);
        if (item == null) throw new IllegalArgumentException("Menu item not found: " + itemName);
        Order order = new Order(orderCounter++, item, qty);
        activeOrders.add(order);
        double cost = item.getPrice() * qty;
        totalRevenue += cost;
        // Log transaction with customer name and quantity ordered
        transactionLog.add(new Transaction("Restaurant", customerName, itemName, qty, cost));
    }

    public void completeOrder(int orderId) {
        for (int i = 0; i < activeOrders.size(); i++) {
            if (activeOrders.get(i).getOrderId() == orderId) {
                Order order = activeOrders.remove(i);
                order.markDelivered();   // auto-delivery: status becomes DELIVERED
                completedOrders.add(order);
                return;
            }
        }
    }

    public ArrayList<Order>    getActiveOrders()    { return activeOrders; }
    public ArrayList<Order>    getCompletedOrders() { return completedOrders; }
    public ArrayList<MenuItem> getMenu()            { return menu; }

    public MenuItem findMenuItem(String name) {
        for (MenuItem m : menu) {
            if (m.getName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    // ── Abstract Method Overrides ────────────────────────────
    @Override
    public double processTransaction(String item, double qty) {
        placeOrder(item, (int) qty, "Staff");
        return 0;
    }

    @Override
    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("          RESTAURANT RECEIPT            \n");
        sb.append("========================================\n");
        if (completedOrders.isEmpty() && activeOrders.isEmpty()) {
            sb.append("  No orders placed yet.\n");
        } else {
            ArrayList<Order> all = activeOrders.isEmpty() ? completedOrders : activeOrders;
            Order last = all.get(all.size() - 1);
            sb.append(String.format("  Order #%d%n",              last.getOrderId()));
            sb.append(String.format("  Item     : %s%n",          last.getItem().getName()));
            sb.append(String.format("  Qty      : %d%n",          last.getQuantity()));
            sb.append(String.format("  Amount   : PKR %.2f%n",    last.getTotal()));
            sb.append(String.format("  Status   : %s%n",          last.getStatus()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("  Total Revenue: PKR %.2f%n", totalRevenue));
        sb.append("========================================\n");
        return sb.toString();
    }

    @Override
    public void displayStatus() {
        System.out.println("=== Restaurant Active Orders ===");
        if (activeOrders.isEmpty()) {
            System.out.println("  No active orders.");
        } else {
            for (Order o : activeOrders) System.out.println("  " + o.getSummary());
        }
        System.out.printf("  Total Revenue: PKR %.2f%n", totalRevenue);
    }

}
