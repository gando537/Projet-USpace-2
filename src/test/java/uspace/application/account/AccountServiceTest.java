package uspace.application.account;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.application.account.dtos.AccountDto;
import uspace.domain.account.*;
import uspace.domain.account.exceptions.AccountNotFoundException;
import uspace.domain.account.exceptions.UsernameAlreadyExistsException;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.itinerary.planet.PlanetName;
import uspace.domain.cruise.itinerary.planet.PlanetValidator;

import java.util.List;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock private AccountRepository accountRepository;
    @Mock private AccountAssembler accountAssembler;
    @Mock private PlanetValidator planetValidator;

    private AccountService service;

    @BeforeEach
    void setup() {
        service = new AccountService(accountRepository, planetValidator, accountAssembler);
    }

    @Test
    void givenNewUsername_whenCreate_thenPersist() {
        AccountDto dto = new AccountDto("johndoe", "Earth", emptyList());
        when(planetValidator.isPlanetValid("Earth")).thenReturn(true);
        when(accountRepository.findByUsername(new AccountUsername("johndoe"))).thenReturn(null);

        Account built = new Account(new AccountUsername("johndoe"), new PlanetName("Earth"));
        when(accountAssembler.toDomain(dto)).thenReturn(built);

        service.create(dto);

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());
        Account saved = captor.getValue();
        assertNotNull(saved);
        assertEquals("johndoe", saved.getUsername().toString());
        assertEquals("Earth", saved.getHomePlanetName().toString());
    }

    @Test
    void givenExistingUsername_whenCreate_thenThrowAlreadyExists() {
        AccountDto dto = new AccountDto("johndoe", "Earth", emptyList());
        when(planetValidator.isPlanetValid("Earth")).thenReturn(true);
        when(accountRepository.findByUsername(new AccountUsername("johndoe")))
                .thenReturn(new Account(new AccountUsername("johndoe"), new PlanetName("Earth")));

        assertThrows(UsernameAlreadyExistsException.class, () -> service.create(dto));
        verify(accountRepository, never()).save(any());
    }

    @Test
    void givenExistingAccount_whenGet_thenReturnDto() {
        Account acc = new Account(new AccountUsername("alice"), new PlanetName("Mars"));
        acc.addBookingIds(new BookingId("B1"));
        when(accountRepository.findByUsername(new AccountUsername("alice"))).thenReturn(acc);

        AccountDto expected = new AccountDto("alice", "Mars", List.of("B1"));
        when(accountAssembler.toDto(acc)).thenReturn(expected);

        AccountDto out = service.get("alice");

        assertEquals("alice", out.username);
        assertEquals("Mars", out.homePlanet);
        assertEquals(1, out.bookingIds.size());
        assertEquals("B1", out.bookingIds.get(0));
    }

    @Test
    void givenMissingAccount_whenGet_thenThrowNotFound() {
        when(accountRepository.findByUsername(new AccountUsername("missing"))).thenReturn(null);

        assertThrows(AccountNotFoundException.class, () -> service.get("missing"));
        verify(accountAssembler, never()).toDto(any());
    }

    @Test
    void givenExistingAccount_whenLinkBooking_thenPersistWithBookingId() {
        Account acc = new Account(new AccountUsername("alice"), new PlanetName("Mars"));
        when(accountRepository.findByUsername(new AccountUsername("alice"))).thenReturn(acc);

        service.linkBooking("alice", "B42");

        assertTrue(acc.getBookingIds().contains(new BookingId("B42")));
        verify(accountRepository).save(acc);
    }
}