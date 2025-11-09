package uspace.api.account;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import uspace.application.account.dtos.AccountDto;
import uspace.application.account.AccountService;

import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountResourceTest {

    private AccountService service;
    private AccountResource resource;

    @BeforeEach
    void setup() {
        service = mock(AccountService.class);
        resource = new AccountResource(service, new AccountDtoValidator());
    }

    @Test
    void whenPostAccount_thenValidateAndCreate_then201() {
        AccountDto dto = new AccountDto("johndoe", "Earth", null);

        Response r = resource.create(dto);

        verify(service).create(argThat(a ->
            a.username.equals("johndoe") &&
            a.homePlanet.equals("Earth")
        ));
        assertEquals(201, r.getStatus());
    }

    @Test
    void whenGetAccount_then200_andBody() {
        when(service.get("johndoe")).thenReturn(new AccountDto("johndoe", "Earth", java.util.List.of("B1","B2")));

        Response r = resource.get("johndoe");

        assertEquals(200, r.getStatus());
        AccountDto body = (AccountDto) r.getEntity();
        assertEquals("johndoe", body.username);
        assertEquals("Earth", body.homePlanet);
        assertEquals(2, body.bookingIds.size());
    }
}