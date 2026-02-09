package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 *
 * @author robinsongarcia
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubContratacion")
public class Subcontratacion {
    
    @XmlElement(name = "RfcLabora")
    private String rfcLabora;
    
    @XmlElement(name = "PorcentajeTiempo")
    private String porcentajeTiempo;

    public String getRfcLabora() {
        return rfcLabora;
    }

    public void setRfcLabora(String rfcLabora) {
        this.rfcLabora = rfcLabora;
    }

    public String getPorcentajeTiempo() {
        return porcentajeTiempo;
    }

    public void setPorcentajeTiempo(String porcentajeTiempo) {
        this.porcentajeTiempo = porcentajeTiempo;
    }
}
