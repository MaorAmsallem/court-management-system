package exceptions;

public class ObjectDoesNotExistException extends Exception {
    public ObjectDoesNotExistException(String objectType, String identifier) {
        super(objectType + " with ID " + identifier + " does not exist in the system.");
    }
}
