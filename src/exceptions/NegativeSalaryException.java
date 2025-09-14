package exceptions;

public class NegativeSalaryException extends Exception {
    public NegativeSalaryException() {
        super("Salary cannot be negative.");
    }
}
