package shop;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A small in-memory shopping cart. No Spring, no database, no browser —
 * just the pricing/discount/shipping rules from the lab spec.
 */
public class Cart {

    /** Thrown for every rule violation (bad quantity, over the limit, bad code). */
    public static class CartException extends RuntimeException {
        public CartException(String message) {
            super(message);
        }
    }

    private static final Map<String, Double> CATALOGUE = new LinkedHashMap<>();
    static {
        CATALOGUE.put("Pen", 2.0);
        CATALOGUE.put("Notebook", 5.0);
        CATALOGUE.put("Backpack", 40.0);
        CATALOGUE.put("Headphones", 60.0);
    }

    private static final int MAX_QTY_PER_ITEM = 10;
    private static final double SAVE10_RATE = 0.10;
    private static final double SAVE20_RATE = 0.20;
    private static final double SAVE20_MIN_SUBTOTAL = 100.0;
    private static final double SHIPPING_COST = 5.0;
    private static final double FREE_SHIPPING_THRESHOLD = 50.0;

    private final Map<String, Integer> items = new LinkedHashMap<>();
    private String appliedCode;

    public void addItem(String name, int quantity) {
        if (!CATALOGUE.containsKey(name)) {
            throw new CartException("Unknown item: " + name);
        }
        if (quantity < 1) {
            throw new CartException("Quantity must be at least 1");
        }
        int newQuantity = items.getOrDefault(name, 0) + quantity;
        if (newQuantity > MAX_QTY_PER_ITEM) {
            throw new CartException("Cannot have more than " + MAX_QTY_PER_ITEM + " of " + name + " in the cart");
        }
        items.put(name, newQuantity);
    }

    public void removeItem(String name) {
        items.remove(name);
    }

    public int getQuantity(String name) {
        return items.getOrDefault(name, 0);
    }

    public double getSubtotal() {
        double subtotal = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            subtotal += CATALOGUE.get(entry.getKey()) * entry.getValue();
        }
        return round2(subtotal);
    }

    public void applyDiscountCode(String code) {
        if (!"SAVE10".equals(code) && !"SAVE20".equals(code)) {
            throw new CartException("Invalid code");
        }
        this.appliedCode = code;
    }

    public double getDiscountedSubtotal() {
        double subtotal = getSubtotal();
        if ("SAVE10".equals(appliedCode)) {
            subtotal = subtotal * (1 - SAVE10_RATE);
        } else if ("SAVE20".equals(appliedCode) && subtotal >= SAVE20_MIN_SUBTOTAL) {
            subtotal = subtotal * (1 - SAVE20_RATE);
        }
        return round2(subtotal);
    }

    public double getShippingCost() {
        return getDiscountedSubtotal() >= FREE_SHIPPING_THRESHOLD ? 0.0 : SHIPPING_COST;
    }

    public double getTotal() {
        return round2(getDiscountedSubtotal() + getShippingCost());
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
