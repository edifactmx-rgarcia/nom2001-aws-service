/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package mx.com.edifact.merida.utilerias;

import Beans.Conceptos;
import Beans.Deduccion;
import Beans.Emision;
import Beans.Empleado;
import Beans.ExpedidoEn;
import Beans.Incapacidad;
import Beans.Jubilacion;
import Beans.N9000;
import Beans.OtroPago;
import Beans.Percepcion;
import Beans.Separacion;
import Beans.Subcontratacion;
import Beans.Totales;
import jakarta.xml.bind.JAXBException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.parsers.ParserConfigurationException;
import mx.com.edifact.nom2001.dto.request.AccionesOTitulos;
import mx.com.edifact.nom2001.dto.request.CompensacionSaldosAFavor;
import mx.com.edifact.nom2001.dto.request.HorasExtra;
import mx.com.edifact.xml.Serializer;
import mx.gob.sat.nomina12.Nomina;
import mx.gob.sat.nomina12.ObjectFactory;
import mx.gob.sat.sitio_internet.cfd.catalogos.CEstado;
import mx.gob.sat.sitio_internet.cfd.catalogos.nomina.COrigenRecurso;
import mx.gob.sat.sitio_internet.cfd.catalogos.nomina.CTipoNomina;
import org.w3c.dom.Document;

/**
 *
 * @author LuisSulu
 */
public class Nomina12 {
    private N9000 n9000;
    
    public Nomina12 (N9000 n9000){
        this.n9000 = n9000;
    }
    
    public List<org.w3c.dom.Document> generar() throws Exception {
        Emision  oEmision = n9000.getComprobante().getEmision();
        Empleado oEmpleado = n9000.getComprobante().getEmpleado();
        
        List<Conceptos> oConceptos = n9000.getComprobante().getConceptos();
        List<Totales> oTotales = n9000.getComprobante().getTotales();
        List<org.w3c.dom.Document> complementosN12 = new ArrayList<org.w3c.dom.Document>();
        
        ExpedidoEn oExpedidoEn = n9000.getComprobante().getExpedidoEn();
        
        for (int R = 0; R < oTotales.size(); R++) {
            
            ObjectFactory factory = new ObjectFactory();
            Nomina nomina = factory.createNomina();
            nomina.setVersion("1.2");
            CTipoNomina tipoN;
            if(oTotales.get(R).getTipoNomina().equals("E")){
                tipoN = CTipoNomina.E;
            }else{
                tipoN = CTipoNomina.O;
            }
            
            if(R==1){
                tipoN = CTipoNomina.E;
            }
            nomina.setTipoNomina(tipoN);
            nomina.setFechaPago(Format.dateXmlGregorianCalendar(oEmpleado.getFechaPago(), "yyyy-MM-dd"));
            nomina.setFechaInicialPago(Format.dateXmlGregorianCalendar(oEmpleado.getFechaInicialPago(), "yyyy-MM-dd"));
            nomina.setFechaFinalPago(Format.dateXmlGregorianCalendar(oEmpleado.getFechaFinalPago(), "yyyy-MM-dd"));
            nomina.setNumDiasPagados(getDecimal(oEmpleado.getNumDiasPagados()));
            nomina.setTotalPercepciones(getDecimalDiffCero(oTotales.get(R).getTotalPercepcion()));
            nomina.setTotalDeducciones(getDecimalDiffCero(oTotales.get(R).getTotalDeduccion()));
            nomina.setTotalOtrosPagos(getDecimal(oTotales.get(R).getTotalOtrosPagos()));

            //Creamos el Nodo Emisor
            Nomina.Emisor Emisor = factory.createNominaEmisor();
            nomina.setEmisor(Emisor);
            Emisor.setCurp(getValue(oEmision.getCURP()));
            if(R==1){
                Emisor.setRegistroPatronal(null);
            }else
            {
                Emisor.setRegistroPatronal(getValue(oEmision.getRegPatronal()));
            }
            Emisor.setRfcPatronOrigen(getValue(oEmision.getRfcPatronOrigen()));

            if(oEmision.getOrigenRecurso() != null && !oEmision.getOrigenRecurso().isEmpty()){
                //creamos el nodo Emisor->EntidadSNCF
                Nomina.Emisor.EntidadSNCF EntidadSNCF = factory.createNominaEmisorEntidadSNCF();
                EntidadSNCF.setOrigenRecurso(COrigenRecurso.valueOf(getValue(oEmision.getOrigenRecurso())));
                EntidadSNCF.setMontoRecursoPropio(getDecimal(oEmision.getMontoRecursoPropio()));
                Emisor.setEntidadSNCF(EntidadSNCF);
            }

            //Creamos el Nodo Receptor
            Nomina.Receptor receptor = factory.createNominaReceptor();
            nomina.setReceptor(receptor);
            receptor.setCurp(getValue(oEmpleado.getCURP()));
            receptor.setNumSeguridadSocial(getValue(oEmpleado.getNumSeguridadSocial()));
            receptor.setFechaInicioRelLaboral((Format.dateXmlGregorianCalendar(oEmpleado.getFechaInicioRelLaboral(), "yyyy-MM-dd")));
            receptor.setAntigüedad(getValue(oEmpleado.getAntiguedad()));
            String tipoContrato = getValue(oEmpleado.getTipoContrato());
            if (tipoContrato != null) {
                if(R==1){
                    tipoContrato="99";
                }else if (tipoContrato.contains(",")) {
                    tipoContrato = tipoContrato.split(",")[0];
                }
                receptor.setTipoContrato(tipoContrato);
            }
            receptor.setSindicalizado(getValue(oEmpleado.getSindicalizado()));
            String tipoJornada = getValue(oEmpleado.getTipoJornada());
            if (tipoJornada != null) {
                if (tipoJornada.contains(",")) {
                    tipoJornada = tipoJornada.split(",")[0];
                }
                receptor.setTipoJornada(tipoJornada);
            }
            
            if(R==1){
                receptor.setTipoRegimen(getValue("13"));
            }else
            {
                receptor.setTipoRegimen(getValue(oEmpleado.getTipoRegimen()));
            }
            
            receptor.setNumEmpleado(getValue(oEmpleado.getNumEmpleado()));
            receptor.setDepartamento(getValue(oEmpleado.getDepartamento()));
            receptor.setPuesto(getValue(oEmpleado.getPuesto()));
            receptor.setRiesgoPuesto(getValue(oEmpleado.getRiesgoPuesto()));
            if(R==1){
                receptor.setPeriodicidadPago("99");
            }else{
                receptor.setPeriodicidadPago(getValue(oEmpleado.getPeriodicidadPago()));
            }
            receptor.setBanco(getValue(oEmpleado.getBanco()));
            receptor.setCuentaBancaria(getValue(oEmpleado.getCLABE()));
            receptor.setSalarioBaseCotApor(getDecimal(oEmpleado.getSalarioBaseCotApor()));
            // Salario Diario Integrado
            String salarioDiarioIntegrado = getValue(oEmpleado.getSalarioDiarioIntegrado());
            if (salarioDiarioIntegrado == null) {
                receptor.setSalarioDiarioIntegrado(null);
            } else {
                if (salarioDiarioIntegrado.startsWith("*")) {
                    salarioDiarioIntegrado = salarioDiarioIntegrado.replaceAll("\\*", "");
                }
                receptor.setSalarioDiarioIntegrado(getDecimal(salarioDiarioIntegrado));
            }
            try {
                receptor.setClaveEntFed(CEstado.fromValue(getValue(oEmpleado.getClaveEntFed())));
            } catch(IllegalArgumentException ex) {
                throw new IllegalArgumentException("NOM186");
            }

            List<Subcontratacion> subcontrataciones = oEmpleado.getSubcontratacion();
            if (subcontrataciones != null) {
                List<Nomina.Receptor.SubContratacion> subContratacion = receptor.getSubContratacion();
                for (Subcontratacion subcontratacion : subcontrataciones) {
                    Nomina.Receptor.SubContratacion receptorSubContratacion = factory.createNominaReceptorSubContratacion();
                    receptorSubContratacion.setRfcLabora(getValue(subcontratacion.getRfcLabora()));
                    receptorSubContratacion.setPorcentajeTiempo(getDecimal(subcontratacion.getPorcentajeTiempo()));
                    subContratacion.add(receptorSubContratacion);
                }
            }

            List<Percepcion> arrPercepciones = n9000.getComprobante().getConceptos().get(R).getPercepciones().getPercepcion();
            int totPercepciones = arrPercepciones.size();
            if (totPercepciones > 0) {
                //Creamos el nodo Percepciones
                Nomina.Percepciones Percepciones = factory.createNominaPercepciones();
                nomina.setPercepciones(Percepciones);
                Percepciones.setTotalSueldos(getDecimal(oTotales.get(R).getPTotalSueldos()));
                Percepciones.setTotalSeparacionIndemnizacion(getDecimalDiffCero(oTotales.get(R).getPTotalSepInd()));
                Percepciones.setTotalJubilacionPensionRetiro(getDecimalDiffCero(oTotales.get(R).getPTotalJubPenRet()));
                Percepciones.setTotalGravado(getDecimal(oTotales.get(R).getPTotalGravado()));
                Percepciones.setTotalExento(getDecimal(oTotales.get(R).getPTotalExento()));
                for (int i = 0; i < totPercepciones; i++) {
                    //Creamos el nodo Percepciones-percepcion
                    Percepcion objPercepcion = (Percepcion) arrPercepciones.get(i);
                    Nomina.Percepciones.Percepcion percepcion = factory.createNominaPercepcionesPercepcion();
                    percepcion.setTipoPercepcion(getValue(objPercepcion.getPTipoPercepcion()));
                    percepcion.setClave(getValue(objPercepcion.getPClave().replace("*", "")));
                    percepcion.setConcepto(getValue(objPercepcion.getPConcepto()));
                    percepcion.setImporteGravado(getDecimal(objPercepcion.getPImporteGravado()));
                    percepcion.setImporteExento(getDecimal(objPercepcion.getPImporteExento()));
                    AccionesOTitulos aAccionesOTitulos = objPercepcion.getAccionesOTitulos();
                    if(aAccionesOTitulos != null){
                        //Creamos el nodo Percepciones-percepcion->PercepcionesOTitulos
                        Nomina.Percepciones.Percepcion.AccionesOTitulos percepcionAccionesOTitulos = factory.createNominaPercepcionesPercepcionAccionesOTitulos();
                        percepcionAccionesOTitulos.setValorMercado(getDecimal(aAccionesOTitulos.getValorMercado()));
                        percepcionAccionesOTitulos.setPrecioAlOtorgarse(getDecimal(aAccionesOTitulos.getPrecioAlOtorgarse()));
                        percepcion.setAccionesOTitulos(percepcionAccionesOTitulos);
                    }

                    List<HorasExtra> aListaHorasExtras = objPercepcion.getListaHorasExtras();
                    aListaHorasExtras.forEach(aHorasExtra -> {
                        if(aHorasExtra.getDias() != null && !aHorasExtra.getDias().isEmpty()){
                             //Esta debe ser un Array
                            //Creamos el nodo Percepciones-percepcion->HorasExtra
                            Nomina.Percepciones.Percepcion.HorasExtra horasExtra = factory.createNominaPercepcionesPercepcionHorasExtra();

                            horasExtra.setDias(Integer.parseInt(aHorasExtra.getDias()));
                            horasExtra.setTipoHoras(getValue(aHorasExtra.getTipoHoras()));
                            try {
                                horasExtra.setHorasExtra(Integer.valueOf(aHorasExtra.getHorasExtra()));
                            } catch (Exception ex) {
                                throw new RuntimeException("Se deben considerar el número de horas extras completas");
                            }
                            horasExtra.setImportePagado(getDecimal(aHorasExtra.getImportePagado()));
                            percepcion.getHorasExtra().add(horasExtra);
                        }
                    });
                    
                    Percepciones.getPercepcion().add(percepcion);
                }
                if(n9000.getComprobante().getConceptos().get(R).getPercepciones().getJubilacion() != null && !n9000.getComprobante().getConceptos().get(R).getPercepciones().getJubilacion().getIngresoAcumulable().isEmpty()){
                    //Creamos el nodo Percepciones->Jubilacion
                    Jubilacion jubilacion = n9000.getComprobante().getConceptos().get(R).getPercepciones().getJubilacion();
                    Nomina.Percepciones.JubilacionPensionRetiro jubilacionPensionRetiro = factory.createNominaPercepcionesJubilacionPensionRetiro();
                    jubilacionPensionRetiro.setTotalUnaExhibicion(getDecimalDiffCero(jubilacion.getTotalUnaExhibicion()));
                    jubilacionPensionRetiro.setTotalParcialidad(getDecimalDiffCero(jubilacion.getTotalParcialidad()));
                    jubilacionPensionRetiro.setMontoDiario(getDecimalDiffCero(jubilacion.getMontoDiario()));
                    jubilacionPensionRetiro.setIngresoAcumulable(getDecimal(jubilacion.getIngresoAcumulable()));
                    jubilacionPensionRetiro.setIngresoNoAcumulable(getDecimal(jubilacion.getIngresoNoAcumulable()));
                    Percepciones.setJubilacionPensionRetiro(jubilacionPensionRetiro);
                }

                if(n9000.getComprobante().getConceptos().get(R).getPercepciones().getSeparacion() != null && !n9000.getComprobante().getConceptos().get(R).getPercepciones().getSeparacion().getTotalPagado().isEmpty()){
                    //Creamos el nodo Percepciones->Separacion
                    Separacion separacion = n9000.getComprobante().getConceptos().get(R).getPercepciones().getSeparacion();
                    Nomina.Percepciones.SeparacionIndemnizacion separacionIndemnizacion = factory.createNominaPercepcionesSeparacionIndemnizacion();
                    separacionIndemnizacion.setTotalPagado(getDecimal(separacion.getTotalPagado()));
                    separacionIndemnizacion.setNumAñosServicio(Integer.parseInt(separacion.getNumAnosServicio()));
                    separacionIndemnizacion.setUltimoSueldoMensOrd(getDecimal(separacion.getUltimoSueldoMensOrd()));
                    separacionIndemnizacion.setIngresoAcumulable(getDecimal(separacion.getIngresoAcumulable()));
                    separacionIndemnizacion.setIngresoNoAcumulable(getDecimal(separacion.getIngresoNoAcumulable()));
                    Percepciones.setSeparacionIndemnizacion(separacionIndemnizacion);
                }

            }

            List<Deduccion> listaDeducciones = n9000.getComprobante().getConceptos().get(R).getListaDeducciones();
            int totDeducciones = listaDeducciones.size();
            if (totDeducciones > 0) {
                //Creamos el nodo Deduciones
                Nomina.Deducciones deducciones = factory.createNominaDeducciones();
                nomina.setDeducciones(deducciones);
                deducciones.setTotalOtrasDeducciones(getDecimal(oTotales.get(R).getTotalOtrasDeducciones()));
                deducciones.setTotalImpuestosRetenidos(getDecimalDiffCero(oTotales.get(R).getDTotalImpuestosRetenidos()));
                listaDeducciones.forEach(objDeduccion -> {
                    //Creamos el nodo deduccion
                    Nomina.Deducciones.Deduccion deduccion = factory.createNominaDeduccionesDeduccion();
                    deduccion.setTipoDeduccion(getValue(getValue(objDeduccion.getDTipoDeduccion())));
                    deduccion.setClave(getValue(objDeduccion.getDClave().replace("*", "")));
                    deduccion.setConcepto(getValue(objDeduccion.getDConcepto()));
                    deduccion.setImporte(getDecimal(objDeduccion.getDImporte()));
                    deducciones.getDeduccion().add(deduccion);
                });
            }

            List<OtroPago> arrOtrosPagos = n9000.getComprobante().getConceptos().get(R).getListaOtrosPagos();
            int totOtrosPagos = arrOtrosPagos.size();
            if(totOtrosPagos > 0) {
                //Creamos OtrosPagos
                Nomina.OtrosPagos OtrosPagos = factory.createNominaOtrosPagos();
                nomina.setOtrosPagos(OtrosPagos);
                for (int i = 0; i < totOtrosPagos; i++) {
                    OtroPago objOtro = (OtroPago) arrOtrosPagos.get(i);
                    //Creamos OtroPago
                    Nomina.OtrosPagos.OtroPago otroPago = factory.createNominaOtrosPagosOtroPago();
                    otroPago.setTipoOtroPago(getValue(objOtro.getTipoOtroPago()));
                    otroPago.setClave(getValue(objOtro.getClave().replace("*", "")));
                    otroPago.setConcepto(getValue(objOtro.getConcepto()));
                    otroPago.setImporte(getDecimal(objOtro.getImporte()));
                    if(!objOtro.getSubsidioCausado().isEmpty()){
                        //Creamos el nodo subsidioAlEmpleo
                        Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo subsidioAlEmpleo = factory.createNominaOtrosPagosOtroPagoSubsidioAlEmpleo();
                        subsidioAlEmpleo.setSubsidioCausado(getDecimal(objOtro.getSubsidioCausado().getFirst()));
                        otroPago.setSubsidioAlEmpleo(subsidioAlEmpleo);
                    }
                    CompensacionSaldosAFavor aCompensancionSaldoAFavor = objOtro.getCompensancionSaldoAFavor();
                    if(aCompensancionSaldoAFavor != null)
                    {
                        String sRemanenteSalFav = aCompensancionSaldoAFavor.getRemanenteSalFav();
                        if (sRemanenteSalFav != null && !sRemanenteSalFav.isEmpty())
                        {
                            //Creamos el nodo SaldosAFavor
                            Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor saldosAFavor = factory.createNominaOtrosPagosOtroPagoCompensacionSaldosAFavor();
                        
                            saldosAFavor.setSaldoAFavor(getDecimal(sRemanenteSalFav));
                            saldosAFavor.setAño(Short.parseShort(aCompensancionSaldoAFavor.getAnio()));
                            saldosAFavor.setRemanenteSalFav(getDecimal(aCompensancionSaldoAFavor.getRemanenteSalFav()));
                            otroPago.setCompensacionSaldosAFavor(saldosAFavor);
                        }
                    }
                    OtrosPagos.getOtroPago().add(otroPago);
                }

            }

            List<Incapacidad> arrIncapacidades = n9000.getComprobante().getConceptos().get(R).getListaIncapacidades();
            int totIncapacidades = arrIncapacidades.size();
            if(totIncapacidades > 0){
                //Creamos nodo Incapacidades
                Nomina.Incapacidades incapacidades = factory.createNominaIncapacidades();
                nomina.setIncapacidades(incapacidades);
                for (int i = 0; i < totIncapacidades; i++) {
                    Incapacidad objIncapacidad = (Incapacidad) arrIncapacidades.get(i);
                    //Creamos nodo Incapacidad
                    Nomina.Incapacidades.Incapacidad incapacidad = factory.createNominaIncapacidadesIncapacidad();
                    incapacidad.setDiasIncapacidad(Integer.parseInt(objIncapacidad.getDiasIncapacidad()));
                    incapacidad.setTipoIncapacidad(getValue(objIncapacidad.getTipoIncapacidad()));
                    incapacidad.setImporteMonetario(getDecimal(objIncapacidad.getDescuento()));
                    incapacidades.getIncapacidad().add(incapacidad);
                }

            }

            Serializer serializer = new Serializer();
            serializer.setSchemaLocation("http://www.sat.gob.mx/nomina12 http://www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xsd");
            Document complementoNomina = null;
            try {
                complementoNomina = serializer.serialize(nomina, false);
                complementosN12.add(complementoNomina);
            } catch (JAXBException | ParserConfigurationException ex) {
                Logger.getLogger(Nomina12.class.getName()).log(Level.SEVERE, null, ex);
            }
        
        }
        
        return complementosN12;
    }
    
    private String getValue(String value) {
        if (value != null && !value.isEmpty()) {
            return value;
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
    
    private BigInteger getInteger(String value) {
        if (value != null && !value.isEmpty()) {
            try {
                return new BigInteger(value);
            } catch(Exception ex) {
                return null;
            }
        }
        return null;
    }
    
    public static void main(String[] args) {
        System.out.println(CEstado.fromValue("QUE"));
    }
}
