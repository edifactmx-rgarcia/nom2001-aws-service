/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 *
 * @author LuisSulu
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SeparacionIndemnizacion")
public class Separacion {

    @XmlElement(name = "TotalPagado")
    private String TotalPagado;
    
    @XmlElement(name = "NumAñosServicio")
    private String NumAnosServicio;
    
    @XmlElement(name = "UltimoSueldoMensOrd")
    private String UltimoSueldoMensOrd;
    
    @XmlElement(name = "IngresoAcumulable")
    private String IngresoAcumulable;
    
    @XmlElement(name = "IngresoNoAcumulable")
    private String IngresoNoAcumulable;

    public String getTotalPagado() {
        return TotalPagado;
    }

    public String getNumAnosServicio() {
        return NumAnosServicio;
    }

    public String getUltimoSueldoMensOrd() {
        return UltimoSueldoMensOrd;
    }

    public String getIngresoAcumulable() {
        return IngresoAcumulable;
    }

    public String getIngresoNoAcumulable() {
        return IngresoNoAcumulable;
    }

    public void setTotalPagado(String TotalPagado) {
        this.TotalPagado = TotalPagado;
    }

    public void setNumAnosServicio(String NumAnosServicio) {
        this.NumAnosServicio = NumAnosServicio;
    }

    public void setUltimoSueldoMensOrd(String UltimoSueldoMensOrd) {
        this.UltimoSueldoMensOrd = UltimoSueldoMensOrd;
    }

    public void setIngresoAcumulable(String IngresoAcumulable) {
        this.IngresoAcumulable = IngresoAcumulable;
    }

    public void setIngresoNoAcumulable(String IngresoNoAcumulable) {
        this.IngresoNoAcumulable = IngresoNoAcumulable;
    }
}
