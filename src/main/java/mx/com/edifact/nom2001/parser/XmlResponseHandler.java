package mx.com.edifact.nom2001.parser;

import mx.com.edifact.nom2001.dto.CertificacionResult;
import mx.com.edifact.nom2001.dto.response.CertificacionNominaResponse;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

/**
 *
 * @author rgarcia
 */
public class XmlResponseHandler extends DefaultHandler {

    private final StringBuilder currentValue = new StringBuilder();
    private final CertificacionResult aResponse = new CertificacionResult();

    public CertificacionResult getResult() {
        return aResponse;
    }

    @Override
    public void characters(char[] ch, int start, int length) {
        // Vamos acumulando el texto contenido entre las etiquetas
        currentValue.append(ch, start, length);
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) {
        currentValue.setLength(0);
    }

    @Override
    public void endElement(String uri, String localName, String qName) {
        String name = localName != null && !localName.isEmpty() ? localName : qName;
        if ("codigoResultado".equalsIgnoreCase(name)) { aResponse.setCode(currentValue.toString().trim()); }
        if ("codigoDescripcion".equalsIgnoreCase(name)) { aResponse.setMessage(currentValue.toString().trim()); }
        if ("documentoTimbrado".equalsIgnoreCase(name)) { aResponse.setXml(currentValue.toString().trim()); }
    }

    @Override
    public void endDocument() {
        if (!"100".equals(aResponse.getCode())) {
            aResponse.setXml(null);
        }
    }

}
