package mx.com.edifact.nom2001.pdf.generator;

import Beans.TimbreFiscal;

/**
 *
 * @author rgarcia
 */
public class QRUtils {

    private static final String QR_PREFIX = "https://verificacfdi.facturaelectronica.sat.gob.mx/default.aspx?";

    public static byte[] generateImage(String emisorRfc, String receptorRfc, String total, TimbreFiscal timbreFiscal) {
        String sSelloCfd = timbreFiscal.getSelloCFD();
        String sData = QR_PREFIX
                + "id=" + timbreFiscal.getUUID()
                + "&re=" + emisorRfc
                + "&rr=" + receptorRfc
                + "&tt=" + total
                + "&fe=" + sSelloCfd.substring(sSelloCfd.length() - 8);
        
        return QRGenerator.generate(sData);
    }
}
