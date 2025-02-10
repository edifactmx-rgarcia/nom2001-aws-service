package mx.com.edifact.merida.doms;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/*
 * 
 * @author Robinson García
 * @date enero 23, 2025
 * @version 0.2
 */
public class DocumentDOM {
	
	public DocumentDOM(){}
	
	//Metodo para obtener DOM document de un File
	public Document getDocument(File file) throws ParserConfigurationException, SAXException, IOException{
		DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
		DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
		return documentBuilder.parse(file);
	}
	
	//Metodo para obtener DOM document de un String
	public Document getDocument(String string) throws ParserConfigurationException, SAXException, IOException{
		DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
                documentBuilderFactory.setNamespaceAware(true);
		DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
		return documentBuilder.parse(new InputSource(new StringReader(string)));
	}
	
	//Metodo para obtener DOM element de un String
	public Element getElement(String string) throws ParserConfigurationException, SAXException, IOException{
		Document document = getDocument(string);
		return document.getDocumentElement();
	}
	
	//Metodo para obtener String de un DOM Document
	public String getString(Document document) throws TransformerException, IOException{
		TransformerFactory transformFactory = TransformerFactory.newInstance();
		Transformer transformer = transformFactory.newTransformer();
		//Origen del documento
		DOMSource source = new DOMSource(document);
		//Destino del documento
		StringWriter stringWriter = new StringWriter();
		StreamResult streamResult = new StreamResult(stringWriter);
		//origen -> destino
		transformer.transform(source, streamResult);
		stringWriter.close();
		return stringWriter.toString();
	}
	
	//Metodo para obtener String de un DOM Document sin saltos de linea
	public String getSimpleString(Document document) throws TransformerException, IOException{
		return getString(document).replaceAll("[\n\r]", "");
	}
	
	//Metodo para obtener String de un File
	public String getString(File file) throws TransformerException, IOException, ParserConfigurationException, SAXException{
		return getString(getDocument(file));
	}
	
	//Metodo para obtener String de un File sin saltos de linea
	public String getSimpleString(File file) throws TransformerException, IOException, ParserConfigurationException, SAXException{
		return getSimpleString(getDocument(file));
	}
	
	//Metodo para obtener String de un Element
	public String getString(Element element) throws TransformerException, IOException, ParserConfigurationException, SAXException{
		TransformerFactory transformFactory = TransformerFactory.newInstance();
		Transformer transformer = transformFactory.newTransformer();
		//Origen del documento
		DOMSource source = new DOMSource(element);
		//Destino del documento
		StringWriter stringWriter = new StringWriter();
		StreamResult streamResult = new StreamResult(stringWriter);
		//origen -> destino
		transformer.transform(source, streamResult);
		stringWriter.close();
		return stringWriter.toString();
	}
	
	//Metodo para obtener String de un File sin saltos de linea
	public String getSimpleString(Element element) throws TransformerException, IOException, ParserConfigurationException, SAXException{
		return getString(element).replaceAll("[\n\r]", "");
	}

}
