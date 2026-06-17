package finalexam.soeury_sreyno.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ProfileBuilderTest {

    private ProfileBuilder profileBuilder;

    @BeforeEach
    void setUp() {
        profileBuilder = new ProfileBuilder();
    }

    @Test
    void buildDefaultProfile_ShouldReturnDefaultProfile() {
        // Act
        Profile profile = profileBuilder.buildDefaultProfile();

        // Assert
        assertNotNull(profile);
        assertEquals(ProfileType.STUDENT, profile.getType());
        assertEquals("New User", profile.getFullName());
        assertEquals("General", profile.getDepartment());
        assertEquals("user@orderzone.net", profile.getEmail());
        assertEquals("O+", profile.getBloodGroup());
        assertNotNull(profile.getIssueDate());
        assertNotNull(profile.getExpiryDate());
        assertEquals(BarcodeType.CODE_128, profile.getBarcodeType());
        assertTrue(profile.getIsActive());
    }

    @Test
    void buildProfile_ShouldReturnCustomProfile() {
        // Arrange
        ProfileType type = ProfileType.EMPLOYEE;
        String fullName = "John Smith";
        String department = "IT";
        String email = "john@orderzone.net";
        String bloodGroup = "A+";
        LocalDate issueDate = LocalDate.of(2026, 6, 17);

        // Act
        Profile profile = profileBuilder.buildProfile(type, fullName, department, email, bloodGroup, issueDate);

        // Assert
        assertNotNull(profile);
        assertEquals(type, profile.getType());
        assertEquals(fullName, profile.getFullName());
        assertEquals(department, profile.getDepartment());
        assertEquals(email, profile.getEmail());
        assertEquals(bloodGroup, profile.getBloodGroup());
        assertEquals(issueDate, profile.getIssueDate());
        assertEquals(issueDate.plusYears(4), profile.getExpiryDate());
        assertEquals(BarcodeType.CODE_128, profile.getBarcodeType());
        assertTrue(profile.getIsActive());
    }

    @Test
    void buildProfile_WithDifferentTypes_ShouldSetCorrectType() {
        // Test STUDENT type
        Profile studentProfile = profileBuilder.buildProfile(
            ProfileType.STUDENT, "Student A", "Engineering", 
            "student@orderzone.net", "B+", LocalDate.now()
        );
        assertEquals(ProfileType.STUDENT, studentProfile.getType());

        // Test EMPLOYEE type
        Profile employeeProfile = profileBuilder.buildProfile(
            ProfileType.EMPLOYEE, "Employee A", "HR", 
            "employee@orderzone.net", "AB+", LocalDate.now()
        );
        assertEquals(ProfileType.EMPLOYEE, employeeProfile.getType());

        // Test USER type
        Profile userProfile = profileBuilder.buildProfile(
            ProfileType.USER, "User A", "General", 
            "user@orderzone.net", "O-", LocalDate.now()
        );
        assertEquals(ProfileType.USER, userProfile.getType());
    }
}