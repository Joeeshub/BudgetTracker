// File: BudgetManager.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: Holds the list of transactions and calculates totals, filters and sorts
package budget;

import java.util.ArrayList;
import java.util.Comparator;

public class BudgetManager {

    private ArrayList<Transaction> transactions;

    public BudgetManager() {
        transactions = new ArrayList<>();
    }

    public void add(Transaction t) {
        if (t != null) {
            transactions.add(t);
        }
    }

    public void remove(Transaction t) {
        transactions.remove(t);
    }

    public ArrayList<Transaction> getAll() {
        return new ArrayList<>(transactions);
    }

    public double getBalance() {
        double balance = 0;

        for (Transaction t : transactions) {
            balance += t.getSignedAmount();
        }

        return balance;
    }

    public double getTotalIncome() {
        double total = 0;

        for (Transaction t : transactions) {
            if (t instanceof Income) {
                total += t.getAmount();
            }
        }

        return total;
    }

    public double getTotalExpenses() {
        double total = 0;

        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                total += t.getAmount();
            }
        }

        return total;
    }

    public ArrayList<Transaction> getByType(String type) {
        ArrayList<Transaction> results = new ArrayList<>();

        for (Transaction t : transactions) {
            if (t.getType().equalsIgnoreCase(type)) {
                results.add(t);
            }
        }

        return results;
    }

    public double getTotalByCategory(String category) {
        double total = 0;

        for (Transaction t : transactions) {
            if (t instanceof Expense &&
                    t.getCategory().equalsIgnoreCase(category)) {
                total += t.getAmount();
            }
        }

        return total;
    }

    public void sortByDate() {
        transactions.sort(Comparator.comparing(Transaction::getDate));
    }

    public void sortByAmount() {
        transactions.sort(Comparator.comparingDouble(Transaction::getAmount));
    }
}
