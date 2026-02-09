package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import java.util.List;
import mx.com.edifact.nom2001.parser.BooleanSNAdapter;

/**
 *
 * @author Uxmal
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Empleado")
public class Empleado {
    
    @XmlElement(name = "NumEmpleado")
    private String NumEmpleado;
    
    @XmlElement(name = "RfcEmpleado")
    private String RfcEmpleado;
    
    @XmlElement(name = "NombreEmpleado")
    private String NombreEmpleado;
    
    @XmlElement(name = "Calle")
    private String Calle;
    
    @XmlElement(name = "NumeroExterior")
    private String NumeroExterior;
    
    @XmlElement(name = "NumeroInterior")
    private String NumeroInterior;
    
    @XmlElement(name = "Localidad")
    private String Localidad;
    
    @XmlElement(name = "Colonia")
    private String Colonia;
    
    @XmlElement(name = "Municipio")
    private String Municipio;
    
    @XmlElement(name = "Estado")
    private String Estado;
    
    @XmlElement(name = "Pais")
    private String Pais;
    
    @XmlElement(name = "CodigoPostal")
    private String CodigoPostal;
    
    @XmlElement(name = "Email")
    private String Email;
    
    @XmlElement(name = "CURP")
    private String CURP;
    
    @XmlElement(name = "TipoRegimen")
    private String TipoRegimen;
    
    @XmlElement(name = "NumSeguridadSocial")
    private String NumSeguridadSocial;
    
    @XmlElement(name = "FechaPago")
    private String FechaPago;
    
    @XmlElement(name = "FechaInicialPago")
    private String FechaInicialPago;
    
    @XmlElement(name = "FechaFinalPago")
    private String FechaFinalPago;
    
    @XmlElement(name = "NumDiasPagados")
    private String NumDiasPagados;
    
    @XmlElement(name = "Departamento")
    private String Departamento;
    
    @XmlElement(name = "CLABE")
    private String CLABE;
    
    @XmlElement(name = "Banco")
    private String Banco;
    
    @XmlElement(name = "FechaInicioRelLaboral")
    private String FechaInicioRelLaboral;
    
    @XmlElement(name = "Antiguedad")
    private String Antiguedad;
    
    @XmlElement(name = "Puesto")
    private String Puesto;
    
    @XmlElement(name = "TipoContrato")
    private String TipoContrato;
    
    @XmlElement(name = "TipoJornada")
    private String TipoJornada;
    
    @XmlElement(name = "PeriodicidadPago")
    private String PeriodicidadPago;
    
    @XmlElement(name = "SalarioBaseCotApor")
    private String SalarioBaseCotApor;
    
    @XmlElement(name = "RiesgoPuesto")
    private String RiesgoPuesto;
    
    @XmlElement(name = "SalarioDiarioIntegrado")
    private String SalarioDiarioIntegrado;
    
    @XmlElement(name = "SalarioDiario")
    private String SalarioDiario;
    
    @XmlElement(name = "TipoSalario")
    private String TipoSalario;
    
    //atributos uso exclusivo nom
    @XmlElement(name = "FechaOpcional")
    private String fechaOpcional;
    
    //variables para la version 1.2
    @XmlElement(name = "Sindicalizado")
    private String Sindicalizado;
    
    @XmlElement(name = "ClaveEntFed")
    private String ClaveEntFed;
    
    @XmlElementWrapper(name = "SubContrataciones")
    @XmlElement(name = "SubContratacion")
    private List<Subcontratacion> subcontratacion;
    
    // atributos para la impresión opcional en el pdf
    @XmlElement(name = "FechaInicioRelLaboralPDF")
    @XmlJavaTypeAdapter(BooleanSNAdapter.class)
    private Boolean fechaInicioRelLaboralPDF = true;
    
    @XmlElement(name = "AntiguedadPDF")
    @XmlJavaTypeAdapter(BooleanSNAdapter.class)
    private Boolean antiguedadPDF = true;

    public void setSindicalizado(String Sindicalizado) {
        this.Sindicalizado = Sindicalizado;
    }

    public void setClaveEntFed(String ClaveEntFed) {
        this.ClaveEntFed = ClaveEntFed;
    }

    public List<Subcontratacion> getSubcontratacion() {
        return subcontratacion;
    }

    public void setSubcontratacion(List<Subcontratacion> subcontratacion) {
        this.subcontratacion = subcontratacion;
    }

    public String getSindicalizado() {
        return Sindicalizado;
    }

    public String getClaveEntFed() {
        return ClaveEntFed;
    }

    public String getNumEmpleado() {
        return NumEmpleado;
    }

    public void setNumEmpleado(String NumEmpleado) {
        this.NumEmpleado = NumEmpleado;
    }

    public String getRfcEmpleado() {
        return RfcEmpleado;
    }

    public void setRfcEmpleado(String RfcEmpleado) {
        this.RfcEmpleado = RfcEmpleado;
    }

    public String getNombreEmpleado() {
        return NombreEmpleado;
    }

    public void setNombreEmpleado(String NombreEmpleado) {
        this.NombreEmpleado = NombreEmpleado;
    }

    public String getCalle() {
        return Calle;
    }

    public void setCalle(String Calle) {
        this.Calle = Calle;
    }

    public String getNumeroExterior() {
        return NumeroExterior;
    }

    public void setNumeroExterior(String NumeroExterior) {
        this.NumeroExterior = NumeroExterior;
    }

    public String getNumeroInterior() {
        return NumeroInterior;
    }

    public void setNumeroInterior(String NumeroInterior) {
        this.NumeroInterior = NumeroInterior;
    }

    public String getLocalidad() {
        return Localidad;
    }

    public void setLocalidad(String Localidad) {
        this.Localidad = Localidad;
    }

    public String getColonia() {
        return Colonia;
    }

    public void setColonia(String Colonia) {
        this.Colonia = Colonia;
    }

    public String getMunicipio() {
        return Municipio;
    }

    public void setMunicipio(String Municipio) {
        this.Municipio = Municipio;
    }

    public String getEstado() {
        return Estado;
    }

    public void setEstado(String Estado) {
        this.Estado = Estado;
    }

    public String getPais() {
        return Pais;
    }

    public void setPais(String Pais) {
        this.Pais = Pais;
    }

    public String getCodigoPostal() {
        return CodigoPostal;
    }

    public void setCodigoPostal(String CodigoPostal) {
        this.CodigoPostal = CodigoPostal;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String Email) {
        this.Email = Email;
    }

    public String getCURP() {
        return CURP;
    }

    public void setCURP(String CURP) {
        this.CURP = CURP;
    }

    public String getTipoRegimen() {
        return TipoRegimen;
    }

    public void setTipoRegimen(String TipoRegimen) {
        this.TipoRegimen = TipoRegimen;
    }

    public String getNumSeguridadSocial() {
        return NumSeguridadSocial;
    }

    public void setNumSeguridadSocial(String NumSeguridadSocial) {
        this.NumSeguridadSocial = NumSeguridadSocial;
    }

    public String getFechaPago() {
        return FechaPago;
    }

    public void setFechaPago(String FechaPago) {
        this.FechaPago = FechaPago;
    }

    public String getFechaInicialPago() {
        return FechaInicialPago;
    }

    public void setFechaInicialPago(String FechaInicialPago) {
        this.FechaInicialPago = FechaInicialPago;
    }

    public String getFechaFinalPago() {
        return FechaFinalPago;
    }

    public void setFechaFinalPago(String FechaFinalPago) {
        this.FechaFinalPago = FechaFinalPago;
    }

    public String getNumDiasPagados() {
        return NumDiasPagados;
    }

    public void setNumDiasPagados(String NumDiasPagados) {
        this.NumDiasPagados = NumDiasPagados;
    }

    public String getDepartamento() {
        return Departamento;
    }

    public void setDepartamento(String Departamento) {
        this.Departamento = Departamento;
    }

    public String getCLABE() {
        return CLABE;
    }

    public void setCLABE(String CLABE) {
        this.CLABE = CLABE;
    }

    public String getBanco() {
        return Banco;
    }

    public void setBanco(String Banco) {
        this.Banco = Banco;
    }

    public String getFechaInicioRelLaboral() {
        return FechaInicioRelLaboral;
    }

    public void setFechaInicioRelLaboral(String FechaInicioRelLaboral) {
        this.FechaInicioRelLaboral = FechaInicioRelLaboral;
    }

    public String getAntiguedad() {
        return Antiguedad;
    }

    public void setAntiguedad(String Antiguedad) {
        this.Antiguedad = Antiguedad;
    }

    public String getPuesto() {
        return Puesto;
    }

    public void setPuesto(String Puesto) {
        this.Puesto = Puesto;
    }

    public String getTipoContrato() {
        return TipoContrato;
    }

    public void setTipoContrato(String TipoContrato) {
        this.TipoContrato = TipoContrato;
    }

    public String getTipoJornada() {
        return TipoJornada;
    }

    public void setTipoJornada(String TipoJornada) {
        this.TipoJornada = TipoJornada;
    }

    public String getPeriodicidadPago() {
        return PeriodicidadPago;
    }

    public void setPeriodicidadPago(String PeriodicidadPago) {
        this.PeriodicidadPago = PeriodicidadPago;
    }

    public String getSalarioBaseCotApor() {
        return SalarioBaseCotApor;
    }

    public void setSalarioBaseCotApor(String SalarioBaseCotApor) {
        this.SalarioBaseCotApor = SalarioBaseCotApor;
    }

    public String getRiesgoPuesto() {
        return RiesgoPuesto;
    }

    public void setRiesgoPuesto(String RiesgoPuesto) {
        this.RiesgoPuesto = RiesgoPuesto;
    }

    public String getSalarioDiarioIntegrado() {
        return SalarioDiarioIntegrado;
    }

    public void setSalarioDiarioIntegrado(String SalarioDiarioIntegrado) {
        this.SalarioDiarioIntegrado = SalarioDiarioIntegrado;
    }

    public String getSalarioDiario() {
        return SalarioDiario;
    }

    public void setSalarioDiario(String SalarioDiario) {
        this.SalarioDiario = SalarioDiario;
    }

    public String getTipoSalario() {
        return TipoSalario;
    }

    public void setTipoSalario(String TipoSalario) {
        this.TipoSalario = TipoSalario;
    }

    public String getFechaOpcional() {
        return fechaOpcional;
    }

    public void setFechaOpcional(String fechaOpcional) {
        this.fechaOpcional = fechaOpcional;
    }

    public Boolean isFechaInicioRelLaboralPDF() {
        return fechaInicioRelLaboralPDF;
    }

    public void setFechaInicioRelLaboralPDF(Boolean fechaInicioRelLaboralPDF) {
        this.fechaInicioRelLaboralPDF = fechaInicioRelLaboralPDF;
    }

    public Boolean isAntiguedadPDF() {
        return antiguedadPDF;
    }

    public void setAntiguedadPDF(Boolean antiguedadPDF) {
        this.antiguedadPDF = antiguedadPDF;
    }
}
