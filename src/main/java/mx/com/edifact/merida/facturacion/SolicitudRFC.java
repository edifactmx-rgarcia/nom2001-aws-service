package mx.com.edifact.merida.facturacion;

import Beans.RespuestaConsulta;
import java.io.IOException;
import java.net.http.HttpResponse;
import javax.xml.parsers.ParserConfigurationException;
import mx.com.edifact.merida.doms.DocumentDOM;
import mx.com.edifact.merida.utilerias.HttpSoapClient;
import mx.com.edifact.merida.utilerias.RfcRequest;
import mx.com.edifact.merida.utilerias.SimpleGenericHTTPSoapClient;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

/**
 *
 * @author RobinsonGarcia
 */
public class SolicitudRFC {
    
    private RespuestaConsulta respuestaConsulta = null;
//    Logger log = Logger.getLogger(SolicitudRFC.class);
    private static final String URL_DE_CONSULTA = "https://multiproposito.cfdise.com/obtenerdatos/obtieneDatos.php?wsdl";
    
    public RespuestaConsulta procesar(String rfc) {
        try {
            RfcRequest aRfcRequest = new RfcRequest ();
            aRfcRequest.setM_sRfc (rfc);
            String sRequest = aRfcRequest.buildRequest ();
            
            HttpSoapClient aClient = new HttpSoapClient ();
            HttpResponse<String> aResponse = aClient.sendSoapMessage(sRequest, URL_DE_CONSULTA);
            _abrirRespuesta (aResponse);
        } catch (Exception ex) {
            respuestaConsulta = new RespuestaConsulta();
            respuestaConsulta.setRfc(rfc);
        }
        return respuestaConsulta;
    }
    
    private void _abrirRespuesta (HttpResponse<String> aResponse) {
        String sMessage = aResponse.body ();
        respuestaConsulta = new RespuestaConsulta();
        respuestaConsulta.setRfc (_extractValue (sMessage, "rfc"));
        respuestaConsulta.setNombre (_extractValue (sMessage, "nombrerazonsocial"));
        respuestaConsulta.setCodigoPostal (_extractValue (sMessage, "codigopostal"));
    }
    
    private String _extractValue (String sMessage, String sName) {
        String startTag = "<" + sName + " xsi:type=\"xsd:string\">";
        String endTag = "</" + sName + ">";
        int startIndex = sMessage.indexOf (startTag) + startTag.length();
        int endIndex = sMessage.indexOf (endTag);
        return (startIndex > -1 && endIndex > startIndex) ? sMessage.substring (startIndex, endIndex) : "";
    }
    
    private void abrirRespuesta(String respuesta) throws Exception {
        DocumentDOM xDOM = new DocumentDOM();
        Document domrespuesta = null;
        try {
            domrespuesta = xDOM.getDocument(respuesta);
        } catch (IOException | ParserConfigurationException | SAXException ex) {
//            log.error("No es posible procesar la respuesta del pac", ex);
//            log.error("Respuesta con error " + respuesta);
            throw new Exception("No es posible procesar la respuesta del pac " + ex.getMessage());
        }
        respuestaConsulta = new RespuestaConsulta();
        //Obtenemos la respuesta del timbrado
        String rfc = domrespuesta.getElementsByTagName("rfc").item(0).getTextContent();
        String nombre = domrespuesta.getElementsByTagName("nombrerazonsocial").item(0).getTextContent();
        String codigoPostal = domrespuesta.getElementsByTagName("codigopostal").item(0).getTextContent();
        
        respuestaConsulta.setRfc(rfc);
        respuestaConsulta.setNombre(nombre);
        respuestaConsulta.setCodigoPostal(codigoPostal);
    }
    
    public static void main(String[] args) {
        SolicitudRFC solicitudRfc = new SolicitudRFC();
        System.out.println(solicitudRfc.procesar("GRA131205N93").getNombre());
    }
}
