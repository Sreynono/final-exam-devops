package finalexam.soeury_sreyno.service;

import finalexam.soeury_sreyno.model.Profile;
import finalexam.soeury_sreyno.model.ProfileType;
import finalexam.soeury_sreyno.model.Template;
import finalexam.soeury_sreyno.repository.ProfileRepository;
import finalexam.soeury_sreyno.repository.TemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class ProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private TemplateRepository templateRepository;

    @Autowired
    private RegistrationNumberService registrationNumberService;

    @Autowired
    private PhotoStorageService photoStorageService;

    public List<Profile> getAllProfiles() {
        return profileRepository.findAll();
    }

    public Profile getProfileById(UUID id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found with id: " + id));
    }

    public Profile getProfileByRegistrationNumber(String registrationNumber) {
        return profileRepository.findByRegistrationNumber(registrationNumber)
                .orElseThrow(() -> new RuntimeException("Profile not found with registration number: " + registrationNumber));
    }

    public List<Profile> getProfilesByType(ProfileType type) {
        return profileRepository.findByType(type);
    }

    public List<Profile> searchProfiles(String searchTerm) {
        return profileRepository.searchProfiles(searchTerm);
    }

    @Transactional
    public Profile createProfile(Profile profile, MultipartFile photo) throws IOException {
        // Generate registration number
        String regNumber = registrationNumberService.generateRegistrationNumber(profile.getType());
        profile.setRegistrationNumber(regNumber);

        // Set default template if none selected
        if (profile.getTemplate() == null) {
            Template defaultTemplate = templateRepository.findByIsDefaultTrue()
                    .orElseThrow(() -> new RuntimeException("No default template found"));
            profile.setTemplate(defaultTemplate);
        }

        // Handle photo upload
        if (photo != null && !photo.isEmpty()) {
            String photoPath = photoStorageService.savePhoto(photo, regNumber);
            profile.setPhotoPath(photoPath);
        }

        // Generate QR and barcode data
        profile.setQrCodeData(generateQRData(profile));
        profile.setBarcodeData(regNumber);

        return profileRepository.save(profile);
    }

    @Transactional
    public Profile updateProfile(UUID id, Profile updatedProfile, MultipartFile photo) throws IOException {
        Profile existingProfile = getProfileById(id);

        existingProfile.setFullName(updatedProfile.getFullName());
        existingProfile.setType(updatedProfile.getType());
        existingProfile.setDepartment(updatedProfile.getDepartment());
        existingProfile.setTitle(updatedProfile.getTitle());
        existingProfile.setEmail(updatedProfile.getEmail());
        existingProfile.setPhoneNumber(updatedProfile.getPhoneNumber());
        existingProfile.setDateOfBirth(updatedProfile.getDateOfBirth());
        existingProfile.setBloodGroup(updatedProfile.getBloodGroup());
        existingProfile.setIssueDate(updatedProfile.getIssueDate());
        existingProfile.setExpiryDate(updatedProfile.getExpiryDate());
        existingProfile.setBarcodeType(updatedProfile.getBarcodeType());

        if (updatedProfile.getTemplate() != null) {
            existingProfile.setTemplate(updatedProfile.getTemplate());
        }

        // Handle photo upload
        if (photo != null && !photo.isEmpty()) {
            // Delete old photo if exists
            if (existingProfile.getPhotoPath() != null) {
                photoStorageService.deletePhoto(existingProfile.getPhotoPath());
            }
            String photoPath = photoStorageService.savePhoto(photo, existingProfile.getRegistrationNumber());
            existingProfile.setPhotoPath(photoPath);
        }

        // Update QR and barcode data
        existingProfile.setQrCodeData(generateQRData(existingProfile));
        existingProfile.setBarcodeData(existingProfile.getRegistrationNumber());

        return profileRepository.save(existingProfile);
    }

    @Transactional
    public void deleteProfile(UUID id) {
        Profile profile = getProfileById(id);
        if (profile.getPhotoPath() != null) {
            photoStorageService.deletePhoto(profile.getPhotoPath());
        }
        profileRepository.deleteById(id);
    }

    @Transactional
    public List<Profile> batchCreateProfiles(List<Profile> profiles, List<MultipartFile> photos) throws IOException {
        for (int i = 0; i < profiles.size(); i++) {
            Profile profile = profiles.get(i);
            MultipartFile photo = (photos != null && i < photos.size()) ? photos.get(i) : null;
            createProfile(profile, photo);
        }
        return profiles;
    }

    private String generateQRData(Profile profile) {
        return String.format("ID:%s|Name:%s|Type:%s|Dept:%s|Email:%s",
                profile.getRegistrationNumber(),
                profile.getFullName(),
                profile.getType(),
                profile.getDepartment(),
                profile.getEmail());
    }
}