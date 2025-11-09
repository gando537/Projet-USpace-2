package uspace.infra.persistence.hibernate;

import jakarta.inject.Inject;
import org.hibernate.SessionFactory;
import uspace.domain.account.Account;
import uspace.domain.account.AccountRepository;
import uspace.domain.account.AccountUsername;

public class HibernateAccountRepository implements AccountRepository {

    private final SessionFactory sessionFactory;

    @Inject
    public HibernateAccountRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Account findByUsername(AccountUsername username) {
        try (var session = sessionFactory.openSession()) {
            return session.get(Account.class, username);
        }
    }

    @Override
    public void save(Account account) {
        try (var session = sessionFactory.openSession()) {
            var transaction = session.beginTransaction();
            session.merge(account);
            transaction.commit();
        }
    }
}
