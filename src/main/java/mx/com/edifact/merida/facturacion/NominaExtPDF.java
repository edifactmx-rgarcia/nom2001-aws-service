package mx.com.edifact.merida.facturacion;

import Beans.Deduccion;
import Beans.Emisor;
import Beans.ExpedidoEn;
import Beans.N9000;
import Beans.Percepcion;
import com.lowagie.text.DocumentException;
import java.io.InputStream;
import java.util.ArrayList;
import mx.com.edifact.merida.utilerias.Format;
import mx.com.edifact.merida.utilerias.JPDF;
import mx.com.edifact.merida.utilerias.NumberToLetterConverter;


/**
 *
 * @author RobinsonGarcia
 */
public class NominaExtPDF extends JPDF{
    private N9000 n9000;
    private InputStream qrcode;
    private Emisor emisor;
    private boolean hayConceptos = true;
    //Datos para la separación por columnas
    private float[] w = {68, 10.1f, 20, 68, 10.1f, 20};
    private float[] wnc = {20, 20, 15, 90, 25, 25.9f};
    private ArrayList arrPercepciones1 = new ArrayList();
    private ArrayList arrPercepciones2 = new ArrayList();
    
    public void setData(N9000 n9000, Emisor emisor, InputStream qrcode){
        this.n9000 = n9000;
        this.emisor = emisor;
        this.qrcode = qrcode;
    }
    
    public NominaExtPDF(String orientation, String format, String unit) {
        super(orientation, format, unit);
    }
    
    public NominaExtPDF(){
        super();
    }
    
    @Override
    public void header() throws DocumentException {        
        InputStream logo = emisor.getLogo();
        if (logo != null)
            this.logo(logo, 10, 8);
        this.setFont("", "B", 12);
        this.setXY(0,30);     
        this.multiCell(emisor.getNombre(), 0, "L");
        float bottomEmisor = this.getY();
        this.rect(156, 0, 207, 5);//izquierda izquierda, de arriba, izquierdo a izquierdo, alto
        this.rect(156, 0, 207, 10);
        this.rect(156, 0, 207, 15);
        this.setXY(148, 0);  
        this.setFont("", "B", 10);
        this.cell("RECIBO");
        this.setXY(148,5);  
        this.cell("Fecha Emisión: "+Format.date( n9000.getComprobante().getEmision().getFechaEmision(), "dd-MM-yyyy"));
        this.setXY(148,10);  
        this.cell("Serie: "+n9000.getComprobante().getEmision().getSerie()+"-"+n9000.getComprobante().getEmision().getFolio());
        this.setXY(0,bottomEmisor);  
        this.setFont("", "", 7);
        this.cell("RFC: "+emisor.getRFC(), 50, "L", "", 2);
        this.cell("Régimen Fiscal: "+emisor.getRegimenfiscal(), 50, "L", "", 2);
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
            this.cell("Clave: "+n9000.getComprobante().getEmpleado().getNumEmpleado(), 50, "L", "", 1);
        this.cell("Nombre: "+n9000.getComprobante().getEmpleado().getNombreEmpleado(), 50, "L", "", 1);
        this.cell("R.F.C.: "+n9000.getComprobante().getEmpleado().getRfcEmpleado(), 50, "L", "", 1);
        if (!n9000.getComprobante().getEmpleado().getDepartamento().isEmpty())
            this.cell("Depto.: "+n9000.getComprobante().getEmpleado().getDepartamento(), 50, "L", "", 1);
        this.cell("Periodo del: "+Format.date(n9000.getComprobante().getEmpleado().getFechaInicialPago(), "dd-MM-yyyy")+" al: "+Format.date(n9000.getComprobante().getEmpleado().getFechaFinalPago(), "dd-MM-yyyy"), 100, "L", "", 1);
        if (!n9000.getComprobante().getEmpleado().getTipoSalario().isEmpty())
            this.cell("Tipo de Salario: " + n9000.getComprobante().getEmpleado().getTipoSalario(), 50, "L", "", 1);
        this.cell("Días Pagados: " + n9000.getComprobante().getEmpleado().getNumDiasPagados(), 50, "L", "", 1);
        if (!n9000.getComprobante().getEmpleado().getTipoJornada().isEmpty())
            this.cell("Tipo de Jornada: " + n9000.getComprobante().getEmpleado().getTipoJornada(), 50, "L", "", 2);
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
        if (!n9000.getComprobante().getEmpleado().getSalarioDiarioIntegrado().isEmpty()) {
            this.cell("S.D.I.: "+Format.number(n9000.getComprobante().getEmpleado().getSalarioDiarioIntegrado(), 2), 0, "L", "", 2);
            this.setX(130);
        } else if (is_sbc) {
            this.ln(); this.setX(130);
        }
        if (!n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral().isEmpty())
            this.cell("F. Ingreso: "+Format.date(n9000.getComprobante().getEmpleado().getFechaInicioRelLaboral(), "dd-MM-yyyy"), 50, "L", "", 1);
        this.cell(n9000.getComprobante().getTotales().get(0).getLotedenomina(), 50, "L", "", 1); //RAMON
        this.cell("Periodicidad: " + n9000.getComprobante().getEmpleado().getPeriodicidadPago(), 50, "L", "", 2);
        max = Math.max(max, this.getY());
        String tipoRegimen = n9000.getComprobante().getEmpleado().getTipoRegimen().trim();
        int regimen = Integer.valueOf(tipoRegimen);
        switch (regimen) {
            case 2:
                tipoRegimen = "Sueldos y salarios";
                break;
            case 3:
                tipoRegimen = "Jubilados";
                break;
            case 4:
                tipoRegimen = "Pensionados";
                break;
            case 5:
                tipoRegimen = "Asimilados a salarios, Miembros de las Sociedades Cooperativas de Producción.";
                break;
            case 6:
                tipoRegimen = "Asimilados a salarios, Integrantes de Sociedades y Asociaciones Civiles";
                break;
            case 7:
                tipoRegimen = "Asimilados a salarios, Miembros de consejos directivos, de \n"
                        + "vigilancia, consultivos, honorarios a administradores, comisarios \n"
                        + "y gerentes generales.";
                break;
            case 8:
                tipoRegimen = "Asimilados a salarios, Actividad empresarial (comisionistas)";
                break;
            case 9:
                tipoRegimen = "Asimilados a salarios, Honorarios asimilados a salarios";
                break;
            case 10:
                tipoRegimen = "Asimilados a salarios, Ingresos acciones o títulos valor";
                break;
        }
        this.setY(max);
        if (!n9000.getComprobante().getEmpleado().getPuesto().isEmpty())
            this.cell("Puesto: " + n9000.getComprobante().getEmpleado().getPuesto(), 0, "L", "", 2);
        this.multiCell("Régimen del Trabajador: " + tipoRegimen);
        this.ln();
        float fenc = this.getY();
        this.setXY(70, linea1+12);
        
        max = 150;
        this.rect(10, fenc +1, 205.9f,fenc +6);//izquierda izquierda, de arriba, izquierdo a izquierdo, alto
        this.rect(10, fenc +6, 205.9f,max);//izquierda izquierda, de arriba, izquierdo a izquierdo, alto
        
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
        float max = 0, left = 152;
        if (!hayConceptos) {
            /*Left*/
            this.setXY(0, 152);
            boolean primero = true;
            int tconceptos = arrPercepciones2.size();
            int contAdicionales = 0;
            for (int i = 0; i < tconceptos; i++){
                Percepcion concepto = (Percepcion) arrPercepciones2.get(i);
                this.setFont("", "");
                contAdicionales++;
                if (primero) {
                    this.setFont("", "B");
                    this.cell("* PRESTACIONES ADICIONALES");
                    this.setFont("", "");
                    primero = false;
                }
                float impgravado = Float.parseFloat(concepto.getPImporteGravado());
                float impexcento = Float.parseFloat(concepto.getPImporteExento());
                float total = impgravado + impexcento;
                this.cell(concepto.getPTipoPercepcion() +" " + concepto.getPClave()+ " " + concepto.getPConcepto() , w[0] + w[1], "L");
                this.cell("$ "+ Format.number(total + "", 2) , w[2], "R");
                this.ln();
            }
            if (contAdicionales>0)
                this.ln();
            max = this.getY();
            left = this.getY();
            //Right
            
            float totalpexc = n9000.getComprobante().getTotales().get(0).getPTotalExento().isEmpty() ? 0.0f : Float.parseFloat(n9000.getComprobante().getTotales().get(0).getPTotalExento()); //RAMON
            float totalpgra = n9000.getComprobante().getTotales().get(0).getPTotalGravado().isEmpty() ? 0.0f : Float.parseFloat(n9000.getComprobante().getTotales().get(0).getPTotalGravado()); //RAMON
            float totalp = totalpexc + totalpgra;

            float totaldexc = n9000.getComprobante().getTotales().get(0).getDTotalExento().isEmpty() ? 0.0f : Float.parseFloat(n9000.getComprobante().getTotales().get(0).getDTotalExento()); //RAMON
            float totaldgra = n9000.getComprobante().getTotales().get(0).getDTotalGravado().isEmpty() ? 0.0f : Float.parseFloat(n9000.getComprobante().getTotales().get(0).getDTotalGravado()); //RAMON
            float totald = totaldexc+ totaldgra;

            this.setFont("", "B");
            this.setXY(w[0] + w[1] + w[2], 152);
            this.cell("Total Percepciones:", w[3], "R", "", 1);
            this.cell("Total Deducciones:", w[3], "R", "", 1);
            this.cell("ISR:", w[3], "R", "", 1);
            this.cell("Neto Pagado:", w[3], "R", "", 1);
            this.setFont("", "");
            if (Double.valueOf(n9000.getComprobante().getTotales().get(0).getTotal()) < 0) { //RAMON
                Double valortotal = Double.valueOf(n9000.getComprobante().getTotales().get(0).getTotal()) * -1; //RAMON
                this.cell("Menos " + NumberToLetterConverter.convertNumberToLetter(Format.number(String.valueOf(valortotal), 2, ".", ""), "MXN"), w[3] + w[4] + w[5], "R", "", 1);
            } else {
                this.cell(NumberToLetterConverter.convertNumberToLetter(Format.number(n9000.getComprobante().getTotales().get(0).getTotal(), 2, ".", ""), "MXN"), w[3] + w[4] + w[5], "R", "", 1); //RAMON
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
            String strMetodos = metodoDePago.toString().replaceAll("\\|", "\n");
            this.multiCell("Método de pago: " + strMetodos, w[3] + w[4] + w[5], "R", "");
            this.setX(w[0] + w[1] + w[2]);
            this.cell("PAGO EN UNA SOLA EXHIBICIÓN", w[3] + w[4] + w[5], "R", "", 1);
            if (max < this.getY())
                max = this.getY() + 5;
            this.setFont("", "");
            this.setXY(w[0] + w[1] + w[2] + w[3] + w[4], 152);
            this.cell("$ "+Format.number(totalp + "", 2), w[5], "R", "", 1);
            this.cell("$ "+Format.number(totald + "", 2), w[5], "R", "", 1);
            this.cell("$ "+Format.number(n9000.getComprobante().getTotales().get(0).getIsr() + "", 2), w[5], "R", "", 1); //RAMON
            this.cell("$ "+Format.number(n9000.getComprobante().getTotales().get(0).getTotal(), 2), w[5], "R", "", 2); //RAMON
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
        this.setFont("", "B");
        this.cell("Sello Digital del Emisor:", 50, "L", "", 1);
        this.setFont("", "",6);
        this.multiCell(n9000.getTimbreFiscal().getSelloCFD(), 0, "L");
        this.ln();
        this.setX(32);
        this.setFont("", "B",8);
        this.cell("Sello Digital del SAT:", 50, "L", "", 1);
        this.setFont("", "",6);
        this.multiCell(n9000.getTimbreFiscal().getSelloSAT(), 0, "L");
        this.ln();
        this.setX(32);
        this.setFont("", "B",8);
        this.cell("Cadena original del complemento de certificación digital del SAT:", 100, "L", "", 1);
        this.setFont("", "",6);
        this.multiCell(n9000.getTimbreFiscal().getCadenaOriginal(), 0, "L");
        this.ln();

        float y1=this.getY();
        this.setXY(35, y1);
        this.image(qrcode, 7, y_qrcode + 6.8f , 78);
        this.setFont("", "");
        this.setXY(0, y_qrcode + 33);
        this.cell("EdifactMx - Aut. PAC 55822");
        this.cell("http://www.edifact.com.mx");
        this.setFont("", "", 8);
        this.setXY(0, -10);
        this.cell("Este es una representación impresa de un comprobante fiscal en CFDI 3.2", 0, "C", "", 1);
    }
    
    @Override
    public void body() throws DocumentException{
        this.partidas();
    }
    
    private void partidas() throws DocumentException {
        int tpercepcion = 0, tdeduccion = 0;
        if (n9000.getComprobante().getConceptos().get(0).getPercepciones().getPercepcion() != null ) { //RAMON
            tpercepcion = n9000.getComprobante().getConceptos().get(0).getPercepciones().getPercepcion().size(); //RAMON
            for (int i = 0; i < tpercepcion; i++) {
                Percepcion percepcion = (Percepcion) n9000.getComprobante().getConceptos().get(0).getPercepciones().getPercepcion().get(i); //RAMON
                if (percepcion.getPClave().startsWith("*")) {
                    this.arrPercepciones2.add(percepcion);
                } else 
                    arrPercepciones1.add(percepcion);
            }
            tpercepcion = arrPercepciones1.size();
        }
        if (n9000.getComprobante().getConceptos().get(0).getDeducciones().getDeduccion() != null) //RAMON
            tdeduccion = n9000.getComprobante().getConceptos().get(0).getDeducciones().getDeduccion().size(); //RAMON
        int maxConceptos = Math.max(tpercepcion, tdeduccion);
        int minConceptos = Math.min(tpercepcion, tdeduccion);
        int tipoConcepto;
        if (tpercepcion > tdeduccion)
            tipoConcepto = 1;
        else tipoConcepto = 2;
        
        for (int i = 0; i < minConceptos; i++) {
            //Percepciones
            Percepcion percepcion = (Percepcion) arrPercepciones1.get(i);
            this.setFont("", "");
            this.cell(percepcion.getPTipoPercepcion() +" " + percepcion.getPClave()+ " " + percepcion.getPConcepto() , w[0], "L");
            float impgravado = Float.parseFloat(percepcion.getPImporteGravado());
            float impexcento = Float.parseFloat(percepcion.getPImporteExento());
            float total = impgravado + impexcento;
            this.cell(percepcion.getPUnidad(), w[1], "C");
            this.cell("$ "+ Format.number(total+"",2) , w[2], "R");
            //Deducciones
            this.setX(w[0] + w[1] + w[2]);
            Deduccion deduccion = (Deduccion) n9000.getComprobante().getConceptos().get(0).getDeducciones().getDeduccion().get(i);  //RAMON
            this.setFont("", "");
            this.cell(deduccion.getDTipoPercepcion() +" " + deduccion.getDClave()+ " " + deduccion.getDConcepto() , w[3], "L");
            float impgra = Float.parseFloat(Format.number(deduccion.getDImporteExento(),2, ".", ""));
            float impexe = Float.parseFloat(Format.number(deduccion.getDImporteGravado(), 2, ".", ""));
            float tot = impgra + impexe;
            //float tot = Float.parseFloat(Format.number(deduccion.getDImporte(), 2, ".", ""));
            this.cell(deduccion.getDUnidad(), w[4], "C");
            this.cell("$ "+Format.number(tot+"",2), w[5], "R");
            this.ln();
        }
        for (int i = minConceptos; i < maxConceptos; i++) {
            if (tipoConcepto == 1) {
                Percepcion concepto = (Percepcion) arrPercepciones1.get(i);
                this.setFont("", "");
                this.cell(concepto.getPTipoPercepcion() +" " + concepto.getPClave()+ " " + concepto.getPConcepto() , w[0], "L");
                float impgravado = Float.parseFloat(concepto.getPImporteGravado());
                float impexcento = Float.parseFloat(concepto.getPImporteExento());
                float total = impgravado + impexcento;
                this.cell(concepto.getPUnidad(), w[1], "C");
                this.cell("$ "+ Format.number(total+"",2) , w[2], "R");
                this.ln();
            } else {
                Deduccion concepto = (Deduccion) n9000.getComprobante().getConceptos().get(0).getDeducciones().getDeduccion().get(i); //RAMON
                this.setFont("", "");
                this.setX(w[0] + w[1] + w[2]);
                this.cell(concepto.getDTipoPercepcion() +" " + concepto.getDClave()+ " " + concepto.getDConcepto() , w[3], "L");
                float impgra = Float.parseFloat(Format.number(concepto.getDImporteExento(),2, ".", ""));
                float impexe = Float.parseFloat(Format.number(concepto.getDImporteGravado(), 2, ".", ""));
                float tot = impgra + impexe;
                //float tot = Float.parseFloat(Format.number(concepto.getDImporte(), 2, ".", ""));
                this.cell(concepto.getDUnidad(), w[4], "C");
                this.cell("$ "+Format.number(tot+"",2), w[5], "R");
                this.ln();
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
        NominaExtPDF pdf = new NominaExtPDF("", "Letter", "mm");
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
}