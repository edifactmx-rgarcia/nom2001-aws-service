package mx.com.edifact.nom2001.service;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.com.edifact.nom2001.dto.CertificacionResult;
import mx.com.edifact.nom2001.dto.response.CertificacionNominaResponse;
import mx.com.edifact.nom2001.entity.Emisor;
import mx.com.edifact.nom2001.exception.ErrorCode;
import mx.com.edifact.nom2001.exception.ServiceException;
import mx.com.edifact.nom2001.xml.generator.PacProvider;
import mx.com.edifact.nom2001.xml.util.HttpSender;

/**
 *
 * @author rgarcia
 */
public class TimbradoService {
    
    private final PacProvider provider;
    private static final Charset XML_CHARSET = Charset.forName("ISO-8859-1");
    
    // Endpoints de TIMBRADO
    private static final String STAMP_PROD_URL = "https://www.edifactmx-pac.com/serviceCFDI4/timbraCFDI40.php?wsdl";
    private static final String STAMP_QA_URL = "https://edifactmx-qa.com/serviceCFDI4/timbraCFDI40.php?wsdl";
    
    // Endpoints de RECUPERACION
    private static final String RECOVERY_PROD_URL = "https://www.edifactmx-pac.com/serviceCFDI4/regresaCFDIU.php?wsdl";
    private static final String RECOVERY_QA_URL = "https://edifactmx-qa.com/serviceCFDI4/regresaCFDIU.php?wsdl";

    // Inyectamos el provider directamente
    public TimbradoService(PacProvider provider) {
        this.provider = provider;
    }
    
    public CertificacionResult stamp (Emisor emisor, String xmlBase64) {
        try {
            // Obtener el ambiente
            boolean isProd = "Produccion".equalsIgnoreCase(emisor.getUrlTimbrado());
            
            // Construir el sobre según el PAC inyectado
            String envelope = provider.buildEnvelope(emisor.getRFC(), xmlBase64);
            
            // 2. Enviar por red usando la utilidad
            String sStampUrl = isProd ? STAMP_PROD_URL : STAMP_QA_URL;
            String timbradoResponse = HttpSender.send(sStampUrl, envelope);
            
            // 3. Interpretar la respuesta inicial
            CertificacionResult procesarRespuesta = provider.parseResponse(timbradoResponse);
            
            // 4. Lógica de recuperación automática si el código es 202
            if ("307".equals(procesarRespuesta.getCode())) {
                String sRecoveryUrl = isProd ? RECOVERY_PROD_URL : RECOVERY_QA_URL;
                String recoveryResponse = HttpSender.send(sRecoveryUrl, envelope);
                procesarRespuesta = provider.parseResponse(recoveryResponse);
            }
            
            return procesarRespuesta;
        } catch (Exception ex) {
            throw new ServiceException(ErrorCode.CONEXION_PAC, "Error al consumir el servicio de timbrado. " + ex.getMessage(), ex);
        }
    }
}
