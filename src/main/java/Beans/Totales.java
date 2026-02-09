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
@XmlType(name = "Totales")
public class Totales {
    
    @XmlElement(name = "Lotedenomina")
    private String Lotedenomina;
    
    @XmlElement(name = "Subtotal")
    private String Subtotal;
    
    @XmlElement(name = "Descuento")
    private String Descuento;
    
    @XmlElement(name = "MotivoDescuento")
    private String MotivoDescuento;
    
    @XmlElement(name = "Total")
    private String Total;
    
    @XmlElement(name = "PTotalGravado")
    private String PTotalGravado;
    
    @XmlElement(name = "PTotalExento")
    private String PTotalExento;
    
    @XmlElement(name = "DTotalGravado")
    private String DTotalGravado;
    
    @XmlElement(name = "DTotalExento")
    private String DTotalExento;
    
    @XmlElement(name = "DiasIncapacidad")
    private String DiasIncapacidad;
    
    @XmlElement(name = "DiasHorasExtra")
    private String DiasHorasExtra;
    
    @XmlElement(name = "Isr")
    private String Isr;
    
    @XmlElement(name = "MetodoDePago")
    private String metodoDePago;
    
    // variables para nomina 1.2
    @XmlElement(name = "TipoNomina")
    private String TipoNomina;
    
    @XmlElement(name = "TotalPercepcion")
    private String TotalPercepcion;
    
    @XmlElement(name = "TotalDeduccion")
    private String TotalDeduccion;
    
    @XmlElement(name = "TotalOtrasDeducciones")
    private String TotalOtrasDeducciones;
    
    @XmlElement(name = "TotalOtrosPagos")
    private String TotalOtrosPagos;
    
    @XmlElement(name = "PTotalSeparacionIndemnizacion")
    private String PTotalSepInd;
    
    @XmlElement(name = "PTotalJubilacionPensionRetiro")
    private String PTotalJubPenRet;
    
    @XmlElement(name = "PTotalSueldos")
    private String PTotalSueldos;
    
    @XmlElement(name = "DTotalImpuestosRetenidos")
    private String DTotalImpuestosRetenidos;

    public void setDTotalImpuestosRetenidos(String DTotalImpuestosRetenidos) {
        this.DTotalImpuestosRetenidos = DTotalImpuestosRetenidos;
    }

    public String getDTotalImpuestosRetenidos() {
        return DTotalImpuestosRetenidos;
    }
    
    public String getPTotalSueldos() {
        return PTotalSueldos;
    }

    public void setPTotalSueldos(String PTotalSueldos) {
        this.PTotalSueldos = PTotalSueldos;
    }

    public String getTotalPercepcion() {
        return TotalPercepcion;
    }

    public void setTotalPercepcion(String TotalPercepcion) {
        this.TotalPercepcion = TotalPercepcion;
    }
    
    public String getTotalOtrosPagos() {
        return TotalOtrosPagos;
    }

    public void setTotalOtrosPagos(String TotalOtrosPagos) {
        this.TotalOtrosPagos = TotalOtrosPagos;
    }
    

    public String getTipoNomina() {
        return TipoNomina;
    }

    public String getTotalDeduccion() {
        return TotalDeduccion;
    }

    

    public String getPTotalSepInd() {
        return PTotalSepInd;
    }

    public void setTipoNomina(String TipoNomina) {
        this.TipoNomina = TipoNomina;
    }

    public void setTotalDeduccion(String TotalDeduccion) {
        this.TotalDeduccion = TotalDeduccion;
    }

    public void setPTotalJubPenRet(String PTotalJubPenRet) {
        this.PTotalJubPenRet = PTotalJubPenRet;
    }

    public String getPTotalJubPenRet() {
        return PTotalJubPenRet;
    }

    
    public void setPTotalSepInd(String PTotalSepInd) {
        this.PTotalSepInd = PTotalSepInd;
    }

    public String getLotedenomina() {
        return Lotedenomina;
    }

    public void setLotedenomina(String Lotedenomina) {
        this.Lotedenomina = Lotedenomina;
    }

    public String getSubtotal() {
        return Subtotal;
    }

    public void setSubtotal(String Subtotal) {
        this.Subtotal = Subtotal;
    }

    public String getDescuento() {
        return Descuento;
    }

    public void setDescuento(String Descuento) {
        this.Descuento = Descuento;
    }

    public String getMotivoDescuento() {
        return MotivoDescuento;
    }

    public void setMotivoDescuento(String MotivoDescuento) {
        this.MotivoDescuento = MotivoDescuento;
    }

    public String getTotal() {
        return Total;
    }

    public void setTotal(String Total) {
        this.Total = Total;
    }

    public String getPTotalGravado() {
        return PTotalGravado;
    }

    public void setPTotalGravado(String PTotalGravado) {
        this.PTotalGravado = PTotalGravado;
    }

    public String getPTotalExento() {
        return PTotalExento;
    }

    public void setPTotalExento(String PTotalExento) {
        this.PTotalExento = PTotalExento;
    }

    public String getDTotalGravado() {
        return DTotalGravado;
    }

    public void setDTotalGravado(String DTotalGravado) {
        this.DTotalGravado = DTotalGravado;
    }

    public String getDTotalExento() {
        return DTotalExento;
    }

    public void setDTotalExento(String DTotalExento) {
        this.DTotalExento = DTotalExento;
    }

    public String getDiasIncapacidad() {
        return DiasIncapacidad;
    }

    public void setDiasIncapacidad(String DiasIncapacidad) {
        this.DiasIncapacidad = DiasIncapacidad;
    }

    public String getDiasHorasExtra() {
        return DiasHorasExtra;
    }

    public void setDiasHorasExtra(String DiasHorasExtra) {
        this.DiasHorasExtra = DiasHorasExtra;
    }

    public String getIsr() {
        return Isr;
    }

    public void setIsr(String Isr) {
        this.Isr = Isr;
    }

    public String getMetodoDePago() {
        return metodoDePago;
    }

    public void setMetodoDePago(String metodoDePago) {
        this.metodoDePago = metodoDePago;
    }

    public String getTotalOtrasDeducciones() {
        return TotalOtrasDeducciones;
    }

    public void setTotalOtrasDeducciones(String TotalOtrasDeducciones) {
        this.TotalOtrasDeducciones = TotalOtrasDeducciones;
    }
}
