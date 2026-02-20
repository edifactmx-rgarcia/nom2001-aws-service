package mx.com.edifact.nom2001.xml.generator;

import mx.com.edifact.nom2001.dto.CertificacionResult;

/**
 *
 * @author rgarcia
 */
public interface PacProvider {
    
    // 1. Construir el sobre (Lo que ya hacíamos)
    String buildEnvelope(String rfc, String invoiceXml);
    
    // 2. Extraer el XML timbrado de la respuesta (Lógica específica de cada PAC)
    CertificacionResult parseResponse(String xmlResponse);
}
