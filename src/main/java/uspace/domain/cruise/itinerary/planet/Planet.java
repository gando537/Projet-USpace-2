package uspace.domain.cruise.itinerary.planet;

import jakarta.persistence.*;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.itinerary.planet.excursion.Excursion;
import uspace.domain.cruise.itinerary.planet.excursion.exceptions.InvalidExcursionException;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Planet {
    @Id
    private PlanetName name;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(
                    name = "localDateTime",
                    column = @Column(name = "arrivalDateTime")
            ),
    })
    private CruiseDateTime arrivalDateTime;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(
                    name = "localDateTime",
                    column = @Column(name = "departureDateTime")
            ),
    })
    private CruiseDateTime departureDateTime;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<Excursion> excursions = new ArrayList<>();

    public Planet() {
    }

    public Planet(PlanetName name, CruiseDateTime arrivalDateTime, CruiseDateTime departureDateTime) {
        this.name = name;
        this.arrivalDateTime = arrivalDateTime;
        this.departureDateTime = departureDateTime;
    }

    public PlanetName getName() {
        return name;
    }

    public CruiseDateTime getArrivalDate() {
        return arrivalDateTime;
    }

    public CruiseDateTime getDepartureDate() {
        return departureDateTime;
    }

    public boolean hasSameNameThan(Planet otherPlanet) {
        return name.equals(otherPlanet.name);
    }

    public boolean arriveBefore(CruiseDateTime dateTime) {
        return arrivalDateTime.isBefore(dateTime);
    }

    public boolean departAfter(CruiseDateTime dateTime) {
        return departureDateTime.isAfter(dateTime);
    }

    public boolean hasSameTimeSlotThan(Planet otherPlanet) {
        return arriveInTimeSlot(otherPlanet) || departInTimeSlot(otherPlanet);
    }

    public int computeExcursionDurationInDays() {
        return arrivalDateTime.calculateDaysBefore(departureDateTime);
    }

    private boolean arriveInTimeSlot(Planet otherPlanet) {
        return !(otherPlanet.arrivalDateTime.isBefore(arrivalDateTime)
                 || otherPlanet.arrivalDateTime.isAfter(departureDateTime));
    }

    private boolean departInTimeSlot(Planet otherPlanet) {
        return !(otherPlanet.departureDateTime.isBefore(arrivalDateTime)
                 || otherPlanet.departureDateTime.isAfter(departureDateTime));
    }

    // ----------------- Ajout méthodes -----------------

    public List<Excursion> getExcursions() {
        return excursions;
    }

    public void addExcursion(Excursion excursion) {
        // début entre arrivée et départ (inclusif) ET fin <= départ
        boolean startsBeforeArrival = excursion.getStartDateTime().isBefore(arrivalDateTime);
        boolean startsAfterDeparture = excursion.getStartDateTime().isAfter(departureDateTime);
        boolean endsAfterDeparture = excursion.computeEndDateTime().isAfter(departureDateTime);

        if (startsBeforeArrival || startsAfterDeparture || endsAfterDeparture) {
            throw new InvalidExcursionException();
        }
        excursions.add(excursion);
    }
}
