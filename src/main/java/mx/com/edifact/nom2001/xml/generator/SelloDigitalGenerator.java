package mx.com.edifact.nom2001.xml.generator;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.transform.Templates;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import mx.com.edifact.nom2001.exception.ErrorCode;
import mx.com.edifact.nom2001.exception.ServiceException;
import org.w3c.dom.Document;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 *
 * @author rgarcia
 */
public class SelloDigitalGenerator {

    private static final TransformerFactory FACTORY = TransformerFactory.newInstance();
    private final Templates xsltTemplate;

    public SelloDigitalGenerator() throws TransformerConfigurationException, FileNotFoundException, IOException {
        try (InputStream is = getClass().getResourceAsStream("/xslt/cadenaoriginal_4_0.xslt")) {

            if (is == null) {
                throw new FileNotFoundException("No se encontró el archivo XSLT en el classpath.");
            }

            StreamSource source = new StreamSource(is);
            // Obtenemos la URL real de la carpeta xslt en el classpath
            URL folderUrl = getClass().getResource("/xslt/");
            if (folderUrl != null) {
                // Esto le dice al motor: "Si buscas un include, búscalo aquí"
                source.setSystemId(folderUrl.toExternalForm());
            }

            this.xsltTemplate = FACTORY.newTemplates(source);
        }
    }

    public void generateDigitalSignature(Document xmlDoc, PrivateKey privateKey) {
        try {
            // 1. Obtener Cadena Original
            String cadenaOriginal = generarCadenaOriginal(xmlDoc);
            
            // 2. Firmar con algoritmos estándar (RSA con SHA256)
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(cadenaOriginal.getBytes(StandardCharsets.UTF_8));
            
            byte[] signedData = signature.sign();
            String sSello = Base64.getEncoder().encodeToString(signedData);
            xmlDoc.getDocumentElement().setAttribute("Sello", sSello);
        } catch (TransformerException ex) {
            throw new ServiceException(ErrorCode.ERROR_CADENA_ORIGINAL, ex);
        } catch (InvalidKeyException | NoSuchAlgorithmException | SignatureException ex) {
            throw new ServiceException(ErrorCode.ERROR_FIRMA_COMPROBANTE, ex);
        }
    }

    private String generarCadenaOriginal(Document xmlDoc) throws TransformerException {
        StringWriter sw = new StringWriter();
        Transformer transformer = xsltTemplate.newTransformer();
        transformer.transform(new DOMSource(xmlDoc), new StreamResult(sw));
        return sw.toString();
    }
}
