package Beans;

/**
 *
 * @author RobinsonGarcia
 */
public class ExpedidoEn {
    String calle;
    String noexterior;
    String nointerior;
    String colonia;
    String localidad;
    String referencia;
    String municipio;
    String estado;
    String pais;//requerido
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
