/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package Beans;

/**
 *
 * @author LuisSulu
 */
public class Separacion {
 private String TotalPagado;
 private String NumAnosServicio;
 private String UltimoSueldoMensOrd;
 private String IngresoAcumulable;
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
