package finalexam.soeury_sreyno.controller;

import finalexam.soeury_sreyno.model.BarcodeType;
import finalexam.soeury_sreyno.model.Profile;
import finalexam.soeury_sreyno.model.ProfileType;
import finalexam.soeury_sreyno.repository.TemplateRepository;
import finalexam.soeury_sreyno.service.PdfExportService;
import finalexam.soeury_sreyno.service.ProfileService;
import finalexam.soeury_sreyno.service.QrCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/profiles")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @Autowired
    private TemplateRepository templateRepository;

    @Autowired
    private QrCodeService qrCodeService;

    @Autowired
    private PdfExportService pdfExportService;

    // ============================================
    // LIST all profiles
    // ============================================
    @GetMapping
    public String listProfiles(Model model) {
        List<Profile> profiles = profileService.getAllProfiles();
        model.addAttribute("profiles", profiles);
        return "profiles/list";
    }

    // ============================================
    // SHOW create form
    // ============================================
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("profile", new Profile());
        model.addAttribute("profileTypes", ProfileType.values());
        model.addAttribute("templates", templateRepository.findAll());
        model.addAttribute("barcodeTypes", BarcodeType.values());
        return "profiles/create";
    }

    // ============================================
    // CREATE new profile
    // ============================================
    @PostMapping
    public String createProfile(@ModelAttribute Profile profile,
                               @RequestParam(value = "photo", required = false) MultipartFile photo,
                               Model model) {
        try {
            Profile savedProfile = profileService.createProfile(profile, photo);
            return "redirect:/profiles/" + savedProfile.getId();
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("profileTypes", ProfileType.values());
            model.addAttribute("templates", templateRepository.findAll());
            model.addAttribute("barcodeTypes", BarcodeType.values());
            return "profiles/create";
        }
    }

    // ============================================
    // VIEW single profile
    // ============================================
    @GetMapping("/{id}")
    public String viewProfile(@PathVariable UUID id, Model model) {
        try {
            Profile profile = profileService.getProfileById(id);
            model.addAttribute("profile", profile);

            // Generate QR code as base64 for display
            try {
                String qrBase64 = qrCodeService.generateQRCodeBase64(
                        profile.getQrCodeData(), 150, 150);
                model.addAttribute("qrCode", qrBase64);
            } catch (Exception e) {
                model.addAttribute("qrError", "Could not generate QR code: " + e.getMessage());
            }

            return "profiles/view";
        } catch (Exception e) {
            model.addAttribute("error", "Profile not found: " + e.getMessage());
            return "redirect:/profiles";
        }
    }

    // ============================================
    // SHOW edit form
    // ============================================
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable UUID id, Model model) {
        try {
            Profile profile = profileService.getProfileById(id);
            model.addAttribute("profile", profile);
            model.addAttribute("profileTypes", ProfileType.values());
            model.addAttribute("templates", templateRepository.findAll());
            model.addAttribute("barcodeTypes", BarcodeType.values());
            return "profiles/edit";
        } catch (Exception e) {
            model.addAttribute("error", "Profile not found: " + e.getMessage());
            return "redirect:/profiles";
        }
    }

    // ============================================
    // UPDATE profile
    // ============================================
    @PostMapping("/{id}")
    public String updateProfile(@PathVariable UUID id,
                               @ModelAttribute Profile profile,
                               @RequestParam(value = "photo", required = false) MultipartFile photo,
                               Model model) {
        try {
            Profile updatedProfile = profileService.updateProfile(id, profile, photo);
            return "redirect:/profiles/" + updatedProfile.getId();
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("profileTypes", ProfileType.values());
            model.addAttribute("templates", templateRepository.findAll());
            model.addAttribute("barcodeTypes", BarcodeType.values());
            return "profiles/edit";
        }
    }

    // ============================================
    // DELETE profile
    // ============================================
    @PostMapping("/{id}/delete")
    public String deleteProfile(@PathVariable UUID id) {
        try {
            profileService.deleteProfile(id);
        } catch (Exception e) {
            // Log error but still redirect
            System.err.println("Error deleting profile: " + e.getMessage());
        }
        return "redirect:/profiles";
    }

    // ============================================
    // DOWNLOAD PDF
    // ============================================
    @GetMapping("/{id}/pdf")
    public ResponseEntity<Resource> downloadPDF(@PathVariable UUID id) {
        try {
            Profile profile = profileService.getProfileById(id);
            byte[] pdfBytes = pdfExportService.generateIDCardPDF(profile);

            ByteArrayResource resource = new ByteArrayResource(pdfBytes);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=idcard_" + profile.getRegistrationNumber() + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(resource);
        } catch (Exception e) {
            // Return empty response or error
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

    // ============================================
    // BATCH CREATE - show form
    // ============================================
    @GetMapping("/batch")
    public String showBatchForm(Model model) {
        model.addAttribute("profileTypes", ProfileType.values());
        model.addAttribute("templates", templateRepository.findAll());
        model.addAttribute("barcodeTypes", BarcodeType.values());
        return "profiles/batch";
    }

    // ============================================
    // BATCH CREATE - process
    // ============================================
    @PostMapping("/batch")
    public String batchCreateProfiles(@RequestParam("count") int count,
                                     @RequestParam("type") ProfileType type,
                                     @RequestParam("department") String department,
                                     @RequestParam("templateId") Long templateId,
                                     Model model) {
        try {
            for (int i = 1; i <= count; i++) {
                Profile profile = new Profile();
                profile.setType(type);
                profile.setFullName(type + " " + i);
                profile.setDepartment(department);
                profile.setEmail(type.toString().toLowerCase() + i + "@orderzone.net");
                profile.setBloodGroup("O+");
                profile.setIssueDate(java.time.LocalDate.now());
                profile.setBarcodeType(BarcodeType.CODE_128);
                
                // Set template
                var template = templateRepository.findById(templateId).orElse(null);
                profile.setTemplate(template);
                
                profileService.createProfile(profile, null);
            }
            
            return "redirect:/profiles";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("profileTypes", ProfileType.values());
            model.addAttribute("templates", templateRepository.findAll());
            model.addAttribute("barcodeTypes", BarcodeType.values());
            return "profiles/batch";
        }
    }
}