package uspace.domain.cruise.itinerary.planet.excursion;

import jakarta.persistence.Embeddable;
import uspace.domain.exceptions.InvalidParameterException;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ExcursionName implements Serializable {
    private String name;

    public ExcursionName() {}

    public ExcursionName(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidParameterException("Invalid excursion name.");
        }
        this.name = value;
    }

    @Override public String toString() { return name; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExcursionName that)) return false;
        return Objects.equals(name, that.name);
    }

    @Override public int hashCode() { return Objects.hash(name); }
}
