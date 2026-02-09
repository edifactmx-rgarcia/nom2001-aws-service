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
@XmlType(name = "CompensacionSaldosAFavor")
public class CompensacionSaldosAFavor {
    
    @XmlElement(name = "SaldoAFavor")
    private String saldoAFavor;
    
    @XmlElement(name = "Año")
    private String anio;
    
    @XmlElement(name = "RemanenteSalFav")
    private String remanenteSalFav;

    public String getSaldoAFavor() {
        return saldoAFavor;
    }

    public void setSaldoAFavor(String saldoAFavor) {
        this.saldoAFavor = saldoAFavor;
    }

    public String getAnio() {
        return anio;
    }

    public void setAnio(String anio) {
        this.anio = anio;
    }

    public String getRemanenteSalFav() {
        return remanenteSalFav;
    }

    public void setRemanenteSalFav(String remanenteSalFav) {
        this.remanenteSalFav = remanenteSalFav;
    }
    
}
