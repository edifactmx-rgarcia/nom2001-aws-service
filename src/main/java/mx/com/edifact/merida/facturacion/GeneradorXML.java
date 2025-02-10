package mx.com.edifact.merida.facturacion;

import Beans.Deduccion;
import Beans.Emisor;
import Beans.Empleado;
import Beans.ExpedidoEn;
import Beans.HoraExtra;
import Beans.Incapacidad;
import Beans.N9000;
import Beans.Percepcion;
import java.util.ArrayList;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.Namespace;
/**
 *
 * @author Gerald Rojas
 * @documentation RGarcia
 */
public class GeneradorXML extends Thread{
    private final Emisor emisor;
    private final N9000 n9000;
    
    public GeneradorXML(Emisor emisor, N9000 n9000) {
        this.emisor = emisor;
        this.n9000 = n9000;
    }
    
    //Método para formar el nuevo xml
    public Document formarXML() {
        //Buscamos si existe un lugar de expedición de acuerdo a la serie
        String serie = n9000.getComprobante().getEmision().getSerie();
        /*AdminExpedidoEn adminExpedidoEn = new AdminExpedidoEn(serie, emisor.getRFC());
        ExpedidoEn expedidoEn = adminExpedidoEn.cargar();*/
        
        //Se inician los namespaces
        Namespace namespace = Namespace.getNamespace("cfdi", "http://www.sat.gob.mx/cfd/3"); 
        Namespace xsi = Namespace.getNamespace("xsi", "http://www.w3.org/2001/XMLSchema-instance");
        // Namespace tfd = Namespace.getNamespace("tfd", "http://www.sat.gob.mx/TimbreFiscalDigital");
        Namespace nsnomina = Namespace.getNamespace("nomina", "http://www.sat.gob.mx/nomina");
        
        //Se inicia el nodo comprobante(raiz) y se agregan los namespaces y el atributo schemaLocation 
        Element raiz = new Element("Comprobante", namespace);
        raiz.addNamespaceDeclaration(xsi);
        raiz.setAttribute("schemaLocation", "http://www.sat.gob.mx/cfd/3 http://www.sat.gob.mx/sitio_internet/cfd/3/cfdv32.xsd http://www.sat.gob.mx/nomina http://www.sat.gob.mx/sitio_internet/cfd/nomina/nomina11.xsd", xsi);
        // raiz.addNamespaceDeclaration(tfd);
        raiz.addNamespaceDeclaration(nsnomina);
        
        //Se inicia un nuevo documento xml y se agrega el nodo raiz
        Document nuevoxml = new Document(raiz);
        
        //Atributos del nodo raiz
        raiz = cargar(raiz, "version", "3.2");
        raiz = cargar(raiz, "serie", n9000.getComprobante().getEmision().getSerie());
        raiz = cargar(raiz, "folio", n9000.getComprobante().getEmision().getFolio());
        raiz = cargar(raiz, "formaDePago", "PAGO EN UNA SOLA EXHIBICION");
        raiz = cargar(raiz, "fecha", n9000.getComprobante().getEmision().getFechaEmision());
        raiz = cargar(raiz, "noCertificado", emisor.getNocertificado());
        raiz = cargar(raiz, "certificado", emisor.getCertificado());
        raiz = cargar(raiz, "condicionesDePago", "");
        raiz = cargar(raiz, "subTotal", n9000.getComprobante().getTotales().get(0).getSubtotal()); //RAMON
        raiz = cargar(raiz, "total", n9000.getComprobante().getTotales().get(0).getTotal()); //RAMON
        String metodoDePago = n9000.getComprobante().getTotales().get(0).getMetodoDePago(); //RAMON
        raiz = cargar(raiz, "metodoDePago", metodoDePago.isEmpty() ? "NO IDENTIFICADO" : metodoDePago);
        raiz = cargar(raiz, "tipoDeComprobante", "egreso");
        raiz = cargar(raiz, "TipoCambio", "1.0000");
        raiz = cargar(raiz, "Moneda", "MXN");
        
        String lugarExpedicion;
        ExpedidoEn expedidoEn = n9000.getComprobante().getExpedidoEn();
        if (expedidoEn != null && !expedidoEn.getPais().isEmpty()) {
            lugarExpedicion = expedidoEn.getEstado() + ", " + expedidoEn.getPais();
        } else {
            lugarExpedicion = emisor.getEstado() + ", " + emisor.getPais();
        }
        emisor.setLugarExpedicion(lugarExpedicion);
        raiz = cargar(raiz, "LugarExpedicion", lugarExpedicion);
        raiz = cargar(raiz, "NumCtaPago", "NO IDENTIFICADO");
        raiz = cargar(raiz, "descuento", n9000.getComprobante().getTotales().get(0).getDescuento()); //RAMON
        raiz = cargar(raiz, "motivoDescuento", "Deducciones nomina");

        //Se inicia el nodo emisor
        Element eEmisor = new Element("Emisor", namespace);
        
        //Atributos del nodo emisor
        eEmisor = cargar(eEmisor, "rfc", emisor.getRFC());
        eEmisor = cargar(eEmisor, "nombre", emisor.getNombre());

        //Se inicia el nodo domicilio fiscal del emisor
        Element domiciliofiscal= new Element("DomicilioFiscal",namespace);
        
        //Atributos del nodo domicilioi fiscal del emisor
        domiciliofiscal = cargar(domiciliofiscal, "calle", emisor.getCalle());
        domiciliofiscal = cargar(domiciliofiscal, "noExterior", emisor.getNoExterior());
        domiciliofiscal = cargar(domiciliofiscal, "noInterior", emisor.getNoInterior());
        domiciliofiscal = cargar(domiciliofiscal, "colonia", emisor.getColonia());
        domiciliofiscal = cargar(domiciliofiscal, "localidad", emisor.getLocalidad());
        domiciliofiscal = cargar(domiciliofiscal, "referencia", emisor.getReferencia());
        domiciliofiscal = cargar(domiciliofiscal, "municipio", emisor.getMunicipio());
        domiciliofiscal = cargar(domiciliofiscal, "estado", emisor.getEstado());
        domiciliofiscal = cargar(domiciliofiscal, "pais", emisor.getPais());
        domiciliofiscal = cargar(domiciliofiscal, "codigoPostal", emisor.getCodigoPostal());

        //Se agregar el emisor al nodo raiz
        raiz.addContent(eEmisor);
        
        //Se agregar domicilio fiscal al nodo emisor
        eEmisor.addContent(domiciliofiscal);

        if (expedidoEn != null && !expedidoEn.getPais().isEmpty()){
            //Se inicia el nodo expedido en
            Element expedidoen = new Element("ExpedidoEn",namespace);

            //Atributos del nodo expedido en
            expedidoen = cargar(expedidoen,"calle", expedidoEn.getCalle());
            expedidoen = cargar(expedidoen,"noExterior", expedidoEn.getNoexterior());
            expedidoen = cargar(expedidoen,"noInterior", expedidoEn.getNointerior());
            expedidoen = cargar(expedidoen,"colonia", expedidoEn.getColonia());
            expedidoen = cargar(expedidoen,"localidad", expedidoEn.getLocalidad());
            expedidoen = cargar(expedidoen,"referencia", expedidoEn.getReferencia());
            expedidoen = cargar(expedidoen,"municipio", expedidoEn.getMunicipio());
            expedidoen = cargar(expedidoen,"estado", expedidoEn.getEstado());
            expedidoen = cargar(expedidoen,"pais", expedidoEn.getPais());
            expedidoen = cargar(expedidoen,"codigoPostal", expedidoEn.getCodigopostal());

            //Se agrega el nodo expedido al nodo emisor
            eEmisor.addContent(expedidoen);
            emisor.setExpedidoEn(expedidoEn);
        }
        
        //Se busca el régimen o los regimenes fiscales
        if (emisor.getRegimenfiscal() != null){
            eEmisor.addContent(cargarRegimen(namespace, emisor.getRegimenfiscal()));
        }
        
        //Se inicia el nodo receptor
        Element receptor = new Element("Receptor",namespace);
        
        Empleado empleado = n9000.getComprobante().getEmpleado();
        //Atributos del nodo receptor
        receptor = cargar(receptor,"rfc", empleado.getRfcEmpleado());
        receptor = cargar(receptor,"nombre", empleado.getNombreEmpleado());
        
        //Se agregar el nodo receptor al nodo raiz
        raiz.addContent(receptor);

        //Se inicia el nodo domicilio del receptor
        Element domicilioreceptor = new Element("Domicilio", namespace);
        
        //Atributos dle nodo domicilio del receptor
        domicilioreceptor = cargar(domicilioreceptor, "calle", empleado.getCalle());
        domicilioreceptor = cargar(domicilioreceptor, "noExterior", empleado.getNumeroExterior());
        domicilioreceptor = cargar(domicilioreceptor, "noInterior", empleado.getNumeroInterior());
        domicilioreceptor = cargar(domicilioreceptor, "colonia", empleado.getColonia());
        domicilioreceptor = cargar(domicilioreceptor, "localidad", empleado.getLocalidad());
        domicilioreceptor = cargar(domicilioreceptor, "referencia", "");
        domicilioreceptor = cargar(domicilioreceptor, "municipio", empleado.getMunicipio());
        domicilioreceptor = cargar(domicilioreceptor, "estado", empleado.getEstado());
        domicilioreceptor = cargar(domicilioreceptor, "pais", empleado.getPais());
        domicilioreceptor = cargar(domicilioreceptor, "codigoPostal", empleado.getCodigoPostal());
        
        //Se agrega el nodo domicilio al nodo receptor
        receptor.addContent(domicilioreceptor);

        //Se llama metodo Para llenar el nodo conceptos y se agrega al nodo raiz
        raiz.addContent(conceptos(namespace));

        //Se inicia el nodo impuestos
        Element impuesto = new Element("Impuestos", namespace);
       
        // Impuestos retenidos
        impuesto = cargar(impuesto, "totalImpuestosRetenidos", n9000.getComprobante().getTotales().get(0).getIsr()); //RAMON
        Element retenidos = new Element("Retenciones", namespace);
        Element retenido = new Element("Retencion", namespace);
        retenido = cargar(retenido, "impuesto", "ISR");
        retenido = cargar(retenido, "importe", n9000.getComprobante().getTotales().get(0).getIsr()); //RAMON
        retenidos.addContent(retenido);
        impuesto.addContent(retenidos);
        
        // Se agrega el nodo impuestos al nodo raiz
        raiz.addContent(impuesto);
        
        Element complemento = new Element("Complemento", namespace);
        //Complemento de nomina
        Element nomina = new Element("Nomina", nsnomina);
        
        
        nomina = cargar(nomina, "Version", "1.1");
        nomina = cargar(nomina, "RegistroPatronal", n9000.getComprobante().getEmision().getRegPatronal());
        nomina = cargar(nomina, "NumEmpleado", n9000.getComprobante().getEmpleado().getNumEmpleado());
        nomina = cargar(nomina, "CURP", n9000.getComprobante().getEmpleado().getCURP());
        nomina = cargar(nomina, "TipoRegimen", n9000.getComprobante().getEmpleado().getTipoRegimen());
        nomina = cargar(nomina, "NumSeguridadSocial", n9000.getComprobante().getEmpleado().getNumSeguridadSocial());
        nomina = cargar(nomina, "FechaPago", n9000.getComprobante().getEmpleado().getFechaPago());
        nomina = cargar(nomina, "FechaInicialPago", n9000.getComprobante().getEmpleado().getFechaInicialPago());
        nomina = cargar(nomina, "FechaFinalPago", n9000.getComprobante().getEmpleado().getFechaFinalPago());
        nomina = cargar(nomina, "NumDiasPagados", n9000.getComprobante().getEmpleado().getNumDiasPagados());
        nomina = cargar(nomina, "Departamento", n9000.getComprobante().getEmpleado().getDepartamento());
        nomina = cargar(nomina, "CLABE", n9000.getComprobante().getEmpleado().getCLABE());
        nomina = cargar(nomina, "Banco", n9000.getComprobante().getEmpleado().getBanco());
        nomina = cargar(nomina, "FechaInicioRelLaboral", n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral());
        nomina = cargar(nomina, "Antiguedad", n9000.getComprobante().getEmpleado().getAntiguedad());
        nomina = cargar(nomina, "Puesto", n9000.getComprobante().getEmpleado().getPuesto());
        nomina = cargar(nomina, "TipoContrato", n9000.getComprobante().getEmpleado().getTipoContrato());
        nomina = cargar(nomina, "TipoJornada", n9000.getComprobante().getEmpleado().getTipoJornada());
        nomina = cargar(nomina, "PeriodicidadPago", n9000.getComprobante().getEmpleado().getPeriodicidadPago());
        nomina = cargar(nomina, "SalarioBaseCotApor", n9000.getComprobante().getEmpleado().getSalarioBaseCotApor());
        nomina = cargar(nomina, "RiesgoPuesto", n9000.getComprobante().getEmpleado().getRiesgoPuesto());
        nomina = cargar(nomina, "SalarioDiarioIntegrado", n9000.getComprobante().getEmpleado().getSalarioDiarioIntegrado());
        complemento.addContent(nomina);
        
        ArrayList arrPercepciones = n9000.getComprobante().getConceptos().get(0).getPercepciones().getPercepcion();//RAMON
        int totPercepciones = arrPercepciones.size();
        if (totPercepciones > 0) {
            Element percepciones = new Element("Percepciones", nsnomina);
            percepciones = cargar(percepciones, "TotalGravado", n9000.getComprobante().getTotales().get(0).getPTotalGravado()); //RAMON
            percepciones = cargar(percepciones, "TotalExento", n9000.getComprobante().getTotales().get(0).getPTotalExento()); //RAMON
            nomina.addContent(percepciones);
            for (int i = 0; i < totPercepciones; i++) {
                Percepcion objPercepcion = (Percepcion) arrPercepciones.get(i);
                Element percepcion = new Element("Percepcion", nsnomina);
                percepcion = cargar(percepcion, "TipoPercepcion", objPercepcion.getPTipoPercepcion());
                percepcion = cargar(percepcion, "Clave", objPercepcion.getPClave());
                percepcion = cargar(percepcion, "Concepto", objPercepcion.getPConcepto());
                percepcion = cargar(percepcion, "ImporteGravado", objPercepcion.getPImporteGravado());
                percepcion = cargar(percepcion, "ImporteExento", objPercepcion.getPImporteExento());
                percepciones.addContent(percepcion);
            }
        }
        
        ArrayList arrDeducciones = n9000.getComprobante().getConceptos().get(0).getDeducciones().getDeduccion(); //RAMON
        int totDeducciones = arrDeducciones.size();
        if (totDeducciones > 0) {
            Element deducciones = new Element("Deducciones", nsnomina);
            deducciones = cargar(deducciones, "TotalGravado", n9000.getComprobante().getTotales().get(0).getDTotalGravado()); //RAMON
            deducciones = cargar(deducciones, "TotalExento", n9000.getComprobante().getTotales().get(0).getDTotalExento()); //RAMON
            nomina.addContent(deducciones);
            for (int i = 0; i < totDeducciones; i++) {
                Deduccion objDeduccion = (Deduccion) arrDeducciones.get(i);
                Element deduccion = new Element("Deduccion", nsnomina);
                deduccion = cargar(deduccion, "TipoDeduccion", objDeduccion.getDTipoPercepcion());
                deduccion = cargar(deduccion, "Clave", objDeduccion.getDClave());
                deduccion = cargar(deduccion, "Concepto", objDeduccion.getDConcepto());
                deduccion = cargar(deduccion, "ImporteGravado", objDeduccion.getDImporteGravado());
                deduccion = cargar(deduccion, "ImporteExento", objDeduccion.getDImporteExento());
                deducciones.addContent(deduccion);
            }
        }
        
        ArrayList arrIncapacidades = n9000.getComprobante().getConceptos().get(0).getIncapacidades().getIncapacidades(); //RAMON
        int totIncapacidades = arrIncapacidades.size();
        if (totIncapacidades > 0) {
            Element incapacidades = new Element("Incapacidades", nsnomina);
            nomina.addContent(incapacidades);
            for (int i = 0; i < totIncapacidades; i++) {
                Incapacidad objIncapacidad = (Incapacidad) arrIncapacidades.get(i);
                Element incapacidad = new Element("Incapacidad", nsnomina);
                incapacidad = cargar(incapacidad, "DiasIncapacidad", objIncapacidad.getIDias());
                incapacidad = cargar(incapacidad, "TipoIncapacidad", objIncapacidad.getITipoIncapacidad());
                incapacidad = cargar(incapacidad, "Descuento", objIncapacidad.getIDescuento());
                incapacidades.addContent(incapacidad);
            }
        }
        
        ArrayList arrHorasExtras = n9000.getComprobante().getConceptos().get(0).getHorasExptras().getHoraExtra(); //RAMON
        int totHorasExtras = arrHorasExtras.size();
        if (totHorasExtras > 0) {
            Element horasExtras = new Element("HorasExtras", nsnomina);
            nomina.addContent(horasExtras);
            for (int i = 0; i < totIncapacidades; i++) {
                HoraExtra objHoraExtra = (HoraExtra) arrHorasExtras.get(i);
                Element horasExtra = new Element("HorasExtra", nsnomina);
                horasExtra = cargar(horasExtra, "Dias", objHoraExtra.getHDias());
                horasExtra = cargar(horasExtra, "TipoHoras", objHoraExtra.getHTipoHoras());
                horasExtra = cargar(horasExtra, "HorasExtra", objHoraExtra.getHHorasExtra());
                horasExtra = cargar(horasExtra, "ImportePagado", objHoraExtra.getHImportePagado());
                horasExtras.addContent(horasExtra);
            }
        }
        raiz.addContent(complemento);
        // Se retorna el xml formado
        return nuevoxml;    
    }
    
    //Método para separar los regimenes fiscales en nodos
    private  ArrayList cargarRegimen(Namespace namespace, String strregimen){
        ArrayList regimenfiscal = new ArrayList();
        Element regimen;
        String[] regimenes = strregimen.split("\\|");
        for (String reg:regimenes){
            regimen = new Element("RegimenFiscal", namespace);
            regimen = cargar(regimen, "Regimen", reg);
            regimenfiscal.add(regimen);
        }
        return regimenfiscal;
    }
    
    //Método para cargar atributos con sus valores
    private Element cargar(Element nodo, String atributo, String valoratributo) {
        if (valoratributo != null && !valoratributo.trim().equals("")) 
            nodo.setAttribute(atributo, valoratributo);
        return nodo;
    }

    private String defmdpago(String banco) {
        String metodoDePago = "NO IDENTIFICADO";
        if (banco != null && !banco.trim().equals("")) 
            metodoDePago = "TRANSFERENCIA BANCARIA";
        return metodoDePago;
    }

    private  Element conceptos(Namespace namespace){
        //Se inicia el nodo conceptos
        Element conceptos = new Element("Conceptos",namespace);
        Element concepto = new Element("Concepto",namespace);
        concepto = cargar(concepto, "cantidad", "1");
        concepto = cargar(concepto, "unidad", "Servicio");
        concepto = cargar(concepto, "descripcion", n9000.getComprobante().getTotales().get(0).getLotedenomina()); //RAMON
        concepto = cargar(concepto, "valorUnitario", n9000.getComprobante().getTotales().get(0).getSubtotal()); //RAMON
        concepto = cargar(concepto, "importe", n9000.getComprobante().getTotales().get(0).getSubtotal()); //RAMON
        conceptos.addContent(concepto);
        return conceptos;
    }
}
