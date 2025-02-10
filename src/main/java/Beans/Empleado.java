/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Beans;

import java.util.List;

/**
 *
 * @author Uxmal
 */
public class Empleado {
    private String NumEmpleado;
    private String RfcEmpleado;
    private String NombreEmpleado;
    private String Calle;
    private String NumeroExterior;
    private String NumeroInterior;
    private String Localidad;
    private String Colonia;
    private String Municipio;
    private String Estado;
    private String Pais;
    private String CodigoPostal;
    private String Email;
    private String CURP;
    private String TipoRegimen;
    private String NumSeguridadSocial;
    private String FechaPago;
    private String FechaInicialPago;
    private String FechaFinalPago;
    private String NumDiasPagados;
    private String Departamento;
    private String CLABE;
    private String Banco;
    private String FechaInicioRelLaboral;
    private String Antiguedad;
    private String Puesto;
    private String TipoContrato;
    private String TipoJornada;
    private String PeriodicidadPago;
    private String SalarioBaseCotApor;
    private String RiesgoPuesto;
    private String SalarioDiarioIntegrado;
    private String SalarioDiario;
    private String TipoSalario;
    //atributos uso exclusivo nom
    private String fechaOpcional;
    //variables para la version 1.2
    private String Sindicalizado;
    private String ClaveEntFed;
    private List<Subcontratacion> subcontratacion;
    // atributos para la impresión opcional en el pdf
    private boolean fechaInicioRelLaboralPDF;
    private boolean antiguedadPDF;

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

    public boolean isFechaInicioRelLaboralPDF() {
        return fechaInicioRelLaboralPDF;
    }

    public void setFechaInicioRelLaboralPDF(boolean fechaInicioRelLaboralPDF) {
        this.fechaInicioRelLaboralPDF = fechaInicioRelLaboralPDF;
    }

    public boolean isAntiguedadPDF() {
        return antiguedadPDF;
    }

    public void setAntiguedadPDF(boolean antiguedadPDF) {
        this.antiguedadPDF = antiguedadPDF;
    }
}
