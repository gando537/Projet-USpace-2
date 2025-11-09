package uspace.application.cruise.booking;

import jakarta.inject.Inject;
import uspace.application.account.AccountService;
import uspace.application.cruise.booking.dtos.BookingDto;
import uspace.application.cruise.booking.dtos.BookingIdDto;
import uspace.application.cruise.booking.dtos.newBooking.NewBookingDto;
import uspace.application.utils.dateTimeParser.LocalDateTimeParser;
import uspace.domain.account.AccountRepository;
import uspace.domain.account.AccountUsername;
import uspace.domain.account.exceptions.AccountNotFoundException;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.booking.BookingFactory;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.booking.exceptions.BookingNotFoundException;
import uspace.domain.cruise.booking.newBooking.NewBooking;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;

import java.time.LocalDateTime;
import uspace.application.cruise.booking.cost.BookingCostCalculator;

public class BookingService {

    private final CruiseRepository cruiseRepository;
    private final BookingFactory bookingFactory;
    private final BookingAssembler bookingAssembler;
    private final LocalDateTimeParser localDateTimeParser;
    private final BookingCostCalculator costCalculator;
    private final AccountService accountService;
    private final AccountRepository accountRepository;

    @Inject
    public BookingService(CruiseRepository cruiseRepository, BookingFactory bookingFactory, BookingAssembler bookingAssembler,
                          LocalDateTimeParser localDateTimeParser,
                          BookingCostCalculator costCalculator, AccountService accountService, AccountRepository accountRepository) {
        this.cruiseRepository = cruiseRepository;
        this.bookingFactory = bookingFactory;
        this.bookingAssembler = bookingAssembler;
        this.localDateTimeParser = localDateTimeParser;
        this.costCalculator = costCalculator;
        this.accountService = accountService;
        this.accountRepository = accountRepository;
    }

    public BookingIdDto createBooking(String cruiseId, NewBookingDto newBookingDto) {

        if (accountRepository.findByUsername(new AccountUsername(newBookingDto.accountUsername)) == null){
            throw new AccountNotFoundException();
        }
        Cruise cruise = findCruiseById(cruiseId);

        LocalDateTime bookingDateTime = localDateTimeParser.parse(newBookingDto.bookingDateTime);

        NewBooking newBooking = bookingAssembler.toNewBooking(newBookingDto, bookingDateTime);
        Booking booking = bookingFactory.create(newBooking);

        //snapshot du coût AVANT d’enregistrer (et avant tout futur changement de tarifs)
        booking.setCostOnce(
                costCalculator.compute(new CruiseId(cruiseId), cruise.getDepartureDateTime(), booking)
        );

        cruise.processBooking(booking);
        cruiseRepository.save(cruise);

        if (newBookingDto.accountUsername != null && !newBookingDto.accountUsername.isBlank()) {
            accountService.linkBooking(newBookingDto.accountUsername, booking.getId().toString());
        }

        return new BookingIdDto(booking.getId().toString());
    }

    public BookingDto findBooking(String cruiseId, String bookingIdStr) {
        Cruise cruise = findCruiseById(cruiseId);

        BookingId bookingId = new BookingId(bookingIdStr);
        Booking booking = cruise.findBookingById(bookingId);
        if (booking == null) {
            throw new BookingNotFoundException();
        }

        return bookingAssembler.toDto(cruiseId, booking);
    }

    private Cruise findCruiseById(String cruiseId) {
        Cruise cruise = cruiseRepository.findById(new CruiseId(cruiseId));
        if (cruise == null) {
            throw new CruiseNotFoundException();
        }
        return cruise;
    }
}
