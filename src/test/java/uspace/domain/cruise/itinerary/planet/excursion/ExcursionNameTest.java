package uspace.domain.cruise.itinerary.planet.excursion;

import org.junit.jupiter.api.Test;
import uspace.domain.exceptions.InvalidParameterException;

import static org.junit.jupiter.api.Assertions.*;

class ExcursionNameTest {

    @Test
    void givenNull_whenCreate_thenThrowInvalidParameterException() {
        assertThrows(InvalidParameterException.class, () -> new ExcursionName(null));
    }

    @Test
    void givenBlank_whenCreate_thenThrowInvalidParameterException() {
        assertThrows(InvalidParameterException.class, () -> new ExcursionName("   "));
    }

    @Test
    void givenValidName_whenCreate_thenToStringReturnsName() {
        ExcursionName name = new ExcursionName("E1");
        assertEquals("E1", name.toString());
    }

    @Test
    void whenTwoNamesHaveSameValue_thenEqualsAndHashCodeMatch() {
        ExcursionName a = new ExcursionName("E1");
        ExcursionName b = new ExcursionName("E1");
        ExcursionName c = new ExcursionName("E2");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }
}
