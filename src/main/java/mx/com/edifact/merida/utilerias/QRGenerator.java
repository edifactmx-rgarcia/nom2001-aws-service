/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

/**
 *
 * @author RobinsonGarcia
 */
public class QRGenerator {
    
    private String formato;
    private int ancho;
    private int alto;
    private InputStream qrcode;
    
    public QRGenerator(){
        ancho = 140;
        alto = 140;
        formato = "jpg";
    }
    
    public QRGenerator(int ancho, int alto, String formato) {
        this.ancho = ancho;
        this.alto = alto;
        this.formato = formato;
    }
    
    public InputStream build(String datos){
        try {
            Writer writer = new QRCodeWriter(); 
            BitMatrix bm = writer.encode(datos, BarcodeFormat.QR_CODE, ancho, alto);
            BufferedImage image = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
            
            for (int y = 0; y < ancho; y++) { 
                for (int x = 0; x < alto; x++) { 
                    int grayValue = (bm.get(x, y) ? 0 : 1) & 0xff; 
                    image.setRGB(x, y, (grayValue == 0 ? 0 : 0xFFFFFF)); 
                } 
            } 
            //Variable output contrendra el flujo de salida
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, formato, output);
            this.qrcode = new ByteArrayInputStream(output.toByteArray());
            
        } catch (WriterException | IOException ex) {
            this.qrcode = null;
            Logger.getLogger(QRGenerator.class.getName()).log(Level.SEVERE, null, ex);
        }
        return qrcode;
    }
}
