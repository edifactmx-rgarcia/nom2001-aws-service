package mx.com.edifact.nom2001.exception;

/**
 *
 * @author rgarcia
 */
public class ServiceException extends RuntimeException {
    private final ErrorCode aErrorCode;
    
    public ServiceException (ErrorCode aErrorCode) {
        super(aErrorCode.getDefaultMessage());
        this.aErrorCode = aErrorCode;
    }
    
    public ServiceException (ErrorCode aErrorCode, String sMessage) {
        super(sMessage);
        this.aErrorCode = aErrorCode;
    }
    
    public ServiceException (ErrorCode aErrorCode, Throwable cause) {
        super(aErrorCode.getDefaultMessage(), cause);
        this.aErrorCode = aErrorCode;
    }
    
    public ServiceException (ErrorCode aErrorCode, String sMessage, Throwable cause) {
        super(sMessage, cause);
        this.aErrorCode = aErrorCode;
    }
    
    public String getCode() { return aErrorCode.getCode(); }
}
