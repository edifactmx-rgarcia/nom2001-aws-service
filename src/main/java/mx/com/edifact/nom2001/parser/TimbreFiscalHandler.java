package mx.com.edifact.nom2001.parser;

import Beans.TimbreFiscal;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

/**
 *
 * @author rgarcia
 */
public class TimbreFiscalHandler extends DefaultHandler {

    private final StringBuilder currentValue = new StringBuilder();
    private final TimbreFiscal aTimbreFiscal = new TimbreFiscal();

    public TimbreFiscal getResult() {
        return aTimbreFiscal;
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) {
        String name = localName != null && !localName.isEmpty() ? localName : qName;
        
        if ("TimbreFiscalDigital".equals(name)) {
            aTimbreFiscal.setVersion(attributes.getValue("Version"));
            aTimbreFiscal.setFechaTimbrado(attributes.getValue("FechaTimbrado"));
            aTimbreFiscal.setLeyenda(attributes.getValue("Leyenda"));
            aTimbreFiscal.setNoCertificadoSAT(attributes.getValue("NoCertificadoSAT"));
            aTimbreFiscal.setRfcProvCertif(attributes.getValue("RfcProvCertif"));
            aTimbreFiscal.setSelloCFD(attributes.getValue("SelloCFD"));
            aTimbreFiscal.setSelloSAT(attributes.getValue("SelloSAT"));
            aTimbreFiscal.setUUID(attributes.getValue("UUID"));
        }
    }

}
