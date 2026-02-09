package mx.com.edifact.nom2001.dto.request;

import Beans.Comprobante;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author rgarcia
 */
@XmlRootElement(name = "NOM2001")
@XmlAccessorType(XmlAccessType.FIELD)
public class NOM2001 {
    
    @XmlElement(name = "Comprobante")
    private Comprobante comprobante;
    
    public Comprobante getComprobante () { return comprobante; }
    public void setComprobante (Comprobante comprobante) { this.comprobante = comprobante; }

}
