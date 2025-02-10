package mx.com.edifact.merida.doms;

import org.jdom2.JDOMException;



/*
 * 
 * @author Robinson García
 * @date enero 23, 2025
 * @version 0.2
 */
public class FromDOMs {

    public FromDOMs() {
    }

    //Obtener jDOM Document de un DOM Document
    public org.jdom2.Document getDocument(org.w3c.dom.Document documentDOM) {
        org.jdom2.input.DOMBuilder domBuilder = new org.jdom2.input.DOMBuilder();
        return domBuilder.build(documentDOM);
    }

    //Obtener jDOM Element de un DOM Element
    public org.jdom2.Element getElement(org.w3c.dom.Element elementDOM) {
        org.jdom2.input.DOMBuilder domBuilder = new org.jdom2.input.DOMBuilder();
        return domBuilder.build(elementDOM);
    }

    //Obtener DOM Document de un jDOM Document
    public org.w3c.dom.Document getDocument(org.jdom2.Document documentjDOM) throws JDOMException {
        org.jdom2.output.DOMOutputter domOutputter = new org.jdom2.output.DOMOutputter();
        return domOutputter.output(documentjDOM);
    }

    //Obtener DOM Element de un jDOM Element
    public org.w3c.dom.Element getElement(org.jdom2.Element elementjDOM) throws JDOMException {
        org.jdom2.output.DOMOutputter domOutputter = new org.jdom2.output.DOMOutputter();
        return domOutputter.output(elementjDOM);
    }

    //Obtener DOM Attribute de un jDOM Attribute
    public org.w3c.dom.Attr getAttribute(org.jdom2.Attribute attributejDOM) throws JDOMException {
        org.jdom2.output.DOMOutputter domOutputter = new org.jdom2.output.DOMOutputter();
        return domOutputter.output(attributejDOM);
    }

}
