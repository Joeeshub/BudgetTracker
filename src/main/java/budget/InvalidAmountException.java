// File: InvalidAmountException.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: Superclass for all income and expense records
package budget;

public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}