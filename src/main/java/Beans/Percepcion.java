package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;
import mx.com.edifact.nom2001.dto.request.AccionesOTitulos;
import mx.com.edifact.nom2001.dto.request.HorasExtra;

/**
 *
 * @author Uxmal
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Percepcion")
public class Percepcion {

    @XmlElement(name = "Porden")
    private String Porden;
    
    @XmlElement(name = "PTipoPercepcion")
    private String PTipoPercepcion;
    
    @XmlElement(name = "PClave")
    private String PClave;
    
    @XmlElement(name = "PConcepto")
    private String PConcepto;
    
    @XmlElement(name = "PImporteGravado")
    private String PImporteGravado;
    
    @XmlElement(name = "PImporteExento")
    private String PImporteExento;
    
    @XmlElement(name = "PUnidad")
    private String PUnidad;
    
    //Variables para nomina 1.2
    @XmlElement(name = "AccionesOTitulos")
    private AccionesOTitulos accionesOTitulos;
    
    @XmlElementWrapper(name = "HorasExtras")
    @XmlElement(name = "HorasExtra")
    private final List<HorasExtra> listaHorasExtras = new ArrayList<>();

    public String getPorden() {
        return Porden;
    }

    public void setPorden(String Porden) {
        this.Porden = Porden;
    }

    public String getPTipoPercepcion() {
        return PTipoPercepcion;
    }

    public void setPTipoPercepcion(String PTipoPercepcion) {
        this.PTipoPercepcion = PTipoPercepcion;
    }

    public String getPClave() {
        return PClave;
    }

    public void setPClave(String PClave) {
        this.PClave = PClave;
    }

    public String getPConcepto() {
        return PConcepto;
    }

    public void setPConcepto(String PConcepto) {
        this.PConcepto = PConcepto;
    }

    public String getPImporteGravado() {
        return PImporteGravado;
    }

    public void setPImporteGravado(String PImporteGravado) {
        this.PImporteGravado = PImporteGravado;
    }

    public String getPImporteExento() {
        return PImporteExento;
    }

    public void setPImporteExento(String PImporteExento) {
        this.PImporteExento = PImporteExento;
    }

    public String getPUnidad() {
        return PUnidad;
    }

    public void setPUnidad(String PUnidad) {
        this.PUnidad = PUnidad;
    }

    public AccionesOTitulos getAccionesOTitulos() {
        return accionesOTitulos;
    }

    public void setAccionesOTitulos(AccionesOTitulos accionesOTitulos) {
        this.accionesOTitulos = accionesOTitulos;
    }

    public List<HorasExtra> getListaHorasExtras() {
        return listaHorasExtras;
    }
}
