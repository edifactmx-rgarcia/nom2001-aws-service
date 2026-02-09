package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 *
 * @author Uxmal
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Deduccion")
public class Deduccion {
    
    @XmlElement(name = "Dorden")
    private String Dorden;
    
    @XmlElement(name = "DTipoDeduccion")
    private String DTipoDeduccion;
    
    @XmlElement(name = "DClave")
    private String DClave;
    
    @XmlElement(name = "DConcepto")
    private String DConcepto;
    
    @XmlElement(name = "DImporteGravado")
    private String DImporteGravado;
    
    @XmlElement(name = "DImporteExento")
    private String DImporteExento;
    
    @XmlElement(name = "DUnidad")
    private String DUnidad;
    
    //variable para nomina 1.2
    @XmlElement(name = "DImporte")
    private String DImporte;

    public String getDImporte() {
        return DImporte;
    }

    public void setDImporte(String DImporte) {
        this.DImporte = DImporte;
    }
    public String getDorden() {
        return Dorden;
    }

    public void setDorden(String Dorden) {
        this.Dorden = Dorden;
    }

    public String getDTipoDeduccion() {
        return DTipoDeduccion;
    }

    public void setDTipoDeduccion(String DTipoDeduccion) {
        this.DTipoDeduccion = DTipoDeduccion;
    }

    public String getDClave() {
        return DClave;
    }

    public void setDClave(String DClave) {
        this.DClave = DClave;
    }

    public String getDConcepto() {
        return DConcepto;
    }

    public void setDConcepto(String DConcepto) {
        this.DConcepto = DConcepto;
    }

    public String getDImporteGravado() {
        return DImporteGravado;
    }

    public void setDImporteGravado(String DImporteGravado) {
        this.DImporteGravado = DImporteGravado;
    }

    public String getDImporteExento() {
        return DImporteExento;
    }

    public void setDImporteExento(String DImporteExento) {
        this.DImporteExento = DImporteExento;
    }

    public String getDUnidad() {
        return DUnidad;
    }

    public void setDUnidad(String DUnidad) {
        this.DUnidad = DUnidad;
    }
}
