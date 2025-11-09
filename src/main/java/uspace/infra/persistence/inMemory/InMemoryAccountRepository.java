package uspace.infra.persistence.inMemory;

import uspace.domain.account.Account;
import uspace.domain.account.AccountRepository;
import uspace.domain.account.AccountUsername;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountRepository implements AccountRepository {

    private static final Map<AccountUsername, Account> store = new ConcurrentHashMap<>();

    @Override
    public Account findByUsername(AccountUsername username) {
        return store.get(username);
    }

    @Override
    public void save(Account account) {
        store.put(account.getUsername(), account);
    }
}
