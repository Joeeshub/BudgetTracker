// File: Expense.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: A transaction that takes money away from the balance
package budget;

import java.time.LocalDate;

public class Expense extends Transaction {

    public Expense(double amount, String description,
                   String category, LocalDate date) {
        super(amount, description, category, date);
    }

    @Override
    public double getSignedAmount() {
        return -getAmount();
    }

    @Override
    public String getType() {
        return "Expense";
    }

    @Override
    public String toString() {
        return "Expense: " + getDescription() +
                " | $" + getAmount() +
                " | " + getCategory() +
                " | " + getDate();
    }
}
