package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 *
 * @author RobinsonGarcia
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "LugarExpedicion")
public class ExpedidoEn {
    
    @XmlElement(name = "Calle")
    String calle;
    
    @XmlElement(name = "Numext")
    String noexterior;
    
    @XmlElement(name = "Numint")
    String nointerior;
    
    @XmlElement(name = "Colonia")
    String colonia;
    
    @XmlElement(name = "Localidad")
    String localidad;
    
    @XmlElement(name = "Referencia")
    String referencia;
    
    @XmlElement(name = "Municipio")
    String municipio;
    
    @XmlElement(name = "Estado")
    String estado;
    
    @XmlElement(name = "Pais")
    String pais;//requerido
    
    @XmlElement(name = "CodPos")
    String codigopostal;

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getNoexterior() {
        return noexterior;
    }

    public void setNoexterior(String noexterior) {
        this.noexterior = noexterior;
    }

    public String getNointerior() {
        return nointerior;
    }

    public void setNointerior(String nointerior) {
        this.nointerior = nointerior;
    }

    public String getColonia() {
        return colonia;
    }

    public void setColonia(String colonia) {
        this.colonia = colonia;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getCodigopostal() {
        return codigopostal;
    }

    public void setCodigopostal(String codigoposta) {
        this.codigopostal = codigoposta;
    }
}
