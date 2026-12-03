// File: Income.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: A transaction that adds money to the balance
package budget;

import java.time.LocalDate;

public class Income extends Transaction {

    public Income(double amount, String description,
                  String category, LocalDate date) {
        super(amount, description, category, date);
    }

    @Override
    public double getSignedAmount() {
        return getAmount();
    }

    @Override
    public String getType() {
        return "Income";
    }

    @Override
    public String toString() {
        return "Income: " + getDescription() +
                " | $" + getAmount() +
                " | " + getCategory() +
                " | " + getDate();
    }
}
