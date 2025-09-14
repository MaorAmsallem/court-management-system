package exceptions;

public class FutureDateException extends Exception {
    public FutureDateException() {
        super("Date cannot be in the future.");
    }
}
