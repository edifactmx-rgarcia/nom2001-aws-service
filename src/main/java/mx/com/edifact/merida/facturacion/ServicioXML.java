package mx.com.edifact.merida.facturacion;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.keyinfo.KeyInfoFactory;
import javax.xml.crypto.dsig.keyinfo.X509Data;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Result;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import mx.com.edifact.merida.utilerias.Parametros;
import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.output.XMLOutputter;
import org.jdom2.transform.JDOMResult;
import org.jdom2.transform.JDOMSource;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 *
 * @author RobinsonGarcia
 */
public class ServicioXML {
    
    Logger log = Logger.getLogger(ServicioXML.class);
    private String carpeta;
    
    public ServicioXML(){
        carpeta = Parametros.getInstance().getWorkDir();
        //carpeta = "/var/www/html/nomina9000/WebService";
    }
    
    public String sellar(Document documentoXML, PrivateKey llave){
        String strSello = null;
        try {
            //Obtenemos la cadena original a partir del documento XML
            Element root = documentoXML.getRootElement();
            JDOMSource source = new JDOMSource(documentoXML);
            JDOMResult result = new JDOMResult();
            Transformer xslt = cargarXSLT();
            xslt.transform(source, result);
            List a = result.getResult();
            String cadenaOriginal = a.get(0).toString().substring(a.get(0).toString().indexOf("||"), a.get(0).toString().lastIndexOf("||") + 2);
            
            //Se firma la cadena original y se obtiene el sello sin codificar
            Signature instance = Signature.getInstance("SHA1withRSA");
            instance.initSign(llave);
            Charset csets = Charset.forName("UTF-8");
            instance.update(csets.encode(cadenaOriginal));
            byte[] signature = instance.sign();
            
            //Se crea el sellodigital codificado y se agrega al documento XML
            String sellodigital = Base64.encodeBase64String(signature);
            root.setAttribute("sello", sellodigital);
            strSello = new XMLOutputter().outputString(root);
            
        } catch (Exception ex) {
            log.error("No es posible sellar el documento.");
        }
        return strSello;
    }
    
    private Transformer cargarXSLT(){
        Transformer transformer = null;
        try {
            String strXSLT = carpeta + "/xslt_xsd/cadenaoriginal_3_2.xslt";
            TransformerFactory tFactory = TransformerFactory.newInstance();
            transformer = tFactory.newTransformer(new StreamSource(new File(strXSLT)));
        } catch (TransformerConfigurationException ex) {
            log.error("No es posible obtener el xslt. Error: " + ex.getMessage());
        }
        return transformer;
    }
    
    public boolean validarXML(String documentoXML){
        try {
            String strXSD = carpeta + "/xslt_xsd/cfdv32.xsd";
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = schemaFactory.newSchema(new File(strXSD));
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(new StringReader(documentoXML)));
            return true;
        } catch (SAXException | IOException ex) {
            log.error("No es posible validar el documento." + ex.getMessage());
            return false;
        }
    }
    
    public String codificarXML(String documentoXML){
        String codificado = null;
        try {
            codificado = Base64.encodeBase64String(documentoXML.getBytes("UTF-8"));
        } catch (Exception ex){}
        return codificado;
    }
    
    public String codificarXMLC(String documentoXML){
        XMLSignatureFactory fac = XMLSignatureFactory.getInstance("DOM");
        try {
            Reference ref = fac.newReference("",
                    fac.newDigestMethod(DigestMethod.SHA1, null),
                    Collections.singletonList(fac.newTransform(Transform.ENVELOPED, (TransformParameterSpec) null)),
                    null, null);
            SignedInfo si = fac.newSignedInfo(fac.newCanonicalizationMethod(CanonicalizationMethod.INCLUSIVE, (C14NMethodParameterSpec) null),
                    fac.newSignatureMethod(SignatureMethod.RSA_SHA1, null),
                    Collections.singletonList(ref));

            KeyStore ks = KeyStore.getInstance("JKS");
            ks.load(new FileInputStream("keystore.paginaweb"), "importkey".toCharArray());
            KeyStore.PrivateKeyEntry keyEntry = (KeyStore.PrivateKeyEntry) ks.getEntry("importkey", new KeyStore.PasswordProtection("importkey".toCharArray()));
            X509Certificate cert = (X509Certificate) keyEntry.getCertificate();

            // Create the KeyInfo containing the X509Data.
            KeyInfoFactory kif = fac.getKeyInfoFactory();
            List x509Content = new ArrayList();
            x509Content.add(kif.newX509IssuerSerial(cert.getIssuerDN().getName(), cert.getSerialNumber()));
            x509Content.add(cert);
            X509Data xd = kif.newX509Data(x509Content);
            KeyInfo ki = kif.newKeyInfo(Collections.singletonList(xd));

            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);

            InputSource source = new InputSource(new StringReader(documentoXML));
            org.w3c.dom.Document doc = dbf.newDocumentBuilder().parse(source);
            DOMSignContext dsc = new DOMSignContext(keyEntry.getPrivateKey(), doc.getDocumentElement());

            XMLSignature signature = fac.newXMLSignature(si, ki);
            // Marshal, generate, and sign the enveloped signature.
            signature.sign(dsc);

            StringWriter xmlFinal = new StringWriter();
            Result destino = new StreamResult(xmlFinal);
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer trans = tf.newTransformer();
            trans.transform(new DOMSource(doc), destino);
            return xmlFinal.toString();
        } catch (Exception ex) {
            log.error("No es posible codificar el documento para cancelación. " + ex.getMessage());
            return null;
        }
    }
}
