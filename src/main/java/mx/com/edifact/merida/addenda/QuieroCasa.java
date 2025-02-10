/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.addenda;

import mx.com.edifact.merida.doms.DocumentDOM;
import org.w3c.dom.Document;

/**
 *
 * @author robinsongarcia
 */
public class QuieroCasa {

    private String claveEmpleado;
    private String centroCosto;

    public void setClaveEmpleado(String claveEmpleado) {
        this.claveEmpleado = claveEmpleado;
    }

    public void setCentroCosto(String centroCosto) {
        this.centroCosto = centroCosto;
    }

    public Document build() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<Poliza>"
                + "<ClaveEmpleado>" + claveEmpleado + "</ClaveEmpleado>"
                + "<CentroCosto>" + centroCosto + "</CentroCosto>"
                + "</Poliza>";
        DocumentDOM ddom = new DocumentDOM();
        return ddom.getDocument(xml);
    }
}
