package mx.com.edifact.nom2001.dto;

/**
 *
 * @author rgarcia
 */
public class CertificacionResult {
    
    private String sCode;
    private String sMessage;
    private String sXml;
    private String sPdf;
    private String sUuid;

    public String getCode() {
        return sCode;
    }

    public void setCode(String sCode) {
        this.sCode = sCode;
    }

    public String getMessage() {
        return sMessage;
    }

    public void setMessage(String sMessage) {
        this.sMessage = sMessage;
    }

    public String getXml() {
        return sXml;
    }

    public void setXml(String sXml) {
        this.sXml = sXml;
    }

    public String getPdf() {
        return sPdf;
    }

    public void setPdf(String sPdf) {
        this.sPdf = sPdf;
    }

    public String getUuid() {
        return sUuid;
    }

    public void setUuid(String sUuid) {
        this.sUuid = sUuid;
    }
}
