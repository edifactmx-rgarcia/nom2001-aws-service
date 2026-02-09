package mx.com.edifact.nom2001.dto.response;

import jakarta.xml.bind.annotation.XmlType;

/**
 *
 * @author rgarcia
 */
@XmlType(name = "CertificacionResponse")
public class CertificacionNominaResponse {

    private String codigo;
    private String mensaje;
    private String xml;
    private String pdf;
    private String uuid;

    public CertificacionNominaResponse() {
    }

    public CertificacionNominaResponse(String codigo, String mensaje) {
        this.codigo = codigo;
        this.mensaje = mensaje;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getXml() {
        return xml;
    }

    public void setXml(String xml) {
        this.xml = xml;
    }

    public String getPdf() {
        return pdf;
    }

    public void setPdf(String pdf) {
        this.pdf = pdf;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
    
    
}
