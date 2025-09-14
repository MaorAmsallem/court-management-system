package exceptions;

public class ObjectAlreadyExistsException extends Exception {
    public ObjectAlreadyExistsException(String objectType, String identifier) {
        super(objectType + " with ID " + identifier + " already exists in the system.");
    }
}
