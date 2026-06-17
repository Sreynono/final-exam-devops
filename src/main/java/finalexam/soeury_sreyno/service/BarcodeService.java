package finalexam.soeury_sreyno.service;

import finalexam.soeury_sreyno.model.BarcodeType;
import org.krysalis.barcode4j.impl.code128.Code128Bean;
import org.krysalis.barcode4j.impl.upcean.EAN13Bean;
import org.krysalis.barcode4j.output.bitmap.BitmapCanvasProvider;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

@Service
public class BarcodeService {
    
    public byte[] generateBarcode(String data, BarcodeType type) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            BitmapCanvasProvider canvas = new BitmapCanvasProvider(
                    baos, "image/png", 300, BufferedImage.TYPE_BYTE_GRAY, false, 0);
            
            if (type == BarcodeType.CODE_128) {
                Code128Bean barcode = new Code128Bean();
                barcode.setHeight(10);
                barcode.setModuleWidth(0.3);
                barcode.doQuietZone(false);
                barcode.generateBarcode(canvas, data);
            } else {
                EAN13Bean barcode = new EAN13Bean();
                barcode.setHeight(10);
                barcode.setModuleWidth(0.3);
                barcode.doQuietZone(false);
                barcode.generateBarcode(canvas, data);
            }
            
            canvas.finish();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate barcode", e);
        }
    }

    public String generateDataUri(String registrationNumber, BarcodeType barcodeType) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'generateDataUri'");
    }

    public byte[] generatePngBytes(String registrationNumber, BarcodeType barcodeType) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'generatePngBytes'");
    }
}