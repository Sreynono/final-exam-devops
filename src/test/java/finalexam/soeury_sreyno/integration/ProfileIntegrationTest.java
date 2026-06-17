package finalexam.soeury_sreyno.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import finalexam.soeury_sreyno.model.Profile;
import finalexam.soeury_sreyno.model.ProfileType;
import finalexam.soeury_sreyno.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProfileIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        profileRepository.deleteAll();
    }

    @Test
    void createProfile_ShouldReturnCreatedProfile() throws Exception {
        // Create a test profile
        Profile profile = new Profile();
        profile.setFullName("Integration Test");
        profile.setType(ProfileType.STUDENT);
        profile.setDepartment("Testing");
        profile.setEmail("integration@orderzone.net");
        profile.setBloodGroup("O+");
        profile.setIssueDate(LocalDate.now());
        profile.setExpiryDate(LocalDate.now().plusYears(4));

        // Convert to JSON
        String profileJson = objectMapper.writeValueAsString(profile);

        // Act & Assert
        mockMvc.perform(post("/profiles")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("fullName", "Integration Test")
                .param("type", "STUDENT")
                .param("department", "Testing")
                .param("email", "integration@orderzone.net")
                .param("bloodGroup", "O+")
                .param("issueDate", LocalDate.now().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/profiles/*"));
    }

    @Test
    void listProfiles_ShouldReturnProfilesPage() throws Exception {
        // Act
        mockMvc.perform(get("/profiles"))
                .andExpect(status().isOk())
                .andExpect(view().name("profiles/list"));
    }

    @Test
    void viewProfile_WithValidId_ShouldReturnProfilePage() throws Exception {
        // Arrange - Create a profile first
        Profile profile = new Profile();
        profile.setRegistrationNumber("2026-ENG-001");
        profile.setFullName("Test View");
        profile.setType(ProfileType.STUDENT);
        profile.setDepartment("Testing");
        profile.setEmail("view@orderzone.net");
        profile.setBloodGroup("O+");
        profile.setIssueDate(LocalDate.now());
        profile.setExpiryDate(LocalDate.now().plusYears(4));
        profile.setIsActive(true);
        Profile saved = profileRepository.save(profile);

        // Act
        mockMvc.perform(get("/profiles/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("profiles/view"))
                .andExpect(model().attributeExists("profile"))
                .andExpect(model().attributeExists("qrCode"));
    }

    @Test
    void showCreateForm_ShouldReturnCreatePage() throws Exception {
        // Act
        mockMvc.perform(get("/profiles/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("profiles/create"))
                .andExpect(model().attributeExists("profile"))
                .andExpect(model().attributeExists("profileTypes"))
                .andExpect(model().attributeExists("templates"))
                .andExpect(model().attributeExists("barcodeTypes"));
    }

    @Test
    void searchProfiles_ShouldReturnSearchResults() throws Exception {
        // Arrange - Create a test profile
        Profile profile = new Profile();
        profile.setRegistrationNumber("2026-ENG-001");
        profile.setFullName("Search Test");
        profile.setType(ProfileType.STUDENT);
        profile.setDepartment("Testing");
        profile.setEmail("search@orderzone.net");
        profile.setBloodGroup("O+");
        profile.setIssueDate(LocalDate.now());
        profile.setExpiryDate(LocalDate.now().plusYears(4));
        profile.setIsActive(true);
        profileRepository.save(profile);

        // Act
        mockMvc.perform(get("/profiles/search")
                .param("q", "Search"))
                .andExpect(status().isOk())
                .andExpect(view().name("profiles/list"))
                .andExpect(model().attributeExists("profiles"))
                .andExpect(model().attributeExists("searchTerm"));
    }

    @Test
    void downloadPDF_ShouldReturnPDFFile() throws Exception {
        // Arrange - Create a profile first
        Profile profile = new Profile();
        profile.setRegistrationNumber("2026-ENG-001");
        profile.setFullName("PDF Test");
        profile.setType(ProfileType.STUDENT);
        profile.setDepartment("Testing");
        profile.setEmail("pdf@orderzone.net");
        profile.setBloodGroup("O+");
        profile.setIssueDate(LocalDate.now());
        profile.setExpiryDate(LocalDate.now().plusYears(4));
        profile.setIsActive(true);
        Profile saved = profileRepository.save(profile);

        // Act
        mockMvc.perform(get("/profiles/{id}/pdf", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().exists("Content-Disposition"));
    }

    @Test
    void deleteProfile_ShouldRemoveProfileAndRedirect() throws Exception {
        // Arrange - Create a profile first
        Profile profile = new Profile();
        profile.setRegistrationNumber("2026-ENG-001");
        profile.setFullName("Delete Test");
        profile.setType(ProfileType.STUDENT);
        profile.setDepartment("Testing");
        profile.setEmail("delete@orderzone.net");
        profile.setBloodGroup("O+");
        profile.setIssueDate(LocalDate.now());
        profile.setExpiryDate(LocalDate.now().plusYears(4));
        profile.setIsActive(true);
        Profile saved = profileRepository.save(profile);

        // Act
        mockMvc.perform(post("/profiles/{id}/delete", saved.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profiles"));
    }
}