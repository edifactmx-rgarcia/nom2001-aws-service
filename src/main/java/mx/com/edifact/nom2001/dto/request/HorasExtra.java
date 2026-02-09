package mx.com.edifact.nom2001.dto.request;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 *
 * @author rgarcia
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "HorasExtra")
public class HorasExtra {
    
    @XmlElement(name = "Horden")
    private String orden;
    
    @XmlElement(name = "Dias")
    private String dias;
    
    @XmlElement(name = "TipoHoras")
    private String tipoHoras;
    
    @XmlElement(name = "HorasExtra")
    private String horasExtra;
    
    @XmlElement(name = "ImportePagado")
    private String importePagado;

    public String getOrden() {
        return orden;
    }

    public void setOrden(String orden) {
        this.orden = orden;
    }

    public String getDias() {
        return dias;
    }

    public void setDias(String dias) {
        this.dias = dias;
    }

    public String getTipoHoras() {
        return tipoHoras;
    }

    public void setTipoHoras(String tipoHoras) {
        this.tipoHoras = tipoHoras;
    }

    public String getHorasExtra() {
        return horasExtra;
    }

    public void setHorasExtra(String horasExtra) {
        this.horasExtra = horasExtra;
    }

    public String getImportePagado() {
        return importePagado;
    }

    public void setImportePagado(String importePagado) {
        this.importePagado = importePagado;
    }
}
