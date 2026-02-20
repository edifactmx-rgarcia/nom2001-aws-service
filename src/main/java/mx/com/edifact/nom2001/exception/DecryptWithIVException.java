package mx.com.edifact.nom2001.exception;

/**
 *
 * @author rgarcia
 */
public class DecryptWithIVException extends ServiceException {

    public DecryptWithIVException(ErrorCode aErrorCode) {
        super(aErrorCode);
    }

    public DecryptWithIVException(ErrorCode aErrorCode, Throwable cause) {
        super(aErrorCode, cause);
    }
    
}
