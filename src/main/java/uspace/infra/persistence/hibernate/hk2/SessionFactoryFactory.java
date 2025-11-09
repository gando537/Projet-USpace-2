package uspace.infra.persistence.hibernate.hk2;

import jakarta.inject.Singleton;
import org.glassfish.hk2.api.Factory;
import org.hibernate.SessionFactory;
import uspace.infra.persistence.hibernate.HibernateUtil;

@Singleton
public class SessionFactoryFactory implements Factory<SessionFactory> {
    @Override
    public SessionFactory provide() {
        return HibernateUtil.getSessionFactory();
    }

    @Override
    public void dispose(SessionFactory sessionFactory) {
        // Pas besoin de faire quoi que ce soit ici, car le SessionFactory est géré par HibernateUtil
    }
}
