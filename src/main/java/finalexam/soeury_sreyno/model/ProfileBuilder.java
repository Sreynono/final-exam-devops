package finalexam.soeury_sreyno.model;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class ProfileBuilder {
    
    public Profile buildDefaultProfile() {
        Profile profile = new Profile();
        profile.setType(ProfileType.STUDENT);
        profile.setFullName("New User");
        profile.setDepartment("General");
        profile.setEmail("user@orderzone.net");
        profile.setBloodGroup("O+");
        profile.setIssueDate(LocalDate.now());
        profile.setExpiryDate(LocalDate.now().plusYears(4));
        profile.setBarcodeType(BarcodeType.CODE_128);
        profile.setIsActive(true);
        return profile;
    }
    
    public Profile buildProfile(ProfileType type, String fullName, String department, 
                               String email, String bloodGroup, LocalDate issueDate) {
        Profile profile = new Profile();
        profile.setType(type);
        profile.setFullName(fullName);
        profile.setDepartment(department);
        profile.setEmail(email);
        profile.setBloodGroup(bloodGroup);
        profile.setIssueDate(issueDate);
        profile.setExpiryDate(issueDate.plusYears(4));
        profile.setBarcodeType(BarcodeType.CODE_128);
        profile.setIsActive(true);
        return profile;
    }
}