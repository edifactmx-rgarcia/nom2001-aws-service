package mx.com.edifact.nom2001.parser;

import mx.com.edifact.nom2001.dto.response.CertificacionNominaResponse;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

/**
 *
 * @author rgarcia
 */
public class XmlResponseHandler extends DefaultHandler {

    private StringBuilder currentValue = new StringBuilder();
    private final CertificacionNominaResponse aResponse = new CertificacionNominaResponse();

    public CertificacionNominaResponse getResult() {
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
        if ("codigoResultado".equalsIgnoreCase(name)) { aResponse.setCodigo(currentValue.toString().trim()); }
        if ("codigoDescripcion".equalsIgnoreCase(name)) { aResponse.setMensaje(currentValue.toString().trim()); }
        if ("documentoTimbrado".equalsIgnoreCase(name)) { aResponse.setXml(currentValue.toString().trim()); }
    }

    @Override
    public void endDocument() {
        if (!"100".equals(aResponse.getCodigo())) {
            aResponse.setXml(null);
        }
    }

}
