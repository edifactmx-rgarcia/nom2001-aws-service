/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.docsservice;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.apache.commons.codec.binary.Base64;

/**
 *
 * @author rgarcia
 */
public class DocsServiceClient {
    
    private final static String ENDPOINT = "http://localhost/nom2001_aws/documents/save-document";

    public boolean saveFile(String sPath, String sFileName, String sXmlB64, String sPdfB64) {

        try {
            // Credenciales Basic Auth
            final String sUsername = "edifactmx-nom2001";
            final String sPassword = "SDar45art3";
            String auth = sUsername + ":" + sPassword;
            String encodedAuth = Base64.encodeBase64String (auth.getBytes ());
            
            // JSON a enviar (ejemplo con xml/pdf en base64)
            String jsonBody = "{"
                    + "\"path\": \"" + sPath +"\","
                    + "\"fileName\": \"" + sFileName + "\","
                    + "\"xmlB64\": \"" + sXmlB64 + "\","
                    + "\"pdfB64\": \"" + sPdfB64 + "\""
                    + "}";
            
            // Cliente HTTP
            HttpClient client = HttpClient.newHttpClient();
            
            // Construir request con Basic Auth y JSON
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(ENDPOINT))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Basic " + encodedAuth)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();
            
            // Enviar request y obtener respuesta
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            System.out.println(response);
            System.out.println(response.body());
            return true;
        } catch (URISyntaxException | InterruptedException | IOException ex) {
            return false;
        }
    }

}
