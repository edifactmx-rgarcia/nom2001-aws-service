package mx.com.edifact.nom2001.exception;

/**
 *
 * @author rgarcia
 */
public class XmlMalFormadoException extends ServiceException {

    public XmlMalFormadoException(Throwable cause) {
        super(ErrorCode.XML_ENTRADA_MAL_FORMADO, cause);
    }
}
