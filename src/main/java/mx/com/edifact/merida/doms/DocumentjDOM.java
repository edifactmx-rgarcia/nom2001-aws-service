package mx.com.edifact.merida.doms;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import org.xml.sax.InputSource;

/*
 * 
 * @author Robinson García
 * @date enero 23, 2025
 * @version 0.2
 */
public class DocumentjDOM {

    public DocumentjDOM() {
    }

    //Metodo para obtener jDOM document de un File
    public Document getDocument(File file) throws JDOMException, IOException {
        SAXBuilder saxBuilder = new SAXBuilder();
        return saxBuilder.build(file);
    }

    //Metodo para obtener jDOM document de un String
    public Document getDocument(String string) throws JDOMException, IOException {
        SAXBuilder saxBuilder = new SAXBuilder();
        return saxBuilder.build(new InputSource(new StringReader(string)));
    }

    //Metodo para obtener jDOM Element de un String
    public Element getElement(String string) throws JDOMException, IOException {
        Document document = getDocument(string);
        return (Element) document.getRootElement().detach();
    }

    //Metodo para obtener String de un jDOM Document
    public String getString(Document document) {
        XMLOutputter xmlOutputter = new XMLOutputter(Format.getPrettyFormat());
        return xmlOutputter.outputString(document);
    }

    //Metodo para obtener String de un jDOM Document sin saltos de linea
    public String getSimpleString(Document document) {
        XMLOutputter xmlOutputter = new XMLOutputter(Format.getCompactFormat());
        return xmlOutputter.outputString(document);
    }

    //Metodo para obtener String de un File
    public String getString(File file) throws JDOMException, IOException {
        return getString(getDocument(file));
    }

    //Metodo para obtener String de un File sin saltos de linea
    public String getSimpleString(File file) throws JDOMException, IOException {
        return getSimpleString(getDocument(file));
    }

    //Metodo para obtener String de un jDOM Element
    public String getString(Element element) {
        XMLOutputter xmlOutputter = new XMLOutputter(Format.getPrettyFormat());
        return xmlOutputter.outputString(element);
    }

    //Metodo para obtener String de un jDOM Element sin saltos de linea
    public String getSimpleString(Element element) {
        XMLOutputter xmlOutputter = new XMLOutputter(Format.getCompactFormat());
        return xmlOutputter.outputString(element);
    }
}
