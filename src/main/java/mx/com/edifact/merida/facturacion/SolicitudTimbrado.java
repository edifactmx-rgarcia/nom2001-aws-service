package mx.com.edifact.merida.facturacion;

import Beans.RespuestaConsulta;
import java.io.File;
import Beans.RespuestaTimbrado;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.http.HttpResponse;
import javax.xml.parsers.ParserConfigurationException;
import mx.com.edifact.merida.doms.DocumentDOM;
import mx.com.edifact.merida.utilerias.HttpSoapClient;
import mx.com.edifact.merida.utilerias.InvoiceRequest;
import mx.com.edifact.merida.utilerias.Parametros;
import mx.com.edifact.merida.utilerias.SimpleGenericHTTPSoapClient;
import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/**
 *
 * @author RobinsonGarcia
 */
public class SolicitudTimbrado {
    
    private static final Logger log = Logger.getLogger(SolicitudTimbrado.class);
    private static final String URL_DE_PRUEBA_4_0 = "https://comprobantes-fiscales.com/serviceCFDI4/timbraCFDI.php?wsdl";
    private static final String URL_DE_PRODUCCION_4_0 = "https://www.edifactmx-pac.com/serviceCFDI4/timbraCFDI40.php?wsdl";
    
    private static final String URL_DE_PRUEBA_RECUPERACION = "https://comprobantes-fiscales.com/service/regresaCFDIU.php?wsdl";
    private static final String URL_DE_PRODUCCION_RECUPERACION = "https://www.edifactmx-pac.com/serviceCFDI/regresaCFDIU.php?wsdl";
    
    private RespuestaTimbrado respuestaTimbrado = null;
    
    public RespuestaTimbrado procesar(String rfc, String documentoXML, String urlTimbrado){
        String answerSOAPMessage = null;
        try {
            InvoiceRequest aRequest = new InvoiceRequest ();
            aRequest.setM_sRfc (rfc);
            aRequest.setM_sInvoice (documentoXML);
            String sRequest = aRequest.buildRequest ();
            
            String url = urlTimbrado.equals("Produccion") ? URL_DE_PRODUCCION_4_0 : URL_DE_PRUEBA_4_0;
            
            HttpSoapClient aSoapClient = new HttpSoapClient ();
            HttpResponse<String> aResponse = aSoapClient.sendSoapMessage (sRequest, url);
            if (aResponse != null && aResponse.statusCode () == 200) {
                _abrirRespuesta (aResponse);
            } else {
                throw new Exception (aResponse.statusCode () + "::" + aResponse.body ());
            }
            
        } catch (Exception ex) {
            log.error("Ocurrio un error al procesar la respuesta del PAC");
            log.error(answerSOAPMessage);
            respuestaTimbrado = new RespuestaTimbrado();
            respuestaTimbrado.setCodigo("0");
            respuestaTimbrado.setMensaje(ex.toString());
        }
        return respuestaTimbrado;
    }
    
    
    public RespuestaTimbrado recuperaCFDI(String rfc, String documentoXML, String urlTimbrado){
        try {
            InvoiceRequest aRequest = new InvoiceRequest ();
            aRequest.setM_sRfc (rfc);
            aRequest.setM_sInvoice (documentoXML);
            String sRequest = aRequest.buildRequest ();
            
            String url = urlTimbrado.equals("Produccion") ? URL_DE_PRODUCCION_RECUPERACION : URL_DE_PRUEBA_RECUPERACION;
            
            HttpSoapClient aSoapClient = new HttpSoapClient ();
            HttpResponse<String> aResponse = aSoapClient.sendSoapMessage (sRequest, url);
            if (aResponse != null && aResponse.statusCode () == 200) {
                _abrirRespuesta (aResponse);
            } else {
                throw new Exception (aResponse.statusCode () + "::" + aResponse.body ());
            }
            
        } catch (Exception ex) {
            respuestaTimbrado = new RespuestaTimbrado();
            respuestaTimbrado.setCodigo("0");
            respuestaTimbrado.setMensaje(ex.toString());
        }
        return respuestaTimbrado;
    }
    
    private void abrirRespuesta(String respuesta) throws Exception {
        DocumentDOM xDOM = new DocumentDOM();
        Document domrespuesta = null;
        try {
            domrespuesta = xDOM.getDocument(respuesta);
        } catch (IOException | ParserConfigurationException | SAXException ex) {
            log.error("No es posible procesar la respuesta del pac", ex);
            log.error("Respuesta con error " + respuesta);
            throw new Exception("No es posible procesar la respuesta del pac " + ex.getMessage());
        }
        respuestaTimbrado = new RespuestaTimbrado();
        //Obtenemos la respuesta del timbrado
        String codigo = domrespuesta.getElementsByTagName("codigoResultado").item(0).getTextContent();
        String mensaje = domrespuesta.getElementsByTagName("codigoDescripcion").item(0).getTextContent();
        if (codigo.equals("100")) {
            String documento = domrespuesta.getElementsByTagName("documentoTimbrado").item(0).getTextContent();
            documento =  new String(Base64.decodeBase64(documento),"UTF-8");
            respuestaTimbrado.setDocumento(documento);
        }
        respuestaTimbrado.setCodigo(codigo);
        respuestaTimbrado.setMensaje(mensaje);
    }
    
    private void _abrirRespuesta (HttpResponse<String> aResponse) throws Exception {
        String sMessage = aResponse.body ();
        respuestaTimbrado = new RespuestaTimbrado();
        String sCodigoResultado = _extractValue (sMessage, "codigoResultado");
        respuestaTimbrado.setCodigo (sCodigoResultado);
        respuestaTimbrado.setMensaje (_extractValue (sMessage, "codigoDescripcion"));
        if (sCodigoResultado.equals ("100")) {
            String sDocumento = _extractValue (sMessage, "documentoTimbrado");
            sDocumento =  new String(Base64.decodeBase64(sDocumento),"UTF-8");
            respuestaTimbrado.setDocumento (sDocumento);
        }
        
    }
    
    private String _extractValue (String sMessage, String sName) {
        String startTag = "<" + sName + " xsi:type=\"xsd:string\">";
        String endTag = "</" + sName + ">";
        int startIndex = sMessage.indexOf (startTag) + startTag.length();
        int endIndex = sMessage.indexOf (endTag);
        return (startIndex > -1 && endIndex > startIndex) ? sMessage.substring (startIndex, endIndex) : "";
    }
}
