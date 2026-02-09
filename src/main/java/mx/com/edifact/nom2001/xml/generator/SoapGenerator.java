package mx.com.edifact.nom2001.xml.generator;

/**
 *
 * @author rgarcia
 */
public class SoapGenerator {
    
    // El Agente TI suele ser fijo por proveedor, podrías tenerlo como constante
    private static final String AGENTE_TI_DEFAULT = "EDI101020E99";

    /**
     * Envuelve un CFDI ya generado en un sobre SOAP para el PAC.
     */
    public static String createTimbradoEnvelope(String rfc, String cfdiXmlBase64) {
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/" 
                               xmlns:xsd="http://www.w3.org/2001/XMLSchema" 
                               xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" 
                               xmlns:tns="urn:respuestaTimbrado">
                <SOAP-ENV:Body>
                    <tns:timbrarCFDI>
                        <suscriptorRFC xsi:type="xsd:string">%s</suscriptorRFC>
                        <agenteTI xsi:type="xsd:string">%s</agenteTI>
                        <documentoXML xsi:type="xsd:string">%s></documentoXML>
                    </tns:timbrarCFDI>
                </SOAP-ENV:Body>
            </SOAP-ENV:Envelope>"""
            .formatted(rfc, AGENTE_TI_DEFAULT, cfdiXmlBase64);
    }
}
