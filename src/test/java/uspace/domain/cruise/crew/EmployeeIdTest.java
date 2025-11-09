package uspace.domain.cruise.crew;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import uspace.domain.cruise.crew.exceptions.InvalidEmployeeIdFormatException;

class EmployeeIdTest {
    @Test void givenValidId_whenCreate_thenOk() {
        assertDoesNotThrow(() -> new EmployeeId("ABC123"));
    }
    @Test void givenLowercase_whenCreate_thenThrow() {
        assertThrows(InvalidEmployeeIdFormatException.class, () -> new EmployeeId("AbC123"));
    }
    @Test void givenBadPattern_whenCreate_thenThrow() {
        assertThrows(InvalidEmployeeIdFormatException.class, () -> new EmployeeId("AB1234"));
        assertThrows(InvalidEmployeeIdFormatException.class, () -> new EmployeeId("ABCD12"));
        assertThrows(InvalidEmployeeIdFormatException.class, () -> new EmployeeId("ABC12"));
        assertThrows(InvalidEmployeeIdFormatException.class, () -> new EmployeeId("123ABC"));
    }

    @Test
    void equalsAndHashCode_onSameString_areEqual() {
        assertEquals(new EmployeeId("XYZ789"), new EmployeeId("XYZ789"));
        assertEquals(new EmployeeId("XYZ789").hashCode(), new EmployeeId("XYZ789").hashCode());
    }
}
