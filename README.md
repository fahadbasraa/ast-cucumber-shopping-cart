# Shopping Cart — Cucumber BDD (AST Lab, Part A)

A small `shop.Cart` system under test, specified in Gherkin and driven by Cucumber 7 + JUnit 5.
No Spring, no database, no browser.

## Requirements
- Java 17+ (JDK)
- Maven 3.8+
- Internet access the first time you run it (Maven downloads Cucumber/JUnit from Maven Central)

## Project layout
```
cart-cucumber/
├── pom.xml
├── README.md
└── src/
    ├── main/java/shop/Cart.java                 # business logic (SUT)
    └── test/
        ├── java/shop/
        │   ├── runner/RunCucumberTest.java      # JUnit 5 Suite that runs Cucumber
        │   └── steps/
        │       ├── World.java                    # shared state (picocontainer)
        │       └── CartSteps.java                # step definitions + hooks + param types
        └── resources/
            ├── features/cart.feature             # Gherkin scenarios
            └── junit-platform.properties         # defaults (glue, tags, reporting)
```

## How to run

Run everything:
```
mvn test
```

### Run by tag (Task 2E)
```
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@regression"
mvn test -Dcucumber.filter.tags="@negative"
mvn test -Dcucumber.filter.tags="not @negative"
```

## Reports (Task 2F)
After `mvn test`:
- HTML: `target/cucumber-report/cucumber.html`  (open in a browser)
- JSON: `target/cucumber-report/cucumber.json`

## Screenshots to capture for submission
1. First `mvn test` BEFORE writing step bodies — the undefined-step snippets Cucumber prints (Task 1C).
2. `mvn test` with all scenarios passing.
3. One tag run, e.g. `mvn test -Dcucumber.filter.tags="@smoke"`.

## The rules implemented (Cart.java)
| Area | Rule |
|---|---|
| Catalogue | Pen $2, Notebook $5, Backpack $40, Headphones $60 |
| Quantity | Min 1 (`"Quantity must be at least 1"`); max 10 per item |
| SAVE10 | 10% off any subtotal |
| SAVE20 | 20% off, only when subtotal >= $100 |
| Invalid code | `"Invalid code"` |
| Shipping | $5, free when discounted subtotal >= $50 |
