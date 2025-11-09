package uspace.domain.cruise.itinerary;

import jakarta.persistence.*;
import uspace.domain.cruise.itinerary.exceptions.InvalidPlanetDateException;
import uspace.domain.cruise.itinerary.exceptions.PlanetAlreadyExistsException;
import uspace.domain.cruise.itinerary.planet.Planet;
import uspace.domain.cruise.itinerary.planet.PlanetName;
import uspace.domain.cruise.itinerary.planet.excursion.Excursion;
import uspace.domain.cruise.itinerary.planet.excursion.exceptions.ExcursionAlreadyExistsException;
import uspace.domain.cruise.itinerary.exceptions.PlanetNotFoundException;

import java.util.List;

@Entity
public class Itinerary {
    @Id
    private ItineraryId id;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<Planet> planets;
    private int minimalDaysForPlanetExcursion;

    public Itinerary() {
    }

    public Itinerary(ItineraryId id, List<Planet> planets, int minimalDaysForPlanetExcursion) {
        this.id = id;
        this.planets = planets;
        this.minimalDaysForPlanetExcursion = minimalDaysForPlanetExcursion;
    }

    public List<Planet> getPlanets() {
        return planets;
    }

    public void addPlanet(Planet newPlanet) {
        if (containsPlanetName(newPlanet)) {
            throw new PlanetAlreadyExistsException();
        }

        if (isPlanetExcursionLessThanMinimalDays(newPlanet) || containsPlanetWithSameTimeSlot(newPlanet)) {
            throw new InvalidPlanetDateException();
        }

        planets.add(newPlanet);
    }

    private boolean containsPlanetName(Planet newPlanet) {
        return planets.stream().anyMatch(newPlanet::hasSameNameThan);
    }

    private boolean isPlanetExcursionLessThanMinimalDays(Planet newPlanet) {
        return newPlanet.computeExcursionDurationInDays() < minimalDaysForPlanetExcursion;
    }

    private boolean containsPlanetWithSameTimeSlot(Planet newPlanet) {
        return planets.stream().anyMatch(newPlanet::hasSameTimeSlotThan);
    }

    // ----------------- Ajout méthodes -----------------

    public void addExcursionToPlanet(PlanetName planetName, Excursion excursion) {
        Planet planet = findPlanetByNameOrThrow(planetName);

        if (containsExcursionWithSameName(excursion)) {
            throw new ExcursionAlreadyExistsException();
        }

        planet.addExcursion(excursion); // vérifie la fenêtre temporelle
    }

    private Planet findPlanetByNameOrThrow(PlanetName name) {
        return planets.stream()
                .filter(p -> p.getName().equals(name))
                .findFirst()
                .orElseThrow(PlanetNotFoundException::new);
    }

    private boolean containsExcursionWithSameName(Excursion excursion) {
        return planets.stream()
                .flatMap(p -> p.getExcursions().stream())
                .anyMatch(excursion::hasSameNameThan);
    }
}
