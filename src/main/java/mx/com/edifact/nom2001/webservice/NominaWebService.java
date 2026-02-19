package mx.com.edifact.nom2001.webservice;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import mx.com.edifact.nom2001.dto.request.NOM2001;
import mx.com.edifact.nom2001.dto.response.CertificacionNominaResponse;
import mx.com.edifact.nom2001.parser.Nom2001Parser;
import mx.com.edifact.nom2001.service.CertificacionNominaService;
import mx.com.edifact.nom2001.xml.writer.JaxbXmlWriter;

/**
 *
 * @author rgarcia
 */
@WebService(name = "NominaWebService")
public class NominaWebService {
    
    private static final JaxbXmlWriter XML_WRITER = JaxbXmlWriter.builder().build();
    private final CertificacionNominaService aService = new CertificacionNominaService(XML_WRITER);
    

    @WebMethod(operationName = "CertificacionNomina")
    @WebResult(name = "factura")
    public CertificacionNominaResponse CertificacionNomina(@WebParam(name = "xmlInput") String sXmlInput) {
        if (sXmlInput == null || sXmlInput.trim().isEmpty()) {
            return new CertificacionNominaResponse("2005", "El XML de entrada es obligatorio y no fue proporcionado.");
        }
        
        Nom2001Parser aParser = new Nom2001Parser();
        NOM2001 aNom2001 = aParser.parse(sXmlInput);
        
        return aService.procesar(aNom2001);
    }

}
