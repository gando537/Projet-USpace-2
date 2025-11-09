package uspace.application.cruise.booking.cost;

import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.cabin.CabinType;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/** Table des prix par croisière (modifiable facilement en changeant ces maps). */
public final class CruisePriceTable {

    private static final Map<String, Map<CabinType, BigDecimal>> TABLE = new HashMap<>();

    static {
        // JUPITER_MOONS_EXPLORATION_2085
        Map<CabinType, BigDecimal> jupiter = new EnumMap<>(CabinType.class);
        jupiter.put(CabinType.STANDARD, new BigDecimal("1000.00"));
        jupiter.put(CabinType.DELUXE,   new BigDecimal("1999.99"));
        jupiter.put(CabinType.SUITE,    new BigDecimal("4500.00"));
        TABLE.put("JUPITER_MOONS_EXPLORATION_2085", jupiter);
    }

    public static BigDecimal basePrice(CruiseId cruiseId, CabinType type) {
        Map<CabinType, BigDecimal> m = TABLE.getOrDefault(cruiseId.toString(), TABLE.get("JUPITER_MOONS_EXPLORATION_2085"));
        return m.get(type);
    }
}
