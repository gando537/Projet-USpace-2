package uspace.domain.cruise.itinerary.exceptions;

public class PlanetNotFoundException extends RuntimeException {
    public PlanetNotFoundException() {
        super("Planet not found.");
    }
}
