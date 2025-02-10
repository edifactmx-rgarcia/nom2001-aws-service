/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import lombok.Data;

/**
 *
 * @author rgarcia
 */
@Data
public class RfcRequest implements ISoapRequest {
    
    private String m_sRfc;
    
    @Override
    public String buildRequest() {
        String sEnvelope = getEnvelope ();
        sEnvelope = sEnvelope.replace("<rfc xsi:type=\"xsd:string\"></rfc>",
				      "<rfc xsi:type=\"xsd:string\">" + m_sRfc + "</rfc>");
        return sEnvelope;
    }
    
    @Override
    public String getEnvelope () {
        String sEnvelope = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                           + "<tns:obtieneDatos xmlns:tns=\"urn:respuestaDatos\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
                           + "    <rfc xsi:type=\"xsd:string\"></rfc>"
                           + "</tns:obtieneDatos>";
        return sEnvelope;
    }
    
}
