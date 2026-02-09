package mx.com.edifact.nom2001.exception;

/**
 *
 * @author rgarcia
 */
public class EntityNotFoundException extends RuntimeException {
    
    public EntityNotFoundException(String message) {
        super(message);
    }
}
