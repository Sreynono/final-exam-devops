package finalexam.soeury_sreyno.controller;

import finalexam.soeury_sreyno.model.Profile;
import finalexam.soeury_sreyno.model.ProfileType;
import finalexam.soeury_sreyno.model.Template;
import finalexam.soeury_sreyno.repository.TemplateRepository;
import finalexam.soeury_sreyno.service.PdfExportService;
import finalexam.soeury_sreyno.service.ProfileService;
import finalexam.soeury_sreyno.service.QrCodeService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/profiles")
public class ProfileController {

    private final ProfileService profileService;

    private final TemplateRepository templateRepository;

    private final QrCodeService qrCodeService;

    private final PdfExportService pdfExportService;

    ProfileController(PdfExportService pdfExportService, QrCodeService qrCodeService, TemplateRepository templateRepository) {
        this.profileService = new ProfileService();
        this.pdfExportService = pdfExportService;
        this.qrCodeService = qrCodeService;
        this.templateRepository = templateRepository;
    }

    // ============================================
    // LIST all profiles
    // ============================================
    @GetMapping
    public String listProfiles(Model model) {
        try {
            List<Profile> profiles = profileService.getAllProfiles();
            model.addAttribute("profiles", profiles);
            return "profiles/list";
        } catch (Exception e) {
            System.err.println("ERROR in listProfiles: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    // ============================================
    // SHOW create form
    // ============================================
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("profile", new Profile());
        model.addAttribute("profileTypes", ProfileType.values());
        model.addAttribute("templates", templateRepository.findAll());
        return "profiles/create";
    }

    // ============================================
    // CREATE new profile
    // ============================================
    @PostMapping
    public String createProfile(@RequestParam String fullName,
                               @RequestParam ProfileType type,
                               @RequestParam String department,
                               @RequestParam(required = false) String title,
                               @RequestParam(required = false) String email,
                               @RequestParam(required = false) String bloodGroup,
                               @RequestParam(required = false) Long templateId,
                               @RequestParam(required = false) MultipartFile photo,
                               Model model) {
        try {
            Profile profile = new Profile();
            profile.setFullName(fullName);
            profile.setType(type);
            profile.setDepartment(department);
            profile.setTitle(title);
            profile.setEmail(email);
            profile.setBloodGroup(bloodGroup);
            
            // Set template
            if (templateId != null) {
                Template template = templateRepository.findById(templateId)
                    .orElseThrow(() -> new RuntimeException("Template not found"));
                profile.setTemplate(template);
            }
            
            Profile saved = profileService.createProfile(profile, photo);
            return "redirect:/profiles/" + saved.getId();
        } catch (Exception e) {
            System.err.println("ERROR creating profile: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", e.getMessage());
            model.addAttribute("profileTypes", ProfileType.values());
            model.addAttribute("templates", templateRepository.findAll());
            return "profiles/create";
        }
    }

    // ============================================
    // VIEW single profile
    // ============================================
    @GetMapping("/{id}")
public String viewProfile(@PathVariable String id, Model model) {
    try {
        System.out.println("=== viewProfile called with ID: " + id);
        
        // Try to parse the UUID
        UUID uuid;
        try {
            uuid = UUID.fromString(id);
            System.out.println("Parsed UUID: " + uuid);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid UUID format: " + id);
            model.addAttribute("error", "Invalid profile ID format: " + id);
            return "error";
        }
        
        Profile profile = profileService.getProfileById(uuid);
        System.out.println("Found profile: " + profile.getFullName());
        System.out.println("Photo path: " + profile.getPhotoPath());
        
        model.addAttribute("profile", profile);

        // Generate QR code as base64 for display
        try {
            String qrBase64 = qrCodeService.generateQRCodeBase64(
                    profile.getQrCodeData(), 150, 150);
            model.addAttribute("qrCode", qrBase64);
            System.out.println("QR code generated successfully");
        } catch (Exception e) {
            System.err.println("QR code generation failed: " + e.getMessage());
            model.addAttribute("qrError", "Could not generate QR code");
        }

        return "profiles/view";
    } catch (Exception e) {
        System.err.println("ERROR viewing profile: " + e.getMessage());
        e.printStackTrace(); // This will print the full stack trace to terminal
        model.addAttribute("error", "Profile not found: " + e.getMessage());
        return "error";
    }
}

    // ============================================
    // SHOW edit form
    // ============================================
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        try {
            // Try to parse the UUID
            UUID uuid;
            try {
                uuid = UUID.fromString(id);
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", "Invalid profile ID format");
                return "error";
            }
            
            Profile profile = profileService.getProfileById(uuid);
            model.addAttribute("profile", profile);
            model.addAttribute("profileTypes", ProfileType.values());
            model.addAttribute("templates", templateRepository.findAll());
            return "profiles/edit";
        } catch (Exception e) {
            System.err.println("ERROR editing profile: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Profile not found: " + e.getMessage());
            return "error";
        }
    }

    // ============================================
    // UPDATE profile
    // ============================================
    @PostMapping("/{id}")
    public String updateProfile(@PathVariable String id,
                               @RequestParam String fullName,
                               @RequestParam ProfileType type,
                               @RequestParam String department,
                               @RequestParam(required = false) String title,
                               @RequestParam(required = false) String email,
                               @RequestParam(required = false) String bloodGroup,
                               @RequestParam(required = false) Long templateId,
                               @RequestParam(required = false) MultipartFile photo,
                               Model model) {
        try {
            UUID uuid = UUID.fromString(id);
            Profile existing = profileService.getProfileById(uuid);
            existing.setFullName(fullName);
            existing.setType(type);
            existing.setDepartment(department);
            existing.setTitle(title);
            existing.setEmail(email);
            existing.setBloodGroup(bloodGroup);
            
            // Set template
            if (templateId != null) {
                Template template = templateRepository.findById(templateId)
                    .orElseThrow(() -> new RuntimeException("Template not found"));
                existing.setTemplate(template);
            }
            
            profileService.updateProfile(uuid, existing, photo);
            return "redirect:/profiles/" + uuid;
        } catch (Exception e) {
            System.err.println("ERROR updating profile: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Update failed: " + e.getMessage());
            return "error";
        }
    }

    // ============================================
    // DELETE profile
    // ============================================
    @PostMapping("/{id}/delete")
    public String deleteProfile(@PathVariable String id, Model model) {
        try {
            UUID uuid = UUID.fromString(id);
            profileService.deleteProfile(uuid);
            return "redirect:/profiles";
        } catch (Exception e) {
            System.err.println("ERROR deleting profile: " + e.getMessage());
            model.addAttribute("error", "Delete failed: " + e.getMessage());
            return "error";
        }
    }

    // ============================================
    // DOWNLOAD PDF
    // ============================================
    @GetMapping("/{id}/pdf")
    public ResponseEntity<Resource> downloadPDF(@PathVariable String id) {
        try {
            UUID uuid = UUID.fromString(id);
            Profile profile = profileService.getProfileById(uuid);
            byte[] pdfBytes = pdfExportService.generateIDCardPDF(profile);

            ByteArrayResource resource = new ByteArrayResource(pdfBytes);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=idcard_" + profile.getRegistrationNumber() + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(resource);
        } catch (Exception e) {
            System.err.println("ERROR generating PDF: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ============================================
    // SEARCH profiles
    // ============================================
    @GetMapping("/search")
    public String searchProfiles(@RequestParam("q") String searchTerm, Model model) {
        List<Profile> profiles = profileService.searchProfiles(searchTerm);
        model.addAttribute("profiles", profiles);
        model.addAttribute("searchTerm", searchTerm);
        return "profiles/list";
    }
}