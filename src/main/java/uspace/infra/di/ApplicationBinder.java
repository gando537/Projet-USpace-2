package uspace.infra.di;

import org.glassfish.jersey.internal.inject.AbstractBinder;
import uspace.domain.cruise.CruiseRepository;
import uspace.infra.persistence.hibernate.HibernateCruiseRepository;

public class ApplicationBinder extends AbstractBinder {
    @Override
    protected void configure() {
        bind(HibernateCruiseRepository.class).to(CruiseRepository.class).ranked(10);
    }
}
