// File: InvalidAmountException.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: Custom error used when the user types a bad amount
package budget;

public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}