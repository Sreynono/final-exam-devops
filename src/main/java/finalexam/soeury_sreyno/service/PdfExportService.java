package finalexam.soeury_sreyno.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import finalexam.soeury_sreyno.model.Profile;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class PdfExportService {

    public byte[] generateIDCardPDF(Profile profile) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try (PdfWriter writer = new PdfWriter(baos);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {
            
            // Set page size to ID card size (85.6mm x 54mm)
            // Using PageSize instead of Rectangle
            pdfDoc.setDefaultPageSize(new PageSize(324, 204));
            
            // Add header
            document.add(new Paragraph("ORDERZONE UNIVERSITY")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(12)
                    .setBold()
                    .setFontColor(ColorConstants.BLUE));
            
            document.add(new Paragraph("Knowledge • Integrity • Service")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(8));
            
            document.add(new Paragraph(profile.getType() + " ID")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(10)
                    .setBold());
            
            // Create table for card details
            Table table = new Table(UnitValue.createPercentArray(new float[]{40, 60}));
            table.setWidth(UnitValue.createPercentValue(100));
            
            // Photo placeholder
            if (profile.getPhotoPath() != null && !profile.getPhotoPath().isEmpty()) {
                // Check if photo file exists
                Path photoPath = Paths.get("./uploads/photos/" + profile.getPhotoPath());
                if (Files.exists(photoPath)) {
                    table.addCell("[Photo]");
                } else {
                    table.addCell("No Photo");
                }
            } else {
                table.addCell("No Photo");
            }
            
            // Details
            String details = "Name: " + profile.getFullName() + "\n" +
                            "ID: " + profile.getRegistrationNumber() + "\n" +
                            "Dept: " + profile.getDepartment() + "\n" +
                            "Blood: " + profile.getBloodGroup() + "\n" +
                            "Valid: " + profile.getExpiryDate();
            
            table.addCell(details);
            document.add(table);
            
            // Add barcode at bottom
            if (profile.getBarcodeData() != null) {
                document.add(new Paragraph("Barcode: " + profile.getBarcodeData())
                        .setTextAlignment(TextAlignment.CENTER)
                        .setFontSize(8));
            }
            
            document.close();
        }
        
        return baos.toByteArray();
    }
    
    public void exportToFile(Profile profile, String filePath) throws IOException {
        byte[] pdfBytes = generateIDCardPDF(profile);
        Path path = Paths.get(filePath);
        Files.createDirectories(path.getParent());
        Files.write(path, pdfBytes);
    }
}