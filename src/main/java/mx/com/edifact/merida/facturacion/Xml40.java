/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.facturacion;

import Beans.Certificado;
import Beans.CfdiRelacionados;
import Beans.ConsultaHoraBO;
import Beans.Emision;
import Beans.Emisor;
import Beans.Empleado;
import Beans.ExpedidoEn;
import Beans.N9000;
import java.io.File;
import java.io.StringReader;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import mx.com.edifact.merida.utilerias.ConsultaHora;
import mx.com.edifact.merida.utilerias.DigitalSignature;
import mx.com.edifact.merida.utilerias.Format;
import mx.com.edifact.merida.utilerias.Parametros;
import mx.com.edifact.xml.Serializer;
import mx.gob.sat.cfd._4.Comprobante;
import mx.gob.sat.cfd._4.ObjectFactory;
import mx.gob.sat.sitio_internet.cfd.catalogos.CMetodoPago;
import mx.gob.sat.sitio_internet.cfd.catalogos.CMoneda;
import mx.gob.sat.sitio_internet.cfd.catalogos.CTipoDeComprobante;
import mx.gob.sat.sitio_internet.cfd.catalogos.CUsoCFDI;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 *
 * @author robinsongarcia
 */
public class Xml40 {
    
    private String issuerStamp;
    
    public Document buildComprobante(Emisor emisorBO, N9000 n9000) {
        
        Beans.Comprobante bComprobante = n9000.getComprobante();
        Emision emision = bComprobante.getEmision();
        //Totales totales = bComprobante.getTotales().get(0); //RAMON
        BigDecimal subtotal = new  BigDecimal(0);
        BigDecimal descuento = new  BigDecimal(0);
        BigDecimal total = new  BigDecimal(0);
        
        for (int i = 0; i < bComprobante.getTotales().size(); i++) {
            subtotal = subtotal.add(getDecimal(bComprobante.getTotales().get(i).getSubtotal()));
            BigDecimal descuentoTemp = getDecimal(bComprobante.getTotales().get(i).getDescuento());
            if (descuentoTemp != null)
                descuento = descuento.add(descuentoTemp);
        }
        total=total.add(subtotal);
        ObjectFactory factory = new ObjectFactory();
        
        //Nodo comprobante
        Comprobante comprobante = factory.createComprobante();
        comprobante.setVersion("4.0");
        comprobante.setSerie(getValue(emision.getSerie()));
        comprobante.setFolio(getValue(emision.getFolio()));
        comprobante.setNoCertificado(getValue(emisorBO.getCsd().getSerial()));
        comprobante.setTipoDeComprobante(CTipoDeComprobante.N);
        
        comprobante.setSubTotal(subtotal);
        comprobante.setDescuento(getDecimalDiffCero(descuento.toString()));
        comprobante.setMoneda(CMoneda.MXN);
        comprobante.setTotal(total.subtract(descuento));
        
        comprobante.setMetodoPago(CMetodoPago.PUE);
        comprobante.setExportacion("01");
        
        String lugarExpedicion;
        ExpedidoEn expedidoEn = n9000.getComprobante().getExpedidoEn();
        if (expedidoEn != null && !expedidoEn.getCodigopostal().isEmpty()) {
            lugarExpedicion = expedidoEn.getCodigopostal();
        } else {
            lugarExpedicion = emisorBO.getCodigoPostal();
        }
        emisorBO.setLugarExpedicion(lugarExpedicion);
        comprobante.setLugarExpedicion(getValue(lugarExpedicion));
        
        // Se hace un reemplazo de la fecha de emisión con respecto al lugar de expedición
        try {
            ConsultaHora consultaHora = new ConsultaHora(lugarExpedicion, emision.getFechaEmision());
            ConsultaHoraBO obtenerHora = consultaHora.obtener();
            if (obtenerHora != null) {
                comprobante.setFecha( getDate(obtenerHora.getFecha()) );
            } else {
                throw new Exception("Error al consultar la fecha: " + consultaHora.getError());
            }
        } catch (Exception ex) {
            comprobante.setFecha( getDate(emision.getFechaEmision()) );
        }
        
        //Atributo confirmación
        comprobante.setConfirmacion(getValue(emision.getConfirmacion()));
        
        // Nodo CfdiRelacionados
        CfdiRelacionados cfdiRelacionados = n9000.getComprobante().getCfdiRelacionados();
        List<String> uuids = cfdiRelacionados.getUuid();
        int sizeUuids = uuids.size();
        if (sizeUuids > 0) {
            Comprobante.CfdiRelacionados comprobanteCfdiRelacionados = factory.createComprobanteCfdiRelacionados();
            comprobante.getCfdiRelacionados().add(comprobanteCfdiRelacionados);
            comprobanteCfdiRelacionados.setTipoRelacion("04");
            
            for (String uuid : uuids) {
                Comprobante.CfdiRelacionados.CfdiRelacionado cfdiRelacionado = factory.createComprobanteCfdiRelacionadosCfdiRelacionado();
                comprobanteCfdiRelacionados.getCfdiRelacionado().add(cfdiRelacionado);
                cfdiRelacionado.setUUID(getValue(uuid));
            }
        }
        
        //Nodo emisor
        Comprobante.Emisor emisor = factory.createComprobanteEmisor();
        emisor.setRfc(getValue(emisorBO.getRFC()));
        emisor.setNombre(getValue(emisorBO.getNombre()));
        //RegimenFiscal
        emisor.setRegimenFiscal(getValue(emisorBO.getRegimenfiscal()));
        comprobante.setEmisor(emisor);
        
        // Nodo receptor
        Empleado receptorBO = bComprobante.getEmpleado();
        Comprobante.Receptor receptor = factory.createComprobanteReceptor();
        receptor.setRfc(getValue(receptorBO.getRfcEmpleado()));
        receptor.setNombre(getValue(receptorBO.getNombreEmpleado()));
        receptor.setDomicilioFiscalReceptor(getValue(receptorBO.getCodigoPostal()));
        receptor.setRegimenFiscalReceptor("605");
        receptor.setUsoCFDI(CUsoCFDI.CN_01);
        comprobante.setReceptor(receptor);
        
        //Nodo Conceptos
        Comprobante.Conceptos conceptos = factory.createComprobanteConceptos();
        Comprobante.Conceptos.Concepto concepto = factory.createComprobanteConceptosConcepto();
        
        concepto.setClaveProdServ("84111505");
        concepto.setNoIdentificacion(null);
        concepto.setCantidad(getDecimal("1"));
        concepto.setClaveUnidad("ACT");
        concepto.setUnidad(null);
        concepto.setDescripcion("Pago de nómina");
        concepto.setValorUnitario(subtotal);
        concepto.setImporte(subtotal);
        concepto.setDescuento(getDecimalDiffCero(descuento.toString()));
        concepto.setObjetoImp("01");
        
        conceptos.getConcepto().add(concepto);
        comprobante.setConceptos(conceptos);
        
        Serializer serializer = new Serializer();
        Document xmlDocument = null;
        try {
            serializer.setSchemaLocation("http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd");
            xmlDocument = serializer.serialize(comprobante, false);
        } catch (Exception ex) {
            //To-do mandar esto al log
        }
        
        return xmlDocument;
    }
    
    public Document issuerStamp(Document xmlDocument, Certificado certificado) {
        try {
            byte[] cer = certificado.getCer();
            byte[] key = certificado.getKey();
            String password = certificado.getPassword();
            DigitalSignature digSign = new DigitalSignature(cer, key, password);
            digSign.stamp40(xmlDocument);
            issuerStamp = xmlDocument.getDocumentElement().getAttribute("Sello");
        } catch(Exception ex){
            //To-do enviar el log
            System.out.println(ex);
        }
        return xmlDocument;
    }
    
    public String validate(String xmlDocument) {
        try {
            File parametros = new File(Parametros.getInstance().getWorkDir());
            File xsd = new File(parametros + File.separator + "xslt_xsd33" + File.separator + "cfdv323.xsd");
            File xsdNomina = new File(parametros + File.separator + "xslt_xsd33" + File.separator + "nomina12.xsd");
            Source xsdSource = new StreamSource(xsd);
            Source xsdNominaSource = new StreamSource(xsdNomina);
            Source[] sources = {xsdSource, xsdNominaSource};
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            
            Schema schema = schemaFactory.newSchema(sources);
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(new StringReader(xmlDocument)));
            return "valido";
        } catch (Exception ex) {
            return ex.getMessage();
        }
    }

    public String getIssuerStamp() {
        return issuerStamp;
    }
    
    private String getValue(String value) {
        if (value != null && !value.isEmpty()) {
            return value.trim();
        }
        return null;
    }
    
    private XMLGregorianCalendar getDate(String date) {
        try {
            Date dob;
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'kk:mm:ss");
            dob = df.parse( date );
            
            GregorianCalendar cal = new GregorianCalendar();
            cal.setTime(dob);
            /**
             * @EdgarMorales (Tanis)
             */
            XMLGregorianCalendar xmlDate2 = DatatypeFactory.newInstance().newXMLGregorianCalendar(cal);
            xmlDate2.setTimezone(DatatypeConstants.FIELD_UNDEFINED);
            xmlDate2.setFractionalSecond(BigDecimal.ZERO);
            return xmlDate2;
        } catch (Exception ex) {
            //Logger.getLogger(Xml.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }
    
    private BigDecimal getDecimal(String value) {
        if (value != null && !value.isEmpty()) {
            try {
                return new BigDecimal(value);
            } catch(Exception ex) {
                return null;
            }
        }
        return null;
    }
    
    private BigDecimal getDecimalDiffCero(String value) {
        BigDecimal decimal = getDecimal(value);
        
        if (decimal != null) {
            return decimal.compareTo(new BigDecimal("0")) == 0 ? null : decimal;
        }
        return null;
    }

    public Document buildCancelacion(String uuid, String rfcEmisor) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(Boolean.TRUE);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document xmlCancel = builder.newDocument();
        
        Element cancelacion = xmlCancel.createElementNS("http://cancelacfd.sat.gob.mx", "Cancelacion");
        xmlCancel.appendChild(cancelacion);
        
        cancelacion.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:xsd", "http://www.w3.org/2001/XMLSchema");
        cancelacion.setAttributeNS("http://www.w3.org/2000/xmlns/","xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance");
        
        cancelacion.setAttribute("Fecha", Format.getCurrentDate());
        cancelacion.setAttribute("RfcEmisor", rfcEmisor);
        
        Element folios = xmlCancel.createElement("Folios");
        cancelacion.appendChild(folios);
        
        Element uuidElement = xmlCancel.createElement("UUID");
        uuidElement.setTextContent(uuid.toUpperCase());
        folios.appendChild(uuidElement);
        
        return xmlCancel;
    }

    public Document sign(Document xmlDocument, Certificado certificado) {
        try {
            byte[] cer = certificado.getCer();
            byte[] key = certificado.getKey();
            String password = certificado.getPassword();
            DigitalSignature digSign = new DigitalSignature(cer, key, password);
            digSign.sign10(xmlDocument);
        } catch (Exception ex) {
            //To-do enviar el log
            System.out.println(ex);
        }
        return xmlDocument;
    }
}
