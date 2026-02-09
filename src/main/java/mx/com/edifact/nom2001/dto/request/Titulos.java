package mx.com.edifact.nom2001.dto.request;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import mx.com.edifact.nom2001.parser.SiNoAdapter;

/**
 *
 * @author rgarcia
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Titulos")
public class Titulos {
    
    @XmlTransient
    private Boolean percepcionesAdicionales = true;
    
    @XmlElement(name = "OtrosPagos")
    @XmlJavaTypeAdapter(SiNoAdapter.class)
    private Boolean otrosPagos = true;
    
    @XmlElement(name = "DeduccionesInformativas")
    @XmlJavaTypeAdapter(SiNoAdapter.class)
    private Boolean deduccionesInformativas = true;

    public Boolean isPercepcionesAdicionales() {
        return percepcionesAdicionales;
    }
    
    @XmlElement(name = "PercepcionesAdicionales")
    @XmlJavaTypeAdapter(SiNoAdapter.class)
    public void setPercepcionesAdicionales(Boolean percepcionesAdicionales) {
        this.percepcionesAdicionales = percepcionesAdicionales;
    }
    
    @XmlElement(name = "PercepcionesAdicionlaes")
    @XmlJavaTypeAdapter(SiNoAdapter.class)
    public void setPercepcionesAdicionlaes(Boolean percepcionesAdicionales) {
        this.percepcionesAdicionales = percepcionesAdicionales;
    }

    public Boolean isOtrosPagos() {
        return otrosPagos;
    }

    public void setOtrosPagos(Boolean otrosPagos) {
        this.otrosPagos = otrosPagos;
    }

    public Boolean isDeduccionesInformativas() {
        return deduccionesInformativas;
    }

    public void setDeduccionesInformativas(Boolean deduccionesInformativas) {
        this.deduccionesInformativas = deduccionesInformativas;
    }
}
