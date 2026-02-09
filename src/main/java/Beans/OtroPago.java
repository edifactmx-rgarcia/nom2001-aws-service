package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;
import mx.com.edifact.nom2001.dto.request.CompensacionSaldosAFavor;

/**
 *
 * @author LuisSulu
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "OtroPago")
public class OtroPago {

    @XmlElement(name = "TipoOtroPago")
    private String TipoOtroPago;
    
    @XmlElement(name = "Clave")
    private String Clave;
    
    @XmlElement(name = "Concepto")
    private String Concepto;
    
    @XmlElement(name = "Importe")
    private String Importe;
    
    @XmlElementWrapper(name = "SubsidioAlEmpleo")
    @XmlElement(name = "SubsidioCausado")
    private final List<String> SubsidioCausado = new ArrayList<>();
    
    @XmlElement(name = "CompensacionSaldosAFavor")
    private CompensacionSaldosAFavor compensancionSaldoAFavor;

    public void setTipoOtroPago(String TipoOtroPago) {
        this.TipoOtroPago = TipoOtroPago;
    }

    public void setClave(String Clave) {
        this.Clave = Clave;
    }

    public void setConcepto(String Concepto) {
        this.Concepto = Concepto;
    }

    public void setImporte(String Importe) {
        this.Importe = Importe;
    }

    public String getTipoOtroPago() {
        return TipoOtroPago;
    }

    public String getClave() {
        return Clave;
    }

    public String getConcepto() {
        return Concepto;
    }

    public String getImporte() {
        return Importe;
    }

    public List<String> getSubsidioCausado() {
        return SubsidioCausado;
    }

    public CompensacionSaldosAFavor getCompensancionSaldoAFavor() {
        return compensancionSaldoAFavor;
    }

    public void setCompensancionSaldoAFavor(CompensacionSaldosAFavor compensancionSaldoAFavor) {
        this.compensancionSaldoAFavor = compensancionSaldoAFavor;
    }
}
