package mx.com.edifact.merida.facturacion;

import Beans.Emisor;
import Beans.N9000;
import Beans.RespuestaTimbrado;
import mx.com.edifact.merida.admin.AdminEmisor;
import org.apache.log4j.Logger;
import org.jdom2.Document;

/**
 *
 * @author RobinsonGarcia
 */
public class Procesador{
    Logger log = Logger.getLogger(Procesador.class);
    private N9000 n9000;
    
    public Procesador(N9000 n9000){
        this.n9000 = n9000;
    }
    
    public void ejecutar() {
        AdminEmisor adminEmisor = new AdminEmisor();
        String rfcEmisor = n9000.getComprobante().getEmision().getRfcEmpresa();
        Emisor emisor = adminEmisor.cargar(rfcEmisor);
        GeneradorXML xml = new GeneradorXML(emisor, n9000);
        Document documentoXML = xml.formarXML();
        // Procesamos y timbramos el documento
        ServicioXML servicio = new ServicioXML();
        String xmlsellado = servicio.sellar(documentoXML, emisor.getLlave());
        String xmlcodificado = servicio.codificarXML(xmlsellado);
        SolicitudTimbrado solicitudTimbrado = new SolicitudTimbrado();
        RespuestaTimbrado respuestaTimbrado = solicitudTimbrado.procesar(rfcEmisor, xmlcodificado, emisor.getUrlTimbrado());        
        /*Doms.respuesta.setCodigo(String.valueOf(respuestaTimbrado.getCodigo()));
        Doms.respuesta.setMensage(respuestaTimbrado.getMensaje());
        if (respuestaTimbrado.getCodigo() == 100) {
            String base64XML = Base64.encodeBase64String(respuestaTimbrado.getDocumento().getBytes());
            Doms.respuesta.setXml(base64XML);
        }*/
    }
}