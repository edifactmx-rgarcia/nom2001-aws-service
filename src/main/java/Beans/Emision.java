/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import mx.com.edifact.nom2001.dto.request.Titulos;
import mx.com.edifact.nom2001.parser.SiNoAdapter;

/**
 *
 * @author Uxmal
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Emision")
public class Emision {
    
    @XmlElement (name = "Version")
    private String version;
    
    @XmlElement (name = "RfcEmpresa")
    private String RfcEmpresa;
    
    @XmlElement (name = "RegistroPatronal")
    private String regPatronal;
    
    @XmlElement (name = "FechaEmision")
    private String FechaEmision;
    
    @XmlElement (name = "Serie")
    private String Serie;
    
    @XmlElement (name = "Folio")
    private String Folio;
    
    @XmlElement (name = "Leyenda")
    private String leyenda;
    
    //variables para nomina 1.2
    @XmlElement (name = "Curp")
    private String CURP;
    
    @XmlElement (name = "RfcPatronOrigen")
    private String RfcPatronOrigen;
    
    @XmlElement (name = "OrigenRecurso")
    private String OrigenRecurso;
    
    @XmlElement (name = "MontoRecursoPropio")
    private String MontoRecursoPropio;
    
    //variable para el cfdi 3.3
    @XmlElement (name = "Confirmacion")
    private String confirmacion;
    
    // Variables exclusivas nom
    @XmlElement(name = "Titulos")
    private Titulos titulos = new Titulos();
    
    @XmlElement(name = "DesglosarSubcontratacion")
    @XmlJavaTypeAdapter(SiNoAdapter.class)
    private Boolean desglosarSubcontratacion;
    
    @XmlElement(name = "LeyendasFiscales")
    @XmlJavaTypeAdapter(SiNoAdapter.class)
    private Boolean leyendasFiscales = false;
    
    @XmlElement(name = "LeyendasFiscalesTemporal")
    @XmlJavaTypeAdapter(SiNoAdapter.class)
    private Boolean leyendasFiscalesTemporal;
    
    @XmlElement (name = "IdNom2001")
    private String idNom2001;
    
    // Refacturacion
    @XmlElement(name = "Refacturacion")
    @XmlJavaTypeAdapter(SiNoAdapter.class)
    private Boolean refacturacion = false;

    public Emision() {
        this.desglosarSubcontratacion = false;
    }

    public void setCURP(String CURP) {
        this.CURP = CURP;
    }

    public void setRfcPatronOrigen(String RfcPatronOrigen) {
        this.RfcPatronOrigen = RfcPatronOrigen;
    }

    public void setOrigenRecurso(String OrigenRecurso) {
        this.OrigenRecurso = OrigenRecurso;
    }

    public void setMontoRecursoPropio(String MontoRecursoPropio) {
        this.MontoRecursoPropio = MontoRecursoPropio;
    }

    public String getCURP() {
        return CURP;
    }

    public String getRfcPatronOrigen() {
        return RfcPatronOrigen;
    }

    public String getOrigenRecurso() {
        return OrigenRecurso;
    }

    public String getMontoRecursoPropio() {
        return MontoRecursoPropio;
    }
    

    public String getRfcEmpresa() {
        return RfcEmpresa;
    }

    public void setRfcEmpresa(String RfcEmpresa) {
        this.RfcEmpresa = RfcEmpresa;
    }

    public String getFechaEmision() {
        return FechaEmision;
    }

    public void setFechaEmision(String FechaEmision) {
        this.FechaEmision = FechaEmision;
    }

    public String getSerie() {
        return Serie;
    }

    public void setSerie(String Serie) {
        this.Serie = Serie;
    }

    public String getFolio() {
        return Folio;
    }

    public void setFolio(String Folio) {
        this.Folio = Folio;
    }

    public String getRegPatronal() {
        return regPatronal;
    }

    public void setRegPatronal(String regPatronal) {
        this.regPatronal = regPatronal;
    }

    public String getLeyenda() {
        return leyenda;
    }

    public void setLeyenda(String leyenda) {
        this.leyenda = leyenda;
    }

    public Titulos getTitulos() { return titulos; }
    public void setTitulos(Titulos titulos) { this.titulos = titulos; }

    public Boolean isDesglosarSubcontratacion() {
        return desglosarSubcontratacion;
    }

    public void setDesglosarSubcontratacion(Boolean desglosarSubcontratacion) {
        this.desglosarSubcontratacion = desglosarSubcontratacion;
    }

    public Boolean isLeyendasFiscales() {
        return leyendasFiscales;
    }

    public void setLeyendasFiscales(Boolean leyendasFiscales) {
        this.leyendasFiscales = leyendasFiscales;
    }

    public Boolean isLeyendasFiscalesTemporal() {
        return leyendasFiscalesTemporal;
    }

    public void setLeyendasFiscalesTemporal(Boolean leyendasFiscalesTemporal) {
        this.leyendasFiscalesTemporal = leyendasFiscalesTemporal;
    }

    public String getConfirmacion() {
        return confirmacion;
    }

    public void setConfirmacion(String confirmacion) {
        this.confirmacion = confirmacion;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getIdNom2001() {
        return idNom2001;
    }

    public void setIdNom2001(String idNom2001) {
        this.idNom2001 = idNom2001;
    }

    public Boolean isRefacturacion() {
        return refacturacion;
    }

    public void setRefacturacion(Boolean refacturacion) {
        this.refacturacion = refacturacion;
    }
}
