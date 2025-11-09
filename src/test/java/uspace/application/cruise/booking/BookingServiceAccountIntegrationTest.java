package uspace.application.cruise.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.application.account.AccountService;
import uspace.application.cruise.booking.cost.BookingCostCalculator;
import uspace.application.cruise.booking.dtos.BookingIdDto;
import uspace.application.cruise.booking.dtos.newBooking.NewBookingDto;
import uspace.application.cruise.booking.dtos.newBooking.NewBookingTravelerDto;
import uspace.application.utils.dateTimeParser.LocalDateTimeParser;
import uspace.domain.account.Account;
import uspace.domain.account.AccountRepository;
import uspace.domain.account.AccountUsername;
import uspace.domain.account.exceptions.AccountNotFoundException;
import uspace.domain.cruise.*;
import uspace.domain.cruise.booking.*;
import uspace.domain.cruise.booking.newBooking.NewBooking;
import uspace.domain.cruise.booking.newBooking.NewBookingTraveler;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.itinerary.planet.PlanetName;
import uspace.domain.exceptions.MissingParameterException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceAccountIntegrationTest {

    private static final String CRUISE_ID = "JUPITER_MOONS_EXPLORATION_2085";

    @Mock private CruiseRepository cruiseRepository;
    @Mock private BookingFactory bookingFactory;
    @Mock private BookingAssembler bookingAssembler;
    @Mock private LocalDateTimeParser localDateTimeParser;
    @Mock private BookingCostCalculator costCalculator;
    @Mock private AccountRepository accountRepository;
    @Mock private AccountService accountService;

    @Mock private Cruise cruise;
    @Mock private Booking booking;

    private BookingService service;

    @BeforeEach
    void setup() {
        service = new BookingService(cruiseRepository, bookingFactory, bookingAssembler, localDateTimeParser, costCalculator, accountService, accountRepository);

    }

    private NewBookingDto validDto() {
        NewBookingDto dto = new NewBookingDto();
        dto.accountUsername = "johndoe";
        dto.cabinType = "DELUXE";
        dto.bookingDateTime = "2085-01-17T12:00";
        dto.travelers = List.of(new NewBookingTravelerDto("A", "adult"));
        return dto;
    }

    @Test
    void givenMissingAccountUsername_whenCreateBooking_thenThrowMissingParameter() {
        NewBookingDto dto = validDto();
        dto.accountUsername = "  ";

        assertThrows(MissingParameterException.class, () -> service.createBooking(CRUISE_ID, dto));
    }

    @Test
    void givenUnknownAccount_whenCreateBooking_thenThrowAccountNotFound() {
        NewBookingDto dto = validDto();
        when(accountRepository.findByUsername(new AccountUsername("johndoe"))).thenReturn(null);

        assertThrows(AccountNotFoundException.class, () -> service.createBooking(CRUISE_ID, dto));
    }

    @Test
    void givenExistingAccount_whenCreateBooking_thenLinkBookingIsCalled() {
        NewBookingDto dto = validDto();
        when(accountRepository.findByUsername(new AccountUsername("johndoe"))).thenReturn(new Account(new AccountUsername("johndoe"), new PlanetName("Earth")));
        when(localDateTimeParser.parse(dto.bookingDateTime)).thenReturn(LocalDateTime.of(2085,1,17,12,0));
        when(bookingAssembler.toNewBooking(eq(dto), any())).thenReturn(
                new NewBooking(
                        CabinType.DELUXE.name(),
                        List.of(new NewBookingTraveler("A", "adult")),
                        LocalDateTime.of(2085,1,17,12,0),
                        "johndoe"
                )
        );
        when(cruiseRepository.findById(new CruiseId(CRUISE_ID))).thenReturn(cruise);
        when(cruise.getDepartureDateTime()).thenReturn(new CruiseDateTime(LocalDateTime.of(2085,1,25,12,0)));
        when(costCalculator.compute(any(), any(), any())).thenReturn(new BigDecimal("1000.00"));
        when(booking.getId()).thenReturn(new BookingId("BID"));
        when(bookingFactory.create(any())).thenReturn(booking);

        BookingIdDto out = service.createBooking(CRUISE_ID, dto);

        verify(accountService).linkBooking("johndoe", "BID");
        verify(cruiseRepository).save(cruise);
        assertEquals("BID", out.id);
    }
}