package finalexam.soeury_sreyno.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

@Service
public class QrCodeService {
    
    public byte[] generateQRCode(String text, int width, int height) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
        
        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
        return pngOutputStream.toByteArray();
    }
    
    public String generateQRCodeBase64(String text, int width, int height) throws WriterException, IOException {
        byte[] qrCodeBytes = generateQRCode(text, width, height);
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(qrCodeBytes);
    }
    
    public void saveQRCode(String text, String filePath, int width, int height) throws WriterException, IOException {
        byte[] qrCodeBytes = generateQRCode(text, width, height);
        Path path = Paths.get(filePath);
        Files.createDirectories(path.getParent());
        Files.write(path, qrCodeBytes);
    }

    public Object buildVerificationUrl(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'buildVerificationUrl'");
    }

    public String generateDataUri(Object verificationUrl) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'generateDataUri'");
    }

    public byte[] generatePngBytes(Object verificationUrl) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'generatePngBytes'");
    }
}