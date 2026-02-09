package mx.com.edifact.nom2001.xml.util;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;

/**
 *
 * @author rgarcia
 */
public class XmlDocumentFactory {

    private static final DocumentBuilderFactory factory;

    static {
        factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
    }

    public Document createEmptyDocument() throws ParserConfigurationException {
        return factory.newDocumentBuilder().newDocument();
    }

    
}
