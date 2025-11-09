package uspace.application.cruise.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import uspace.application.account.AccountService;
import uspace.application.cruise.booking.cost.BookingCostCalculator;
import uspace.application.cruise.booking.dtos.BookingIdDto;
import uspace.application.cruise.booking.dtos.newBooking.NewBookingDto;
import uspace.application.cruise.booking.dtos.newBooking.NewBookingTravelerDto;
import uspace.application.utils.dateTimeParser.LocalDateTimeParser;
import uspace.domain.account.Account;
import uspace.domain.account.AccountRepository;
import uspace.domain.account.AccountUsername;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.booking.BookingFactory;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.exceptions.MissingParameterException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceCostTest {

    private BookingService service;

    private final CruiseRepository cruiseRepo = mock(CruiseRepository.class);
    private final BookingFactory bookingFactory =
            spy(new BookingFactory(new uspace.domain.cruise.booking.traveler.TravelerFactory()));
    private final BookingAssembler assembler = new BookingAssembler(new BookingTravelerAssembler());
    private final LocalDateTimeParser parser =
            new LocalDateTimeParser(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    private final BookingCostCalculator costCalc = mock(BookingCostCalculator.class);
    private final Cruise cruise = mock(Cruise.class);
    private final AccountService accountService = mock(AccountService.class);
    private final AccountRepository accountRepository = mock(AccountRepository.class);

    @BeforeEach
    void setup() {
        service = new BookingService(
                cruiseRepo, bookingFactory, assembler, parser, costCalc, accountService, accountRepository);

        when(cruiseRepo.findById(new CruiseId("CID"))).thenReturn(cruise);
        when(cruise.getDepartureDateTime())
                .thenReturn(new CruiseDateTime(LocalDateTime.of(2085, 1, 25, 12, 0)));
    }

    private NewBookingDto newDto(String accountUsername, String cabin, String when, List<NewBookingTravelerDto> travelers) {
        NewBookingDto dto = new NewBookingDto();
        dto.accountUsername = accountUsername;
        dto.cabinType = cabin;
        dto.bookingDateTime = when;
        dto.travelers = travelers;
        return dto;
    }

    @Test
    void givenBooking_whenCreateBooking_thenCostIsComputedAndSetInBooking() {
        NewBookingDto dto = newDto(
                "johndoe",
                "DELUXE",
                "2085-01-17T12:00",
                List.of(
                        new NewBookingTravelerDto("A", "ADULT"),
                        new NewBookingTravelerDto("C", "CHILD")
                )
        );
        when(accountRepository.findByUsername(new AccountUsername("johndoe")))
                .thenReturn(new Account(new AccountUsername("johndoe"),
                        new uspace.domain.cruise.itinerary.planet.PlanetName("Earth")));

        BigDecimal expected = new BigDecimal("2999.98");
        when(costCalc.compute(eq(new CruiseId("CID")), any(CruiseDateTime.class), any(Booking.class)))
                .thenReturn(expected);

        BookingIdDto id = service.createBooking("CID", dto);

        assertNotNull(id);
        ArgumentCaptor<Booking> bookingCap = ArgumentCaptor.forClass(Booking.class);
        verify(cruise).processBooking(bookingCap.capture());
        Booking created = bookingCap.getValue();
        assertNotNull(created, "booking should be created");

        assertEquals(0, created.getCost().compareTo(expected));

        verify(costCalc).compute(eq(new CruiseId("CID")), eq(new CruiseDateTime(LocalDateTime.of(2085,1,25,12,0))), eq(created));

        verify(cruiseRepo).save(cruise);

        verify(accountService).linkBooking(eq("johndoe"), eq(created.getId().toString()));
    }

    @Test
    void givenMissingAccountUsername_whenCreate_thenMissingParameter() {
        NewBookingDto dto = newDto(
                "   ",
                "STANDARD",
                "2085-01-20T10:00",
                List.of(new NewBookingTravelerDto("A", "ADULT"))
        );
        assertThrows(MissingParameterException.class, () -> service.createBooking("CID", dto));
        verifyNoInteractions(costCalc, accountService);
        verify(cruiseRepo, never()).save(any());
    }

    @Test
    void givenUnknownAccount_whenCreate_then404AccountNotFound() {
        NewBookingDto dto = newDto(
                "ghost",
                "STANDARD",
                "2085-01-20T10:00",
                List.of(new NewBookingTravelerDto("A", "ADULT"))
        );
        when(accountRepository.findByUsername(new AccountUsername("ghost"))).thenReturn(null);

        assertThrows(uspace.domain.account.exceptions.AccountNotFoundException.class,
                () -> service.createBooking("CID", dto));

        verify(costCalc, never()).compute(any(), any(), any());
        verify(cruise, never()).processBooking(any());
        verify(cruiseRepo, never()).save(any());
        verify(accountService, never()).linkBooking(anyString(), anyString());
    }

    @Test
    void givenExistingAccount_whenCreate_thenBookingIdLinkedToAccount() {
        NewBookingDto dto = newDto(
                "alice",
                "SUITE",
                "2085-01-10T09:00",
                List.of(new NewBookingTravelerDto("A", "ADULT"))
        );
        when(accountRepository.findByUsername(new AccountUsername("alice")))
                .thenReturn(new Account(new AccountUsername("alice"),
                        new uspace.domain.cruise.itinerary.planet.PlanetName("Mars")));

        when(costCalc.compute(any(), any(), any())).thenReturn(new BigDecimal("4500.00"));

        BookingIdDto id = service.createBooking("CID", dto);
        assertNotNull(id);

        ArgumentCaptor<Booking> bookingCap = ArgumentCaptor.forClass(Booking.class);
        verify(cruise).processBooking(bookingCap.capture());
        String bookingId = bookingCap.getValue().getId().toString();

        verify(accountService).linkBooking("alice", bookingId);
        verify(cruiseRepo).save(cruise);
    }

    @Test
    void givenLateBooking_thenCostCalculatorCalledWithSameBookingSnapshot() {
        NewBookingDto dto = newDto(
                "lateuser",
                "STANDARD",
                "2085-01-24T12:00",
                List.of(new NewBookingTravelerDto("A", "ADULT"))
        );
        when(accountRepository.findByUsername(new AccountUsername("lateuser")))
                .thenReturn(new Account(new AccountUsername("lateuser"),
                        new uspace.domain.cruise.itinerary.planet.PlanetName("Earth")));
        when(costCalc.compute(any(), any(), any())).thenReturn(new BigDecimal("1500.00"));

        service.createBooking("CID", dto);

        // on veut vérifier que le Booking passé à compute est EXACTEMENT le même
        // qui sera ensuite passé à processBooking (pas une copie divergente).
        ArgumentCaptor<Booking> capCompute = ArgumentCaptor.forClass(Booking.class);
        ArgumentCaptor<Booking> capProcess = ArgumentCaptor.forClass(Booking.class);

        verify(costCalc).compute(eq(new CruiseId("CID")),
                eq(new CruiseDateTime(LocalDateTime.of(2085,1,25,12,0))),
                capCompute.capture());

        verify(cruise).processBooking(capProcess.capture());

        assertSame(capCompute.getValue(), capProcess.getValue(),
                "The booking used for cost calculation must be the same instance passed to the domain");
    }

    @Test
    void givenVariousCabins_thenCostIsSetWithTwoDecimals() {
        when(accountRepository.findByUsername(new AccountUsername("johndoe")))
                .thenReturn(new Account(new AccountUsername("johndoe"),
                        new uspace.domain.cruise.itinerary.planet.PlanetName("Earth")));
        // force un montant avec > 2 décimales côté calculateur
        when(costCalc.compute(any(), any(), any())).thenReturn(new BigDecimal("1234.56789"));

        NewBookingDto dto = newDto(
                "johndoe",
                CabinType.DELUXE.name(),
                "2085-01-12T08:00",
                List.of(new NewBookingTravelerDto("A", "ADULT"))
        );

        service.createBooking("CID", dto);

        ArgumentCaptor<Booking> bookingCap = ArgumentCaptor.forClass(Booking.class);
        verify(cruise).processBooking(bookingCap.capture());

        // Le Booking doit normaliser le coût à 2 décimales (si ta méthode setCostOnce le fait)
        assertEquals(new BigDecimal("1234.57"), bookingCap.getValue().getCost());
    }
}