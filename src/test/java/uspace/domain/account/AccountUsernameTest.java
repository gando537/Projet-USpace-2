package uspace.domain.account;

import org.junit.jupiter.api.Test;
import uspace.domain.exceptions.MissingParameterException;
import static org.junit.jupiter.api.Assertions.*;

class AccountUsernameTest {

    @Test
    void givenNull_whenCreate_thenThrowMissingParameter() {
        assertThrows(MissingParameterException.class, () -> new AccountUsername(null));
    }

    @Test
    void givenBlank_whenCreate_thenThrowMissingParameter() {
        assertThrows(MissingParameterException.class, () -> new AccountUsername("  "));
    }

    @Test
    void givenValueWithSpaces_whenCreate_thenTrimAndKeepValue() {
        AccountUsername u = new AccountUsername("  johndoe  ");
        assertEquals("johndoe", u.toString());
    }

    @Test
    void givenSameValue_whenEquals_thenTrue_andSameHash() {
        AccountUsername u1 = new AccountUsername("alice");
        AccountUsername u2 = new AccountUsername("alice");
        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());
    }
}