package mx.com.edifact.nom2001.xml.builder;

import Beans.Conceptos;
import Beans.Deduccion;
import Beans.Emision;
import Beans.Empleado;
import Beans.ExpedidoEn;
import Beans.Incapacidad;
import Beans.Jubilacion;
import Beans.OtroPago;
import Beans.Percepcion;
import Beans.Separacion;
import Beans.Subcontratacion;
import Beans.Totales;
import java.util.ArrayList;
import java.util.List;
import mx.com.edifact.merida.utilerias.Format;
import mx.com.edifact.nom2001.dto.request.AccionesOTitulos;
import mx.com.edifact.nom2001.dto.request.CompensacionSaldosAFavor;
import mx.com.edifact.nom2001.dto.request.HorasExtra;
import mx.com.edifact.nom2001.xml.util.CfdiValueUtils;
import mx.gob.sat.nomina12.Nomina;
import mx.gob.sat.nomina12.ObjectFactory;
import mx.gob.sat.sitio_internet.cfd.catalogos.CEstado;
import mx.gob.sat.sitio_internet.cfd.catalogos.nomina.COrigenRecurso;
import mx.gob.sat.sitio_internet.cfd.catalogos.nomina.CTipoNomina;

/**
 *
 * @author rgarcia
 */
public class ComplementoNomina12Builder {
    
    private final ObjectFactory factory = new ObjectFactory();
    
    public List<Object> build(Beans.Comprobante aNom2001Comprobante) {
        Emision  oEmision = aNom2001Comprobante.getEmision();
        Empleado oEmpleado = aNom2001Comprobante.getEmpleado();
        
        List<Conceptos> oConceptos = aNom2001Comprobante.getConceptos();
        List<Totales> oTotales = aNom2001Comprobante.getTotales();
        List<Object> listaComplementos = new ArrayList<>();
        
        ExpedidoEn oExpedidoEn = aNom2001Comprobante.getExpedidoEn();
        
        for (int R = 0; R < oTotales.size(); R++) {
            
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
            nomina.setNumDiasPagados(CfdiValueUtils.getDecimal(oEmpleado.getNumDiasPagados()));
            nomina.setTotalPercepciones(CfdiValueUtils.getDecimalDiffCero(oTotales.get(R).getTotalPercepcion()));
            nomina.setTotalDeducciones(CfdiValueUtils.getDecimalDiffCero(oTotales.get(R).getTotalDeduccion()));
            nomina.setTotalOtrosPagos(CfdiValueUtils.getDecimal(oTotales.get(R).getTotalOtrosPagos()));

            //Creamos el Nodo Emisor
            Nomina.Emisor Emisor = factory.createNominaEmisor();
            nomina.setEmisor(Emisor);
            Emisor.setCurp(CfdiValueUtils.getString(oEmision.getCURP()));
            if(R==1){
                Emisor.setRegistroPatronal(null);
            }else
            {
                Emisor.setRegistroPatronal(CfdiValueUtils.getString(oEmision.getRegPatronal()));
            }
            Emisor.setRfcPatronOrigen(CfdiValueUtils.getString(oEmision.getRfcPatronOrigen()));

            if(oEmision.getOrigenRecurso() != null && !oEmision.getOrigenRecurso().isEmpty()){
                //creamos el nodo Emisor->EntidadSNCF
                Nomina.Emisor.EntidadSNCF EntidadSNCF = factory.createNominaEmisorEntidadSNCF();
                EntidadSNCF.setOrigenRecurso(COrigenRecurso.valueOf(CfdiValueUtils.getString(oEmision.getOrigenRecurso())));
                EntidadSNCF.setMontoRecursoPropio(CfdiValueUtils.getDecimal(oEmision.getMontoRecursoPropio()));
                Emisor.setEntidadSNCF(EntidadSNCF);
            }

            //Creamos el Nodo Receptor
            Nomina.Receptor receptor = factory.createNominaReceptor();
            nomina.setReceptor(receptor);
            receptor.setCurp(CfdiValueUtils.getString(oEmpleado.getCURP()));
            receptor.setNumSeguridadSocial(CfdiValueUtils.getString(oEmpleado.getNumSeguridadSocial()));
            receptor.setFechaInicioRelLaboral((Format.dateXmlGregorianCalendar(oEmpleado.getFechaInicioRelLaboral(), "yyyy-MM-dd")));
            receptor.setAntigüedad(CfdiValueUtils.getString(oEmpleado.getAntiguedad()));
            String tipoContrato = CfdiValueUtils.getString(oEmpleado.getTipoContrato());
            if (tipoContrato != null) {
                if(R==1){
                    tipoContrato="99";
                }else if (tipoContrato.contains(",")) {
                    tipoContrato = tipoContrato.split(",")[0];
                }
                receptor.setTipoContrato(tipoContrato);
            }
            receptor.setSindicalizado(CfdiValueUtils.getString(oEmpleado.getSindicalizado()));
            String tipoJornada = CfdiValueUtils.getString(oEmpleado.getTipoJornada());
            if (tipoJornada != null) {
                if (tipoJornada.contains(",")) {
                    tipoJornada = tipoJornada.split(",")[0];
                }
                receptor.setTipoJornada(tipoJornada);
            }
            
            if(R==1){
                receptor.setTipoRegimen(CfdiValueUtils.getString("13"));
            }else
            {
                receptor.setTipoRegimen(CfdiValueUtils.getString(oEmpleado.getTipoRegimen()));
            }
            
            receptor.setNumEmpleado(CfdiValueUtils.getString(oEmpleado.getNumEmpleado()));
            receptor.setDepartamento(CfdiValueUtils.getString(oEmpleado.getDepartamento()));
            receptor.setPuesto(CfdiValueUtils.getString(oEmpleado.getPuesto()));
            receptor.setRiesgoPuesto(CfdiValueUtils.getString(oEmpleado.getRiesgoPuesto()));
            if(R==1){
                receptor.setPeriodicidadPago("99");
            }else{
                receptor.setPeriodicidadPago(CfdiValueUtils.getString(oEmpleado.getPeriodicidadPago()));
            }
            receptor.setBanco(CfdiValueUtils.getString(oEmpleado.getBanco()));
            receptor.setCuentaBancaria(CfdiValueUtils.getString(oEmpleado.getCLABE()));
            receptor.setSalarioBaseCotApor(CfdiValueUtils.getDecimal(oEmpleado.getSalarioBaseCotApor()));
            // Salario Diario Integrado
            String salarioDiarioIntegrado = CfdiValueUtils.getString(oEmpleado.getSalarioDiarioIntegrado());
            if (salarioDiarioIntegrado == null) {
                receptor.setSalarioDiarioIntegrado(null);
            } else {
                if (salarioDiarioIntegrado.startsWith("*")) {
                    salarioDiarioIntegrado = salarioDiarioIntegrado.replaceAll("\\*", "");
                }
                receptor.setSalarioDiarioIntegrado(CfdiValueUtils.getDecimal(salarioDiarioIntegrado));
            }
            try {
                receptor.setClaveEntFed(CEstado.fromValue(CfdiValueUtils.getString(oEmpleado.getClaveEntFed())));
            } catch(IllegalArgumentException ex) {
                throw new IllegalArgumentException("NOM186");
            }

            List<Subcontratacion> subcontrataciones = oEmpleado.getSubcontratacion();
            if (subcontrataciones != null) {
                List<Nomina.Receptor.SubContratacion> subContratacion = receptor.getSubContratacion();
                for (Subcontratacion subcontratacion : subcontrataciones) {
                    Nomina.Receptor.SubContratacion receptorSubContratacion = factory.createNominaReceptorSubContratacion();
                    receptorSubContratacion.setRfcLabora(CfdiValueUtils.getString(subcontratacion.getRfcLabora()));
                    receptorSubContratacion.setPorcentajeTiempo(CfdiValueUtils.getDecimal(subcontratacion.getPorcentajeTiempo()));
                    subContratacion.add(receptorSubContratacion);
                }
            }

            List<Percepcion> arrPercepciones = aNom2001Comprobante.getConceptos().get(R).getPercepciones().getPercepcion();
            int totPercepciones = arrPercepciones.size();
            if (totPercepciones > 0) {
                //Creamos el nodo Percepciones
                Nomina.Percepciones Percepciones = factory.createNominaPercepciones();
                nomina.setPercepciones(Percepciones);
                Percepciones.setTotalSueldos(CfdiValueUtils.getDecimal(oTotales.get(R).getPTotalSueldos()));
                Percepciones.setTotalSeparacionIndemnizacion(CfdiValueUtils.getDecimalDiffCero(oTotales.get(R).getPTotalSepInd()));
                Percepciones.setTotalJubilacionPensionRetiro(CfdiValueUtils.getDecimalDiffCero(oTotales.get(R).getPTotalJubPenRet()));
                Percepciones.setTotalGravado(CfdiValueUtils.getDecimal(oTotales.get(R).getPTotalGravado()));
                Percepciones.setTotalExento(CfdiValueUtils.getDecimal(oTotales.get(R).getPTotalExento()));
                for (int i = 0; i < totPercepciones; i++) {
                    //Creamos el nodo Percepciones-percepcion
                    Percepcion objPercepcion = (Percepcion) arrPercepciones.get(i);
                    Nomina.Percepciones.Percepcion percepcion = factory.createNominaPercepcionesPercepcion();
                    percepcion.setTipoPercepcion(CfdiValueUtils.getString(objPercepcion.getPTipoPercepcion()));
                    percepcion.setClave(CfdiValueUtils.getString(objPercepcion.getPClave().replace("*", "")));
                    percepcion.setConcepto(CfdiValueUtils.getString(objPercepcion.getPConcepto()));
                    percepcion.setImporteGravado(CfdiValueUtils.getDecimal(objPercepcion.getPImporteGravado()));
                    percepcion.setImporteExento(CfdiValueUtils.getDecimal(objPercepcion.getPImporteExento()));
                    AccionesOTitulos aAccionesOTitulos = objPercepcion.getAccionesOTitulos();
                    if(aAccionesOTitulos != null){
                        //Creamos el nodo Percepciones-percepcion->PercepcionesOTitulos
                        Nomina.Percepciones.Percepcion.AccionesOTitulos percepcionAccionesOTitulos = factory.createNominaPercepcionesPercepcionAccionesOTitulos();
                        percepcionAccionesOTitulos.setValorMercado(CfdiValueUtils.getDecimal(aAccionesOTitulos.getValorMercado()));
                        percepcionAccionesOTitulos.setPrecioAlOtorgarse(CfdiValueUtils.getDecimal(aAccionesOTitulos.getPrecioAlOtorgarse()));
                        percepcion.setAccionesOTitulos(percepcionAccionesOTitulos);
                    }

                    List<HorasExtra> aListaHorasExtras = objPercepcion.getListaHorasExtras();
                    aListaHorasExtras.forEach(aHorasExtra -> {
                        if(aHorasExtra.getDias() != null && !aHorasExtra.getDias().isEmpty()){
                             //Esta debe ser un Array
                            //Creamos el nodo Percepciones-percepcion->HorasExtra
                            Nomina.Percepciones.Percepcion.HorasExtra horasExtra = factory.createNominaPercepcionesPercepcionHorasExtra();

                            horasExtra.setDias(Integer.parseInt(aHorasExtra.getDias()));
                            horasExtra.setTipoHoras(CfdiValueUtils.getString(aHorasExtra.getTipoHoras()));
                            try {
                                horasExtra.setHorasExtra(Integer.valueOf(aHorasExtra.getHorasExtra()));
                            } catch (Exception ex) {
                                throw new RuntimeException("Se deben considerar el número de horas extras completas");
                            }
                            horasExtra.setImportePagado(CfdiValueUtils.getDecimal(aHorasExtra.getImportePagado()));
                            percepcion.getHorasExtra().add(horasExtra);
                        }
                    });
                    
                    Percepciones.getPercepcion().add(percepcion);
                }
                if(aNom2001Comprobante.getConceptos().get(R).getPercepciones().getJubilacion() != null && !aNom2001Comprobante.getConceptos().get(R).getPercepciones().getJubilacion().getIngresoAcumulable().isEmpty()){
                    //Creamos el nodo Percepciones->Jubilacion
                    Jubilacion jubilacion = aNom2001Comprobante.getConceptos().get(R).getPercepciones().getJubilacion();
                    Nomina.Percepciones.JubilacionPensionRetiro jubilacionPensionRetiro = factory.createNominaPercepcionesJubilacionPensionRetiro();
                    jubilacionPensionRetiro.setTotalUnaExhibicion(CfdiValueUtils.getDecimalDiffCero(jubilacion.getTotalUnaExhibicion()));
                    jubilacionPensionRetiro.setTotalParcialidad(CfdiValueUtils.getDecimalDiffCero(jubilacion.getTotalParcialidad()));
                    jubilacionPensionRetiro.setMontoDiario(CfdiValueUtils.getDecimalDiffCero(jubilacion.getMontoDiario()));
                    jubilacionPensionRetiro.setIngresoAcumulable(CfdiValueUtils.getDecimal(jubilacion.getIngresoAcumulable()));
                    jubilacionPensionRetiro.setIngresoNoAcumulable(CfdiValueUtils.getDecimal(jubilacion.getIngresoNoAcumulable()));
                    Percepciones.setJubilacionPensionRetiro(jubilacionPensionRetiro);
                }

                if(aNom2001Comprobante.getConceptos().get(R).getPercepciones().getSeparacion() != null && !aNom2001Comprobante.getConceptos().get(R).getPercepciones().getSeparacion().getTotalPagado().isEmpty()){
                    //Creamos el nodo Percepciones->Separacion
                    Separacion separacion = aNom2001Comprobante.getConceptos().get(R).getPercepciones().getSeparacion();
                    Nomina.Percepciones.SeparacionIndemnizacion separacionIndemnizacion = factory.createNominaPercepcionesSeparacionIndemnizacion();
                    separacionIndemnizacion.setTotalPagado(CfdiValueUtils.getDecimal(separacion.getTotalPagado()));
                    separacionIndemnizacion.setNumAñosServicio(Integer.parseInt(separacion.getNumAnosServicio()));
                    separacionIndemnizacion.setUltimoSueldoMensOrd(CfdiValueUtils.getDecimal(separacion.getUltimoSueldoMensOrd()));
                    separacionIndemnizacion.setIngresoAcumulable(CfdiValueUtils.getDecimal(separacion.getIngresoAcumulable()));
                    separacionIndemnizacion.setIngresoNoAcumulable(CfdiValueUtils.getDecimal(separacion.getIngresoNoAcumulable()));
                    Percepciones.setSeparacionIndemnizacion(separacionIndemnizacion);
                }

            }

            List<Deduccion> listaDeducciones = aNom2001Comprobante.getConceptos().get(R).getListaDeducciones();
            int totDeducciones = listaDeducciones.size();
            if (totDeducciones > 0) {
                //Creamos el nodo Deduciones
                Nomina.Deducciones deducciones = factory.createNominaDeducciones();
                nomina.setDeducciones(deducciones);
                deducciones.setTotalOtrasDeducciones(CfdiValueUtils.getDecimal(oTotales.get(R).getTotalOtrasDeducciones()));
                deducciones.setTotalImpuestosRetenidos(CfdiValueUtils.getDecimalDiffCero(oTotales.get(R).getDTotalImpuestosRetenidos()));
                listaDeducciones.forEach(objDeduccion -> {
                    //Creamos el nodo deduccion
                    Nomina.Deducciones.Deduccion deduccion = factory.createNominaDeduccionesDeduccion();
                    deduccion.setTipoDeduccion(CfdiValueUtils.getString(CfdiValueUtils.getString(objDeduccion.getDTipoDeduccion())));
                    deduccion.setClave(CfdiValueUtils.getString(objDeduccion.getDClave().replace("*", "")));
                    deduccion.setConcepto(CfdiValueUtils.getString(objDeduccion.getDConcepto()));
                    deduccion.setImporte(CfdiValueUtils.getDecimal(objDeduccion.getDImporte()));
                    deducciones.getDeduccion().add(deduccion);
                });
            }

            List<OtroPago> arrOtrosPagos = aNom2001Comprobante.getConceptos().get(R).getListaOtrosPagos();
            int totOtrosPagos = arrOtrosPagos.size();
            if(totOtrosPagos > 0) {
                //Creamos OtrosPagos
                Nomina.OtrosPagos OtrosPagos = factory.createNominaOtrosPagos();
                nomina.setOtrosPagos(OtrosPagos);
                for (int i = 0; i < totOtrosPagos; i++) {
                    OtroPago objOtro = (OtroPago) arrOtrosPagos.get(i);
                    //Creamos OtroPago
                    Nomina.OtrosPagos.OtroPago otroPago = factory.createNominaOtrosPagosOtroPago();
                    otroPago.setTipoOtroPago(CfdiValueUtils.getString(objOtro.getTipoOtroPago()));
                    otroPago.setClave(CfdiValueUtils.getString(objOtro.getClave().replace("*", "")));
                    otroPago.setConcepto(CfdiValueUtils.getString(objOtro.getConcepto()));
                    otroPago.setImporte(CfdiValueUtils.getDecimal(objOtro.getImporte()));
                    if(!objOtro.getSubsidioCausado().isEmpty()){
                        //Creamos el nodo subsidioAlEmpleo
                        Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo subsidioAlEmpleo = factory.createNominaOtrosPagosOtroPagoSubsidioAlEmpleo();
                        subsidioAlEmpleo.setSubsidioCausado(CfdiValueUtils.getDecimal(objOtro.getSubsidioCausado().getFirst()));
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
                        
                            saldosAFavor.setSaldoAFavor(CfdiValueUtils.getDecimal(sRemanenteSalFav));
                            saldosAFavor.setAño(Short.parseShort(aCompensancionSaldoAFavor.getAnio()));
                            saldosAFavor.setRemanenteSalFav(CfdiValueUtils.getDecimal(aCompensancionSaldoAFavor.getRemanenteSalFav()));
                            otroPago.setCompensacionSaldosAFavor(saldosAFavor);
                        }
                    }
                    OtrosPagos.getOtroPago().add(otroPago);
                }

            }

            List<Incapacidad> arrIncapacidades = aNom2001Comprobante.getConceptos().get(R).getListaIncapacidades();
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
                    incapacidad.setTipoIncapacidad(CfdiValueUtils.getString(objIncapacidad.getTipoIncapacidad()));
                    incapacidad.setImporteMonetario(CfdiValueUtils.getDecimal(objIncapacidad.getDescuento()));
                    incapacidades.getIncapacidad().add(incapacidad);
                }

            }
            
            
            listaComplementos.add(nomina);
            
        }
        
        return listaComplementos;
        
    }
}
