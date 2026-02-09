package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Uxmal
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Conceptos")
public class Conceptos {
    
    @XmlElement(name = "Percepciones")
    private Percepciones Percepciones;
    
    @XmlElementWrapper(name = "Deducciones")
    @XmlElement(name = "Deduccion")
    private final List<Deduccion> ListaDeducciones = new ArrayList<>();
    
    //Variables para nomina 1.2
    @XmlElementWrapper(name = "OtrosPagos")
    @XmlElement(name = "OtroPago")
    private final List<OtroPago> listaOtrosPagos = new ArrayList<>();
    
    @XmlElementWrapper(name = "Incapacidades")
    @XmlElement(name = "Incapacidad")
    private final List<Incapacidad> listaIncapacidades = new ArrayList<>();
    
    // Variables para uso informativo
    @XmlElementWrapper(name = "Informativos")
    @XmlElement(name = "Informativo")
    private final List<Informativo> listaInformativos = new ArrayList<>();

    public Percepciones getPercepciones() {
        return Percepciones;
    }

    public void setPercepciones(Percepciones Percepciones) {
        this.Percepciones = Percepciones;
    }

    public List<Deduccion> getListaDeducciones() {
        return ListaDeducciones;
    }

    public List<OtroPago> getListaOtrosPagos() {
        return listaOtrosPagos;
    }

    public List<Incapacidad> getListaIncapacidades() {
        return listaIncapacidades;
    }

    public List<Informativo> getListaInformativos() {
        return listaInformativos;
    }
    
}
