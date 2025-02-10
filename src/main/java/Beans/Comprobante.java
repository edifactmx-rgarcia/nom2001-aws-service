package Beans;

import java.util.List;

/**
 *
 * @author Uxmal
 */
public class Comprobante {
    private Emision Emision;
    private ExpedidoEn expedidoEn;
    private List<Conceptos> Conceptos;
    private Empleado Empleado;
    private List<Totales> Totales;
    private Addenda addenda;
    private CfdiRelacionados cfdiRelacionados;
    private String hashNom2001;
    private String hashUnico;
    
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

    public CfdiRelacionados getCfdiRelacionados() {
        return cfdiRelacionados;
    }

    public void setCfdiRelacionados(CfdiRelacionados cfdiRelacionados) {
        this.cfdiRelacionados = cfdiRelacionados;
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
}
