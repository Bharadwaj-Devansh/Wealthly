package wealthly.exception;

/**
 * CUSTOM EXCEPTION
 * ----------------
 * Our own exception class. It is thrown whenever the user enters a wrong amount,
 * for example: -500, 0, or "abc".
 *
 * It "extends Exception", so it is a CHECKED exception. This means Java forces
 * every method that can throw it to either catch it (try-catch) or declare it
 * using "throws InvalidAmountException".
 */
public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}
