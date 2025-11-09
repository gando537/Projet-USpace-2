package uspace.api.cruise.planet.excursion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import uspace.application.cruise.planet.dtos.ExcursionDto;
import uspace.domain.exceptions.InvalidParameterException;
import uspace.domain.exceptions.MissingParameterException;

import static org.junit.jupiter.api.Assertions.*;

class ExcursionDtoValidatorTest {

    private static final String ANY_NAME = "Excursion sur Mars";
    private static final String ANY_DESC = "Découvrez la planète rouge!";
    private static final String ANY_START = "2085-01-27T12:00";

    private ExcursionDtoValidator validator;

    @BeforeEach
    void setUp() { validator = new ExcursionDtoValidator(); }

    @Test
    void givenMissingName_whenValidate_thenMissingParameter() {
        ExcursionDto dto = new ExcursionDto(null, ANY_DESC, ANY_START, 2, 10);
        assertThrows(MissingParameterException.class, () -> validator.validate(dto));
    }

    @Test
    void givenMissingDescription_whenValidate_thenMissingParameter() {
        ExcursionDto dto = new ExcursionDto(ANY_NAME, null, ANY_START, 2, 10);
        assertThrows(MissingParameterException.class, () -> validator.validate(dto));
    }

    @Test
    void givenMissingStart_whenValidate_thenMissingParameter() {
        ExcursionDto dto = new ExcursionDto(ANY_NAME, ANY_DESC, null, 2, 10);
        assertThrows(MissingParameterException.class, () -> validator.validate(dto));
    }

    @Test
    void givenNonPositiveDuration_whenValidate_thenInvalidParameter() {
        ExcursionDto dto = new ExcursionDto(ANY_NAME, ANY_DESC, ANY_START, 0, 10);
        Executable validate = () -> validator.validate(dto);
        InvalidParameterException ex = assertThrows(InvalidParameterException.class, validate);
        assertTrue(ex.getMessage().toLowerCase().contains("duration"));
    }

    @Test
    void givenNonPositiveCapacity_whenValidate_thenInvalidParameter() {
        ExcursionDto dto = new ExcursionDto(ANY_NAME, ANY_DESC, ANY_START, 2, 0);
        Executable validate = () -> validator.validate(dto);
        InvalidParameterException ex = assertThrows(InvalidParameterException.class, validate);
        assertTrue(ex.getMessage().toLowerCase().contains("capacity"));
    }

    @Test
    void givenAllValid_whenValidate_thenOk() {
        ExcursionDto dto = new ExcursionDto(ANY_NAME, ANY_DESC, ANY_START, 2, 10);
        assertDoesNotThrow(() -> validator.validate(dto));
    }
}
