package uspace.application.account;

import uspace.application.account.dtos.AccountDto;
import uspace.domain.account.Account;
import uspace.domain.account.AccountUsername;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.itinerary.planet.PlanetName;

import java.util.List;

public class AccountAssembler {
    public Account toDomain(AccountDto dto) {
        return new Account(new AccountUsername(dto.username), new PlanetName(dto.homePlanet));
    }

    public AccountDto toDto(Account account) {
        List<String> bookingIds = account.getBookingIds().stream()
                .map(BookingId::toString)
                .toList();
        return new AccountDto(account.getUsername().toString(),
                              account.getHomePlanetName().toString(),
                              bookingIds);
    }

}
