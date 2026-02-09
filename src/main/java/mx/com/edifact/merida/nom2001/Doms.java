package mx.com.edifact.merida.nom2001;

import Beans.Addenda;
import Beans.CfdiRelacionados;
import Beans.Comprobante;
import Beans.Conceptos;
import Beans.Deduccion;
import Beans.Emision;
import Beans.Empleado;
import Beans.ExpedidoEn;
import Beans.HoraExtra;
import Beans.HorasExtras;
import Beans.Incapacidad;
import Beans.Incapacidades;
import Beans.Informativo;
import Beans.Jubilacion;
import Beans.N9000;
import Beans.OtroPago;
import Beans.Percepcion;
import Beans.Percepciones;
import Beans.Separacion;
import Beans.Subcontratacion;
import Beans.Totales;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import mx.com.edifact.merida.addenda.QuieroCasa;
import mx.com.edifact.nom2001.dto.request.AccionesOTitulos;
import mx.com.edifact.nom2001.dto.request.CompensacionSaldosAFavor;
import mx.com.edifact.nom2001.dto.request.HorasExtra;
import mx.com.edifact.nom2001.dto.request.Titulos;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.log4j.Logger;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;
import org.xml.sax.InputSource;

/**
 *
 * @author Uxmal
 */
public class Doms {
    private Logger log = Logger.getLogger(Doms.class);
    private String cadena;
    private Document jdoc;
    private Emision emision ;
    private ExpedidoEn expedidoEn = null;
    private Empleado empleado ;
    private List<Totales> totales ;
    private List<Conceptos> conceptos;
    private Comprobante comp;
    private N9000 n9000;
    private String txt;
        
    public  void aDom(String txt){
        this.txt=txt;
        comp = new Comprobante();
        emision = new Emision();
        empleado = new Empleado();
        totales = new ArrayList<Totales>();
        conceptos = new ArrayList<Conceptos>();
        n9000 = new N9000();
        try {
            
            SAXBuilder saxb = new SAXBuilder();
            jdoc = saxb.build(new InputSource(new StringReader(txt)));
            
        } catch (Exception ex) {
            log.error("Error al leer el archivo layout ", ex);
            log.info("Información del xml con error = " + txt);
        }
        poblar();
    }

    public N9000 getN9000() {
        return n9000;
    }    
    
    public void poblar() {
        Element raiz = this.jdoc.getRootElement();
        Element Comprobante=raiz.getChild("Comprobante");
        Element Emision = Comprobante.getChild("Emision");
        Element elementCfdiRelacionados = Comprobante.getChild("CfdiRelacionados");
        Element Empleado = Comprobante.getChild("Empleado");
        
        List<Element> Totales = new ArrayList<Element>();
        List<Element> Conceptos = new ArrayList<Element>();
        
        //Element Totales = Comprobante.getChild("Totales");
        //Element Conceptos = Comprobante.getChild("Conceptos");
        
        Element LugarExpedicion = Comprobante.getChild("LugarExpedicion");
        Element addenda = raiz.getChild("Addenda");
        
        
        List<Element> childrenRoot = Comprobante.getChildren();
        for(Element child: childrenRoot){  
            String name = child.getName();
            if(name.equals("Totales")){
                Totales.add(child);
            }
 
            if(name.equals("Conceptos")) {
                Conceptos.add(child);
            }
        }  
        
        if(Totales.size() > Conceptos.size()){
           Totales.remove(Totales.size()-1);
        }else if(Totales.size() < Conceptos.size()){
           Conceptos.remove(Totales.size()-1);
        }

        emision12(Emision);
        Empleado12(Empleado);
        Totales12(Totales);
        Conceptos12(Conceptos);
        expedido(LugarExpedicion);
        
       
        //Elemento Addenda
        Addenda objAddenda = addenda(addenda);
        comp.setAddenda(objAddenda);
        // Elemento CfdiRelacionados
        cfdiRelacionados(elementCfdiRelacionados).forEach(comp.getListaCfdiRelacionados()::add);
        
        comp.setEmision(emision);
        comp.setExpedidoEn(expedidoEn);
        comp.setEmpleado(empleado);
        comp.setTotales(totales);
        comp.setConceptos(conceptos);
        String hashNom2001 = DigestUtils.sha256Hex(this.txt);
        comp.setHashNom2001(hashNom2001);
        // Generación de un hash unico para evitar duplicidad
        // Los datos que integraran el hash son:
        // RFC emisor, RFC receptor, fecha pago, fecha inicio, fecha final, tipo de nómina y total
        String stringUnico = emision.getRfcEmpresa() + "_" + empleado.getRfcEmpleado() + "_" + empleado.getFechaPago() 
                + "_" + empleado.getFechaInicialPago() + "_" + empleado.getFechaFinalPago()
                + "_" + totales.get(0).getTipoNomina() + "_" + totales.get(0).getTotal();
        String hashUnico = DigestUtils.sha256Hex(stringUnico);
        comp.setHashUnico(hashUnico);
        
        n9000.setComprobante(comp);
        
//        Output.save(this.txt,Parametros.getInstance().getWorkDir(), comp.getEmision().getIdNom2001() +"_" + hashNom2001 + ".xml");
    }
    
    public Boolean searchVersion11(Element Totales){
        Boolean valor;
       String Tipo = ov(Totales, "TipoNomina");
       if(Tipo.isEmpty()){
           valor = true;
       }else{
           valor = false;
       }
       return valor;
    }
    public void emision(Element Emision){
        emision.setFechaEmision(ov(Emision,"FechaEmision"));
        emision.setSerie(ov(Emision,"Serie"));
        emision.setFolio(ov(Emision,"Folio"));
        emision.setRfcEmpresa(ov(Emision,"RfcEmpresa"));
        emision.setRegPatronal(ov(Emision,"RegistroPatronal"));
        emision.setLeyenda(ov(Emision, "Leyenda"));
    }
    
    public void emision12(Element Emision) {
        String RfcEmpresa = ov(Emision,"RfcEmpresa");
        emision.setRfcEmpresa(RfcEmpresa);
        emision.setCURP(ov(Emision,"Curp"));
        emision.setRfcPatronOrigen(ov(Emision,"RfcPatronOrigen"));
        emision.setRegPatronal(ov(Emision,"RegistroPatronal"));
        emision.setFechaEmision(ov(Emision,"FechaEmision"));
        emision.setSerie(ov(Emision, "Serie"));
        emision.setFolio(ov(Emision, "Folio"));
        emision.setLeyenda(ov(Emision, "Leyenda"));
        emision.setIdNom2001(ov(Emision, "IdNom2001"));
        Element entidadSNCF = Emision.getChild("EntidadSNCF");
        if (entidadSNCF != null) {
            emision.setOrigenRecurso(ov(entidadSNCF, "OrigenRecurso"));
            emision.setMontoRecursoPropio(ov(entidadSNCF, "MontoRecursoPropio"));
        }
        Element titulos = Emision.getChild("Titulos");
        if (titulos != null) {
            Titulos aTitulos = new Titulos();
            emision.setTitulos(aTitulos);
            aTitulos.setPercepcionesAdicionales(!ov(titulos, "PercepcionesAdicionlaes").equals("No"));
            aTitulos.setOtrosPagos(!ov(titulos, "OtrosPagos").equals("No"));
            aTitulos.setDeduccionesInformativas(!ov(titulos, "DeduccionesInformativas").equals("No"));
        }
        emision.setDesglosarSubcontratacion(ov(Emision, "DesglosarSubcontratacion").equals("Si"));
        emision.setLeyendasFiscales(ov(Emision, "LeyendasFiscales").equals("Si"));
        emision.setLeyendasFiscalesTemporal(ov(Emision, "LeyendasFiscalesTemporal").equals("Si"));
        emision.setConfirmacion(ov(Emision,"Confirmacion"));
        String version = ov(Emision, "Version");
        if (version.isEmpty()) {
            emision.setVersion("4.0");
        } else {
            emision.setVersion(version);
        }
        // Refacturacion
        emision.setRefacturacion(ov(Emision, "Refacturacion").equals("Si"));
    }
    
    public void expedido(Element LugarExpedicion) {
        if (LugarExpedicion != null) {
            expedidoEn = new ExpedidoEn();
            expedidoEn.setCalle(ov(LugarExpedicion, "Calle"));
            expedidoEn.setNoexterior(ov(LugarExpedicion, "Numext"));
            expedidoEn.setNointerior(ov(LugarExpedicion, "NumInt"));
            expedidoEn.setColonia(ov(LugarExpedicion, "Colonia"));
            expedidoEn.setCodigopostal(ov(LugarExpedicion, "CodPos"));
            expedidoEn.setMunicipio(ov(LugarExpedicion, "Municipio"));
            expedidoEn.setEstado(ov(LugarExpedicion, "Estado"));
            expedidoEn.setPais(ov(LugarExpedicion, "Pais"));
        }
    }
    
    public void Empleado(Element Empleado){
        empleado.setNumEmpleado(ov(Empleado,"NumEmpleado"));
        empleado.setRfcEmpleado(ov(Empleado,"RfcEmpleado"));
        empleado.setNombreEmpleado(ov(Empleado,"NombreEmpleado"));
        empleado.setCalle(ov(Empleado,"Calle"));
        empleado.setNumeroExterior(ov(Empleado,"NumeroExterior"));
        empleado.setNumeroInterior(ov(Empleado,"NumeroInterior"));
        empleado.setLocalidad(ov(Empleado,"Localidad"));
        empleado.setColonia(ov(Empleado,"Colonia"));
        empleado.setMunicipio(ov(Empleado,"Municipio"));
        empleado.setEstado(ov(Empleado,"Estado"));
        empleado.setPais(ov(Empleado,"Pais"));
        empleado.setCodigoPostal(ov(Empleado,"CodigoPostal"));
        empleado.setEmail(ov(Empleado,"Email"));
        empleado.setCURP(ov(Empleado,"CURP"));
        empleado.setTipoRegimen(ov(Empleado,"TipoRegimen"));
        empleado.setNumSeguridadSocial(ov(Empleado,"NumSeguridadSocial"));
        empleado.setFechaPago(ov(Empleado,"FechaPago"));
        empleado.setFechaInicialPago(ov(Empleado,"FechaInicialPago"));
        empleado.setFechaFinalPago(ov(Empleado,"FechaFinalPago"));
        empleado.setNumDiasPagados(ov(Empleado,"NumDiasPagados"));
        empleado.setDepartamento(ov(Empleado,"Departamento"));
        empleado.setCLABE(ov(Empleado,"CLABE"));
        empleado.setBanco(ov(Empleado,"Banco"));
        empleado.setFechaInicioRelLaboral(ov(Empleado,"FechaInicioRelLaboral"));
        empleado.setAntiguedad(ov(Empleado,"Antiguedad"));
        empleado.setPuesto(ov(Empleado,"Puesto"));
        empleado.setTipoContrato(ov(Empleado,"TipoContrato"));
        empleado.setTipoJornada(ov(Empleado,"TipoJornada"));
        empleado.setPeriodicidadPago(ov(Empleado,"PeriodicidadPago"));
        empleado.setSalarioBaseCotApor(ov(Empleado,"SalarioBaseCotApor"));
        empleado.setRiesgoPuesto(ov(Empleado,"RiesgoPuesto"));
        empleado.setSalarioDiarioIntegrado(ov(Empleado,"SalarioDiarioIntegrado"));
        empleado.setSalarioDiario(ov(Empleado,"SalarioDiario"));
        empleado.setTipoSalario(ov(Empleado,"TipoSalario"));
    }
    
    public void Empleado12(Element Empleado){
        empleado.setNumEmpleado(ov(Empleado,"NumEmpleado"));
        empleado.setRfcEmpleado(ov(Empleado,"RfcEmpleado"));
        empleado.setNombreEmpleado(ov(Empleado,"NombreEmpleado"));
        empleado.setCalle(ov(Empleado,"Calle"));
        empleado.setNumeroExterior(ov(Empleado,"NumeroExterior"));
        empleado.setNumeroInterior(ov(Empleado,"NumeroInterior"));
        empleado.setLocalidad(ov(Empleado,"Localidad"));
        empleado.setColonia(ov(Empleado,"Colonia"));
        empleado.setMunicipio(ov(Empleado,"Municipio"));
        empleado.setEstado(ov(Empleado,"Estado"));
        empleado.setPais(ov(Empleado,"Pais"));
        empleado.setCodigoPostal(ov(Empleado,"CodigoPostal"));
        empleado.setEmail(ov(Empleado,"Email"));
        empleado.setCURP(ov(Empleado,"CURP"));
        empleado.setTipoRegimen(ov(Empleado,"TipoRegimen"));
        empleado.setNumSeguridadSocial(ov(Empleado,"NumSeguridadSocial"));
        empleado.setFechaPago(ov(Empleado,"FechaPago"));
        empleado.setFechaInicialPago(ov(Empleado,"FechaInicialPago"));
        empleado.setFechaFinalPago(ov(Empleado,"FechaFinalPago"));
        empleado.setNumDiasPagados(ov(Empleado,"NumDiasPagados"));
        empleado.setDepartamento(ov(Empleado,"Departamento"));
        empleado.setCLABE(ov(Empleado,"CLABE"));
        empleado.setBanco(ov(Empleado,"Banco"));
        empleado.setFechaInicioRelLaboral(ov(Empleado,"FechaInicioRelLaboral"));
        empleado.setAntiguedad(ov(Empleado,"Antiguedad"));
        empleado.setPuesto(ov(Empleado,"Puesto"));
        empleado.setRiesgoPuesto(ov(Empleado,"RiesgoPuesto"));
        empleado.setTipoJornada(ov(Empleado,"TipoJornada"));
        empleado.setPeriodicidadPago(ov(Empleado,"PeriodicidadPago"));
        empleado.setSalarioBaseCotApor(ov(Empleado,"SalarioBaseCotApor"));
        empleado.setSalarioDiarioIntegrado(ov(Empleado,"SalarioDiarioIntegrado"));
        empleado.setSalarioDiario(ov(Empleado,"SalarioDiario"));
        empleado.setTipoSalario(ov(Empleado,"TipoSalario"));
        empleado.setTipoContrato(ov(Empleado,"TipoContrato"));
        empleado.setFechaOpcional(ov(Empleado,"FechaOpcional"));
        //agregamos estos Set para la version 1.2
        empleado.setSindicalizado(ov(Empleado,"Sindicalizado"));
        empleado.setClaveEntFed(ov(Empleado,"ClaveEntFed"));
        //Obtenemos El nodo Subcontrataciones
        Element subContrataciones = Empleado.getChild("SubContrataciones");
        //obtenemos el nodo SubContratacion
        if(subContrataciones != null){
            List<Element> childrenSubcontrataciones = subContrataciones.getChildren();
            List<Subcontratacion> subcontrataciones = new ArrayList();
            empleado.setSubcontratacion(subcontrataciones);
            for (Element child : childrenSubcontrataciones) {
                Subcontratacion subcontratacion = new Subcontratacion();
                subcontratacion.setRfcLabora(ov(child, "RfcLabora"));
                subcontratacion.setPorcentajeTiempo(ov(child, "PorcentajeTiempo"));
                subcontrataciones.add(subcontratacion);
            }
        }
        // obtenemos los datos opcionales para impresión en PDF
        empleado.setFechaInicioRelLaboralPDF(cargaOpcional(Empleado, "FechaInicioRelLaboralPDF"));
        empleado.setAntiguedadPDF(cargaOpcional(Empleado, "AntiguedadPDF"));
    }
    
    /*public void Totales(Element Totales){
        totales.setLotedenomina(ov(Totales,"Lotedenomina"));
        totales.setSubtotal(ov(Totales,"Subtotal"));
        totales.setDescuento(ov(Totales,"Descuento"));
        totales.setMotivoDescuento(ov(Totales,"MotivoDescuento"));
        totales.setTotal(ov(Totales,"Total"));
        totales.setPTotalGravado(ov(Totales,"PTotalGravado"));
        totales.setPTotalExento(ov(Totales,"PTotalExento"));
        totales.setDTotalGravado(ov(Totales,"DTotalGravado"));
        totales.setDTotalExento(ov(Totales,"DTotalExento"));
	totales.setDiasIncapacidad(ov(Totales,"DiasIncapacidad"));
        totales.setDiasHorasExtra(ov(Totales,"DiasHorasExtra"));
	totales.setIsr(ov(Totales,"Isr"));
        totales.setMetodoDePago(ov(Totales, "MetodoDePago"));
        totales.setTotalOtrasDeducciones(ov(Totales, "TotalOtrasDeducciones"));
    }*/
    
    public void Totales12(List<Element> Totales){
        for (int i = 0; i < Totales.size(); i++) {
            Totales totales = new Totales();
            totales.setTipoNomina(ov(Totales.get(i),"TipoNomina"));
            totales.setLotedenomina(ov(Totales.get(i),"Lotedenomina"));
            totales.setMetodoDePago(ov(Totales.get(i), "MetodoDePago"));
            totales.setSubtotal(ov(Totales.get(i),"Subtotal"));
            totales.setDescuento(ov(Totales.get(i),"Descuento"));
            totales.setMotivoDescuento(ov(Totales.get(i),"MotivoDescuento"));
            totales.setTotal(ov(Totales.get(i),"Total"));
            totales.setIsr(ov(Totales.get(i),"Isr"));
            totales.setTotalPercepcion(ov(Totales.get(i),"TotalPercepcion"));
            totales.setTotalDeduccion(ov(Totales.get(i),"TotalDeduccion"));
            totales.setDTotalImpuestosRetenidos(ov(Totales.get(i), "DTotalImpuestosRetenidos"));
            totales.setTotalOtrosPagos(ov(Totales.get(i),"TotalOtrosPagos"));
            totales.setPTotalGravado(ov(Totales.get(i),"PTotalGravado"));
            totales.setPTotalExento(ov(Totales.get(i),"PTotalExento"));
            totales.setPTotalSueldos(ov(Totales.get(i), "PTotalSueldos"));
            totales.setPTotalSepInd(ov(Totales.get(i), "PTotalSeparacionIndemnizacion"));
            totales.setPTotalJubPenRet(ov(Totales.get(i), "PTotalJubilacionPensionRetiro"));
            totales.setDTotalGravado(ov(Totales.get(i),"DTotalGravado"));
            totales.setDTotalExento(ov(Totales.get(i),"DTotalExento"));
            totales.setDiasIncapacidad(ov(Totales.get(i),"DiasIncapacidad"));
            totales.setDiasHorasExtra(ov(Totales.get(i),"DiasHorasExtra"));
            totales.setTotalOtrasDeducciones(ov(Totales.get(i), "TotalOtrasDeducciones"));
             this.totales.add(totales);
        }
    }
    
    /*public void Conceptos(Element Conceptos){
        conceptos.setPercepciones(percepciones(Conceptos));
        conceptos.setDeducciones(deducciones(Conceptos));
        conceptos.setIncapacidades(incapacidades(Conceptos));
        conceptos.setHorasExptras(horasExtras(Conceptos));  
    }*/
    
    public void Conceptos12(List<Element> Conceptos){
        for (int i = 0; i < Conceptos.size(); i++) {
            Conceptos conceptos = new Conceptos();
            conceptos.setPercepciones(percepciones(Conceptos.get(i)));
            deducciones(Conceptos.get(i)).forEach(conceptos.getListaDeducciones()::add);
            incapacidades12(Conceptos.get(i)).forEach(conceptos.getListaIncapacidades()::add);
            otrosPagos(Conceptos.get(i)).forEach(conceptos.getListaOtrosPagos()::add);
            informativos(Conceptos.get(i)).forEach(conceptos.getListaInformativos()::add);
            
            this.conceptos.add(conceptos);
        }
    }
    
    private Percepciones percepciones(Element Percepciones){
        ArrayList Apercepciones = new ArrayList();
        Jubilacion jubilacion = null;
        Separacion separacion = null;
        List percepciones = Percepciones.getChildren("Percepciones");
        for ( int i = 0; i < percepciones.size(); i++ )
        {
            Element tabla = (Element) percepciones.get(i);
            List lista_campos = tabla.getChildren();
            for ( int j = 0; j < lista_campos.size(); j++ )
            {
                Element campo = (Element)lista_campos.get( j );
                String tipo = campo.getName();
                if(tipo.equals("JubilacionPensionRetiro") ){
                    jubilacion = new Jubilacion();
                    jubilacion.setIngresoAcumulable(ov(campo, "IngresoAcumulable"));
                    jubilacion.setIngresoNoAcumulable(ov(campo, "IngresoNoAcumulable"));
                    jubilacion.setTotalUnaExhibicion(ov(campo, "TotalUnaExhibicion"));
                    jubilacion.setTotalParcialidad(ov(campo, "TotalParcialidad"));
                    jubilacion.setMontoDiario(ov(campo, "MontoDiario"));
                }else if(tipo.equals("SeparacionIndemnizacion")){
                        separacion = new Separacion();
                        separacion.setTotalPagado(ov(campo, "TotalPagado"));
                        separacion.setNumAnosServicio(ov(campo, "NumAñosServicio"));
                        separacion.setUltimoSueldoMensOrd(ov(campo, "UltimoSueldoMensOrd"));
                        separacion.setIngresoAcumulable(ov(campo, "IngresoAcumulable"));
                        separacion.setIngresoNoAcumulable(ov(campo, "IngresoNoAcumulable"));
            } else {
                    Percepcion percepcion = new Percepcion();
                    percepcion.setPorden(ov(campo,"Porden"));
                    percepcion.setPTipoPercepcion(ov(campo,"PTipoPercepcion"));
                    percepcion.setPClave(ov(campo,"PClave"));
                    percepcion.setPConcepto(ov(campo,"PConcepto"));
                    percepcion.setPImporteGravado(ov(campo,"PImporteGravado"));
                    percepcion.setPImporteExento(ov(campo,"PImporteExento"));
                    percepcion.setPUnidad(ov(campo,"PUnidad"));
                    //variables agregadas para 1.2
                    Element AccionesOTitulo = campo.getChild("AccionesOTitulos");
                    if(AccionesOTitulo != null){
                        AccionesOTitulos aAccionesOTitulos = new AccionesOTitulos();
                        percepcion.setAccionesOTitulos(aAccionesOTitulos);
                        
                        aAccionesOTitulos.setValorMercado(ov(AccionesOTitulo, "ValorMercado"));
                        aAccionesOTitulos.setPrecioAlOtorgarse(ov(AccionesOTitulo, "PrecioAlOtorgarse"));
                    }
                    Element HorasExtrasN = campo.getChild("HorasExtras");
                    if(HorasExtrasN != null){
                        Element HorasExtraN = HorasExtrasN.getChild("HorasExtra");
                        if(HorasExtraN != null) {
                            HorasExtra aHorasExtra = new HorasExtra();
                            percepcion.getListaHorasExtras().add(aHorasExtra);
                            
                            aHorasExtra.setOrden(ov(HorasExtraN, "Horden"));
                            aHorasExtra.setDias(ov(HorasExtraN, "Dias"));
                            aHorasExtra.setTipoHoras(ov(HorasExtraN, "TipoHoras"));
                            aHorasExtra.setHorasExtra(ov(HorasExtraN, "HorasExtra"));
                            aHorasExtra.setImportePagado(ov(HorasExtraN, "ImportePagado"));
                        }
                    }
                    Apercepciones.add(percepcion);
                }
                
                
            }
        }
        
        Percepciones pPercepciones = new Percepciones();
        pPercepciones.setPercepcion(Apercepciones);
        if(jubilacion != null)
            pPercepciones.setJubilacion(jubilacion);
        if(separacion != null)
            pPercepciones.setSeparacion(separacion);
        
        return pPercepciones;
    }
    
    private List<Deduccion> deducciones(Element Deducciones){
        List<Deduccion> listaDeducciones = new ArrayList<>();
        List deducciones = Deducciones.getChildren("Deducciones");
        for ( int i = 0; i < deducciones.size(); i++ )
        {     
            Element tabla = (Element) deducciones.get(i);
            List lista_campos = tabla.getChildren();
            for ( int j = 0; j < lista_campos.size(); j++ )
            {
                Element campo = (Element)lista_campos.get( j );
                Deduccion deduccion = new Deduccion();
                deduccion.setDorden(ov(campo,"Dorden"));
                deduccion.setDTipoDeduccion(ov(campo,"DTipoDeduccion"));
                deduccion.setDClave(ov(campo,"DClave"));
                deduccion.setDConcepto(ov(campo,"DConcepto"));
                deduccion.setDImporteGravado(ov(campo,"DImporteGravado"));
                deduccion.setDImporteExento(ov(campo,"DImporteExento"));
                deduccion.setDUnidad(ov(campo,"DUnidad"));
                deduccion.setDImporte(ov(campo, "DImporte"));
                
                listaDeducciones.add(deduccion);
            }
         }
        
        return listaDeducciones;
    }
    
    private List<OtroPago> otrosPagos(Element OtrosPagos){
        List<OtroPago> aListaOtrosPagos = new ArrayList<>();
        List otroPago = OtrosPagos.getChildren("OtrosPagos");
        for ( int i = 0; i < otroPago.size(); i++ ) { 
            Element tabla = (Element) otroPago.get(i);
            List lista_campos = tabla.getChildren();
            for ( int j = 0; j < lista_campos.size(); j++ )
            {
                Element campo = (Element)lista_campos.get( j );
                OtroPago otro = new OtroPago();
                otro.setTipoOtroPago(ov(campo,"TipoOtroPago"));
                otro.setClave(ov(campo,"Clave"));
                otro.setConcepto(ov(campo,"Concepto"));
                otro.setImporte(ov(campo,"Importe"));
                Element SubsidioAlEmpleo = campo.getChild("SubsidioAlEmpleo");
                if(SubsidioAlEmpleo != null){
                    String sSubsidioCausado = ov(SubsidioAlEmpleo,"SubsidioCausado"); 
                    if (!sSubsidioCausado.isEmpty()) otro.getSubsidioCausado().add(sSubsidioCausado);
                }
                Element Compensacion = campo.getChild("CompensacionSaldosAFavor");
                if(Compensacion != null) {
                    CompensacionSaldosAFavor aCompensacionSaldoAFavor = new CompensacionSaldosAFavor();
                    otro.setCompensancionSaldoAFavor(aCompensacionSaldoAFavor);
                    
                    aCompensacionSaldoAFavor.setSaldoAFavor(ov(Compensacion,"SaldoAFavor"));
                    aCompensacionSaldoAFavor.setAnio(ov(Compensacion,"Año"));
                    aCompensacionSaldoAFavor.setRemanenteSalFav(ov(Compensacion, "RemanenteSalFav"));
                }
                aListaOtrosPagos.add(otro);
            }
            
        }
        return aListaOtrosPagos;
    }
    
    private List<Informativo> informativos(Element informativosElement) {
        List<Informativo> listaInformativos = new ArrayList<>();
        List informativosList = informativosElement.getChildren("Informativos");
        for ( int i = 0; i < informativosList.size(); i++ ) { 
            Element tabla = (Element) informativosList.get(i);
            List lista_campos = tabla.getChildren();
            for ( int j = 0; j < lista_campos.size(); j++ ) {
                Element campo = (Element)lista_campos.get( j );
                Informativo informativo = new Informativo();
                informativo.setConcepto(ov(campo, "Concepto"));
                informativo.setImporte(ov(campo, "Importe"));
                listaInformativos.add(informativo);
            }
        }
        return listaInformativos;
    }
    
    private Incapacidades incapacidades(Element Incapacidades){
        ArrayList AIncapacidades = new ArrayList();
        List Incapacidad = Incapacidades.getChildren("Incapacidades");
         for ( int i = 0; i < Incapacidad.size(); i++ ){
             
             Element tabla = (Element) Incapacidad.get(i);
             List lista_campos = tabla.getChildren();
              for ( int j = 0; j < lista_campos.size(); j++ )
            {
                Element campo = (Element)lista_campos.get( j );
                Incapacidad cIncapacidad = new Incapacidad();
                cIncapacidad.setIorden(ov(campo,"Iorden"));
                cIncapacidad.setITipoIncapacidad(ov(campo,"ITipoIncapacidad"));
                cIncapacidad.setIDescuento(ov(campo,"IDescuento"));
                cIncapacidad.setIDiasIncapacidad(ov(campo,"IDias"));
                			
                AIncapacidades.add(cIncapacidad);
            }
         }
         Incapacidades dAIncapacidades = new Incapacidades();
         dAIncapacidades.setIncapacidades(AIncapacidades);
        return dAIncapacidades;
    }
    
    private List<Incapacidad> incapacidades12(Element Incapacidades){
        List<Incapacidad> aListaIncapacidades = new ArrayList();
        List Incapacidad = Incapacidades.getChildren("Incapacidades");
        for (int i = 0; i < Incapacidad.size(); i++) {

            Element tabla = (Element) Incapacidad.get(i);
            List lista_campos = tabla.getChildren();
            for (int j = 0; j < lista_campos.size(); j++) {
                Element campo = (Element) lista_campos.get(j);
                String diadIncapacidad = ov(campo, "IDias");
                String tipoIncapacidad = ov(campo, "ITipoIncapacidad");
                String descuento = ov(campo, "IDescuento");
                if (!diadIncapacidad.isEmpty() && !tipoIncapacidad.isEmpty() && !descuento.isEmpty()) {
                    Incapacidad cIncapacidad = new Incapacidad();
                    cIncapacidad.setDiasIncapacidad(diadIncapacidad);
                    cIncapacidad.setTipoIncapacidad(tipoIncapacidad);
                    cIncapacidad.setIDescuento(descuento);

                    aListaIncapacidades.add(cIncapacidad);
                } else {
                    diadIncapacidad = ov(campo, "DiasIncapacidad");
                    tipoIncapacidad = ov(campo, "TipoIncapacidad");
                    descuento = ov(campo, "Descuento");
                    if (!diadIncapacidad.isEmpty() && !tipoIncapacidad.isEmpty() && !descuento.isEmpty()) {
                        Incapacidad cIncapacidad = new Incapacidad();
                        cIncapacidad.setDiasIncapacidad(diadIncapacidad);
                        cIncapacidad.setTipoIncapacidad(tipoIncapacidad);
                        cIncapacidad.setIDescuento(descuento);

                        aListaIncapacidades.add(cIncapacidad);
                    }
                }
            }
        }
        return aListaIncapacidades;
    }
    
    private HorasExtras horasExtras(Element HorasExtras){
        ArrayList AHorasExtras = new ArrayList();
        List HorasExtra = HorasExtras.getChildren("HorasExtras");
         for ( int i = 0; i < HorasExtra.size(); i++ ) {
             Element tabla = (Element) HorasExtra.get(i);
             List lista_campos = tabla.getChildren();
              for ( int j = 0; j < lista_campos.size(); j++ )
            {
                Element campo = (Element)lista_campos.get( j );
                HoraExtra cHorasExtras = new HoraExtra();
                cHorasExtras.setHorden(ov(campo,"Horden"));
                cHorasExtras.setHDias(ov(campo,"HDias"));
                cHorasExtras.setHTipoHoras(ov(campo,"HTipoHoras"));
                cHorasExtras.setHHorasExtra(ov(campo,"HHorasExtra"));
                cHorasExtras.setHImportePagado(ov(campo,"HImportePagado"));
                			
                AHorasExtras.add(cHorasExtras);
            }
         }
         HorasExtras dHorasExtras = new HorasExtras();
         dHorasExtras.setHoraExtra(AHorasExtras);
        return dHorasExtras;
    }
    
    private Addenda addenda(Element addenda) {
        Addenda objAddenda = new Addenda();
        if (addenda != null) {
            String claveEmpleado = ov(addenda, "ClaveEmpleado");
            String centroCosto = ov(addenda, "CentroCosto");
            if (!claveEmpleado.isEmpty() && !centroCosto.isEmpty()) {
                QuieroCasa addendaQuieroCasa = new QuieroCasa();
                addendaQuieroCasa.setClaveEmpleado(claveEmpleado);
                addendaQuieroCasa.setCentroCosto(centroCosto);
                
                objAddenda.getAddendas().add(addendaQuieroCasa);
                return objAddenda;
            }
        }
        return objAddenda;
    }
    
    private List<String> cfdiRelacionados(Element CfdiRelacionados) {
        List<String> listaCfdiRelacionados = new ArrayList<>();
        if (CfdiRelacionados != null) {
            List<Element> uuids = CfdiRelacionados.getChildren("UUID");
            for (Element uuid : uuids) {
                String value = uuid.getValue();
                if (value != null && !value.isEmpty()) {
                    listaCfdiRelacionados.add(value);
                }
            }
        }
        return listaCfdiRelacionados;
    }
    
    private String ov(Element elemento, String nodo) {
        String valor = "";
        Element temp_element = elemento.getChild(nodo);
        if (temp_element != null)
            valor = temp_element.getValue() == null ? "" : codificacionUTF8(temp_element.getValue());
        return valor;
    }
    
    private String codificacionUTF8(String xmlString) {
        byte ptext[] = xmlString.getBytes(StandardCharsets.UTF_8);
        return new String(ptext);
    }
    
    public boolean cargaOpcional(Element elemento, String nodo) {
        boolean opcional = true;
        Element temp_element = elemento.getChild(nodo);
        if (temp_element != null)
            opcional = temp_element.getValue() == null || !temp_element.getValue().toUpperCase().equals("N");
        return opcional;
    }
    
}
