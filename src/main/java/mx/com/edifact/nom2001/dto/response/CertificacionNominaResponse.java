package mx.com.edifact.nom2001.dto.response;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 *
 * @author rgarcia
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CertificacionResponse")
public class CertificacionNominaResponse {

    private String codigo;
    private String mensaje;
    private String xml;
    private String pdf;
    private String uuid;


    public CertificacionNominaResponse(String codigo, String mensaje) {
        this.codigo = codigo;
        this.mensaje = mensaje;
    }

    public CertificacionNominaResponse(String codigo, String mensaje, String xml, String pdf, String uuid) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.xml = xml;
        this.pdf = pdf;
        this.uuid = uuid;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getXml() {
        return xml;
    }

    public String getPdf() {
        return pdf;
    }

    public String getUuid() {
        return uuid;
    }


}
