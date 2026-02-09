package mx.com.edifact.nom2001.pdf.generator;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 *
 * @author rgarcia
 */
public class QRGenerator {
    
    private static final String DEFAULT_FORMAT = "jpg";
    private static final int DEFAULT_WIDTH = 140;
    private static final int DEFAULT_HEIGHT = 140;
    
    public static byte[] generate (String data, int width, int height, String imageFormat) {
        try {
            Writer writer = new QRCodeWriter(); 
            BitMatrix bm = writer.encode(data, BarcodeFormat.QR_CODE, width, height);
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            
            for (int y = 0; y < height; y++) { 
                for (int x = 0; x < height; x++) { 
                    int grayValue = (bm.get(x, y) ? 0 : 1) & 0xff; 
                    image.setRGB(x, y, (grayValue == 0 ? 0 : 0xFFFFFF)); 
                } 
            } 
            //Variable output contrendra el flujo de salida
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, imageFormat, output);
            return output.toByteArray();
        } catch (WriterException | IOException ex) {
            throw new RuntimeException("Se encontró el siguiente error al generar la imagen qr: " + ex.getMessage());
        }
    }
    
    public static byte[] generate (String data) {
        return generate (data, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_FORMAT);
    }
}
