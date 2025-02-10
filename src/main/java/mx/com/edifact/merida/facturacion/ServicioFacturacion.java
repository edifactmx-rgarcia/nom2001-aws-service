package mx.com.edifact.merida.facturacion;

import Beans.Addenda;
import Beans.Emisor;
import Beans.N9000;
import Beans.Response;
import Beans.RespuestaConsulta;
import Beans.RespuestaTimbrado;
import Beans.TimbreFiscal;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Result;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import mx.com.edifact.add.Extra2CFDI;
import mx.com.edifact.merida.addenda.QuieroCasa;
import mx.com.edifact.merida.admin.AdminComprobanteHashes;
import mx.com.edifact.merida.admin.AdminDocumento;
import mx.com.edifact.merida.admin.AdminEmisor;
import mx.com.edifact.merida.doms.DocumentDOM;
import mx.com.edifact.merida.utilerias.CadenaOriginalTFD11;
import mx.com.edifact.merida.utilerias.Nomina12;
import mx.com.edifact.merida.utilerias.Output;
import mx.com.edifact.merida.utilerias.Parametros;
import mx.com.edifact.merida.utilerias.QRGenerator;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.apache.log4j.Logger;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/**
 *
 * @author RobinsonGarcia
 * @version Nomina 0.2
 */
public class ServicioFacturacion {
    private N9000 n9000;
    private Response resultado;
    private InputStream qrcode;
    Logger log = Logger.getLogger(ServicioFacturacion.class);
    private final List grupoAxo = new ArrayList();
    
    public ServicioFacturacion(N9000 n9000) {
        this.n9000 = n9000;
        this.resultado = new Response();
        setGrupoAxo();
    }
    
    public void iniciar() {
        log.info("Procesando petición " + n9000.getComprobante().getEmision().getIdNom2001() + " ...");
        procesar();
        log.info("Retornando petición ...");
    }
    
    public void procesar() {
        AdminEmisor adminEmisor = new AdminEmisor();
        String rfcEmisor = n9000.getComprobante().getEmision().getRfcEmpresa();
        Emisor emisor = adminEmisor.cargar(rfcEmisor);
        if (emisor != null && emisor.getStatus() == 1) {
            String xmlcodificado = null;
            String version = n9000.getComprobante().getEmision().getVersion();
            
            boolean isRefacturacion = n9000.getComprobante().getEmision().isRefacturacion();
            // Confirma la unicidad del comprobante antes de procesarlo
            boolean consultarHashUnico = true;
            if (!isRefacturacion) {
                AdminComprobanteHashes comprobanteHashes = new AdminComprobanteHashes();
                consultarHashUnico = comprobanteHashes.consultarHashUnico(n9000.getComprobante().getHashUnico());
            }
            
            if (!consultarHashUnico) {
                resultado.setCodigo("EDI307");
                resultado.setMensage("El comprobante cuenta con un timbre previo.");
            } else {
                try {
                    Extra2CFDI e2Cfdi = new Extra2CFDI();
                    boolean leyendas = n9000.getComprobante().getEmision().isLeyendasFiscales();
                        
                    if (emisor.getVersion40() == 0) {
                        resultado.setCodigo("002");
                        resultado.setMensage("El RFC " + emisor.getRFC() + " no se encuentra habilitado para emitir CFDI 4.0.");
                        return;
                    }

                    if (emisor.getRFC().equals("EDI101020E99")) {
                        version = "4.0";
                        SolicitudRFC solicitudRfc = new SolicitudRFC();
                        RespuestaConsulta respuestaConsulta = solicitudRfc.procesar(n9000.getComprobante().getEmpleado().getRfcEmpleado());
                        if (respuestaConsulta.getNombre() != null && !respuestaConsulta.getNombre().isEmpty()) {
                            n9000.getComprobante().getEmpleado().setNombreEmpleado(respuestaConsulta.getNombre());
                            n9000.getComprobante().getEmpleado().setCodigoPostal(respuestaConsulta.getCodigoPostal());
                        }
                    }

                    Xml40 xml = new Xml40();
                    org.w3c.dom.Document buildComprobante = xml.buildComprobante(emisor, n9000);
                    Nomina12 nomina12 = new Nomina12(n9000);

                    for (int i = 0; i < nomina12.generar().size(); i++) {
                        org.w3c.dom.Document complementoNomina = nomina12.generar().get(i); 
                        buildComprobante = e2Cfdi.generate(buildComprobante, complementoNomina);
                    }

                    org.w3c.dom.Document sign = xml.issuerStamp(buildComprobante, emisor.getCsd());

                    DocumentDOM dd = new DocumentDOM();
                    String xmlv40 = dd.getString(sign);
                    xmlcodificado = Base64.encodeBase64String(xmlv40.getBytes("UTF-8"));
                    //Output.save(xmlv40, Parametros.getInstance().getWorkDir(), "nom40.xml");
                    
                } catch(Exception ex) {
                    String message = ex.getMessage();
                    log.error("Se presento un error al generar comprobante de nómina versión 1.2", ex);
                    if (message.startsWith("NOM186")) {
                        resultado.setCodigo("NOM186");
                        resultado.setMensage("El valor del atributo ClaveEntFed no cumple con un valor del catálogo c_Estado.");
                        return;
                    } else {
                        resultado.setCodigo("EXCINT");
                        resultado.setMensage(message);
                        return;
                    }

                }

                SolicitudTimbrado solicitudTimbrado = new SolicitudTimbrado();
                RespuestaTimbrado respuestaTimbrado = solicitudTimbrado.procesar(rfcEmisor, xmlcodificado, emisor.getUrlTimbrado());
                if (respuestaTimbrado != null) {
                    
                    //Si el documento cuenta con timbre previo se hará el intento de recuperación
                    if (respuestaTimbrado.getCodigo().equals("307")) {
                        RespuestaTimbrado recuperaCFDI = solicitudTimbrado.recuperaCFDI(rfcEmisor, xmlcodificado, emisor.getUrlTimbrado());
                        if (recuperaCFDI.getCodigo().equals("100")) {
                            respuestaTimbrado = recuperaCFDI;
                        }
                    }
                    
                    resultado.setCodigo(String.valueOf(respuestaTimbrado.getCodigo()));
                    resultado.setMensage(respuestaTimbrado.getMensaje());
                    if (respuestaTimbrado.getCodigo().equals("100")) {
                        String xmlCertificado = respuestaTimbrado.getDocumento();
                        String DocEnvio = respuestaTimbrado.getDocumento();
                        //log.info("XML timbrado:" + xmlCertificado);

                        obtenerDatosFiscales11(xmlCertificado);

                        String uuid = n9000.getTimbreFiscal().getUUID();
                        String fechaCorta = n9000.getComprobante().getEmision().getFechaEmision().replaceAll("-", "").substring(0, 6);
                        String rutaFacturas = Parametros.getInstance().getHtdocs() + File.separator + "facturas";
                        String rutaPdf = rutaFacturas + File.separator + emisor.getRFC() + File.separator + fechaCorta + File.separator + "pdf";
                        String rutaXml = rutaPdf.replace("pdf", "xml");

                        // Generación de la info para el qrcode
                        String selloEmisor = n9000.getTimbreFiscal().getSelloCFD();
                        int lengthSelloEmisor = selloEmisor.length();
                        QRCode("https://verificacfdi.facturaelectronica.sat.gob.mx/default.aspx?" 
                                + "id=" + uuid
                                + "&re=" + emisor.getRFC()
                                + "&rr=" + n9000.getComprobante().getEmpleado().getRfcEmpleado()
                                + "&tt=" + n9000.getComprobante().getTotales().get(0).getTotal() //RAMON
                                + "&fe=" + selloEmisor.substring(lengthSelloEmisor - 8)
                        );

                        GeneradorPDF pdf = new GeneradorPDF(n9000, emisor, qrcode);
                        ByteArrayOutputStream pdfFinal = pdf.generar();
                        // Almacenar el registro en la base de datos
                        n9000.setXML(xmlCertificado);
                        //1 de octubre 2015

                        /**/
                        // SCH110221542  SERVICIOS DE CAPITAL HUMANO AXO SA DE CV
                        // ICA1102216S8  INTEGRACION DE CAPITAL AXO SA DE CV
                        // ARO141209PY5  ALIANZA RETAIL AND OUTLET S.A DE C.V.
                        // AGE1412099M5  ADMINISTRADORA GEP S.A DE C.V.
                        try {
                            String totalNeto = pdf.getTotalAXO();
                            if(this.grupoAxo.contains(emisor.getRFC())) {
                                ActionGpoAxo action = new ActionGpoAxo(n9000, emisor);
                                action.generarObjt(totalNeto);
                                try{
                                    String base64XML = Base64.encodeBase64String(DocEnvio.getBytes("UTF-8"));
                                     String base64PDF = encodeBase64PDF(pdfFinal);
                                     String[] fechaTim = n9000.getTimbreFiscal().getFechaTimbrado().split("T");
                                     action.sendFileHttp(base64XML, base64PDF, n9000.getTimbreFiscal().getUUID(), fechaTim[0], emisor.getRFC());
                                }catch(Exception ex){
                                    System.out.print("Error => " + ex.getMessage());
                                    log.error("Error al enviar el documento " +  ex.getMessage());
                                }
                            }
                        } catch (Exception axoError) {
                            log.error("Se presento un error al procesar información de gpo Axo", axoError);
                        }
                        /**/
                        //Generación Addendas
                        Addenda objAddenda = n9000.getComprobante().getAddenda();
                        List<Object> addendas = objAddenda.getAddendas();
                        for (Object addenda: addendas) {
                            if (addenda instanceof QuieroCasa)
                            {
                                QuieroCasa quieroCasa = (QuieroCasa) addenda;
                                try {
                                    org.w3c.dom.Document addendaQuieroCasa = quieroCasa.build();
                                    DocumentDOM ddom = new DocumentDOM();
                                    org.w3c.dom.Document objXml = ddom.getDocument(xmlCertificado);
                                    Extra2CFDI e2Cfdi = new Extra2CFDI(Extra2CFDI.CfdiElementType.ADDENDA);
                                    objXml = e2Cfdi.generate(objXml, addendaQuieroCasa);
                                    xmlCertificado = ddom.getString(objXml);
                                } catch (Exception ignore) {
                                    ignore.printStackTrace();
                                }
                            }
                        }

                        //se enviará xml y pdf en null a la base de datos
                        AdminDocumento adminDocumento = new AdminDocumento(n9000, emisor, null, null);
                        adminDocumento.start();

                        // Almacenar xml y pdf en archivos
                        Output.save(xmlCertificado, rutaXml, uuid + ".xml");
                        // Ya no se almacena PDF en directorio
                        // 1 de octubre de 2017. 
                        // Para cfdi 3.3 se requiere guardar el PDF
                        if (pdfFinal != null) {
                            Output.save(new ByteArrayInputStream(((ByteArrayOutputStream)pdfFinal).toByteArray()), rutaPdf, uuid + ".pdf");
                        }
                        String base64XML;
                        try{
                          base64XML = Base64.encodeBase64String(xmlCertificado.getBytes("UTF-8"));
                        }catch(Exception ex){
                            base64XML = Base64.encodeBase64String(xmlCertificado.getBytes());
                        }
                        String base64PDF;
                        if (pdfFinal != null)
                            base64PDF = encodeBase64PDF(pdfFinal);
                        else base64PDF = null;

                        resultado.setXml(base64XML);
                        resultado.setPdf(base64PDF);
                        resultado.setUuid(n9000.getTimbreFiscal().getUUID());
                    }
                } else {
                    resultado.setCodigo("002");
                    resultado.setMensage("Error Interno. No se logro comunicación con los servicios del PAC");
                }
            }
        } else {
            resultado.setCodigo("001");
            resultado.setMensage("RFC no resgistrado para emitir comprobantes de nómina");
        }
    }
    
    public Response getResultado() {
        return resultado;
    }
    
    private void obtenerDatosFiscales(String xmlCertificado) {
        DocumentDOM xdom = new DocumentDOM();
        org.w3c.dom.Document docTimbrado = null;
        try {
            docTimbrado = xdom.getDocument(xmlCertificado);
        } catch (ParserConfigurationException | SAXException | IOException ex) {
            log.error("Error al parsear el documento certificado " +  ex.getMessage());
        }
        NamedNodeMap atributos;
        
        //TimbreFiscalDigital
        Node tfd = docTimbrado == null ? null : docTimbrado.getElementsByTagName("tfd:TimbreFiscalDigital").item(0);
        atributos = cargarNodo(tfd);
        String version = cargarAtributo(atributos, "version");
        String uuid = cargarAtributo(atributos, "UUID");
        String noCertificadoSAT = cargarAtributo(atributos, "noCertificadoSAT");
        String selloSAT = cargarAtributo(atributos, "selloSAT");
        String selloCFD = cargarAtributo(atributos, "selloCFD");
        String FechaTimbrado = cargarAtributo(atributos, "FechaTimbrado");
        StringBuffer sb = new StringBuffer().append("||").append(version);
        sb.append("|").append(uuid).append("|").append(FechaTimbrado.replace("[\n\r]", ""));
        sb.append("|").append(selloCFD).append("|").append(noCertificadoSAT).append("||");
        String cadenaOriginal = sb.toString();
        
        TimbreFiscal tf = new TimbreFiscal();
        tf.setFechaTimbrado(FechaTimbrado);
        tf.setNoCertificadoSAT(noCertificadoSAT);
        tf.setSelloCFD(selloCFD);
        tf.setSelloSAT(selloSAT);
        tf.setUUID(uuid);
        tf.setVersion(version);
        tf.setCadenaOriginal(cadenaOriginal);
        n9000.setTimbreFiscal(tf);
    }
    
    private void obtenerDatosFiscales11(String xmlCertificado) {
        DocumentDOM xdom = new DocumentDOM();
        org.w3c.dom.Document docTimbrado = null;
        try {
            docTimbrado = xdom.getDocument(xmlCertificado);
        } catch (ParserConfigurationException | SAXException | IOException ex) {
            log.error("Error al parsear el documento certificado " +  ex.getMessage());
        }
        NamedNodeMap atributos;
        
        //TimbreFiscalDigital
        Node tfd = docTimbrado == null ? null : docTimbrado.getElementsByTagName("tfd:TimbreFiscalDigital").item(0);
        atributos = cargarNodo(tfd);
        String Version = cargarAtributo(atributos, "Version");
        String UUID = cargarAtributo(atributos, "UUID");
        String NoCertificadoSAT = cargarAtributo(atributos, "NoCertificadoSAT");
        String SelloSAT = cargarAtributo(atributos, "SelloSAT");
        String SelloCFD = cargarAtributo(atributos, "SelloCFD");
        String FechaTimbrado = cargarAtributo(atributos, "FechaTimbrado");
        String RfcProvCertif = cargarAtributo(atributos, "RfcProvCertif");
        String Leyenda = cargarAtributo(atributos, "Leyenda");
        
        String cadenaOriginalTFD11 = null;
        try {
            String elementoTFD = xdom.getString((Element)tfd);
            DOMSource source = new DOMSource(xdom.getDocument(elementoTFD));
            Writer outputWriter = new StringWriter();
            Result result = new StreamResult(outputWriter);
            //TransformerFactory factory = TransformerFactory.newInstance();
            Transformer transformer = CadenaOriginalTFD11.getInstance().getCachedXSLT().newTransformer();
            transformer.transform(source, result);

            cadenaOriginalTFD11 = outputWriter.toString();
        } catch (IOException | ParserConfigurationException | TransformerException | SAXException ignore) {
            ignore.printStackTrace();
        }
        TimbreFiscal tf = new TimbreFiscal();
        tf.setFechaTimbrado(FechaTimbrado);
        tf.setNoCertificadoSAT(NoCertificadoSAT);
        tf.setSelloCFD(SelloCFD);
        tf.setSelloSAT(SelloSAT);
        tf.setUUID(UUID);
        tf.setVersion(Version);
        tf.setCadenaOriginal(cadenaOriginalTFD11);
        tf.setRfcProvCertif(RfcProvCertif);
        tf.setLeyenda(Leyenda);
        n9000.setTimbreFiscal(tf);
    }
    
    private String cargarAtributo(NamedNodeMap attributes, String valor) {
        if (attributes != null)
            return attributes.getNamedItem(valor) != null ? attributes.getNamedItem(valor).getTextContent() : null;
        else return null;
    }
    
    private NamedNodeMap cargarNodo(Node nodo) {
        return nodo != null ? nodo.getAttributes() : null;
    }
    
    private void QRCode(String datosQRCode) {
        QRGenerator qr = new QRGenerator();
        qrcode = qr.build(datosQRCode);
    }

    private String encodeBase64PDF(ByteArrayOutputStream pdfFinal) {
        try {
            byte[] bytes = IOUtils.toByteArray(new ByteArrayInputStream((pdfFinal).toByteArray()));
            byte[] encoded = Base64.encodeBase64(bytes);
            return new String(encoded);
        } catch (IOException ex) {
            log.error("Error al transformar el pdf a base64. " + ex.getMessage());
            return null;
        }
    }

    private String obtenerNTF(String xmlsellado, String xmlCertificado) {
        try {
            DocumentDOM document = new DocumentDOM();
            org.w3c.dom.Document original = document.getDocument(xmlsellado);
            org.w3c.dom.Document certificado = document.getDocument(xmlCertificado);
            Element comprobante = original.getDocumentElement();
            Node complemento = comprobante.getElementsByTagName("cfdi:Complemento").item(0);
            Node tfd = certificado.getElementsByTagName("tfd:TimbreFiscalDigital").item(0);
            Node temp = original.importNode(tfd, true);
            complemento.appendChild(temp);
            return document.getSimpleString(original);
        } catch (ParserConfigurationException | SAXException | IOException | DOMException | TransformerException ex) {
            return xmlCertificado;
        }
    }
    
    private void setGrupoAxo() {
        this.grupoAxo.add("SCH110221542");
        this.grupoAxo.add("ICA1102216S8");
        this.grupoAxo.add("ARO141209PY5");
        this.grupoAxo.add("AGE1412099M5");
        this.grupoAxo.add("EDI101020X99");
        this.grupoAxo.add("BAS0108275N9");
        this.grupoAxo.add("BST1410212R8");
        this.grupoAxo.add("CIT100804GX8");
        this.grupoAxo.add("CME120518JL1");
        this.grupoAxo.add("DGU090619AD3");
        this.grupoAxo.add("ECM141105GC8");
        this.grupoAxo.add("GGU060301LX4");
        this.grupoAxo.add("INF090331SZ2");
        this.grupoAxo.add("LME0305095Y8");
        this.grupoAxo.add("MMO120426CVA");
        this.grupoAxo.add("MRA061023142");
        this.grupoAxo.add("MOS150123565");
        this.grupoAxo.add("PDO130827D41");
        this.grupoAxo.add("PVD091120Q79");
        this.grupoAxo.add("RST141127478");
        this.grupoAxo.add("RMM150127SI1");
        this.grupoAxo.add("TEN0101121Q0");
        this.grupoAxo.add("TBA130604MZ2");
        this.grupoAxo.add("LFA140313H67");
        this.grupoAxo.add("VOP210618IW9");
    }
}
