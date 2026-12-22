package shop.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.ParameterType;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CartSteps {

    private final World world;

    // Cucumber-picocontainer injects the same World instance that every
    // other step class in this scenario receives.
    public CartSteps(World world) {
        this.world = world;
    }

    // ---------- Custom parameter types (Task 2C) ----------

    @ParameterType("\\$\\d+(?:\\.\\d{1,2})?")
    public double money(String value) {
        return Double.parseDouble(value.substring(1));
    }

    @ParameterType("SAVE10|SAVE20|[A-Z0-9]+")
    public String discountCode(String value) {
        return value;
    }

    // ---------- Hooks (Task 2D) ----------

    @Before
    public void freshCart() {
        world.resetCart();
    }

    @After
    public void cleanUp() {
        world.resetCart();
    }

    @AfterStep
    public void attachOnFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.log("Cart state at failure -> subtotal: " + world.getCart().getSubtotal()
                    + ", discounted: " + world.getCart().getDiscountedSubtotal());
        }
    }

    // ---------- Given ----------

    @Given("an empty cart")
    public void anEmptyCart() {
        world.resetCart();
    }

    @Given("the customer has added {int} {string} to the cart")
    public void theCustomerHasAddedToTheCart(int quantity, String item) {
        world.getCart().addItem(item, quantity);
    }

    @Given("the customer has added these items:")
    public void theCustomerHasAddedTheseItems(DataTable dataTable) {
        addItemsFromTable(dataTable);
    }

    // ---------- When ----------

    @When("the customer adds {int} {string} to the cart")
    public void theCustomerAddsToTheCart(int quantity, String item) {
        world.getCart().addItem(item, quantity);
    }

    @When("the customer adds these items:")
    public void theCustomerAddsTheseItems(DataTable dataTable) {
        addItemsFromTable(dataTable);
    }

    @When("the customer attempts to add {int} {string} to the cart")
    public void theCustomerAttemptsToAdd(int quantity, String item) {
        tryAdd(item, quantity);
    }

    @When("the customer attempts to add {int} more {string} to the cart")
    public void theCustomerAttemptsToAddMore(int quantity, String item) {
        tryAdd(item, quantity);
    }

    @When("the customer removes {string} from the cart")
    public void theCustomerRemoves(String item) {
        world.getCart().removeItem(item);
    }

    @When("the customer views the subtotal")
    public void theCustomerViewsTheSubtotal() {
        // No action needed: the Then step reads getSubtotal() directly.
        // This step exists purely to make the scenario read naturally.
    }

    @When("the customer applies the code {discountCode}")
    public void theCustomerAppliesTheCode(String code) {
        try {
            world.getCart().applyDiscountCode(code);
            world.setLastError(null);
        } catch (RuntimeException e) {
            world.setLastError(e);
        }
    }

    // ---------- Then ----------

    @Then("the cart should contain {int} {string}")
    public void theCartShouldContain(int quantity, String item) {
        assertEquals(quantity, world.getCart().getQuantity(item));
    }

    @Then("the cart should not contain {string}")
    public void theCartShouldNotContain(String item) {
        assertEquals(0, world.getCart().getQuantity(item));
    }

    @Then("the subtotal should be {money}")
    public void theSubtotalShouldBe(double expected) {
        assertEquals(expected, world.getCart().getSubtotal(), 0.001);
    }

    @Then("the discounted subtotal should be {money}")
    public void theDiscountedSubtotalShouldBe(double expected) {
        assertEquals(expected, world.getCart().getDiscountedSubtotal(), 0.001);
    }

    @Then("shipping should cost {money}")
    public void shippingShouldCost(double expected) {
        assertEquals(expected, world.getCart().getShippingCost(), 0.001);
    }

    @Then("the cart should refuse it with {string}")
    public void theCartShouldRefuseItWith(String message) {
        assertNotNull(world.getLastError(), "Expected the cart to raise an error, but it did not");
        assertEquals(message, world.getLastError().getMessage());
    }

    @Then("the cart should refuse it")
    public void theCartShouldRefuseIt() {
        assertNotNull(world.getLastError(), "Expected the cart to raise an error, but it did not");
    }

    // ---------- helpers (kept out of the step methods on purpose: Task 1D
    // says business logic belongs in Cart.java, not in the step classes) ----------

    private void addItemsFromTable(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            String item = row.get("item");
            int quantity = Integer.parseInt(row.get("quantity"));
            world.getCart().addItem(item, quantity);
        }
    }

    private void tryAdd(String item, int quantity) {
        try {
            world.getCart().addItem(item, quantity);
            world.setLastError(null);
        } catch (RuntimeException e) {
            world.setLastError(e);
        }
    }
}
