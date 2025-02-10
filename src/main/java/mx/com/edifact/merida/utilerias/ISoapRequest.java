/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

/**
 *
 * @author rgarcia
 */
public interface ISoapRequest {
    
    abstract String buildRequest ();
    abstract String getEnvelope ();
}
