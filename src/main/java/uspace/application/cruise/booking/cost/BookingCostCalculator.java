package uspace.application.cruise.booking.cost;

import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.dateTime.CruiseDateTime;

import java.math.BigDecimal;

public interface BookingCostCalculator {
    BigDecimal compute(CruiseId cruiseId, CruiseDateTime departureDateTime, Booking booking);
}
