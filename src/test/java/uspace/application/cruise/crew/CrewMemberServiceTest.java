package uspace.application.cruise.crew;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.application.cruise.crew.dtos.CrewMemberDto;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.crew.CrewMember;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrewMemberServiceTest {

    private static final String CRUISE_ID = "CRZ";
    private CrewMemberService service;

    @Mock private CruiseRepository repo;
    @Mock private Cruise cruise;

    @BeforeEach void setUp() { service = new CrewMemberService(repo); }

    @Test
    void givenNonExistingCruise_whenAddCrewMember_thenThrowCruiseNotFoundException() {
        when(repo.findById(new CruiseId(CRUISE_ID))).thenReturn(null);
        CrewMemberDto dto = new CrewMemberDto();
        dto.name = "John";
        dto.employeeId = "ABC123";

        Executable add = () -> service.addCrewMember(CRUISE_ID, dto);

        assertThrows(CruiseNotFoundException.class, add);
    }

    @Test
    void givenExistingCruise_whenAddCrewMember_thenDelegatesToDomainAndSaves() {
        when(repo.findById(new CruiseId(CRUISE_ID))).thenReturn(cruise);
        CrewMemberDto dto = new CrewMemberDto();
        dto.name = "John";
        dto.employeeId = "ABC123";

        service.addCrewMember(CRUISE_ID, dto);

        // Vérifie l’appel au domaine
        ArgumentCaptor<CrewMember> captor = ArgumentCaptor.forClass(CrewMember.class);
        verify(cruise).addCrewMember(captor.capture());
        assertEquals("ABC123", captor.getValue().getEmployeeId());

        // Vérifie la persistance
        verify(repo).save(cruise);
    }
}
