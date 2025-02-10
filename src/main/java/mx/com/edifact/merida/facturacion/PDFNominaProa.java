package mx.com.edifact.merida.facturacion;

import Beans.Deduccion;
import Beans.Emisor;
import Beans.ExpedidoEn;
import Beans.N9000;
import Beans.OtroPago;
import Beans.Percepcion;
import Beans.Totales;
import com.lowagie.text.DocumentException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import mx.com.edifact.merida.utilerias.Format;
import mx.com.edifact.merida.utilerias.JPDF;
import mx.com.edifact.merida.utilerias.NumberToLetterConverter;
import mx.com.edifact.merida.utilerias.Utils;
import org.joda.time.DateTime;
import org.joda.time.Period;
import org.joda.time.PeriodType;


/**
 *
 * @author RobinsonGarcia
 */
public class PDFNominaProa extends JPDF {
    private N9000 n9000;
    private InputStream qrcode;
    private Emisor emisor;
    private boolean hayConceptos = true;
    //Datos para la separación por columnas
    private float[] w = {68, 10.1f, 20, 68, 10.1f, 20};
    private float[] wnc = {20, 20, 15, 90, 25, 25.9f};
    private ArrayList arrPercepciones1 = new ArrayList();
    private ArrayList arrPercepciones2 = new ArrayList();
    private ArrayList<Deduccion> arrDeducciones1 = new ArrayList();
    private ArrayList<Deduccion> arrDeducciones2 = new ArrayList();
    private List<OtroPago> arrOtroPagosInformativos = new ArrayList<>();
    private String totalAXO;
    private float bottom = 172;
    
    public void setData(N9000 n9000, Emisor emisor, InputStream qrcode){
        this.n9000 = n9000;
        this.emisor = emisor;
        this.qrcode = qrcode;
    }
    
    public PDFNominaProa(String orientation, String format, String unit) {
        super(orientation, format, unit);
    }
    
    public PDFNominaProa(){
        super();
    }
    
    @Override
    public void header() throws DocumentException {        
        InputStream logo = emisor.getLogo();
        if (logo != null)
            this.logo(logo, 10, 8);
        this.setFont("", "B", 12);
        this.setXY(0, 24);     
        this.multiCell(emisor.getNombre(), 0, "L");
        float bottomEmisor = this.getY();
        this.rect(156, 0, 207, 5);//izquierda izquierda, de arriba, izquierdo a izquierdo, alto
        this.rect(156, 0, 207, 10);
        this.rect(156, 0, 207, 15);
        this.setXY(148, 0);  
        this.setFont("", "B", 8);
        this.cell("Tipo de Comprobante: N Nómina");
        this.setXY(148, 5);  
        this.cell("Fecha Emisión: " + Format.date(n9000.getComprobante().getEmision().getFechaEmision(), "dd-MM-yyyy"));
        this.setXY(148, 10);
        this.cell("Serie: " + n9000.getComprobante().getEmision().getSerie() + "-" + n9000.getComprobante().getEmision().getFolio());
        this.setXY(0,bottomEmisor);
        
        // sección derecha
        this.setFont("", "", 7);
        this.setXY(148, 29);
        this.cell("Lugar de Expedición: " + emisor.getLugarExpedicion(), 0, "L", "", 1);
        this.cell("Uso CFDI: CN01 Nómina", 0, "L", "", 1);
        String tipoNomina = n9000.getComprobante().getTotales().get(0).getTipoNomina().equals("O") ? "O Nómina Ordinaria" : "E Nómina Extraordinaria";
        this.cell("Tipo de Nómina: " + tipoNomina, 0, "L", "", 1);
        
        this.setFont("", "", 7);
        this.setXY(0, 29);
        this.cell("RFC: " + emisor.getRFC(), 50, "L", "", 2);
        String emisorRegimenFiscal = emisor.getRegimenfiscal();
        switch(emisorRegimenFiscal) {
            case "601":
                emisorRegimenFiscal += " General de Ley Personas Morales";
                break;
            case "603":
                emisorRegimenFiscal += " Personas Morales con Fines no Lucrativos";
                break;
            case "605":
                emisorRegimenFiscal += " Sueldos y Salarios e Ingresos Asimilados a Salarios";
                break;
            case "606":
                emisorRegimenFiscal += " Arrendamiento";
                break;
            case "608":
                emisorRegimenFiscal += " Demás ingresos";
                break;
            case "609":
                emisorRegimenFiscal += " Consolidación";
                break;
            case "610":
                emisorRegimenFiscal += " Residentes en el Extranjero sin Establecimiento Permanente en México";
                break;
            case "611":
                emisorRegimenFiscal += " Ingresos por Dividendos (socios y accionistas)";
                break;
            case "612":
                emisorRegimenFiscal += " Personas Físicas con Actividades Empresariales y Profesionales";
                break;
            case "614":
                emisorRegimenFiscal += " Ingresos por intereses";
                break;
            case "616":
                emisorRegimenFiscal += " Sin obligaciones fiscales";
                break;
            case "620":
                emisorRegimenFiscal += " Sociedades Cooperativas de Producción que optan por diferir sus ingresos";
                break;
            case "621":
                emisorRegimenFiscal += " Incorporación Fiscal";
                break;
            case "622":
                emisorRegimenFiscal += " Actividades Agrícolas, Ganaderas, Silvícolas y Pesqueras";
                break;
            case "623":
                emisorRegimenFiscal += " Opcional para Grupos de Sociedades";
                break;
            case "624":
                emisorRegimenFiscal += " Coordinados";
                break;
            case "628":
                emisorRegimenFiscal += " Hidrocarburos";
                break;
            case "607":
                emisorRegimenFiscal += " Régimen de Enajenación o Adquisición de Bienes";
                break;
            case "629":
                emisorRegimenFiscal += " De los Regímenes Fiscales Preferentes y de las Empresas Multinacionales";
                break;
            case "630":
                emisorRegimenFiscal += " Enajenación de acciones en bolsa de valores";
                break;
            case "615":
                emisorRegimenFiscal += " Régimen de los ingresos por obtención de premios";
                break;
        }
        this.cell("Régimen Fiscal: " + emisorRegimenFiscal, 0, "L", "", 2);
        if (!n9000.getComprobante().getEmision().getRegPatronal().isEmpty())
            this.cell("Reg.Pat.: "+n9000.getComprobante().getEmision().getRegPatronal(), 40, "L", "", 2);
        this.setFont("", "B", 8);
        this.cell("Domicilio fiscal:", 40, "L", "", 2);
        this.setFont("", "", 8);
        StringBuilder domicilio = new StringBuilder();
        if (!limpiar(emisor.getCalle()).isEmpty()) 
            domicilio.append("Calle ").append(emisor.getCalle());
        if (!limpiar(emisor.getNoExterior()).isEmpty())
            domicilio.append(", No. ").append(emisor.getNoExterior());
        if (!limpiar(emisor.getNoInterior()).isEmpty())
            domicilio.append(", Int. ").append(emisor.getNoInterior());
        if (!limpiar(emisor.getColonia()).isEmpty())
            domicilio.append(", Col. ").append(emisor.getColonia());
        this.multiCell(domicilio.toString());
        StringBuilder ciudad = new StringBuilder();
        if (!limpiar(emisor.getMunicipio()).isEmpty()) 
            ciudad.append(emisor.getMunicipio());
        if (!limpiar(emisor.getEstado()).isEmpty())
            ciudad.append(", ").append(emisor.getEstado());
        if (!limpiar(emisor.getPais()).isEmpty())
            ciudad.append(", ").append(emisor.getPais());
        if (!limpiar(emisor.getCodigoPostal()).isEmpty())
            ciudad.append(" C.P. ").append(emisor.getCodigoPostal());
        this.multiCell(ciudad.toString());
        float max_domicilio = this.getY();
        this.setXY(130, bottomEmisor);
        ExpedidoEn expedidoEn = n9000.getComprobante().getExpedidoEn();
        if (expedidoEn != null && !expedidoEn.getPais().isEmpty()) {
            StringBuilder lugarExpedicion = new StringBuilder();
            lugarExpedicion.append("Lugar de expedicion:\n");
            if (!limpiar(expedidoEn.getCalle()).isEmpty()) 
                lugarExpedicion.append("Calle ").append(expedidoEn.getCalle());
            if (!limpiar(expedidoEn.getNoexterior()).isEmpty())
                lugarExpedicion.append(", No. ").append(expedidoEn.getNoexterior());
            if (!limpiar(expedidoEn.getNointerior()).isEmpty())
                lugarExpedicion.append(", Int. ").append(expedidoEn.getNointerior());
            if (!limpiar(expedidoEn.getColonia()).isEmpty())
                lugarExpedicion.append(", Col. ").append(expedidoEn.getColonia()).append("\n");
            if (!limpiar(expedidoEn.getMunicipio()).isEmpty()) 
                lugarExpedicion.append(expedidoEn.getMunicipio());
            if (!limpiar(expedidoEn.getEstado()).isEmpty())
                lugarExpedicion.append(", ").append(expedidoEn.getEstado());
            lugarExpedicion.append(", ").append(expedidoEn.getPais());
            if (!limpiar(expedidoEn.getCodigopostal()).isEmpty())
                lugarExpedicion.append(" C.P. ").append(expedidoEn.getCodigopostal());
            this.multiCell(lugarExpedicion.toString());
        }
        max_domicilio = Math.max(max_domicilio, this.getY());
        float linea1 = max_domicilio + 2;
        this.line(10, linea1, 205.9f, linea1);
        
        this.setXY(0,linea1+1);
        if (!n9000.getComprobante().getEmpleado().getNumEmpleado().isEmpty())
            this.cell("Número de Empleado: "+n9000.getComprobante().getEmpleado().getNumEmpleado(), 50, "L", "", 1);
        this.cell("Nombre: "+n9000.getComprobante().getEmpleado().getNombreEmpleado(), 50, "L", "", 1);
        this.cell("R.F.C.: "+n9000.getComprobante().getEmpleado().getRfcEmpleado(), 50, "L", "", 1);
        this.cell("Domicilio Fiscal Receptor: " + n9000.getComprobante().getEmpleado().getCodigoPostal(), 50, "L", "", 1);
        this.cell("Régimen Fiscal Receptor: 605 Sueldos y Salarios e Ingresos Asimilados a Salarios", 110, "L", "", 1);
        if (!n9000.getComprobante().getEmpleado().getDepartamento().isEmpty())
            this.cell("Depto.: "+n9000.getComprobante().getEmpleado().getDepartamento(), 50, "L", "", 1);
        
        this.cell("Fecha Inicial de Pago: " + Format.date(n9000.getComprobante().getEmpleado().getFechaInicialPago(), "dd-MM-yyyy"), 70, "L", "", 1);
        this.cell("Fecha Final de Pago:" + Format.date(n9000.getComprobante().getEmpleado().getFechaFinalPago(), "dd-MM-yyyy"), 70, "L", "", 1);
        
        if (!n9000.getComprobante().getEmpleado().getTipoSalario().isEmpty())
            this.cell("Tipo de Salario: " + n9000.getComprobante().getEmpleado().getTipoSalario(), 50, "L", "", 1);
        this.cell("Días Pagados: " + n9000.getComprobante().getEmpleado().getNumDiasPagados(), 50, "L", "", 1);
        String tipoJornada = n9000.getComprobante().getEmpleado().getTipoJornada();
        if (!tipoJornada.isEmpty()) {
            switch (tipoJornada) {
                case "01":
                    tipoJornada = tipoJornada + " Diurna";
                    break;
                case "02":
                    tipoJornada = tipoJornada + " Nocturna";
                    break;
                case "03":
                    tipoJornada = tipoJornada + " Mixta";
                    break;
                case "04":
                    tipoJornada = tipoJornada + " Por hora";
                    break;
                case "05":
                    tipoJornada = tipoJornada + " Reducida";
                    break;
                case "06":
                    tipoJornada = tipoJornada + " Continuada";
                    break;
                case "07":
                    tipoJornada = tipoJornada + " Partida";
                    break;
                case "08":
                    tipoJornada = tipoJornada + " Por turnos";
                    break;
                case "99":
                    tipoJornada = tipoJornada + " Otra jornada";
                    break;
            }
            this.cell("Tipo de Jornada: " + tipoJornada, 50, "L", "", 2);
        }
        float max = this.getY();
        this.setXY(130,linea1+1);
        this.cell("CURP: "+n9000.getComprobante().getEmpleado().getCURP(), 50, "L", "", 1);
        if (!n9000.getComprobante().getEmpleado().getNumSeguridadSocial().isEmpty())
            this.cell("N.S.S.: "+n9000.getComprobante().getEmpleado().getNumSeguridadSocial(), 50, "L", "", 1);
        if (!n9000.getComprobante().getEmpleado().getSalarioDiario().isEmpty())
            this.cell("S.D.: "+Format.number(n9000.getComprobante().getEmpleado().getSalarioDiario(), 2), 50, "L", "", 1);
        boolean is_sbc = false; 
        if (!n9000.getComprobante().getEmpleado().getSalarioBaseCotApor().isEmpty()) {
            this.cell("S.B.C.: "+Format.number(n9000.getComprobante().getEmpleado().getSalarioBaseCotApor(), 2), 32, "L", "", 0);
            is_sbc = true;
        }
        String salarioDiarioIntegrado = n9000.getComprobante().getEmpleado().getSalarioDiarioIntegrado();
        if (!salarioDiarioIntegrado.isEmpty() && !salarioDiarioIntegrado.startsWith("*")) {
            this.cell("S.D.I.: "+Format.number(salarioDiarioIntegrado, 2), 0, "L", "", 2);
            this.setX(130);
        } else if (is_sbc) {
            this.ln(); this.setX(130);
        }
        /**
         * No imprimir estos valores cuando se solicite explicitamente 2021-05-26
         */
        if (n9000.getComprobante().getEmpleado().isFechaInicioRelLaboralPDF()) {
            String fechaOpcional = n9000.getComprobante().getEmpleado().getFechaOpcional();
            if (!fechaOpcional.isEmpty() && fechaOpcional.startsWith("Fecha de alta")) {
                if (!n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral().isEmpty()) {
                    this.cell("F. Antigüedad: "+Format.date(n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral(), "dd-MM-yyyy"), 50, "L", "", 1);
                }

            } else {
                if (!n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral().isEmpty()) {
                    this.cell("F. Ingreso: "+Format.date(n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral(), "dd-MM-yyyy"), 50, "L", "", 1);
                }
            }
            //dato FechaOpcional
            if (!fechaOpcional.isEmpty()) {
                this.cell(fechaOpcional, 50, "L", "", 1);
            }
        }
        
        /**
         * No imprimir estos valores cuando se solicite explicitamente 2021-05-26
         */
        if (n9000.getComprobante().getEmpleado().isAntiguedadPDF()) {
            // Antigüedad en años
            /*Calcular la antiguedad 2020-02-19*/ 
            // String antiguedad = n9000.getComprobante().getEmpleado().getAntiguedad();
            // antiguedad = antiguedad.replaceAll("P", "").replaceAll("W", "");
            if (n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral() != null && !n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral().isEmpty()) {
                Period antiguedad = new Period(new DateTime(n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral()),	new DateTime(n9000.getComprobante().getEmpleado().getFechaFinalPago()), PeriodType.yearMonthDay());
                StringBuilder formatoAntiguedad = new StringBuilder();
                if (antiguedad.getYears() == 1) {
                    formatoAntiguedad.append(antiguedad.getYears()).append(" AÑO ");
                } else 
                {
                    formatoAntiguedad.append(antiguedad.getYears()).append(" AÑOS ");
                }
                if (antiguedad.getYears() == 1) {
                    formatoAntiguedad.append(antiguedad.getMonths()).append(" MES ");
                } else {
                    formatoAntiguedad.append(antiguedad.getMonths()).append(" MESES ");
                }
                if (antiguedad.getYears() == 1) {
                    formatoAntiguedad.append(antiguedad.getDays()).append(" DÍA ");
                } else {
                    formatoAntiguedad.append(antiguedad.getDays()).append(" DÍAS ");
                }
                //String formatoAntiguedad = antiguedad.getYears() + "Y " + antiguedad.getMonths() + "M " + antiguedad.getDays() + "D";
                this.cell("Antigüedad en años " + formatoAntiguedad.toString(), 50, "L", "", 1);
            }
        }
        
        this.cell(n9000.getComprobante().getTotales().get(0).getLotedenomina(), 50, "L", "", 1); //RAMON
        String periodicidadPago = n9000.getComprobante().getEmpleado().getPeriodicidadPago();
        switch (periodicidadPago) {
            case "01":
                periodicidadPago += " Diario";
                break;
            case "02":
                periodicidadPago += " Semanal";
                break;
            case "03":
                periodicidadPago += " Catorcenal";
                break;
            case "04":
                periodicidadPago += " Quincenal";
                break;
            case "05":
                periodicidadPago += " Mensual";
                break;
            case "06":
                periodicidadPago += " Bimestral";
                break;
            case "07":
                periodicidadPago += " Unidad obra";
                break;
            case "08":
                periodicidadPago += " Comisión";
                break;
            case "09":
                periodicidadPago += " Precio alzado";
                break;
            case "99":
                periodicidadPago += " Otra Periodicidad";
                break;
        }
        this.cell("Periodicidad: " + periodicidadPago, 50, "L", "", 1);
        this.cell("Tipo Contrato: " + n9000.getComprobante().getEmpleado().getTipoContrato(), 50, "L", "", 1);
        this.cell("Sindicalizado: " + n9000.getComprobante().getEmpleado().getSindicalizado(), 50, "L", "", 1);
        this.cell("Riesgo Puesto: " + n9000.getComprobante().getEmpleado().getRiesgoPuesto(), 50, "L", "", 1);
        this.cell("Clave Entidad Federativa: " + n9000.getComprobante().getEmpleado().getClaveEntFed(), 50, "L", "", 2);
        max = Math.max(max, this.getY());
        String tipoRegimen = n9000.getComprobante().getEmpleado().getTipoRegimen().trim();
        int regimen = Integer.valueOf(tipoRegimen);
        switch (regimen) {
            case 2:
                tipoRegimen = "Sueldos";
                break;
            case 3:
                tipoRegimen = "Jubilados";
                break;
            case 4:
                tipoRegimen = "Pensionados";
                break;
            case 5:
                tipoRegimen = "Asimilados Miembros Sociedades Cooperativas Produccion";
                break;
            case 6:
                tipoRegimen = "Asimilados Integrantes Sociedades Asociaciones Civiles";
                break;
            case 7:
                tipoRegimen = "Asimilados Miembros consejos";
                break;
            case 8:
                tipoRegimen = "Asimilados comisionistas";
                break;
            case 9:
                tipoRegimen = "Asimilados Honorarios";
                break;
            case 10:
                tipoRegimen = "Asimilados acciones";
                break;
            case 11:
                tipoRegimen = "Asimilados otros";
                break;
            case 99:
                tipoRegimen = "Otro Regimen";
                break;
        }
        this.setY(max);
        if (!n9000.getComprobante().getEmpleado().getPuesto().isEmpty())
            this.cell("Puesto: " + n9000.getComprobante().getEmpleado().getPuesto(), 0, "L", "", 2);
        this.multiCell("Régimen del Trabajador: " + tipoRegimen);
        
        this.setFont("", "B");
        this.cell("Clave Prod Serv", 25, "L", "1", 0);
        this.cell("Cantidad", 15, "L", "1", 0);
        this.cell("Clave Unidad", 20, "L", "1", 0);
        this.cell("Descripcion", 40, "L", "1", 0);
        this.cell("Valor Unitario", 20, "L", "1", 0);
        this.cell("Importe", 20, "L", "1", 0);
        this.cell("Descuento", 20, "L", "1", 0);
        this.cell("Objeto Imp", 0, "L", "1", 2);
        
        this.setFont("", "");
        this.cell("84111505", 25, "R", "1", 0);
        this.cell("1", 15, "R", "1", 0);
        this.cell("ACT", 20, "L", "1", 0);
        this.cell("Pago de nómina", 40, "L", "1", 0);
        
        BigDecimal subtotal = new  BigDecimal(0);
        BigDecimal descuento = new  BigDecimal(0);
        List<Totales> totales = n9000.getComprobante().getTotales();
        for (Totales total : totales) {
            subtotal = subtotal.add(Utils.getDecimal(total.getSubtotal()));
            BigDecimal descuentoTemp = Utils.getDecimal(total.getDescuento());
            if (descuentoTemp != null)
                descuento = descuento.add(descuentoTemp);
        }
        this.cell(Format.number(subtotal.toString(), 2), 20, "R", "1", 0);
        this.cell(Format.number(subtotal.toString(), 2), 20, "R", "1", 0);
        this.cell(Format.number(descuento.toString(), 2), 20, "R", "1", 0);
        this.cell("01 No Objeto impuesto", 0, "L", "1", 2);
        
        this.ln();
        float fenc = this.getY();
//        this.setXY(70, linea1+12);
        
        max = this.bottom - 2;
        this.rect(10, fenc +1, 205.9f,fenc +6);//izquierda izquierda, de arriba, izquierdo a izquierdo, alto
        this.rect(10, fenc +6, 205.9f, max);//izquierda izquierda, de arriba, izquierdo a izquierdo, alto
        
        this.line(w[0]+10, fenc +1, w[0]+10, max);
        this.line(w[0]+w[1]+10, fenc +1, w[0]+w[1]+10, max);
        this.line(w[0]+w[1]+w[2]+10, fenc +1, w[0]+w[1]+w[2]+10, max);
        this.line(w[0]+w[1]+w[2]+w[3]+10, fenc +1, w[0]+w[1]+w[2]+w[3]+10, max);
        this.line(w[0]+w[1]+w[2]+w[3]+w[4]+10, fenc +1, w[0]+w[1]+w[2]+w[3]+w[4]+10, max);
        float y = this.getY();
        this.setXY(0, fenc - 2);
        
        headerF();
    }
    
    private void headerF() throws DocumentException{
        String[] encabezado = {
            "Percepciones", 
            "Unidad",
            "Importe",
            "Deducciones",
            "Unidad",
            "Importe",
        };
        this.ln();
        int total = w.length;
        this.setFont("", "B");
        for (int i = 0; i < total; i++)
            this.cell(encabezado[i], w[i], "C");
        this.ln(3);
        this.setFont("", "");
    }
    
    @Override
    public void footer() throws DocumentException {
        this.setFont("", "", 7);
        float max = 0, left = this.bottom;
        if (!hayConceptos) {
            /*Left*/
            this.setXY(0, this.bottom);
            boolean primero = true;
            boolean primeroOP = true;
            int tconceptos = arrPercepciones2.size();
            int contAdicionales = 0;
            BigDecimal totalPercepcionesAdicionales = new BigDecimal("0");
            BigDecimal totalDeduccionesAdicionales = new BigDecimal("0");
            for (int i = 0; i < tconceptos; i++) {
                Object objPercepciones2 = arrPercepciones2.get(i);
                if (objPercepciones2 instanceof Percepcion) {
                    Percepcion concepto = (Percepcion) objPercepciones2;
                    this.setFont("", "");
                    contAdicionales++;
                    if (primero && n9000.getComprobante().getEmision().isPercepcionesAdicionales()) {
                        this.setFont("", "B");
                        this.cell("* PRESTACIONES ADICIONALES");
                        this.setFont("", "");
                        primero = false;
                    }
                    BigDecimal impgravado = new BigDecimal(concepto.getPImporteGravado());
                    BigDecimal impexcento = new BigDecimal(concepto.getPImporteExento());
                    BigDecimal total = impgravado.add(impexcento);
                    totalPercepcionesAdicionales = totalPercepcionesAdicionales.add(total);
                    this.cell(concepto.getPTipoPercepcion() +" " + concepto.getPClave()+ " " + concepto.getPConcepto() , w[0] + w[1], "L");
                    this.cell("$ "+ Format.number(String.valueOf(total), 2) , w[2], "R");
                }
                if (objPercepciones2 instanceof OtroPago) {
                    OtroPago concepto = (OtroPago) objPercepciones2;
                    this.setFont("", "");
                    contAdicionales++;
                    if (primeroOP && n9000.getComprobante().getEmision().isOtrosPagos()) {
                        this.setFont("", "B");
                        this.cell("* OTROS PAGOS");
                        this.setFont("", "");
                        primeroOP = false;
                    }
                    BigDecimal total = new BigDecimal(concepto.getImporte());
                    totalPercepcionesAdicionales = totalPercepcionesAdicionales.add(total);
                    this.cell(concepto.getTipoOtroPago() +" " + concepto.getClave()+ " " + concepto.getConcepto() , w[0] + w[1], "L");
                    this.cell("$ "+ Format.number(String.valueOf(total), 2) , w[2], "R");
                }
                this.ln();
            }
            // Deducciones adicionales
            boolean primeraDeduccion = true;
            int tconceptosDeduccion = arrDeducciones2.size();
            for (int i = 0; i < tconceptosDeduccion; i++) {
                Deduccion concepto = arrDeducciones2.get(i);
                this.setFont("", "");
                contAdicionales++;
                if (primeraDeduccion && n9000.getComprobante().getEmision().isDeduccionesInformativas()) {
                    this.setFont("", "B");
                    this.cell("* DEDUCCIONES INFORMATIVAS");
                    this.setFont("", "");
                    primeraDeduccion = false;
                }
                BigDecimal total = new BigDecimal(concepto.getDImporte());
                totalDeduccionesAdicionales = totalDeduccionesAdicionales.add(total);
                this.cell(concepto.getDTipoPercepcion() +" " + concepto.getDClave()+ " " + concepto.getDConcepto() , w[0] + w[1], "L");
                this.cell("$ "+ Format.number(String.valueOf(total), 2) , w[2], "R");
                this.ln();
            }
            
            // Otros Pagos
            primeroOP = true;
            if (arrOtroPagosInformativos.size() > 0) {
                tconceptos = arrOtroPagosInformativos.size();
                for (int i = 0; i < tconceptos; i++) {
                    OtroPago concepto = arrOtroPagosInformativos.get(i);
                    this.setFont("", "");
                    contAdicionales++;
                    if (primeroOP) {
                        this.setFont("", "B");
                        this.cell("OTROS PAGOS (INFORMATIVOS)");
                        this.setFont("", "");
                        primeroOP = false;
                    }
                    BigDecimal total = new BigDecimal(concepto.getImporte());
                    // totalPercepcionesAdicionales = totalPercepcionesAdicionales.add(total);
                    this.cell(concepto.getTipoOtroPago() +" " + concepto.getClave()+ " " + concepto.getConcepto() , w[0] + w[1], "L");
                    this.cell("$ "+ Format.number(String.valueOf(total), 2) , w[2], "R");
                    if (concepto.getSubsidioCausado() != null && !concepto.getSubsidioCausado().isEmpty()) {
                        this.ln();
                        BigDecimal subsidioCausado = new BigDecimal(concepto.getSubsidioCausado());
                        this.cell(" - Subsidio causado", w[0] + w[1], "L");
                        this.cell("$ "+ Format.number(String.valueOf(subsidioCausado), 2) , w[2], "R");
                    }
                    this.ln();
                }
            }
            
            if (contAdicionales > 0) {
                this.ln();
            }
            max = this.getY();
            left = this.getY();
            //Right
            BigDecimal totalOtrosPagos = n9000.getComprobante().getTotales().get(0).getTotalOtrosPagos().isEmpty() ? new BigDecimal("0") : new BigDecimal(n9000.getComprobante().getTotales().get(0).getTotalOtrosPagos()); //RAMON
            
            BigDecimal totalpexc = n9000.getComprobante().getTotales().get(0).getPTotalExento().isEmpty() ? new BigDecimal("0") : new BigDecimal(n9000.getComprobante().getTotales().get(0).getPTotalExento()); //RAMON
            BigDecimal totalpgra = n9000.getComprobante().getTotales().get(0).getPTotalGravado().isEmpty() ? new BigDecimal("0") : new BigDecimal(n9000.getComprobante().getTotales().get(0).getPTotalGravado()); //RAMON
            BigDecimal totalp = totalpexc.add(totalpgra).add(totalOtrosPagos).subtract(totalPercepcionesAdicionales);

            //float totaldexc = n9000.getComprobante().getTotales().getDTotalExento().isEmpty() ? 0.0f : Float.parseFloat(n9000.getComprobante().getTotales().getDTotalExento());
            //float totaldgra = n9000.getComprobante().getTotales().getDTotalGravado().isEmpty() ? 0.0f : Float.parseFloat(n9000.getComprobante().getTotales().getDTotalGravado());
            //float totald = totaldexc+ totaldgra;
            BigDecimal totald = n9000.getComprobante().getTotales().get(0).getTotalDeduccion().isEmpty() ? new BigDecimal("0") : new BigDecimal(n9000.getComprobante().getTotales().get(0).getTotalDeduccion()); //RAMON
            BigDecimal isr = new BigDecimal(n9000.getComprobante().getTotales().get(0).getDTotalImpuestosRetenidos()); //RAMON
            totald = totald.subtract(isr.add(totalDeduccionesAdicionales));
            BigDecimal total = new BigDecimal(n9000.getComprobante().getTotales().get(0).getTotal()); //RAMON
            BigDecimal totalPA = totalPercepcionesAdicionales;
            BigDecimal totalDA = totalDeduccionesAdicionales;
            BigDecimal netoPagado = total.subtract(totalPA.subtract(totalDA));
            this.totalAXO = Format.number(netoPagado.toString(), 2, ".", "");

            this.setFont("", "B");
            this.setXY(w[0] + w[1] + w[2], this.bottom);
            this.cell("Total Percepciones:", w[3], "R", "", 1);
            this.cell("Otras Deducciones:", w[3], "R", "", 1);
            this.cell("ISR:", w[3], "R", "", 1);
            this.cell("Neto Pagado:", w[3], "R", "", 1);
            this.setFont("", "");
            if (netoPagado.compareTo(new BigDecimal("0")) == -1) {
                netoPagado = netoPagado.multiply(new BigDecimal("-1"));
                this.cell("Menos " + NumberToLetterConverter.convertNumberToLetter(Format.number(netoPagado.toString(), 2, ".", ""), "MXN"), w[3] + w[4] + w[5], "R", "", 1);
            } else {
                this.multiCell(NumberToLetterConverter.convertNumberToLetter(Format.number(netoPagado.toString(), 2, ".", ""), "MXN"), w[3] + w[4] + w[5], "R", "");
            }
            String metodosDePago = n9000.getComprobante().getTotales().get(0).getMetodoDePago().isEmpty() ? "NO IDENTIFICADO" : n9000.getComprobante().getTotales().get(0).getMetodoDePago(); //RAMON
            String[] splitMetodos = metodosDePago.split(",");
            StringBuilder metodoDePago = new StringBuilder();
            for (String metodo : splitMetodos) {
                switch(metodo) {
                    case "01":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.EFECTIVO).append("|");
                        break;
                    case "02":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.CHEQUE_NOMINATIVO).append("|");
                        break;
                    case "03":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.TRANSFERENCIA_ELECTRONICA).append("|");
                        break;
                    case "04":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.TARJETA_DE_CREDITO).append("|");
                        break;
                    case "05":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.MONEDERO_ELECTRONICO).append("|");
                        break;
                    case "06":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.DINERO_ELECTRONICO).append("|");
                        break;
                    case "08":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.VALES_DE_DESPENSA).append("|");
                        break;
                    case "28":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.TARJETA_DE_DEBITO).append("|");
                        break;
                    case "29":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.TARJETA_DE_SERVICIO).append("|");
                        break;
                    case "99":
                        metodoDePago.append(metodo).append(" ").append(MetodoDePago.OTROS).append("|");
                        break;
                    default:
                        metodoDePago.append(metodo).append("|");
                }
            }
            this.setX(w[0] + w[1] + w[2]);
            String strMetodos = metodoDePago.toString().replaceAll("\\|", "\n");
            if (!strMetodos.equals("XX\n")) {
                this.multiCell("Método de pago: " + strMetodos, w[3] + w[4] + w[5], "R", "");
            }
            this.setX(w[0] + w[1] + w[2]);
            this.cell("PAGO EN UNA SOLA EXHIBICIÓN", w[3] + w[4] + w[5], "R", "", 1);
            if (max < this.getY())
                max = this.getY() + 5;
            this.setFont("", "");
            this.setXY(w[0] + w[1] + w[2] + w[3] + w[4], this.bottom);
            this.cell("$ "+Format.number(totalp.toString(), 2), w[5], "R", "", 1);
            this.cell("$ "+Format.number(totald.toString(), 2), w[5], "R", "", 1);
            this.cell("$ "+Format.number(n9000.getComprobante().getTotales().get(0).getDTotalImpuestosRetenidos()+"", 2), w[5], "R", "", 1); //RAMON
            
            this.cell("$ "+Format.number(netoPagado.toString(), 2), w[5], "R", "", 2);
        }
        this.setY(left);
        this.setFont("", "B");
        this.cell("Folio Fiscal:", 25, "L", "", 0);
        this.setFont("", "");
        this.cell( n9000.getTimbreFiscal().getUUID(), 50, "L", "", 1);

        this.setX(0);
        this.setFont("", "B");
        this.cell("Fecha Timbrado:" , 25, "L", "", 0);
        this.setFont("", "");
        this.cell(n9000.getTimbreFiscal().getFechaTimbrado(), 50, "L", "", 1);

        this.setX(0);
        this.setFont("", "B");
        this.cell("Fecha Pago:" , 25, "L", "", 0);
        this.setFont("", "");
        this.cell(Format.date( n9000.getComprobante().getEmpleado().getFechaPago(), "dd-MM-yyyy"), 50, "L", "", 1);

        this.setX(0);
        this.setFont("", "B");
        this.cell("No de Serie del Certificado del SAT:", 50, "L", "", 0);
        this.setFont("", "");
        this.cell( n9000.getTimbreFiscal().getNoCertificadoSAT(), 50, "L", "", 1);
        this.setX(0);
        this.setFont("", "B");
        this.cell("No de Serie del CSD del emisor:", 50, "L", "", 0);
        this.setFont("", "");
        this.cell(emisor.getNocertificado(), 50, "L", "", 1);
        max = Math.max(max, this.getY());
        this.setXY(115, max);
        this.setFont("", "B", 8);
        if (!hayConceptos) {
            this.cell("Firma:" , 50, "L", "", 1);
            this.line(this.getX()+10, this.getY(), this.getX()+80, this.getY());
        } else this.cell("", 50, "L", "", 1);
        this.setFont("", "B", 6);
        this.setXY(0, this.getY() + 4);
        this.setTextColor(255, 0, 0);
        if (n9000.getComprobante().getEmision().getLeyenda() != null 
                && !n9000.getComprobante().getEmision().getLeyenda().isEmpty()) {
            if (!n9000.getComprobante().getEmision().getLeyenda().equals("SIN ETIQUETA"))
                this.multiCell(n9000.getComprobante().getEmision().getLeyenda(), 0, "J");
        } else {
            this.multiCell("Recibí de " + emisor.getNombre() + " el CFDI correspondiente y su representación impresa y estoy conforme con los conceptos y cantidades pagadas por la empresa, así como con las deducciones efectuadas, otorgándole a ésta el más amplio finiquito liberatorio de obligaciones que en derecho proceda y no reservándome ninguna acción o derecho a ejercitar en su contra." , 0, "J");
        }
        this.setTextColor(0, 0, 0);
        this.ln();
        float y_qrcode = this.getY();
        this.setXY(32, y_qrcode);
        this.setFont("", "B", 6.5f);
        this.cell("Sello Digital del Emisor:", 50, "L", "", 1);
        this.setFont("", "",5.5f);
        this.multiCell(n9000.getTimbreFiscal().getSelloCFD(), 0, "L");
        this.ln(2);
        this.setX(32);
        this.setFont("", "B",6.5f);
        this.cell("Sello Digital del SAT:", 50, "L", "", 1);
        this.setFont("", "",5.5f);
        this.multiCell(n9000.getTimbreFiscal().getSelloSAT(), 0, "L");
        this.ln(2);
        this.setX(32);
        this.setFont("", "B",6.5f);
        this.cell("Cadena original del complemento de certificación digital del SAT:", 100, "L", "", 1);
        this.setFont("", "",5.5f);
        this.multiCell(n9000.getTimbreFiscal().getCadenaOriginal(), 0, "L");
        this.ln(2);

        float y1=this.getY();
        this.setXY(35, y1);
        this.image(qrcode, 7, y_qrcode + 6.8f , 78);
        this.setFont("", "");
        this.setXY(0, y_qrcode + 33);
        this.cell("EdifactMx - Aut. PAC 55822");
        this.cell("http://www.edifact.com.mx");
        this.setFont("", "", 8);
        this.setXY(0, -10);
        this.cell("Este documento es una representación impresa de un CFDI.", 0, "C", "", 1);
    }
    
    @Override
    public void body() throws DocumentException{
        this.partidas();
    }
    
    private void partidas() throws DocumentException {
        int tpercepcion = 0, tdeduccion = 0;
        // Separación de percepciones
        if (n9000.getComprobante().getConceptos().get(0).getPercepciones().getPercepcion() != null ) { //RAMON
            tpercepcion = n9000.getComprobante().getConceptos().get(0).getPercepciones().getPercepcion().size(); //RAMON
            for (int i = 0; i < tpercepcion; i++) {
                Percepcion percepcion = (Percepcion) n9000.getComprobante().getConceptos().get(0).getPercepciones().getPercepcion().get(i); //RAMON
                if (percepcion.getPClave().startsWith("*")) {
                    this.arrPercepciones2.add(percepcion);
                } else 
                    arrPercepciones1.add(percepcion);
            }
        }
        if (n9000.getComprobante().getConceptos().get(0).getOtrosPagos().getOtroPago() != null ) { //RAMON
            tpercepcion = n9000.getComprobante().getConceptos().get(0).getOtrosPagos().getOtroPago().size(); //RAMON
            for (int i = 0; i < tpercepcion; i++) {
                OtroPago otroPago = (OtroPago) n9000.getComprobante().getConceptos().get(0).getOtrosPagos().getOtroPago().get(i); //RAMON
                if (new BigDecimal(otroPago.getImporte()).compareTo(BigDecimal.ZERO) != 0)
                {
                    if (otroPago.getClave().startsWith("*")) {
                        arrPercepciones2.add(otroPago);
                    } else {
                        arrPercepciones1.add(otroPago);
                        arrOtroPagosInformativos.add(otroPago);
                    }
                }
            }
            
            
        }
        tpercepcion = arrPercepciones1.size();
        // Separación de deducciones
        if (n9000.getComprobante().getConceptos().get(0).getDeducciones().getDeduccion() != null) { //RAMON
            ArrayList<Deduccion> deducciones = n9000.getComprobante().getConceptos().get(0).getDeducciones().getDeduccion(); //RAMON
            tdeduccion = deducciones.size();
            for (int i = 0; i < tdeduccion; i++) {
                Deduccion deduccion = deducciones.get(i);
                if (deduccion.getDClave().startsWith("*")) {
                    arrDeducciones2.add(deduccion);
                } else {
                    arrDeducciones1.add(deduccion);
                }
            }
        }
        tdeduccion = arrDeducciones1.size();
        
        int maxConceptos = Math.max(tpercepcion, tdeduccion);
        int minConceptos = Math.min(tpercepcion, tdeduccion);
        int tipoConcepto = tpercepcion > tdeduccion ? 1 : 2;
        
        for (int i = 0; i < minConceptos; i++) {
            //Percepciones
            Object percep = arrPercepciones1.get(i);
            float posicion = 0;
            float maxPosicion = 0;
            boolean salto = true;
            if (percep instanceof Percepcion) {
                Percepcion percepcion = (Percepcion) percep;
                this.setFont("", "");
                this.cell(percepcion.getPTipoPercepcion() +" " + percepcion.getPClave()+ " " + percepcion.getPConcepto() , w[0], "L");
                posicion = this.getY();
                BigDecimal impgravado = new BigDecimal(percepcion.getPImporteGravado());
                BigDecimal impexcento = new BigDecimal(percepcion.getPImporteExento());
                BigDecimal total = impgravado.add(impexcento);
                this.cell(percepcion.getPUnidad(), w[1], "C");
                this.cell("$ "+ Format.number(total.toString(),2) , w[2], "R");
                maxPosicion = this.getY();
            }
            if (percep instanceof OtroPago) {
                OtroPago otroPago = (OtroPago) percep;
                this.setFont("", "");
                BigDecimal total = new BigDecimal(otroPago.getImporte());
                this.cell("", w[0], "L");
                posicion = this.getY();
                this.cell("", w[1], "C");
                this.cell("$ "+ Format.number(total.toString(),2) , w[2], "R");
                this.setX(0);
                this.multiCell(otroPago.getTipoOtroPago() +" " + otroPago.getClave() + " " + otroPago.getConcepto() , w[0], "L");
                maxPosicion = this.getY();
                salto = false;
            }
            
            //Deducciones
            
            Deduccion deduccion = arrDeducciones1.get(i);
            this.setFont("", "");
            //float impgra = Float.parseFloat(Format.number(deduccion.getDImporteExento(),2, ".", ""));
            //float impexe = Float.parseFloat(Format.number(deduccion.getDImporteGravado(), 2, ".", ""));
            this.setXY(w[0] + w[1] + w[2] + w[3], posicion);
            BigDecimal tot = new BigDecimal(Format.number(deduccion.getDImporte(), 2, ".", ""));
            this.cell(deduccion.getDUnidad(), w[4], "C");
            this.cell("$ "+Format.number(tot.toString(),2), w[5], "R");
            
            this.setXY(w[0] + w[1] + w[2], posicion);
            this.multiCell(deduccion.getDTipoPercepcion() +" " + deduccion.getDClave()+ " " + deduccion.getDConcepto() , w[3], "L");
            this.setXY(0, Math.max(maxPosicion, this.getY()));
            /*if (salto) {
                this.ln();
            }*/
        }
        for (int i = minConceptos; i < maxConceptos; i++) {
            if (tipoConcepto == 1) {
                Object percep = arrPercepciones1.get(i);
                if (percep instanceof Percepcion) {
                    Percepcion concepto = (Percepcion) percep;
                    this.setFont("", "");
                    this.cell(concepto.getPTipoPercepcion() +" " + concepto.getPClave()+ " " + concepto.getPConcepto() , w[0], "L");
                    BigDecimal impgravado = new BigDecimal(concepto.getPImporteGravado());
                    BigDecimal impexcento = new BigDecimal(concepto.getPImporteExento());
                    BigDecimal total = impgravado.add(impexcento);
                    this.cell(concepto.getPUnidad(), w[1], "C");
                    this.cell("$ "+ Format.number(total.toString(),2) , w[2], "R");
                    this.ln();
                }
                if (percep instanceof OtroPago) {
                    OtroPago concepto = (OtroPago) percep;
                    this.setFont("", "");
                    
                    BigDecimal total = new BigDecimal(concepto.getImporte());
                    this.cell("", w[0], "L");
                    this.cell("", w[1], "C");
                    this.cell("$ "+ Format.number(total.toString(),2) , w[2], "R");
                    this.setX(0);
                    this.multiCell(concepto.getTipoOtroPago() +" " + concepto.getClave()+ " " + concepto.getConcepto() , w[0], "L");
                }
            } else {
                Deduccion concepto = arrDeducciones1.get(i);
                this.setFont("", "");
                this.setX(w[0] + w[1] + w[2] + w[3]);
                //float impgra = Float.parseFloat(Format.number(concepto.getDImporteExento(),2, ".", ""));
                //float impexe = Float.parseFloat(Format.number(concepto.getDImporteGravado(), 2, ".", ""));
                BigDecimal tot = new BigDecimal(Format.number(concepto.getDImporte(), 2, ".", ""));
                this.cell(concepto.getDUnidad(), w[4], "C");
                this.cell("$ "+Format.number(tot.toString(),2), w[5], "R");
                // this.ln();
                this.setX(w[0] + w[1] + w[2]);
                this.multiCell(concepto.getDTipoPercepcion() +" " + concepto.getDClave()+ " " + concepto.getDConcepto() , w[3], "L");
            }
        }
        this.ln();
        hayConceptos = false;
    }
    
    private StringBuffer cargarDato(StringBuffer sb, String dato, String str){
        if (dato != null && !dato.isEmpty())
            sb.append(str).append(dato.trim());
        return sb;
    }
    
    public static void main(String[] args) throws Exception {
        PDFNominaProa pdf = new PDFNominaProa("", "Letter", "mm");
        pdf.createPDF("factura.pdf");
        pdf.setMargin(10, 10, 10);
        pdf.addFont("fonts/LiberationSans-Regular.ttf", "LiberationSans");
        pdf.setFont("LiberationSans", "", 12);
        pdf.addPage();
        pdf.body();
        pdf.closePDF();
    }
    
    private String limpiar(String cadena) {
        if (cadena != null && !cadena.equals(""))
            return cadena;
        else return "";
    }
    
    private String defmdpago(String banco) {
        String metodoDePago = "NO IDENTIFICADO";
        if (banco != null && !banco.trim().equals("")) 
            metodoDePago = "TRANSFERENCIA BANCARIA";
        return metodoDePago;
    }
    
    class MetodoDePago {
        public static final String EFECTIVO = "Efectivo";
        public static final String CHEQUE_NOMINATIVO = "Cheque nominativo";
        public static final String TRANSFERENCIA_ELECTRONICA = "Transferencia electrónica de fondos";
        public static final String TARJETA_DE_CREDITO = "Tarjeta de Crédito";
        public static final String MONEDERO_ELECTRONICO = "Monedero Electrónico";
        public static final String DINERO_ELECTRONICO = "Dinero electrónico";
        public static final String VALES_DE_DESPENSA = "Vales de despensa";
        public static final String TARJETA_DE_DEBITO = "Tarjeta de Débito";
        public static final String TARJETA_DE_SERVICIO = "Tarjeta de Servicio";
        public static final String OTROS = "Otros";
    }

    public String getTotalAXO() {
        return totalAXO;
    }
    
    public void setBottom (float bottom) {
        this.bottom = bottom;
    }
}