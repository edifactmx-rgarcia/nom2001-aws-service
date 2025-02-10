/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.apache.log4j.Logger;


/**
 *
 * @author rgarcia
 */
public class HttpSoapClient {
    
    private static final Logger LOG = Logger.getLogger (HttpSoapClient.class);
    
    public HttpResponse<String> sendSoapMessage (String sRequest, String sEndpoint) throws IOException, InterruptedException {
        URI aURL = URI.create (sEndpoint);
        HttpClient aClient = HttpClient.newHttpClient ();
        HttpRequest aHttpRequest = HttpRequest.newBuilder ().uri (aURL)
				              .header ("Content-Type", "text/xml; charset=ISO-8859-1")
				              .POST (HttpRequest.BodyPublishers.ofString (sRequest))
                                              .build ();
	HttpResponse<String> aResponse = aClient.send (aHttpRequest, HttpResponse.BodyHandlers.ofString());
        

        if (aResponse.statusCode() != 200) {
            String sErrMessage = String.format("Error al consumir el servicio de timbrado :: %s > $s",
                                               aResponse.statusCode (),
                                               aResponse.body ());
            LOG.error (sErrMessage);
        }
        return aResponse;
    }
    
}
