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
 * @author rgarcia
 */
public class Extra2Retenciones {

    private String Retenciones_NS = null;
    private static final String RETENCIONES_NS10 = "http://www.sat.gob.mx/esquemas/retencionpago/1";
    private static final String RETENCIONES_NS20 = "http://www.sat.gob.mx/esquemas/retencionpago/2";

    private RetencionesElementType type;

    public enum RetencionesElementType {
        ADDENDA, COMPLEMENTO;
    }

    public Extra2Retenciones() {
        this.type = RetencionesElementType.COMPLEMENTO;
    }

    public Extra2Retenciones(RetencionesElementType type) {
        this.type = type;
    }

    public Document generate(Document invoice, Document extraContent) {
        String tag = null;
        String prefix = null;
        String namespaceURI = null;
        String schemaLocation = null;
        if (this.type.equals(RetencionesElementType.ADDENDA)) {
            tag = "Addenda";
        }
        if (this.type.equals(RetencionesElementType.COMPLEMENTO)) {
            tag = "Complemento";
            Element documentElement = extraContent.getDocumentElement();
            prefix = documentElement.getPrefix();
            namespaceURI = documentElement.getNamespaceURI();
            schemaLocation = documentElement.getAttribute("xsi:schemaLocation");
            documentElement.removeAttribute("xsi:schemaLocation");
        }
        if (tag != null) {
            Element extraElement, invoiceDocumentElement = invoice.getDocumentElement();
            String version = invoiceDocumentElement.getAttribute("Version");
            Retenciones_NS = version.equals("2.0") ? Extra2Retenciones.RETENCIONES_NS20 : Extra2Retenciones.RETENCIONES_NS10;
            
            NodeList extraElements = invoiceDocumentElement.getElementsByTagNameNS(Retenciones_NS, "retenciones:" + tag);
            int totalOfElements = extraElements.getLength();
            if (totalOfElements == 0) {
                extraElement = invoice.createElementNS(Retenciones_NS, "retenciones:" + tag);
                invoiceDocumentElement.appendChild(extraElement);
            } else {
                extraElement = (Element) extraElements.item(0);
            }
            if (prefix != null && namespaceURI != null) {
                invoiceDocumentElement.setAttribute("xmlns:" + prefix, namespaceURI);
            }
            if (schemaLocation != null) {
                String cfdiSchemaLocation = invoiceDocumentElement.getAttribute("xsi:schemaLocation");
                cfdiSchemaLocation = cfdiSchemaLocation + " " + schemaLocation;
                invoiceDocumentElement.setAttribute("xsi:schemaLocation", cfdiSchemaLocation);
            }
            Node contentNode = invoice.importNode(extraContent.getDocumentElement(), true);
            extraElement.appendChild(contentNode);
        }
        return invoice;
    }
}
