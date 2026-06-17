package finalexam.soeury_sreyno.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class PhotoStorageService {
    
    @Value("${app.upload.dir:./uploads/photos/}")
    private String uploadDir;
    
    public String savePhoto(MultipartFile photo, String regNumber) throws IOException {
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Validate file type
        String contentType = photo.getContentType();
        if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
            throw new IllegalArgumentException("Only JPEG and PNG files are allowed");
        }
        
        // Validate file size (5MB max)
        if (photo.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds 5MB limit");
        }
        
        // Get file extension
        String originalFilename = photo.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        // Generate filename using registration number
        String fileName = regNumber + extension;
        Path filePath = uploadPath.resolve(fileName);
        
        // Save file (overwrite if exists)
        Files.copy(photo.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        return fileName; // Return just the filename, not the full path
    }
    
    public void deletePhoto(String photoPath) {
        try {
            if (photoPath != null) {
                Path path = Paths.get(uploadDir).resolve(photoPath);
                Files.deleteIfExists(path);
            }
        } catch (IOException e) {
            System.err.println("Could not delete photo: " + photoPath);
        }
    }
    
    public byte[] getPhoto(String filename) throws IOException {
        Path path = Paths.get(uploadDir).resolve(filename);
        if (Files.exists(path)) {
            return Files.readAllBytes(path);
        }
        return null;
    }
}