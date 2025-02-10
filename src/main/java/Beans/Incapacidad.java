/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Beans;

/**
 *
 * @author Uxmal
 */
public class Incapacidad {
    private String Iorden;
    private String ITipoIncapacidad;
    private String IDescuento;
    private String IDias;
    //Variables nomina 1.2
    private String DiasIncapacidad;
    private String TipoIncapacidad;

    public void setDiasIncapacidad(String DiasIncapacidad) {
        this.DiasIncapacidad = DiasIncapacidad;
    }

    public void setTipoIncapacidad(String TipoIncapacidad) {
        this.TipoIncapacidad = TipoIncapacidad;
    }

    public String getDiasIncapacidad() {
        return DiasIncapacidad;
    }

    public String getTipoIncapacidad() {
        return TipoIncapacidad;
    }

    public String getIorden() {
        return Iorden;
    }

    public void setIorden(String Iorden) {
        this.Iorden = Iorden;
    }

    public String getITipoIncapacidad() {
        return ITipoIncapacidad;
    }

    public void setITipoIncapacidad(String ITipoIncapacidad) {
        this.ITipoIncapacidad = ITipoIncapacidad;
    }

    public String getIDescuento() {
        return IDescuento;
    }

    public void setIDescuento(String IDescuento) {
        this.IDescuento = IDescuento;
    }

    public String getIDias() {
        return IDias;
    }

    public void setIDias(String IDias) {
        this.IDias = IDias;
    }
}
