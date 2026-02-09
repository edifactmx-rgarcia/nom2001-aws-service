package mx.com.edifact.nom2001.xml.util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.time.Duration;
import java.util.concurrent.Executors;

/**
 *
 * @author rgarcia
 */
public class HttpSender {
    
    // Cliente único para toda la aplicación (Thread-safe)
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .executor(Executors.newVirtualThreadPerTaskExecutor()) // Optimizado Java 21
            .build();

    private static final Charset ISO_8859_1 = Charset.forName("ISO-8859-1");

    /**
     * Método principal para timbrar. 
     * Recibe el objeto con los parámetros y devuelve la respuesta del PAC.
     */
    public static String send(String endpointUrl, String soapRequest) throws Exception {

        // 2. Configurar la petición
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpointUrl))
                .header("Content-Type", "text/xml; charset=ISO-8859-1")
                .POST(HttpRequest.BodyPublishers.ofString(soapRequest, ISO_8859_1))
                .build();

        // 3. Enviar y recibir
        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return response.body(); // XML de respuesta exitosa
        } else {
            throw new RuntimeException("Error PAC (" + response.statusCode() + "): " + response.body());
        }
    }
}
