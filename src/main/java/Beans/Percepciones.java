package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Uxmal
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Percepciones")
public class Percepciones {
    
    @XmlElement(name = "Percepcion")
    private List<Percepcion> Percepcion;
    
    @XmlElement(name = "JubilacionPensionRetiro")
    private Jubilacion Jubilacion;
    
    @XmlElement(name = "SeparacionIndemnizacion")
    private Separacion Separacion;

    public Jubilacion getJubilacion() {
        return Jubilacion;
    }

    public Separacion getSeparacion() {
        return Separacion;
    }

    public void setJubilacion(Jubilacion Jubilacion) {
        this.Jubilacion = Jubilacion;
    }

    public void setSeparacion(Separacion Separacion) {
        this.Separacion = Separacion;
    }

    public List<Percepcion> getPercepcion() {
        return Percepcion;
    }

    public void setPercepcion(List<Percepcion> Percepcion) {
        this.Percepcion = Percepcion;
    }
}
