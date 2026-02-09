package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 *
 * @author Uxmal
 */
@XmlAccessorType(XmlAccessType.PROPERTY)
@XmlType(name = "Incapacidad")
public class Incapacidad {
    
    @XmlElement(name = "Iorden")
    private String Iorden;
    
    //Variables nomina 1.2
    private String descuento;
    private String diasIncapacidad;
    private String tipoIncapacidad;

    public String getIorden() {
        return Iorden;
    }

    public void setIorden(String Iorden) {
        this.Iorden = Iorden;
    }

    public String getDescuento() {
        return descuento;
    }
    
    @XmlElement(name = "IDescuento")
    public void setIDescuento(String descuento) {
        this.descuento = descuento;
    }

    @XmlElement(name = "Descuento")
    public void setDescuento(String descuento) {
        this.descuento = descuento;
    }

    public String getDiasIncapacidad() {
        return diasIncapacidad;
    }

    @XmlElement(name = "IDias")
    public void setIDiasIncapacidad(String diasIncapacidad) {
        this.diasIncapacidad = diasIncapacidad;
    }
    
    @XmlElement(name = "DiasIncapacidad")
    public void setDiasIncapacidad(String diasIncapacidad) {
        this.diasIncapacidad = diasIncapacidad;
    }

    public String getTipoIncapacidad() {
        return tipoIncapacidad;
    }
    
    @XmlElement(name = "ITipoIncapacidad")
    public void setITipoIncapacidad(String tipoIncapacidad) {
        this.tipoIncapacidad = tipoIncapacidad;
    }

    @XmlElement(name = "TipoIncapacidad")
    public void setTipoIncapacidad(String tipoIncapacidad) {
        this.tipoIncapacidad = tipoIncapacidad;
    }

}
