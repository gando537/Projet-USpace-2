package uspace.api;

import jakarta.inject.Singleton;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import planetValidatorVowelSystem.PlanetValidatorVowelSystem;
import uspace.api.account.AccountDtoValidator;
import uspace.api.cruise.booking.NewBookingDtoValidator;
import uspace.api.cruise.booking.traveler.zeroGravityExperienceRequest.ZeroGravityExperienceRequestValidator;
import uspace.api.cruise.crew.CrewMemberDtoValidator;
import uspace.api.cruise.planet.PlanetDtoValidator;
import uspace.api.cruise.planet.excursion.ExcursionDtoValidator;
import uspace.application.account.AccountAssembler;
import uspace.application.account.AccountService;
import uspace.application.cruise.booking.cost.BookingCostCalculator;
import uspace.application.cruise.booking.cost.DefaultBookingCostCalculator;
import uspace.application.cruise.crew.CrewMemberService;
import uspace.application.cruise.planet.ExcursionAssembler;
import uspace.application.cruise.planet.PlanetAssembler;
import uspace.application.cruise.planet.PlanetService;
import uspace.application.cruise.planet.excursion.ExcursionService;
import uspace.application.utils.dateTimeParser.LocalDateTimeParser;
import uspace.application.cruise.booking.BookingAssembler;
import uspace.application.cruise.booking.BookingService;
import uspace.application.cruise.CruiseAssembler;
import uspace.application.cruise.CruiseService;
import uspace.application.cruise.booking.BookingTravelerAssembler;
import uspace.application.cruise.booking.traveler.TravelerService;
import uspace.domain.account.AccountRepository;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.booking.BookingFactory;
import uspace.domain.cruise.booking.traveler.TravelerFactory;
import uspace.domain.cruise.itinerary.planet.PlanetValidator;
import uspace.infra.persistence.hibernate.HibernateAccountRepository;
import uspace.infra.persistence.inMemory.InMemoryAccountRepository;
import uspace.infra.persistence.inMemory.InMemoryCruiseRepository;

import java.time.format.DateTimeFormatter;

public class ConfigurationServerRest extends AbstractBinder {

    @Override
    protected void configure() {
        bindAsContract(TravelerFactory.class);
        bindAsContract(BookingFactory.class);

        bindAsContract(PlanetAssembler.class);
        bindAsContract(BookingTravelerAssembler.class);
        bindAsContract(BookingAssembler.class);
        bindAsContract(CruiseAssembler.class);

        bind(DateTimeFormatter.ISO_LOCAL_DATE_TIME).to(DateTimeFormatter.class);
        bindAsContract(LocalDateTimeParser.class);

        bind(PlanetValidatorVowelSystem.class).to(PlanetValidator.class);

        bind(InMemoryCruiseRepository.class).to(CruiseRepository.class);
        bind(InMemoryAccountRepository.class).to(AccountRepository.class);

        bindAsContract(CrewMemberDtoValidator.class);
        bindAsContract(PlanetDtoValidator.class);
        bindAsContract(ZeroGravityExperienceRequestValidator.class);
        bindAsContract(NewBookingDtoValidator.class);

        bindAsContract(CrewMemberService.class);
        bindAsContract(PlanetService.class);
        bindAsContract(TravelerService.class);
        bindAsContract(BookingService.class);
        bindAsContract(CruiseService.class);

        bindAsContract(ExcursionAssembler.class);
        bindAsContract(ExcursionService.class);
        bindAsContract(ExcursionDtoValidator.class);

        bindAsContract(PlanetAssembler.class);
        bindAsContract(AccountService.class).in(Singleton.class);
        bindAsContract(AccountAssembler.class).in(Singleton.class);
        bindAsContract(AccountDtoValidator.class).in(Singleton.class);

        bind(DefaultBookingCostCalculator.class)
                .to(BookingCostCalculator.class)
                .in(Singleton.class);

    }
}
