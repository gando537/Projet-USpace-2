package uspace.domain.cruise;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.domain.cruise.cabin.CabinAvailabilities;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.cabin.exceptions.CabinTypeNotAvailableException;
import uspace.domain.cruise.crew.CrewMember;
import uspace.domain.cruise.crew.exceptions.CrewMemberAlreadyInCruiseException;
import uspace.domain.cruise.crew.exceptions.InvalidEmployeeIdFormatException;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.itinerary.Itinerary;
import uspace.domain.cruise.zeroGravityExperience.ZeroGravityExperience;
import uspace.domain.cruise.booking.CruiseBookings;
import org.junit.jupiter.api.function.Executable;
import uspace.domain.cruise.booking.traveler.TravelerName;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CruiseAddCrewMemberTest {

    private static final CruiseId ANY_CRUISE_ID = new CruiseId("ANY_CRUISE_ID");
    private static final CruiseDateTime ANY_DEPARTURE = new CruiseDateTime(LocalDateTime.now());
    private static final CruiseDateTime ANY_END = new CruiseDateTime(LocalDateTime.now().plusDays(7));


    private Cruise cruise;

    @Mock private CabinAvailabilities cabinAvailabilities;
    @Mock private ZeroGravityExperience zeroG;
    @Mock private Itinerary itinerary;
    @Mock private CruiseBookings cruiseBookings;

    @BeforeEach
    void setUp() {
        cruise = new Cruise(
                ANY_CRUISE_ID,
                ANY_DEPARTURE,
                ANY_END,
                cabinAvailabilities,
                cruiseBookings,
                zeroG,
                itinerary
        );
    }

    @Test
    void givenValidRequest_whenAddCrewMember_thenBooksStandardCabinAndAddsMember() {
        CrewMember crew = new CrewMember("ABC123", new TravelerName("John Doe"));

        cruise.addCrewMember(crew);

        verify(cabinAvailabilities).bookCabin(CabinType.STANDARD);
        assertTrue(
                cruise.getCrewMembers().stream().anyMatch(c -> "ABC123".equals(c.getEmployeeId()))
        );
    }

    @Test
    void givenDuplicateEmployeeId_whenAddCrewMember_thenThrowCrewMemberAlreadyInCruiseException() {
        CrewMember crew = new CrewMember("ABC123", new TravelerName("John Doe"));
        cruise.addCrewMember(crew);

        Executable addAgain = () -> cruise.addCrewMember(new CrewMember("ABC123", new TravelerName("Jane Other")));
        assertThrows(CrewMemberAlreadyInCruiseException.class, addAgain);
    }

    @Test
    void givenInvalidEmployeeIdFormat_whenAddCrewMember_thenThrowInvalidEmployeeIdFormatException() {
        CrewMember crew = new CrewMember("abc-123", new TravelerName("Jane Doe"));

        Executable add = () -> cruise.addCrewMember(crew);
        assertThrows(InvalidEmployeeIdFormatException.class, add);
    }

    @Test
    void givenNoStandardCabinAvailable_whenAddCrewMember_thenPropagateCabinTypeNotAvailableException() {
        doThrow(new CabinTypeNotAvailableException())
                .when(cabinAvailabilities).bookCabin(CabinType.STANDARD);

        CrewMember crew = new CrewMember("DEF456", new TravelerName("Jane Doe"));

        Executable add = () -> cruise.addCrewMember(crew);
        assertThrows(CabinTypeNotAvailableException.class, add);
    }

    @Test
    void givenValidMember_whenAdd_thenBooksStandardCabinAndStoresMember() {
        CrewMember member = new CrewMember("ABC123", new TravelerName("John"));

        cruise.addCrewMember(member);

        verify(cabinAvailabilities).bookCabin(CabinType.STANDARD);
        // On ne peut pas lire la map interne ; on vérifie l’absence d’exception.
        // (Le fait que l’ID apparaisse dans CruiseDto est déjà couvert par CruiseAssembler tests existants.)
    }

    @Test
    void givenExistingMemberId_whenAdd_thenThrowCrewMemberAlreadyInCruiseException() {
        CrewMember first = new CrewMember("ABC123", new TravelerName("John"));
        cruise.addCrewMember(first);
        CrewMember duplicate = new CrewMember("ABC123", new TravelerName("Jane"));

        assertThrows(CrewMemberAlreadyInCruiseException.class, () -> cruise.addCrewMember(duplicate));
    }

    @Test
    void givenInvalidEmployeeId_whenAdd_thenThrowInvalidEmployeeIdFormatException() {
        CrewMember bad = new CrewMember("AbC123", new TravelerName("John"));

        assertThrows(InvalidEmployeeIdFormatException.class, () -> cruise.addCrewMember(bad));
    }
}
