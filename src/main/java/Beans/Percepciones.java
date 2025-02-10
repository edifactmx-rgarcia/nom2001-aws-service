/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Beans;

import java.util.ArrayList;

/**
 *
 * @author Uxmal
 */
public class Percepciones {
    private ArrayList Percepcion;
    private Jubilacion Jubilacion;
    private Separacion Separacion;

    public Jubilacion getJubilacion() {
        return Jubilacion;
    }

    public Separacion getSeparacion() {
        return Separacion;
    }

    public void setJubilacion(Jubilacion Jubilacion) {
        this.Jubilacion = Jubilacion;
    }

    public void setSeparacion(Separacion Separacion) {
        this.Separacion = Separacion;
    }

    public ArrayList getPercepcion() {
        return Percepcion;
    }

    public void setPercepcion(ArrayList Percepcion) {
        this.Percepcion = Percepcion;
    }
}
