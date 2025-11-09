package uspace.domain.cruise.crew;

import jakarta.persistence.Embeddable;
import uspace.domain.cruise.crew.exceptions.InvalidEmployeeIdFormatException;

import java.io.Serializable;

@Embeddable
public class EmployeeId implements Serializable {
    private static final String PATTERN = "^[A-Z]{3}[0-9]{3}$";
    private String value;

    protected EmployeeId() {}

    public EmployeeId(String value) {
        if (value == null || !value.matches(PATTERN)) {
            throw new InvalidEmployeeIdFormatException();
        }
        this.value = value;
    }

    @Override
    public String toString() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmployeeId)) return false;
        return value.equals(((EmployeeId) o).value);
    }

    @Override
    public int hashCode() { return value.hashCode(); }
}
