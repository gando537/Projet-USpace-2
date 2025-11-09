package uspace.domain.account;

import jakarta.persistence.*;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.itinerary.planet.PlanetName;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "accounts")
public class Account {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "username", nullable = false, updatable = false))
    private AccountUsername username;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "home_planet_name", nullable = false))
    private PlanetName homePlanetName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "account_booking_ids",
            joinColumns = @JoinColumn(name = "username", referencedColumnName = "username"))
    @AttributeOverride(name = "id", column = @Column(name = "booking_id", nullable = false))
    private List<BookingId> bookingIds = new ArrayList<>();

    protected Account() { }

    public Account(AccountUsername username, PlanetName homePlanetName) {
        this.username = username;
        this.homePlanetName = homePlanetName;
    }

    public AccountUsername getUsername() { return username; }
    public PlanetName getHomePlanetName() { return homePlanetName; }
    public List<BookingId> getBookingIds() { return List.copyOf(bookingIds); }

    public void addBookingIds(BookingId id) {
        if (!bookingIds.contains(id)) bookingIds.add(id);
    }
}
