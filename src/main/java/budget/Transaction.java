// File: Transaction.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: Superclass for all income and expense records
package budget;

import java.time.LocalDate;

public abstract class Transaction {

    private double amount;
    private String description;
    private String category;
    private LocalDate date;

    public Transaction(double amount, String description,
                       String category, LocalDate date) {
        this.amount = amount;
        this.description = description;
        this.category = category;
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public abstract double getSignedAmount();

    public abstract String getType();

    public String toFileLine() {
        String descriptionEncoded = java.util.Base64.getEncoder()
                .encodeToString(description.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        String categoryEncoded = java.util.Base64.getEncoder()
                .encodeToString(category.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        return getType() + "," + amount + "," +
                descriptionEncoded + "," + categoryEncoded + "," + date;
    }
}
