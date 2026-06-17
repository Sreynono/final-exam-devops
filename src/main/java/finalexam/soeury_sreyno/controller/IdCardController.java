package finalexam.soeury_sreyno.controller;

import finalexam.soeury_sreyno.model.Profile;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.util.UUID;

@Controller
@RequestMapping("/id-card")
public class IdCardController {

    @Autowired
    private ProfileService profileService;
    
    @Autowired
    private QrCodeService qrCodeService;
    
    @Autowired
    private PdfExportService pdfExportService;
    
    @GetMapping("/{id}")
    public String viewIdCard(@PathVariable UUID id, Model model) {
        Profile profile = profileService.getProfileById(id);
        model.addAttribute("profile", profile);
        
        // Generate QR code
        try {
            String qrBase64 = qrCodeService.generateQRCodeBase64(
                profile.getQrCodeData(), 150, 150
            );
            model.addAttribute("qrCode", qrBase64);
        } catch (Exception e) {
            model.addAttribute("qrError", "Could not generate QR code");
        }
        
        return "id-card";
    }
    
    @GetMapping("/{id}/pdf")
    public ResponseEntity<Resource> downloadPdf(@PathVariable UUID id) throws IOException {
        Profile profile = profileService.getProfileById(id);
        byte[] pdfBytes = pdfExportService.generateIDCardPDF(profile);
        
        ByteArrayResource resource = new ByteArrayResource(pdfBytes);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=idcard_" + profile.getRegistrationNumber() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdfBytes.length)
                .body(resource);
    }
}