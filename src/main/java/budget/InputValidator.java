// File: InputValidator.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: Checks what the user types before the app uses it
package budget;

public class InputValidator {

    // Turns the Amount box text into a number, or throws a friendly error
    public static double parseAmount(String text) throws InvalidAmountException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidAmountException("Please enter an amount.");
        }
        // Allow "$25" or "1,000" by removing $ and commas
        String cleaned = text.trim().replace("$", "").replace(",", "");
        double amount;
        try {
            amount = Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Amount must be a number, like 25 or 12.50.");
        }
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0.");
        }
        return amount;
    }

    // Makes sure a text box isn't empty
    public static String requireText(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a " + fieldName + ".");
        }
        return text.trim();
    }
}