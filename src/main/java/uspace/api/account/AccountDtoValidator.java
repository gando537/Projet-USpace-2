package uspace.api.account;

import uspace.application.account.dtos.AccountDto;
import uspace.domain.exceptions.MissingParameterException;

public class AccountDtoValidator {
    public void validate(AccountDto dto){
        if (dto == null) {
            throw new MissingParameterException("account");
        }
        if (dto.username == null || dto.username.isBlank()) {
            throw new MissingParameterException("username");
        }
        if (dto.homePlanet == null || dto.homePlanet.isBlank()) {
            throw new MissingParameterException("homePlanet");
        }
    }
}
