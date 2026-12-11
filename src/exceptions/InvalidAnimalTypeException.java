package exceptions;

// Thrown when the animal type is not bird, reptile or mammal
public class InvalidAnimalTypeException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidAnimalTypeException(String message) {
        super(message);
    }
}
