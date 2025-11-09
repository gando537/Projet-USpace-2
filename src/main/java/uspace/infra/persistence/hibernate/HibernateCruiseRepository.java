package uspace.infra.persistence.hibernate;

import org.hibernate.Session;
import org.hibernate.Transaction;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;

public class HibernateCruiseRepository implements CruiseRepository {

    @Override
    public Cruise findById(CruiseId cruiseId) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.get(Cruise.class, cruiseId);
        }
    }

    @Override
    public void save(Cruise cruise) {
        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            tx = s.beginTransaction();
            s.merge(cruise);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}
