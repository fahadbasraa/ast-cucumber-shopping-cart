Feature: Shopping cart pricing, discounts and shipping
  As an online shopper
  I want to add items to a cart, apply discount codes and see the shipping cost
  So that I know the correct total before I check out

  Background:
    Given an empty cart

  @smoke
  Scenario: Add one item to the cart
    When the customer adds 1 "Pen" to the cart
    Then the cart should contain 1 "Pen"
    And the subtotal should be $2.00

  @smoke
  Scenario: Adding the same item twice increases its quantity
    Given the customer has added 1 "Notebook" to the cart
    When the customer adds 2 "Notebook" to the cart
    Then the cart should contain 3 "Notebook"
    And the subtotal should be $15.00

  @regression
  Scenario: Remove an item from the cart
    Given the customer has added 1 "Backpack" to the cart
    When the customer removes "Backpack" from the cart
    Then the cart should contain 0 "Backpack"
    But the subtotal should be $0.00

  @regression
  Scenario: Empty cart total is zero
    When the customer views the subtotal
    Then the subtotal should be $0.00
    And shipping should cost $5.00

  @regression
  Scenario: Subtotal of mixed items
    When the customer adds these items:
      | item       | quantity |
      | Pen        | 2        |
      | Notebook   | 1        |
      | Headphones | 1        |
    Then the subtotal should be $69.00

  @regression
  Scenario: Shipping is charged below the free threshold
    Given the customer has added 1 "Pen" to the cart
    Then shipping should cost $5.00

  @smoke
  Scenario: Shipping is free at or above the threshold
    Given the customer has added these items:
      | item     | quantity |
      | Backpack | 1        |
      | Notebook | 2        |
    Then the subtotal should be $50.00
    And shipping should cost $0.00

  @negative
  Scenario: Quantity must be at least 1
    When the customer attempts to add 0 "Pen" to the cart
    Then the cart should refuse it with "Quantity must be at least 1"

  @negative
  Scenario: Cannot exceed the 10-unit limit for one item
    Given the customer has added 10 "Pen" to the cart
    When the customer attempts to add 1 more "Pen" to the cart
    Then the cart should refuse it
    And the cart should contain 10 "Pen"

  @negative
  Scenario: A removed item does not reappear in the cart
    Given the customer has added 1 "Headphones" to the cart
    When the customer removes "Headphones" from the cart
    Then the cart should not contain "Headphones"

  @regression
  Scenario Outline: Discount codes and the shipping boundary
    Given the customer has added these items:
      | item   | quantity |
      | <item> | <qty>    |
    When the customer applies the code <code>
    Then the discounted subtotal should be <discounted>
    And shipping should cost <shipping>

    Examples:
      | item       | qty | code   | discounted | shipping |
      | Backpack   | 1   | SAVE10 | $36.00     | $5.00    |
      | Backpack   | 1   | SAVE20 | $40.00     | $5.00    |
      | Headphones | 1   | SAVE20 | $60.00     | $0.00    |
      | Headphones | 2   | SAVE20 | $96.00     | $0.00    |
      | Notebook   | 10  | SAVE10 | $45.00     | $5.00    |
      | Pen        | 1   | SAVE10 | $1.80      | $5.00    |
