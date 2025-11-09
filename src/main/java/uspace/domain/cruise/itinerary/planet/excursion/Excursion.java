package uspace.domain.cruise.itinerary.planet.excursion;

import jakarta.persistence.*;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.itinerary.planet.excursion.exceptions.InvalidExcursionException;

@Entity
public class Excursion {
    @Id
    private ExcursionName name;

    @Column(nullable = false, length = 2000)
    private String description;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "localDateTime", column = @Column(name = "startDateTime"))
    })
    private CruiseDateTime startDateTime;

    @Column(nullable = false)
    private int durationHours;

    @Column(nullable = false)
    private int capacity;

    public Excursion() {}

    public Excursion(ExcursionName name, String description, CruiseDateTime startDateTime, int durationHours, int capacity) {
        if (durationHours <= 0 || capacity <= 0) {
            throw new InvalidExcursionException();
        }
        this.name = name;
        this.description = description;
        this.startDateTime = startDateTime;
        this.durationHours = durationHours;
        this.capacity = capacity;
    }

    public ExcursionName getName() { return name; }
    public CruiseDateTime getStartDateTime() { return startDateTime; }
    public int getDurationHours() { return durationHours; }
    public int getCapacity() { return capacity; }

    public CruiseDateTime computeEndDateTime() {
        return startDateTime.plusHours(durationHours);
    }

    public boolean hasSameNameThan(Excursion other) {
        return name.equals(other.name);
    }

    public String getDescription() { return description; }

}
