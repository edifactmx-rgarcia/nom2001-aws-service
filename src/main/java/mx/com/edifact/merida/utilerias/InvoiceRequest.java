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
public class InvoiceRequest implements ISoapRequest {
    
    private String m_sRfc;
    private String m_sInvoice;
    
    @Override
    public String buildRequest() {
        String sEnvelope = getEnvelope ();
        sEnvelope = sEnvelope.replace("<suscriptorRFC xsi:type=\"xsd:string\"></suscriptorRFC>",
				      "<suscriptorRFC xsi:type=\"xsd:string\">" + m_sRfc + "</suscriptorRFC>");
        sEnvelope = sEnvelope.replace("<documentoXML xsi:type=\"xsd:string\"></documentoXML>",
                                      "<documentoXML xsi:type=\"xsd:string\">" + m_sInvoice + "</documentoXML>");
        return sEnvelope;
    }
    
    @Override
    public String getEnvelope () {
        String sEnvelope = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                           + "<SOAP-ENV:Envelope SOAP-ENV:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\" xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:SOAP-ENC=\"http://schemas.xmlsoap.org/soap/encoding/\" xmlns:tns=\"urn:respuestaTimbrado\">\n"
                           + "	<SOAP-ENV:Body>\n" + "		<tns:timbrarCFDI xmlns:tns=\"urn:respuestaTimbrado\">\n"
                           + "			<suscriptorRFC xsi:type=\"xsd:string\"></suscriptorRFC>\n"
                           + "			<agenteTI xsi:type=\"xsd:string\">EDI101020E99</agenteTI>\n"
                           + "			<documentoXML xsi:type=\"xsd:string\"></documentoXML>\n" + "		</tns:timbrarCFDI>\n"
                           + "	</SOAP-ENV:Body>\n" + "</SOAP-ENV:Envelope>";
        return sEnvelope;
    }
    
}
