package mx.com.edifact.nom2001.exception;

/**
 *
 * @author rgarcia
 */
public class ErrorProcesamientoXmlException extends ServiceException {

    public ErrorProcesamientoXmlException(Throwable cause) {
        super(ErrorCode.XML_ENTRADA_ERROR, cause);
    }
    
}
