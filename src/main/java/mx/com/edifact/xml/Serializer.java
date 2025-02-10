/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.xml;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/**
 *
 * @author robinsongarcia
 */
public class Serializer {
    
    private String encoding = "UTF-8";
    
    private String schemaLocation = null;
    
    private Boolean formatOutput = Boolean.TRUE; 

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    public void setFormatOutput(Boolean formatOutput) {
        this.formatOutput = formatOutput;
    }

    public void setSchemaLocation(String schemaLocation) {
        this.schemaLocation = schemaLocation;
    }
    
    public org.w3c.dom.Document serialize(Object object) throws JAXBException, ParserConfigurationException {
        return this.serialize(object, Boolean.FALSE);
    }
    
    public org.w3c.dom.Document serialize(Object object, Boolean console) throws JAXBException, ParserConfigurationException {
        JAXBContext jaxbctx = JAXBContext.newInstance(object.getClass().getPackage().getName());
        Marshaller marshaller = jaxbctx.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_ENCODING, this.encoding);
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, this.formatOutput);
        
        if (this.schemaLocation != null) {
            marshaller.setProperty(Marshaller.JAXB_SCHEMA_LOCATION, this.schemaLocation);
        }
        
        if (console) {
            marshaller.marshal(object, System.out);
        }
        
        org.w3c.dom.Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        
        marshaller.marshal(object, doc);
        return doc;
    }
}
