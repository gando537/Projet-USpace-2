package uspace.domain.cruise.itinerary.planet.excursion.exceptions;

public class ExcursionAlreadyExistsException extends RuntimeException {
    public ExcursionAlreadyExistsException() {
        super("Excursion already exists in the cruise itinerary.");
    }
}