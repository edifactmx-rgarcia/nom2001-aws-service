package mx.com.edifact.nom2001.webservice;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import java.sql.SQLException;
import javax.sql.DataSource;
import mx.com.edifact.nom2001.config.DataSourceProvider;
import mx.com.edifact.nom2001.dto.CertificacionResult;
import mx.com.edifact.nom2001.dto.request.NOM2001;
import mx.com.edifact.nom2001.dto.response.CertificacionNominaResponse;
import mx.com.edifact.nom2001.exception.ErrorCode;
import mx.com.edifact.nom2001.exception.ServiceException;
import mx.com.edifact.nom2001.parser.Nom2001Parser;
import mx.com.edifact.nom2001.service.CertificacionNominaService;
import mx.com.edifact.nom2001.xml.writer.JaxbXmlWriter;

/**
 *
 * @author rgarcia
 */
@WebService(name = "NominaWebService")
public class NominaWebService {
    
    private static final Nom2001Parser aParser = new Nom2001Parser();
    private static final JaxbXmlWriter XML_WRITER = JaxbXmlWriter.builder().build();
    private final CertificacionNominaService aService = new CertificacionNominaService(XML_WRITER);
    
    static {
        try {
            // Validar la conexión a la base de datos
            DataSource ds = DataSourceProvider.getDataSource();
            ds.getConnection().close();
            System.out.println("DataSource y BD validados correctamente.");
            
        } catch (Exception e) {
            throw new RuntimeException("Error crítico de infraestructura. No se pudo inicializar la aplicación por problema de BD.", e);
        }
    }
    

    @WebMethod(operationName = "CertificacionNomina")
    @WebResult(name = "factura")
    public CertificacionNominaResponse CertificacionNomina(@WebParam(name = "xmlInput") String sXmlInput) {
        
        try {
            
            if (sXmlInput == null || sXmlInput.trim().isEmpty()) {
                throw new ServiceException(ErrorCode.XML_ENTRADA_VACIO);
            }
            
            NOM2001 aNom2001 = aParser.parse(sXmlInput);
        
            CertificacionResult aResult = aService.procesar(aNom2001);
            
            return new CertificacionNominaResponse(aResult.getCode(),
                    aResult.getMessage(), 
                    aResult.getXml(), 
                    aResult.getPdf(), 
                    aResult.getUuid());
            
        } catch (ServiceException ex) {
            return new CertificacionNominaResponse(ex.getCode(), ex.getMessage());
        } catch (Exception ex) {
            return new CertificacionNominaResponse("2400", "Error interno del servicio.");
        }
    }

}
