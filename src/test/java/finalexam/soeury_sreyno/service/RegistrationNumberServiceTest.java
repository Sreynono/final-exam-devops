package finalexam.soeury_sreyno.service;

import finalexam.soeury_sreyno.model.ProfileType;
import finalexam.soeury_sreyno.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrationNumberServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private RegistrationNumberService registrationNumberService;

    @BeforeEach
    void setUp() {
        // Reset mocks before each test
    }

    @Test
    void generateRegistrationNumber_ForStudent_ShouldReturnCorrectFormat() {
        // Arrange
        when(profileRepository.countByType(ProfileType.STUDENT)).thenReturn(0L);

        // Act
        String regNumber = registrationNumberService.generateRegistrationNumber(ProfileType.STUDENT);

        // Assert
        assertNotNull(regNumber);
        assertTrue(regNumber.matches("\\d{4}-ENG-\\d{3}"));
        assertTrue(regNumber.endsWith("-001"));
    }

    @Test
    void generateRegistrationNumber_ForEmployee_ShouldReturnCorrectFormat() {
        // Arrange
        when(profileRepository.countByType(ProfileType.EMPLOYEE)).thenReturn(0L);

        // Act
        String regNumber = registrationNumberService.generateRegistrationNumber(ProfileType.EMPLOYEE);

        // Assert
        assertNotNull(regNumber);
        assertTrue(regNumber.matches("\\d{4}-MAR-\\d{3}"));
        assertTrue(regNumber.endsWith("-001"));
    }

    @Test
    void generateRegistrationNumber_ForUser_ShouldReturnCorrectFormat() {
        // Arrange
        when(profileRepository.countByType(ProfileType.USER)).thenReturn(0L);

        // Act
        String regNumber = registrationNumberService.generateRegistrationNumber(ProfileType.USER);

        // Assert
        assertNotNull(regNumber);
        assertTrue(regNumber.matches("\\d{4}-USR-\\d{3}"));
        assertTrue(regNumber.endsWith("-001"));
    }

    @Test
    void generateRegistrationNumber_ShouldIncrementSequence() {
        // Arrange
        when(profileRepository.countByType(ProfileType.STUDENT))
            .thenReturn(0L)  // First call - should be 001
            .thenReturn(1L)  // Second call - should be 002
            .thenReturn(5L); // Third call - should be 006

        // Act
        String first = registrationNumberService.generateRegistrationNumber(ProfileType.STUDENT);
        String second = registrationNumberService.generateRegistrationNumber(ProfileType.STUDENT);
        String third = registrationNumberService.generateRegistrationNumber(ProfileType.STUDENT);

        // Assert
        assertTrue(first.endsWith("-001"));
        assertTrue(second.endsWith("-002"));
        assertTrue(third.endsWith("-006"));
    }

    @Test
    void generateRegistrationNumber_ShouldContainCurrentYear() {
        // Arrange
        String currentYear = String.valueOf(java.time.LocalDate.now().getYear());
        when(profileRepository.countByType(any(ProfileType.class))).thenReturn(0L);

        // Act
        String regNumber = registrationNumberService.generateRegistrationNumber(ProfileType.STUDENT);

        // Assert
        assertTrue(regNumber.startsWith(currentYear));
    }
}