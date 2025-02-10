/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Beans;

/**
 *
 * @author Uxmal
 */
public class Emision {
    private String RfcEmpresa;
    private String FechaEmision;
    private String Serie;
    private String Folio;
    private String regPatronal;
    private String leyenda;
    //variables para nomina 1.2
    private String CURP;
    private String RfcPatronOrigen;
    private String OrigenRecurso;
    private String MontoRecursoPropio;
    //variable para el cfdi 3.3
    private String confirmacion;
    // Variables exclusivas nom
    private boolean percepcionesAdicionales;
    private boolean otrosPagos;
    private boolean deduccionesInformativas;
    private boolean desglosarSubcontratacion;
    private boolean leyendasFiscales;
    private boolean leyendasFiscalesTemporal;
    private String version;
    private String idNom2001;
    // Refacturacion
    private boolean refacturacion = false;

    public Emision() {
        this.percepcionesAdicionales = true;
        this.otrosPagos = true;
        this.deduccionesInformativas = true;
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

    public boolean isPercepcionesAdicionales() {
        return percepcionesAdicionales;
    }

    public void setPercepcionesAdicionales(boolean percepcionesAdicionales) {
        this.percepcionesAdicionales = percepcionesAdicionales;
    }

    public boolean isOtrosPagos() {
        return otrosPagos;
    }

    public void setOtrosPagos(boolean otrosPagos) {
        this.otrosPagos = otrosPagos;
    }

    public boolean isDeduccionesInformativas() {
        return deduccionesInformativas;
    }

    public void setDeduccionesInformativas(boolean deduccionesInformativas) {
        this.deduccionesInformativas = deduccionesInformativas;
    }

    public boolean isDesglosarSubcontratacion() {
        return desglosarSubcontratacion;
    }

    public void setDesglosarSubcontratacion(boolean desglosarSubcontratacion) {
        this.desglosarSubcontratacion = desglosarSubcontratacion;
    }

    public boolean isLeyendasFiscales() {
        return leyendasFiscales;
    }

    public void setLeyendasFiscales(boolean leyendasFiscales) {
        this.leyendasFiscales = leyendasFiscales;
    }

    public boolean isLeyendasFiscalesTemporal() {
        return leyendasFiscalesTemporal;
    }

    public void setLeyendasFiscalesTemporal(boolean leyendasFiscalesTemporal) {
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

    public boolean isRefacturacion() {
        return refacturacion;
    }

    public void setRefacturacion(boolean refacturacion) {
        this.refacturacion = refacturacion;
    }
}
