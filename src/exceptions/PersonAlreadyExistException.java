package exceptions;

public class PersonAlreadyExistException extends RuntimeException {
    public PersonAlreadyExistException(String firstName, String lastName) {
        super(firstName + " " + lastName + " already exists in the system, will not be added again.");
    }
}