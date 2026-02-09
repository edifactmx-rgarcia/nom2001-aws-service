package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 *
 * @author LuisSulu
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "JubilacionPensionRetiro")
public class Jubilacion {

    @XmlElement(name = "IngresoAcumulable")
    private String IngresoAcumulable;
    
    @XmlElement(name = "IngresoNoAcumulable")
    private String IngresoNoAcumulable;
    
    @XmlElement(name = "TotalUnaExhibicion")
    private String TotalUnaExhibicion;
    
    @XmlElement(name = "TotalParcialidad")
    private String TotalParcialidad;
    
    @XmlElement(name = "MontoDiario")
    private String MontoDiario;

    public String getIngresoAcumulable() {
        return IngresoAcumulable;
    }

    public String getIngresoNoAcumulable() {
        return IngresoNoAcumulable;
    }

    public String getTotalUnaExhibicion() {
        return TotalUnaExhibicion;
    }

    public String getTotalParcialidad() {
        return TotalParcialidad;
    }

    public String getMontoDiario() {
        return MontoDiario;
    }

    public void setIngresoAcumulable(String IngresoAcumulable) {
        this.IngresoAcumulable = IngresoAcumulable;
    }

    public void setIngresoNoAcumulable(String IngresoNoAcumulable) {
        this.IngresoNoAcumulable = IngresoNoAcumulable;
    }

    public void setTotalUnaExhibicion(String TotalUnaExhibicion) {
        this.TotalUnaExhibicion = TotalUnaExhibicion;
    }

    public void setTotalParcialidad(String TotalParcialidad) {
        this.TotalParcialidad = TotalParcialidad;
    }

    public void setMontoDiario(String MontoDiario) {
        this.MontoDiario = MontoDiario;
    }
}
