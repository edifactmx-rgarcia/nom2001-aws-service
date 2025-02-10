/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Beans;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author rgarcia
 */
public class Informativos {
    
    private List<Informativo> informativos = new ArrayList<>();

    public List<Informativo> getInformativos() {
        return informativos;
    }

    public void setInformativos(List<Informativo> informativos) {
        this.informativos = informativos;
    }
    
}
