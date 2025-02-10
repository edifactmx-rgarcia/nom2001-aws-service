//network communication via HTTP
package mx.com.edifact.merida.utilerias;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URL;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Vector;
import javax.mail.MessagingException;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import org.w3c.dom.Document;

/**
 *
 * @author RobinsonGarcia
 */
public class SimpleGenericHTTPSoapClient {
    /*private final Document doc;
    private final String hostURL;
    private String URI = "urn:edifactmx";
    private SOAPContext request;
    
    public SimpleGenericHTTPSoapClient(Document doc, String hostURL){
        this.doc = doc;
        this.hostURL = hostURL;
    }
	
    public String sendSOAPMessage() throws Exception{
        StringBuilder resultado = null;
        Envelope envelope = new Envelope(); 
        @SuppressWarnings("UseOfObsoleteCollectionType")
        Vector bodyElements = new Vector();
        bodyElements.add(doc.getDocumentElement());
        Body body = new Body();
        body.setBodyEntries(bodyElements);
        envelope.setBody(body); 
        Message msg = new Message();
        URL url = new URL(hostURL);
        
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(new KeyManager[0], new TrustManager[]{new DefaultTrustManager()}, new SecureRandom());
        SSLContext.setDefault(ctx);
        
        msg.send (url, URI, envelope);
        request = msg.getRequestSOAPContext();
        SOAPTransport st = msg.getSOAPTransport();
        BufferedReader br = st.receive ();
        String line = br.readLine();
        if (line != null) {
            resultado = new StringBuilder();
            while (line != null) {
                resultado.append(line);
                line = br.readLine();
            }
        }
        return resultado == null ? null : resultado.toString();
    }
    
    public String getRequest(String path, String nameFile) throws IOException, MessagingException {
        return soapContextoToString(request);
    }*/
    
    /*public void saveResponse(String path, String nameFile) throws IOException, MessagingException {
        Output output = new Output(path, nameFile);
        output.saveTxt(response);
    }*/
    
    /*private String soapContextoToString(SOAPContext context) throws IOException, MessagingException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        context.writeTo(baos);
        return new String(baos.toByteArray());
    }
    
    private static class DefaultTrustManager implements X509TrustManager {
        @Override
        public void checkClientTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
        }
        @Override
        public void checkServerTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
        }
        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return null;
        }
    }

    public void setURI(String URI) {
        this.URI = URI;
    }*/
}
