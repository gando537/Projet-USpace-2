package uspace.domain.account;

import org.junit.jupiter.api.Test;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.itinerary.planet.PlanetName;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    void givenValidFields_whenCreate_thenFieldsAreSet() {
        Account a = new Account(new AccountUsername("johndoe"), new PlanetName("Earth"));
        assertEquals("johndoe", a.getUsername().toString());
        assertEquals("Earth", a.getHomePlanetName().toString());
        assertTrue(a.getBookingIds().isEmpty());
    }

    @Test
    void givenNoBooking_whenAddBooking_thenAddedOnce() {
        Account a = new Account(new AccountUsername("johndoe"), new PlanetName("Earth"));
        a.addBookingIds(new BookingId("B1"));
        assertEquals(1, a.getBookingIds().size());
        assertEquals(List.of(new BookingId("B1")), a.getBookingIds());
    }

    @Test
    void givenExistingBooking_whenAddSameBooking_thenNoDuplicate() {
        Account a = new Account(new AccountUsername("johndoe"), new PlanetName("Earth"));
        a.addBookingIds(new BookingId("B1"));
        a.addBookingIds(new BookingId("B1"));
        assertEquals(1, a.getBookingIds().size());
        assertEquals(List.of(new BookingId("B1")), a.getBookingIds());
    }
}