package mx.com.edifact.nom2001.xml.util;

import Beans.TimbreFiscal;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import mx.com.edifact.nom2001.parser.TimbreFiscalHandler;

/**
 *
 * @author rgarcia
 */
public class TimbreFiscalSaxUtils {

    private static final SAXParserFactory SPF;

    static {
        SPF = SAXParserFactory.newInstance();
        SPF.setNamespaceAware(true);
    }

    private TimbreFiscalSaxUtils() {
    }

    public static TimbreFiscal extractExtraData (String xmlBase64) {

        TimbreFiscal aTimbreFiscal = new TimbreFiscal();

        if (xmlBase64 == null || xmlBase64.isEmpty()) {
            return aTimbreFiscal;
        }

        try {

            SAXParser parser = SPF.newSAXParser();
            TimbreFiscalHandler handler = new TimbreFiscalHandler();
            byte[] decodedXml = Base64.getDecoder().decode(xmlBase64);
            try (InputStream is = new ByteArrayInputStream(decodedXml)) {
                parser.parse (is, handler);
                return handler.getResult();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return aTimbreFiscal;
        }
    }
}
