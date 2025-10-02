package Beans;

import java.io.InputStream;
import java.security.PrivateKey;

/**
 *
 * @author RobinsonGarcia
 */
public class Emisor {
    private int id;
    private String RFC;
    private String nombre;
    private String calle;
    private String noExterior;
    private String noInterior;
    private String colonia;
    private String localidad;
    private String referencia;
    private String municipio;
    private String estado;
    private String pais;
    private String codigoPostal;
    private String certificado;
    private String nocertificado;
    private String regimenfiscal;
    private String registroPatronal;
    private String passwd;
    private String urlTimbrado;
    private String lugarExpedicion;
    private int status;
    private int portal;
    private InputStream logo;
    private PrivateKey llave;
    private ExpedidoEn expedidoEn;
    private Certificado csd;
    private int version40;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRFC() {
        return RFC;
    }

    public void setRFC(String RFC) {
        this.RFC = RFC;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getNoExterior() {
        return noExterior;
    }

    public void setNoExterior(String noExterior) {
        this.noExterior = noExterior;
    }

    public String getNoInterior() {
        return noInterior;
    }

    public void setNoInterior(String noInterior) {
        this.noInterior = noInterior;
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

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getCertificado() {
        return certificado;
    }

    public void setCertificado(String certificado) {
        this.certificado = certificado;
    }

    public String getNocertificado() {
        return nocertificado;
    }

    public void setNocertificado(String nocertificado) {
        this.nocertificado = nocertificado;
    }

    public PrivateKey getLlave() {
        return llave;
    }

    public void setLlave(PrivateKey llave) {
        this.llave = llave;
    }

    public String getRegimenfiscal() {
        return regimenfiscal;
    }

    public void setRegimenfiscal(String regimenfiscal) {
        this.regimenfiscal = regimenfiscal;
    }

    public String getRegistroPatronal() {
        return registroPatronal;
    }

    public void setRegistroPatronal(String registroPatronal) {
        this.registroPatronal = registroPatronal;
    }

    public String getPasswd() {
        return passwd;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    public int getPortal() {
        return portal;
    }

    public void setPortal(int portal) {
        this.portal = portal;
    }

    public String getUrlTimbrado() {
        return urlTimbrado;
    }

    public void setUrlTimbrado(String urlTimbrado) {
        this.urlTimbrado = urlTimbrado;
    }

    public InputStream getLogo() {
        return logo;
    }

    public void setLogo(InputStream logo) {
        this.logo = logo;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public ExpedidoEn getExpedidoEn() {
        return expedidoEn;
    }

    public void setExpedidoEn(ExpedidoEn expedidoEn) {
        this.expedidoEn = expedidoEn;
    }

    public String getLugarExpedicion() {
        return lugarExpedicion;
    }

    public void setLugarExpedicion(String lugarExpedicion) {
        this.lugarExpedicion = lugarExpedicion;
    }

    public Certificado getCsd() {
        return csd;
    }

    public void setCsd(Certificado csd) {
        this.csd = csd;
    }

    public int getVersion40() {
        return version40;
    }

    public void setVersion40(int version40) {
        this.version40 = version40;
    }
}
