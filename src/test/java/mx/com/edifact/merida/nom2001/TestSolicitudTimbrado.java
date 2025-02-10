/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.nom2001;

import Beans.RespuestaTimbrado;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import mx.com.edifact.merida.doms.DocumentDOM;
import mx.com.edifact.merida.facturacion.SolicitudTimbrado;
import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

/**
 *
 * @author rgarcia
 */
public class TestSolicitudTimbrado {
    
    private static final Logger LOG = Logger.getLogger (TestSolicitudTimbrado.class);
    
    public static void main(String[] args) throws ParserConfigurationException, SAXException, IOException, TransformerException {
        SolicitudTimbrado aTimbrado = new SolicitudTimbrado ();
        
        DocumentDOM aDomParser = new DocumentDOM ();
        Document aDocument = aDomParser.getDocument (new File ("src/test/resources/documents/xml_sellado_global.xml"));
        String sCfdi = aDomParser.getString (aDocument);
        String sEncodeCfdi = Base64.encodeBase64String (sCfdi.getBytes (StandardCharsets.UTF_8));
        
        RespuestaTimbrado aRespuesta = aTimbrado.procesar ("IIA040805DZ4", sEncodeCfdi, "TEST");
        
        LOG.info ("Code:" + aRespuesta.getCodigo ());
        LOG.info ("Message:" + aRespuesta.getMensaje ());
    }
}
