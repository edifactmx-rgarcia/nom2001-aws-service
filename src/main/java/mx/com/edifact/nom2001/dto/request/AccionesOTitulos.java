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
@XmlType(name = "AccionesOTitulos")
public class AccionesOTitulos {
    
    @XmlElement(name = "ValorMercado")
    private String valorMercado;
    
    @XmlElement(name = "PrecioAlOtorgarse")
    private String precioAlOtorgarse;

    public String getValorMercado() {
        return valorMercado;
    }

    public void setValorMercado(String valorMercado) {
        this.valorMercado = valorMercado;
    }

    public String getPrecioAlOtorgarse() {
        return precioAlOtorgarse;
    }

    public void setPrecioAlOtorgarse(String precioAlOtorgarse) {
        this.precioAlOtorgarse = precioAlOtorgarse;
    }
    
}
