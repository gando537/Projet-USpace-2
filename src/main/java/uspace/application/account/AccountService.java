package uspace.application.account;

import jakarta.inject.Inject;
import uspace.application.account.dtos.AccountDto;
import uspace.domain.account.Account;
import uspace.domain.account.AccountRepository;
import uspace.domain.account.AccountUsername;
import uspace.domain.account.exceptions.AccountNotFoundException;
import uspace.domain.account.exceptions.UsernameAlreadyExistsException;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.itinerary.planet.PlanetValidator;
import uspace.domain.cruise.itinerary.planet.exceptions.InvalidPlanetException;

public class AccountService {

    private final AccountRepository accountRepository;
    private final PlanetValidator planetValidator;
    private final AccountAssembler accountAssembler;

    @Inject
    public AccountService(AccountRepository accountRepository, PlanetValidator planetValidator, AccountAssembler accountAssembler) {
        this.accountRepository = accountRepository;
        this.planetValidator = planetValidator;
        this.accountAssembler = accountAssembler;
    }

    public void create(AccountDto dto){
        if (!planetValidator.isPlanetValid(dto.homePlanet)){
            throw new InvalidPlanetException();
        }

        AccountUsername username = new AccountUsername(dto.username);
        if (accountRepository.findByUsername(username) != null) {
            throw new UsernameAlreadyExistsException();
        }

        Account account = accountAssembler.toDomain(dto);
        accountRepository.save(account);
    }

    public AccountDto get(String username){
        Account account = accountRepository.findByUsername(new AccountUsername(username));
        if (account == null) {
            throw new AccountNotFoundException();
        }
        return accountAssembler.toDto(account);
    }

    public void linkBooking(String username, String bookingId) {
        Account account = accountRepository.findByUsername(new AccountUsername(username));
        if (account == null) {
            throw new AccountNotFoundException();
        }
        account.addBookingIds(new BookingId(bookingId));
        accountRepository.save(account);
    }
}
