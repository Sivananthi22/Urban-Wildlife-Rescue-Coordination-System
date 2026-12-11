package validation;

import exceptions.RescueSystemException;

// Abstraction: every validator checks one kind of item and throws an exception if it is wrong
public interface Validator<T> {
    void validate(T item) throws RescueSystemException;
}
