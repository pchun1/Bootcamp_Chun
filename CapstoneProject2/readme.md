# OngiPOS

OngiPOS is a Java point-of-sale terminal for a Korean BBQ restaurant. I built it for my Year Up United Application Development capstone, drawing on my experience bartending at MOA. I started with a question: what would an employee need the app to do during a dinner shift?

## Getting started

1. Open the project in IntelliJ IDEA as a Maven project.
2. Set the project SDK to **Java 17** and let Maven load the dependencies from `pom.xml`.
3. Run `org.example.Main`. The app runs in the console and uses a desktop dialog for password entry.
4. Sign in with a demo employee account. To demonstrate a discount or refund, have the demo manager credentials on hand too.

## Features

- **Dine-in and takeout:** Seat guests at a table, check restaurant status, and move between active dine-in and pending takeout orders.
- **Customizable menu:** Start with a signature grill set or order kitchen dishes, sides, and drinks. Change selections or quantities before checkout.
- **Checkout and discounts:** Employees can check out orders with simulated cash or card payments. A manager can authorize a percentage or fixed-dollar discount.
- **Transaction history and refunds:** Review completed sales, issue manager-approved full or partial refunds, and see the remaining refundable balance.

## Quick demo

1. Open a table for two and add an **ONGI House Signature** grill set. Remove the pork belly and watch the price update.
2. Return to the main menu without canceling the order. Start a takeout order, add an item, and leave it pending. Reopen the dine-in table to see that its order is still there.
3. Apply a manager-approved discount, check out, and review the sale receipt.
4. Open the sale in **Transaction history** and issue a partial refund. Check the updated refundable balance and confirm the original sale is still intact.

## Project structure

| Package | Responsibility |
| --- | --- |
| `restaurant` | Menu catalog, table capacity, and seating |
| `product` | Menu items, grill sets, add-ons, and item-specific pricing |
| `order` | Orders, line items, discounts, and refunds |
| `user` | Employee login and manager authorization |
| `filemanager` | Formatting and saving sale and refund receipts |
| `ui` | Console menus and input |

I kept `Table` separate from `Order` so dine-in can track seating while takeout still uses the same order model. Signature presets reuse `GrillSet` and its pricing rules instead of needing a separate class for each preset.

See the [UML diagram](docs/architecture.png) or its [editable Mermaid source](docs/architecture.mmd).

## Capstone scope

Payments and refunds are simulated. Sales receipts are saved in `receipts/`, and refund receipts go in `receipts/refunds/`. Those files stay on disk, but open orders and in-app transaction history don’t carry over after the app restarts. Loading past transactions across shifts would be my next improvement.

I tested the main workflows manually in IntelliJ.
