package mx.com.edifact.nom2001.xml.generator;

import java.io.IOException;
import java.io.StringReader;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import mx.com.edifact.nom2001.dto.response.CertificacionNominaResponse;
import mx.com.edifact.nom2001.parser.XmlResponseHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 *
 * @author rgarcia
 */
public class EdifactProvider implements PacProvider {

    private static final SAXParserFactory SPF;

    static {
        SPF = SAXParserFactory.newInstance();
    }

    @Override
    public String buildEnvelope(String rfc, String invoiceXml) {
        return SoapGenerator.createTimbradoEnvelope(rfc, invoiceXml);
    }

    @Override
    public CertificacionNominaResponse parseResponse(String xmlResponse) {
        if (xmlResponse == null || xmlResponse.isBlank()) {
            throw new IllegalArgumentException("La respuesta del PAC está vacía.");
        }
        try {
            SAXParser aParser = SPF.newSAXParser();

            XmlResponseHandler aResponseHandler = new XmlResponseHandler();
            StringReader reader = new StringReader(xmlResponse);
            InputSource is = new InputSource(reader);
            aParser.parse(is, aResponseHandler);
            return aResponseHandler.getResult();

        } catch (ParserConfigurationException e) {
            // Error grave: La configuración del parser es incompatible con esta JVM
            // logger.error("Error crítico de configuración del parser XML", e);
            throw new RuntimeException("Configuración de XML inválida", e);
        } catch (SAXException e) {
            // El PAC mandó algo que no es XML (ejemplo: un error 404 en HTML)
            throw new RuntimeException("Error de formato XML en la respuesta del PAC", e);
        } catch (IOException e) {
            // Error de lectura del String (poco probable, pero necesario por firma)
            throw new RuntimeException("Error de lectura al procesar el XML", e);
        }

    }

}
