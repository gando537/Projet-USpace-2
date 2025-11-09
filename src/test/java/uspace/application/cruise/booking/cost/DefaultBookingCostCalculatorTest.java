package uspace.application.cruise.booking.cost;

import org.junit.jupiter.api.Test;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.booking.traveler.*;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.dateTime.CruiseDateTime;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DefaultBookingCostCalculatorTest {

    @Test
    void givenDeluxe_1Adult1Child_early8days_then2999_98() {
        Booking booking = new Booking(
                new BookingId(),
                List.of(
                        new AdultTraveler(new TravelerId(), new TravelerName("A"), List.of()),
                        new ChildTraveler(new TravelerId(), new TravelerName("C"), List.of())
                ),
                CabinType.DELUXE,
                new uspace.domain.cruise.dateTime.CruiseDateTime(LocalDateTime.of(2085,1,17,12,0))
        );
        CruiseDateTime departure = new CruiseDateTime(LocalDateTime.of(2085,1,25,12,0));

        BigDecimal cost = new DefaultBookingCostCalculator()
                .compute(new CruiseId("JUPITER_MOONS_EXPLORATION_2085"), departure, booking);

        assertEquals(new BigDecimal("2999.98"), cost);
    }

    @Test
    void givenDeluxe_1Adult1Child_late3days_then5999_97() {
        Booking booking = new Booking(
                new BookingId(),
                List.of(
                        new AdultTraveler(new TravelerId(), new TravelerName("A"), List.of()),
                        new ChildTraveler(new TravelerId(), new TravelerName("C"), List.of())
                ),
                CabinType.DELUXE,
                new uspace.domain.cruise.dateTime.CruiseDateTime(LocalDateTime.of(2085,1,22,12,0))
        );
        CruiseDateTime departure = new CruiseDateTime(LocalDateTime.of(2085,1,25,12,0));

        BigDecimal cost = new DefaultBookingCostCalculator()
                .compute(new CruiseId("JUPITER_MOONS_EXPLORATION_2085"), departure, booking);

        assertEquals(new BigDecimal("5999.97"), cost);
    }
}
