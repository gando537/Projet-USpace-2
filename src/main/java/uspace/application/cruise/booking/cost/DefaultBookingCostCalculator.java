package uspace.application.cruise.booking.cost;

import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.booking.traveler.Traveler;
import uspace.domain.cruise.booking.traveler.TravelerCategory;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.dateTime.CruiseDateTime;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class DefaultBookingCostCalculator implements BookingCostCalculator {

    private static final RoundingMode MONEY_RND = RoundingMode.HALF_EVEN;
    private static final BigDecimal CHILD_REBATE = new BigDecimal("0.5");

    private final Map<CruiseId, Map<CabinType, BigDecimal>> basePricesByCruise;
    private final BigDecimal lateFactor;  // ex: 1.5
    private final int earlyThresholdDays; // ex: 7

    public DefaultBookingCostCalculator() {
        this(buildDefaultTable(), new BigDecimal("1.5"), 7);
    }

    public DefaultBookingCostCalculator(
            Map<CruiseId, Map<CabinType, BigDecimal>> basePricesByCruise,
            BigDecimal lateFactor,
            int earlyThresholdDays
    ) {
        this.basePricesByCruise = basePricesByCruise;
        this.lateFactor = lateFactor;
        this.earlyThresholdDays = earlyThresholdDays;
    }

    private static Map<CruiseId, Map<CabinType, BigDecimal>> buildDefaultTable() {
        Map<CabinType, BigDecimal> jupiter = new EnumMap<>(CabinType.class);
        jupiter.put(CabinType.STANDARD, new BigDecimal("1000.00"));
        jupiter.put(CabinType.DELUXE,   new BigDecimal("1999.99"));
        jupiter.put(CabinType.SUITE,    new BigDecimal("4500.00"));

        Map<CruiseId, Map<CabinType, BigDecimal>> map = new HashMap<>();
        map.put(new CruiseId("JUPITER_MOONS_EXPLORATION_2085"), jupiter);
        return map;
    }

    @Override
    public BigDecimal compute(CruiseId cruiseId, CruiseDateTime cruiseDeparture, Booking booking) {
        Map<CabinType, BigDecimal> table = basePricesByCruise.get(cruiseId);
        if (table == null) return BigDecimal.ZERO.setScale(2, MONEY_RND);

        BigDecimal base = table.get(booking.getCabinType());
        if (base == null) return BigDecimal.ZERO.setScale(2, MONEY_RND);

        boolean isEarly = booking.getBookingDateTime().calculateDaysBefore(cruiseDeparture) >= earlyThresholdDays;

        BigDecimal total = BigDecimal.ZERO;
        for (Traveler t : booking.getTravelers()) {
            BigDecimal person = base;
            if (isEarly && t.getCategory() == TravelerCategory.CHILD) {
                person = person.multiply(CHILD_REBATE); // 1999.99 * 0.5 = 999.995 (pas d’arrondi ici)
            }
            total = total.add(person);
        }

        if (!isEarly) {
            total = total.multiply(lateFactor); // ex: * 1.5
        }

        // Arrondi final en HALF_EVEN → 2999.985 -> 2999.98 (attendu)
        return total.setScale(2, MONEY_RND);
    }
}
