package finalexam.soeury_sreyno.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PhotoStorageServiceTest {

    private PhotoStorageService photoStorageService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        photoStorageService = new PhotoStorageService();
        // Set upload directory to temp directory for testing
        // Note: You might need to use Reflection or set the field directly
        // For simplicity, we'll test the logic
    }

    @Test
    void savePhoto_WithValidJpeg_ShouldSaveSuccessfully() throws IOException {
        // Arrange
        byte[] imageBytes = "JPEG Image Content".getBytes();
        MultipartFile file = new MockMultipartFile(
            "photo", 
            "test.jpg", 
            "image/jpeg", 
            imageBytes
        );
        String regNumber = "2026-ENG-001";

        // This will create the file but might fail if directory doesn't exist
        // For proper testing, we need to mock file system operations
        // Or create the directory first
        Files.createDirectories(Path.of("./uploads/photos"));
        
        // Act
        String savedPath = photoStorageService.savePhoto(file, regNumber);

        // Assert
        assertNotNull(savedPath);
        assertTrue(savedPath.contains(regNumber));
        assertTrue(savedPath.endsWith(".jpg") || savedPath.contains(".jpg"));
    }

    @Test
    void savePhoto_WithPng_ShouldSaveSuccessfully() throws IOException {
        // Arrange
        byte[] imageBytes = "PNG Image Content".getBytes();
        MultipartFile file = new MockMultipartFile(
            "photo", 
            "test.png", 
            "image/png", 
            imageBytes
        );
        String regNumber = "2026-ENG-001";

        Files.createDirectories(Path.of("./uploads/photos"));

        // Act
        String savedPath = photoStorageService.savePhoto(file, regNumber);

        // Assert
        assertNotNull(savedPath);
        assertTrue(savedPath.contains(".png"));
    }

    @Test
    void savePhoto_WithInvalidType_ShouldThrowException() {
        // Arrange
        byte[] imageBytes = "Invalid Content".getBytes();
        MultipartFile file = new MockMultipartFile(
            "photo", 
            "test.gif", 
            "image/gif", 
            imageBytes
        );
        String regNumber = "2026-ENG-001";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            photoStorageService.savePhoto(file, regNumber);
        });
    }

    @Test
    void savePhoto_WithFileTooLarge_ShouldThrowException() {
        // Arrange
        byte[] imageBytes = new byte[6 * 1024 * 1024]; // 6MB
        MultipartFile file = new MockMultipartFile(
            "photo", 
            "test.jpg", 
            "image/jpeg", 
            imageBytes
        );
        String regNumber = "2026-ENG-001";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            photoStorageService.savePhoto(file, regNumber);
        });
    }

    @Test
    void deletePhoto_ShouldDeleteExistingFile() throws IOException {
        // Arrange - create a test file
        Path testFile = Path.of("./uploads/photos/test_delete.jpg");
        Files.createDirectories(testFile.getParent());
        Files.write(testFile, "Test content".getBytes());
        
        assertTrue(Files.exists(testFile));

        // Act
        photoStorageService.deletePhoto(testFile.toString());

        // Assert
        assertFalse(Files.exists(testFile));
    }

    @Test
    void deletePhoto_WithNonExistentFile_ShouldNotThrowException() {
        // Act & Assert
        assertDoesNotThrow(() -> {
            photoStorageService.deletePhoto("/nonexistent/file.jpg");
        });
    }
}