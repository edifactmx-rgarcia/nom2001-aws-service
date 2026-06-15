package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Uxmal
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Comprobante")
public class Comprobante {
    
    @XmlElement (name = "Emision")
    private Emision Emision;
    
    @XmlElement (name = "LugarExpedicion")
    private ExpedidoEn expedidoEn;
    
    @XmlElement (name = "Empleado")
    private Empleado Empleado;
    
    @XmlElement (name = "Totales")
    private List<Totales> Totales;
    
    @XmlElement (name = "Conceptos")
    private List<Conceptos> Conceptos;
    
    private Addenda addenda;
    
    @XmlElementWrapper(name = "CfdiRelacionados")
    @XmlElement(name = "UUID")
    private final List<String> listaCfdiRelacionados = new ArrayList<>();
    
    private String hashNom2001;
    private String hashUnico;
    private String subtotal;
    private String descuento;
    private String total;
    
    private String xmlPath;
    private String pdfPath;
    
    public Emision getEmision() {
        return Emision;
    }

    public void setEmision(Emision Emision) {
        this.Emision = Emision;
    }

    public List<Conceptos> getConceptos() {
        return Conceptos;
    }

    public void setConceptos(List<Conceptos> Conceptos) {
        this.Conceptos = Conceptos;
    }

    public Empleado getEmpleado() {
        return Empleado;
    }

    public void setEmpleado(Empleado Empleado) {
        this.Empleado = Empleado;
    }

    public List<Totales> getTotales() {
        return Totales;
    }

    public void setTotales(List<Totales> Totales) {
        this.Totales = Totales;
    }

    public ExpedidoEn getExpedidoEn() {
        return expedidoEn;
    }

    public void setExpedidoEn(ExpedidoEn expedidoEn) {
        this.expedidoEn = expedidoEn;
    }

    public Addenda getAddenda() {
        return addenda;
    }

    public void setAddenda(Addenda addenda) {
        this.addenda = addenda;
    }

    public List<String> getListaCfdiRelacionados() {
        return listaCfdiRelacionados;
    }

    public String getHashNom2001() {
        return hashNom2001;
    }

    public void setHashNom2001(String hashNom2001) {
        this.hashNom2001 = hashNom2001;
    }

    public String getHashUnico() {
        return hashUnico;
    }

    public void setHashUnico(String hashUnico) {
        this.hashUnico = hashUnico;
    }

    public String getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(String subtotal) {
        this.subtotal = subtotal;
    }

    public String getDescuento() {
        return descuento;
    }

    public void setDescuento(String descuento) {
        this.descuento = descuento;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    public String getXmlPath() {
        return xmlPath;
    }

    public void setXmlPath(String xmlPath) {
        this.xmlPath = xmlPath;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }
}
