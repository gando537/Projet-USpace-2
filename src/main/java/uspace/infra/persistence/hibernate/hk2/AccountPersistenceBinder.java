package uspace.infra.persistence.hibernate.hk2;

import jakarta.inject.Singleton;
import org.hibernate.SessionFactory;
import uspace.domain.account.AccountRepository;
import uspace.infra.persistence.hibernate.HibernateAccountRepository;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

public class AccountPersistenceBinder extends AbstractBinder {
    @Override
    protected void configure() {
        bindFactory(SessionFactoryFactory.class)
                .to(SessionFactory.class)
                .in(Singleton.class);
        bind(HibernateAccountRepository.class)
                .to(AccountRepository.class)
                .in(Singleton.class);

    }
}
