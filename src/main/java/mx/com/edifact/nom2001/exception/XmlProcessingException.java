package mx.com.edifact.nom2001.exception;

/**
 *
 * @author rgarcia
 */
public class XmlProcessingException extends Exception {

    public XmlProcessingException(String message) {
        super(message);
    }

    public XmlProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
    
}
