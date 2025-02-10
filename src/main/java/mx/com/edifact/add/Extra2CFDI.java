/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.add;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 *
 * @author robinsongarcia
 */
public class Extra2CFDI {
    
    private String CFDI_NS = null;
    private static final String CFDI_NS33 = "http://www.sat.gob.mx/cfd/3";
    private static final String CFDI_NS40 = "http://www.sat.gob.mx/cfd/4";
    private CfdiElementType type;
    
    public static enum CfdiElementType {
        ADDENDA, COMPLEMENTO
    };
    
    public Extra2CFDI() {
        this.type = CfdiElementType.COMPLEMENTO;
    }
    
    public Extra2CFDI(CfdiElementType type) {
        this.type = type;
    }
    
    public Document generate(Document invoice, Document extraContent) {
        String tag = null;
        String prefix = null;
        String namespaceURI = null;
        String schemaLocation = null;
        if (type.equals(CfdiElementType.ADDENDA))
        {
            tag = "Addenda";
        }
        if (type.equals(CfdiElementType.COMPLEMENTO))
        {
            tag = "Complemento";
            Element documentElement = extraContent.getDocumentElement();
            prefix = documentElement.getPrefix();
            namespaceURI = documentElement.getNamespaceURI();
            schemaLocation = documentElement.getAttribute("xsi:schemaLocation");
            documentElement.removeAttribute("xsi:schemaLocation");
        }
        
        if (tag != null) {
            Element invoiceDocumentElement = invoice.getDocumentElement();
            String version = invoiceDocumentElement.getAttribute("Version");
            this.CFDI_NS = version.equals("4.0") ? Extra2CFDI.CFDI_NS40 : Extra2CFDI.CFDI_NS33;
            NodeList extraElements = invoiceDocumentElement.getElementsByTagNameNS(this.CFDI_NS, tag);
            
            int totalOfElements = extraElements.getLength();        
            Element extraElement;
            if (totalOfElements == 0) {
                extraElement = invoice.createElementNS(this.CFDI_NS, "cfdi:" + tag);
                invoiceDocumentElement.appendChild(extraElement);
            } else {
                extraElement = (Element) extraElements.item(0);
            }
            if (prefix != null && namespaceURI != null) {
                invoiceDocumentElement.setAttribute("xmlns:"+prefix, namespaceURI);
            }
            if (schemaLocation != null) {
                String cfdiSchemaLocation = invoiceDocumentElement.getAttribute("xsi:schemaLocation");
                if (!cfdiSchemaLocation.contains(schemaLocation)) {
                    cfdiSchemaLocation = cfdiSchemaLocation + " " + schemaLocation;
                    invoiceDocumentElement.setAttribute("xsi:schemaLocation", cfdiSchemaLocation);
                }
            }
            Node contentNode = invoice.importNode(extraContent.getDocumentElement(), true);
            extraElement.appendChild(contentNode);
        }
        
        return invoice;
    }
}
