package shop.steps;

import shop.Cart;

/**
 * Shared state for one scenario. Cucumber creates a fresh World (and injects
 * it into every step class that asks for it in its constructor) at the start
 * of every scenario, via cucumber-picocontainer.
 */
public class World {

    private Cart cart = new Cart();
    private RuntimeException lastError;

    public Cart getCart() {
        return cart;
    }

    public void resetCart() {
        this.cart = new Cart();
        this.lastError = null;
    }

    public RuntimeException getLastError() {
        return lastError;
    }

    public void setLastError(RuntimeException lastError) {
        this.lastError = lastError;
    }
}
