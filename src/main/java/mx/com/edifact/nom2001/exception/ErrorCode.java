package mx.com.edifact.nom2001.exception;

/**
 *
 * @author rgarcia
 */
public enum ErrorCode {
    
    
    XML_ENTRADA_VACIO("2000", "El XML de entrada es obligatorio y no fue proporcionado."),
    XML_ENTRADA_MAL_FORMADO("2001", "El XML de entrada no es válido o está mal formado."),
    XML_ENTRADA_ERROR("2004", "Error interno al procesar el XML."),
    
    EMISOR_NO_EXISTE("2010", "El RFC del emisor no se encuentra registrado."),
    EMISOR_INACTIVO("2011", "El emisor se encuentra inactivo."),
    EMISOR_SIN_CSD("2012", "El emisor no cuenta con un CSD cargado."),
    
    DOCUMENTO_DUPLICADO("2100", "El documento ya fue generado previamente."),
    DOCUMENTO_NO_ENCONTRADO("2101", "No existe un documento con los datos proporcionados."),
    DOCUMENTO_CANCELADO("2102", "El documento existe pero se encuentra cancelado."),
    
    ERROR_INTERNO("2400", "Error interno del servicio."),
    ERROR_MARSHALLING_XML("2401", "No fue posible generar el XML del comprobante."),
    ERROR_DESCIFRADO_CSD("2402", "Error al descifrar el certificado/clave privada."),
    ERROR_CARGANDO_CSD("2403", "Error al leer certificado."),
    ERROR_FIRMA_COMPROBANTE("2404", "Error al firmar el comprobante."),
    ERROR_CADENA_ORIGINAL("2405", "Error al generar cadena original."),
    ERROR_CONVERSION_BASE64("2405", "Error al convertir el comprobante a Base64."),
    
    CONEXION_PAC("2500", "Error al consumir el servicio del PAC."),
    RECIBO_GUARDAR_DB("2501", "El documento fue procesado correctamente, pero ocurrió un error al registrar la operación.");
    
    private final String sCode;
    private final String sDefaultMessage;

    private ErrorCode(String sCode, String sDefaultMessage) {
        this.sCode = sCode;
        this.sDefaultMessage = sDefaultMessage;
    }

    public String getCode() {
        return sCode;
    }

    public String getDefaultMessage() {
        return sDefaultMessage;
    }
   
}
