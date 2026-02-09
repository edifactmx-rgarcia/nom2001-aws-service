package mx.com.edifact.merida.facturacion;

import Beans.Comprobante;
import Beans.Deduccion;
import mx.com.edifact.nom2001.entity.Emisor;
import Beans.ExpedidoEn;
import Beans.N9000;
import Beans.OtroPago;
import Beans.Percepcion;
import Beans.TimbreFiscal;
import com.lowagie.text.DocumentException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import mx.com.edifact.merida.utilerias.Format;
import mx.com.edifact.merida.utilerias.JPDF;
import mx.com.edifact.merida.utilerias.NumberToLetterConverter;


/**
 *
 * @author RobinsonGarcia
 */
public class NominaExtPDF12_2 extends JPDF{
    
    private Comprobante aNom2001Comprobante;
    private byte[] qrcode;
    private TimbreFiscal aTimbreFiscal;
    private Emisor emisor;
    private boolean hayConceptos = true;
    //Datos para la separación por columnas
    private float[] w = {10,10,50,10,20,10,10,50,10,20};
    //private float[] w = {68, 10.1f, 20, 68, 10.1f, 20};
    private float[] wnc = {20, 20, 15, 90, 25, 25.9f};
    
    private String totalAXO;
    private float ypartida;
    
    public void setData(Comprobante aNom2001Comprobante, Emisor emisor, TimbreFiscal aTimbreFiscal, InputStream qrcode){
        this.aNom2001Comprobante = aNom2001Comprobante;
        this.emisor = emisor;
        this.aTimbreFiscal = aTimbreFiscal;
        try {
            this.qrcode = qrcode.readAllBytes();
        } catch (IOException ex) {
        }
    }
    
    public void setData(Comprobante aNom2001Comprobante, Emisor emisor, TimbreFiscal aTimbreFiscal, byte[] qrcode){
        this.aNom2001Comprobante = aNom2001Comprobante;
        this.emisor = emisor;
        this.aTimbreFiscal = aTimbreFiscal;
        this.qrcode = qrcode;
    }
    
    public NominaExtPDF12_2(String orientation, String format, String unit) {
        super(orientation, format, unit);
    }
    
    public NominaExtPDF12_2(){
        super();
    }
    
    private void headerF() throws DocumentException{
        
        this.setBackgroundColor(0, 0, 0);
        this.setFill(true);
        this.setTextColor(255,255,255);
        this.cell("PERCEPCIONES", 115, "C", "", 0);
        this.cell("DEDUCCIONES", 85, "C", "", 2);
        
        this.setTextColor(0,0,0);
        this.setFill(false);
        
        String[] encabezado = {
            "Tipo", 
            "Clave",
            "Concepto",
            "Unidad",
            "Importe",
            "Tipo", 
            "Clave",
            "Concepto",
            "Unidad",
            "Importe"
        };
        int total = w.length;
        this.setFont("", "B");
        for (int i = 0; i < total; i++)
            this.cell(encabezado[i], w[i], "C");
        //this.ln(3);
        this.setFont("", "");
    }
    
    @Override
    public void body() throws DocumentException {
        this.cuerpo();
        
        this.setXY(0, 128);
        
        this.setLineDash(true);
        this.line(this.getX(), this.getY(), this.getX()+200, this.getY());
        this.setLineDash(false);
        this.ln();
        
        this.cuerpo();
        this.cell("copia", 0, "C", "", 1);
        
    }
    
    private void cuerpo() throws DocumentException {
        //HEADER
        
        ArrayList arrPercepciones1 = new ArrayList();
        ArrayList arrPercepciones2 = new ArrayList();
        ArrayList<Deduccion> arrDeducciones1 = new ArrayList();
        ArrayList<Deduccion> arrDeducciones2 = new ArrayList();
        
        this.setFont("", "B", 7);
        this.setX(5);     
        this.multiCell(emisor.getNombre(), 0, "L");
        float header = this.getY();
        this.setX(5);  
        this.setFont("", "", 5);
        this.cell("Domicilio fiscal:", 40, "L", "", 1);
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
        this.setX(5); 
        this.multiCell(ciudad.toString());
        this.setX(5); 
        this.cell("RFC: "+emisor.getRFC(), 50, "L", "", 1);
        String emisorRegimenFiscal = emisor.getRegimenfiscal();
        switch(emisorRegimenFiscal) {
            case "601":
                emisorRegimenFiscal = emisorRegimenFiscal + " General de Ley Personas Morales";
                break;
            case "603":
                emisorRegimenFiscal = emisorRegimenFiscal + " Personas Morales con Fines no Lucrativos";
                break;
            case "605":
                emisorRegimenFiscal = emisorRegimenFiscal + " Sueldos y Salarios e Ingresos Asimilados a Salarios";
                break;
            case "606":
                emisorRegimenFiscal = emisorRegimenFiscal + " Arrendamiento";
                break;
            case "608":
                emisorRegimenFiscal = emisorRegimenFiscal + " Demás ingresos";
                break;
            case "609":
                emisorRegimenFiscal = emisorRegimenFiscal + " Consolidación";
                break;
            case "610":
                emisorRegimenFiscal = emisorRegimenFiscal + " Residentes en el Extranjero sin Establecimiento Permanente en México";
                break;
            case "611":
                emisorRegimenFiscal = emisorRegimenFiscal + " Ingresos por Dividendos (socios y accionistas)";
                break;
            case "612":
                emisorRegimenFiscal = emisorRegimenFiscal + " Personas Físicas con Actividades Empresariales y Profesionales";
                break;
            case "614":
                emisorRegimenFiscal = emisorRegimenFiscal + " Ingresos por intereses";
                break;
            case "616":
                emisorRegimenFiscal = emisorRegimenFiscal + " Sin obligaciones fiscales";
                break;
            case "620":
                emisorRegimenFiscal = emisorRegimenFiscal + " Sociedades Cooperativas de Producción que optan por diferir sus ingresos";
                break;
            case "621":
                emisorRegimenFiscal = emisorRegimenFiscal + " Incorporación Fiscal";
                break;
            case "622":
                emisorRegimenFiscal = emisorRegimenFiscal + " Actividades Agrícolas, Ganaderas, Silvícolas y Pesqueras";
                break;
            case "623":
                emisorRegimenFiscal = emisorRegimenFiscal + " Opcional para Grupos de Sociedades";
                break;
            case "624":
                emisorRegimenFiscal = emisorRegimenFiscal + " Coordinados";
                break;
            case "628":
                emisorRegimenFiscal = emisorRegimenFiscal + " Hidrocarburos";
                break;
            case "607":
                emisorRegimenFiscal = emisorRegimenFiscal + " Régimen de Enajenación o Adquisición de Bienes";
                break;
            case "629":
                emisorRegimenFiscal = emisorRegimenFiscal + " De los Regímenes Fiscales Preferentes y de las Empresas Multinacionales";
                break;
            case "630":
                emisorRegimenFiscal = emisorRegimenFiscal + " Enajenación de acciones en bolsa de valores";
                break;
            case "615":
                emisorRegimenFiscal = emisorRegimenFiscal + " Régimen de los ingresos por obtención de premios";
                break;
        }
        this.cell("Régimen Fiscal: " + emisorRegimenFiscal, 0, "L", "", 1);
        if (!aNom2001Comprobante.getEmision().getRegPatronal().isEmpty())
            this.cell("Reg.Pat.: "+aNom2001Comprobante.getEmision().getRegPatronal(), 40, "L", "", 1);

        StringBuilder lugarExpedicion = new StringBuilder();
        lugarExpedicion.append("Lugar de expedicion: ");
        
        ExpedidoEn expedidoEn = aNom2001Comprobante.getExpedidoEn();
        if (expedidoEn != null && !expedidoEn.getPais().isEmpty()) {
            
            if (!limpiar(expedidoEn.getMunicipio()).isEmpty()) 
                lugarExpedicion.append(expedidoEn.getMunicipio());
            if (!limpiar(expedidoEn.getEstado()).isEmpty())
                lugarExpedicion.append(", ").append(expedidoEn.getEstado());

        }else{
            
            if (!limpiar(emisor.getMunicipio()).isEmpty()) 
                lugarExpedicion.append(emisor.getMunicipio());
            if (!limpiar(emisor.getEstado()).isEmpty())
                lugarExpedicion.append(", ").append(emisor.getEstado());
            
        }
        
        this.multiCell(lugarExpedicion.toString());
        
        float bottomEmisor = this.getY();
        
        this.setXY(110,header);
        this.cell("CFDI: "+aNom2001Comprobante.getEmision().getSerie()+"-"+aNom2001Comprobante.getEmision().getFolio(), 40, "L", "", 0);
        this.cell("Tipo: egreso", 20, "L", "", 1);
        this.setX(110);
        this.cell("Fecha y Hora de Emisión: "+aNom2001Comprobante.getEmision().getFechaEmision(), 50, "L", "", 1);
        this.cell("Fecha y Hora de Certificación: "+aTimbreFiscal.getFechaTimbrado(), 50, "L", "", 1);
        this.cell("No. de Serie del CSD del Emisor: "+emisor.getCsd().getSerial(), 50, "L", "", 1);
        this.cell("No. Serie del CSD del SAT: "+aTimbreFiscal.getNoCertificadoSAT(), 50, "L", "", 1);
        this.cell("Folio Fiscal: "+aTimbreFiscal.getUUID(), 50, "L", "", 1);

        this.setXY(0,bottomEmisor+5);
        
        this.cell("No. de Trabajador:", 20, "L", "", 0);
        this.cell(aNom2001Comprobante.getEmpleado().getNumEmpleado(), 20, "L", "", 0);
        this.cell("Nombre:", 20, "L", "", 0);
        this.cell(aNom2001Comprobante.getEmpleado().getNombreEmpleado(), 80, "L", "", 0);
        this.cell("RFC:", 20, "L", "", 0);
        this.cell(aNom2001Comprobante.getEmpleado().getRfcEmpleado(), 30, "L", "", 2);
        
        this.cell("CURP:", 20, "L", "", 0);
        this.cell(aNom2001Comprobante.getEmpleado().getCURP(), 120, "L", "", 0);
        this.cell("No. IMSS:", 20, "L", "", 0);
        this.cell(aNom2001Comprobante.getEmpleado().getNumSeguridadSocial(), 30, "L", "", 2);
        
        
        String periodicidadPago = aNom2001Comprobante.getEmpleado().getPeriodicidadPago();
        switch (periodicidadPago) {
            case "01":
                periodicidadPago = "Diario";
                break;
            case "02":
                periodicidadPago = "Semanal";
                break;
            case "03":
                periodicidadPago = "Catorcenal";
                break;
            case "04":
                periodicidadPago = "Quincenal";
                break;
            case "05":
                periodicidadPago = "Mensual";
                break;
            case "06":
                periodicidadPago = "Bimestral";
                break;
            case "07":
                periodicidadPago = "Unidad obra";
                break;
            case "08":
                periodicidadPago = "Comisión";
                break;
            case "09":
                periodicidadPago = "Precio alzado";
                break;
            case "99":
                periodicidadPago = "Otra Periodicidad";
                break;
        }
        
        this.cell("Periodo de Pago:", 20, "L", "", 0);
        this.cell(periodicidadPago, 20, "L", "", 0);
        this.cell("Días Trabajados:", 20, "L", "", 0);
        this.cell(aNom2001Comprobante.getEmpleado().getNumDiasPagados(), 80, "L", "", 0);
        this.cell("Tipo Régimen:", 20, "L", "", 0);
        this.cell(aNom2001Comprobante.getEmpleado().getTipoRegimen(), 30, "L", "", 2);
        
        this.cell("Fecha Inicial Pago:", 20, "L", "", 0);
        this.cell(Format.date(aNom2001Comprobante.getEmpleado().getFechaInicialPago(), "dd-MM-yyyy"), 20, "L", "", 0);
        this.cell("Fecha Final Pago:", 20, "L", "", 0);
        this.cell(Format.date(aNom2001Comprobante.getEmpleado().getFechaFinalPago(), "dd-MM-yyyy"), 80, "L", "", 0);
        this.cell("Fecha Pago:", 20, "L", "", 0);
        this.cell(Format.date(aNom2001Comprobante.getEmpleado().getFechaPago(), "dd-MM-yyyy"), 30, "L", "", 2);
        
        this.ln();
        
        headerF();
        //FIN HEADER
        
        
        // Partidas
        this.setFont("", "", 4);
        int tpercepcion = 0, tdeduccion = 0;
        // Separación de percepciones
        if (aNom2001Comprobante.getConceptos().get(0).getPercepciones().getPercepcion() != null ) { //RAMON
            tpercepcion = aNom2001Comprobante.getConceptos().get(0).getPercepciones().getPercepcion().size(); //RAMON
            for (int i = 0; i < tpercepcion; i++) {
                Percepcion percepcion = (Percepcion) aNom2001Comprobante.getConceptos().get(0).getPercepciones().getPercepcion().get(i); //RAMON
                /*if (percepcion.getPClave().startsWith("*")) {
                    this.arrPercepciones2.add(percepcion);
                } else*/ 
                    arrPercepciones1.add(percepcion);
            }
        }
        
        
        List<OtroPago> listaOtrosPagos = aNom2001Comprobante.getConceptos().get(0).getListaOtrosPagos();
        for (OtroPago otroPago : listaOtrosPagos) {
            if (otroPago.getClave().startsWith("*")) {
                arrPercepciones2.add(otroPago);
            } else {
                arrPercepciones1.add(otroPago);
            }
        }
            
        tpercepcion = arrPercepciones1.size();
        // Separación de deducciones
        
        List<Deduccion> deducciones = aNom2001Comprobante.getConceptos().get(0).getListaDeducciones();
        tdeduccion = deducciones.size();
        for (int i = 0; i < tdeduccion; i++) {
            Deduccion deduccion = deducciones.get(i);
            if (deduccion.getDClave().startsWith("*")) {
                arrDeducciones2.add(deduccion);
            } else {
                arrDeducciones1.add(deduccion);
            }
        }
        
        tdeduccion = arrDeducciones1.size();
        
        int maxConceptos = Math.max(tpercepcion, tdeduccion);
        int minConceptos = Math.min(tpercepcion, tdeduccion);
        int tipoConcepto = tpercepcion > tdeduccion ? 1 : 2;
        
        for (int i = 0; i < minConceptos; i++) {
            //Percepciones
            Object percep = arrPercepciones1.get(i);
            if (percep instanceof Percepcion) {
                Percepcion percepcion = (Percepcion) percep;
                this.setFont("", "");
                this.cell(percepcion.getPTipoPercepcion(), w[0], "R");
                this.cell(percepcion.getPClave(), w[1], "R");
                this.cell(percepcion.getPConcepto() , w[2], "L");
                this.cell(percepcion.getPUnidad() , w[3], "C");
                float impgravado = Float.parseFloat(percepcion.getPImporteGravado());
                float impexcento = Float.parseFloat(percepcion.getPImporteExento());
                float total = impgravado + impexcento;
                //this.cell(percepcion.getPUnidad(), w[1], "C");
                this.cell("$ "+ Format.number(total+"",2) , w[4], "R");
                //this.cell("$ "+ Format.number(impexcento+"",2) , w[4], "R");
            }
            if (percep instanceof OtroPago) {
                OtroPago otroPago = (OtroPago) percep;
                this.setFont("", "");
                //this.cell(otroPago.getTipoOtroPago() +" " + otroPago.getClave() + " " + otroPago.getConcepto() , w[0], "L");
                
                this.cell(otroPago.getTipoOtroPago(), w[0], "R");
                this.cell(otroPago.getClave(), w[1], "R");
                this.cell(otroPago.getConcepto() , w[2], "L");
                this.cell("" , w[3], "L");
                
                float total = Float.parseFloat(otroPago.getImporte());
                //this.cell("", w[3], "C");
                //this.cell("", w[4], "C");
                this.cell("$ "+ Format.number(total+"",2) , w[4], "R");
            }
            
            //Deducciones
            this.setX(w[0] + w[1] + w[2] + w[3] + w[4]);
            Deduccion deduccion = arrDeducciones1.get(i);
            this.setFont("", "");
            //this.cell(deduccion.getDTipoPercepcion() +" " + deduccion.getDClave()+ " " + deduccion.getDConcepto() , w[3], "L");
            
            this.cell(deduccion.getDTipoDeduccion(), w[0], "R");
            this.cell(deduccion.getDClave(), w[1], "R");
            this.cell(deduccion.getDConcepto() , w[2], "L");
            this.cell(deduccion.getDUnidad() , w[3], "C");
            //float impgra = Float.parseFloat(Format.number(deduccion.getDImporteExento(),2, ".", ""));
            //float impexe = Float.parseFloat(Format.number(deduccion.getDImporteGravado(), 2, ".", ""));
            float tot = Float.parseFloat(Format.number(deduccion.getDImporte(), 2, ".", ""));
            //this.cell(deduccion.getDUnidad(), w[4], "C");
            this.cell("$ "+Format.number(tot+"",2), w[4], "R");
            this.ln();
        }
        for (int i = minConceptos; i < maxConceptos; i++) {
            if (tipoConcepto == 1) {
                Object percep = arrPercepciones1.get(i);
                if (percep instanceof Percepcion) {
                    Percepcion concepto = (Percepcion) percep;
                    this.setFont("", "");
                    //this.cell(concepto.getPTipoPercepcion() +" " + concepto.getPClave()+ " " + concepto.getPConcepto() , w[0], "L");
                    
                    this.cell(concepto.getPTipoPercepcion(), w[0], "R");
                    this.cell(concepto.getPClave(), w[1], "R");
                    this.cell(concepto.getPConcepto() , w[2], "L");
                    this.cell(concepto.getPUnidad() , w[3], "C");
                    
                    float impgravado = Float.parseFloat(concepto.getPImporteGravado());
                    float impexcento = Float.parseFloat(concepto.getPImporteExento());
                    float total = impgravado + impexcento;
                    //this.cell(concepto.getPUnidad(), w[1], "C");
                    this.cell("$ "+ Format.number(total+"",2) , w[4], "R");
                    this.ln();
                }
                if (percep instanceof OtroPago) {
                    OtroPago concepto = (OtroPago) percep;
                    this.setFont("", "");
                    //this.cell(concepto.getTipoOtroPago() +" " + concepto.getClave()+ " " + concepto.getConcepto() , w[0], "L");
                    
                    this.cell(concepto.getTipoOtroPago(), w[0], "R");
                    this.cell(concepto.getClave(), w[1], "R");
                    this.cell(concepto.getConcepto() , w[2], "L");
                    this.cell("" , w[3], "C");
                    
                    float total = Float.parseFloat(concepto.getImporte());
                    //this.cell("", w[1], "C");
                    this.cell("$ "+ Format.number(total+"",2) , w[4], "R");
                    this.ln();
                }
            } else {
                Deduccion concepto = arrDeducciones1.get(i);
                this.setFont("", "");
                this.setX(w[0] + w[1] + w[2] + w[3] + w[4]);
                //this.cell(concepto.getDTipoPercepcion() +" " + concepto.getDClave()+ " " + concepto.getDConcepto() , w[3], "L");
                
                this.cell(concepto.getDTipoDeduccion(), w[0], "R");
                this.cell(concepto.getDClave(), w[1], "R");
                this.cell(concepto.getDConcepto() , w[2], "L");
                this.cell(concepto.getDUnidad() , w[3], "C");
                //float impgra = Float.parseFloat(Format.number(concepto.getDImporteExento(),2, ".", ""));
                //float impexe = Float.parseFloat(Format.number(concepto.getDImporteGravado(), 2, ".", ""));
                float tot = Float.parseFloat(Format.number(concepto.getDImporte(), 2, ".", ""));
                //this.cell(concepto.getDUnidad(), w[4], "C");
                this.cell("$ "+Format.number(tot+"",2), w[4], "R");
                this.ln();
            }
        }
        this.ln();
        hayConceptos = false;
        this.ypartida = this.getY();
        
        //Fin partidas
        
        //FOOTER
        this.setFont("", "", 6);
        float max = 0, left = this.ypartida;
        if (!hayConceptos) {
            
            this.setXY(0, this.ypartida);
            boolean primero = true;
            boolean primeroOP = true;
            int tconceptos = arrPercepciones2.size();
            int contAdicionales = 0;
            float totalPercepcionesAdicionales = 0;
            float totalDeduccionesAdicionales = 0;
            for (int i = 0; i < tconceptos; i++) {
                Object objPercepciones2 = arrPercepciones2.get(i);
                if (objPercepciones2 instanceof Percepcion) {
                    Percepcion concepto = (Percepcion) objPercepciones2;

                    contAdicionales++;
                    float impgravado = Float.parseFloat(concepto.getPImporteGravado());
                    float impexcento = Float.parseFloat(concepto.getPImporteExento());
                    float total = impgravado + impexcento;
                    totalPercepcionesAdicionales += total;
                }
                if (objPercepciones2 instanceof OtroPago) {
                    OtroPago concepto = (OtroPago) objPercepciones2;

                    contAdicionales++;

                    float total = Float.parseFloat(concepto.getImporte());
                    totalPercepcionesAdicionales += total;

                }

            }
            // Deducciones adicionales
            boolean primeraDeduccion = true;
            int tconceptosDeduccion = arrDeducciones2.size();
            for (int i = 0; i < tconceptosDeduccion; i++) {
                Deduccion concepto = arrDeducciones2.get(i);

                contAdicionales++;

                float total = Float.parseFloat(concepto.getDImporte());
                totalDeduccionesAdicionales += total;

            }

            float totalOtrosPagos = aNom2001Comprobante.getTotales().get(0).getTotalOtrosPagos().isEmpty() ? 0.0f : Float.parseFloat(aNom2001Comprobante.getTotales().get(0).getTotalOtrosPagos()); //RAMON
            
            float totalpexc = aNom2001Comprobante.getTotales().get(0).getPTotalExento().isEmpty() ? 0.0f : Float.parseFloat(aNom2001Comprobante.getTotales().get(0).getPTotalExento()); //RAMON
            float totalpgra = aNom2001Comprobante.getTotales().get(0).getPTotalGravado().isEmpty() ? 0.0f : Float.parseFloat(aNom2001Comprobante.getTotales().get(0).getPTotalGravado()); //RAMON
            float totalp = totalpexc + totalpgra + totalOtrosPagos - totalPercepcionesAdicionales;

            float totald = aNom2001Comprobante.getTotales().get(0).getTotalDeduccion().isEmpty() ? 0.0f : Float.parseFloat(aNom2001Comprobante.getTotales().get(0).getTotalDeduccion()); //RAMON
            //float isr = Float.valueOf(aNom2001Comprobante.getTotales().getDTotalImpuestosRetenidos());
            //totald -= (isr + totalDeduccionesAdicionales);
            BigDecimal total = new BigDecimal(aNom2001Comprobante.getTotales().get(0).getTotal()); //RAMON
            BigDecimal totalPA = new BigDecimal(totalPercepcionesAdicionales);
            BigDecimal totalDA = new BigDecimal(totalDeduccionesAdicionales);
            BigDecimal netoPagado = total.subtract(totalPA.subtract(totalDA));
            this.totalAXO = Format.number(netoPagado.toString(), 2, ".", "");

            this.setXY(w[0] + w[1], this.ypartida);
            this.cell("Total Percepciones Gravado:", w[2], "L", "", 1);
            this.cell("Total Percepciones Exento:", w[2], "L", "", 1);
            this.cell("Total Percepciones:", w[2], "L", "", 1);


            this.setFont("", "");
            this.setXY(w[0] + w[1] + w[2], this.ypartida);
            this.cell("$ "+Format.number(totalpgra + "", 2), w[3], "R", "", 1);
            this.cell("$ "+Format.number(totalpexc + "", 2), w[3], "R", "", 1);
            this.cell("$ "+Format.number(totalp + "", 2), w[3], "R", "", 1);
            
            left = this.getY();
            
            this.setXY(w[0] + w[1] + w[2] + w[3] + w[4]+ w[5] + w[6], this.ypartida);
            this.cell("Total Deducciones:", w[7], "L", "", 1);
            
            this.setXY(w[0] + w[1] + w[2] + w[3] + w[4] + w[5] + w[6] + w[7] + w[8], this.ypartida);
            this.cell("$ "+Format.number(totald + "", 2), w[9], "R", "", 2);
  
            this.setY(left);

            this.cell(NumberToLetterConverter.convertNumberToLetter(Format.number(netoPagado.toString(), 2, ".", ""), "MXN"), w[0] + w[1] + w[2] + w[3] + w[4] + w[5] + w[6] + 40, "C", "1", 0);
            this.cell("Neto Pagado", w[4], "R", "1", 0);
            this.cell("$ "+Format.number(String.valueOf(netoPagado), 2), w[4], "R", "1", 2);
        
            
            
        
        }

        
        max = Math.max(max, this.getY());
        this.setXY(0, max);

        
        this.multiCell("Recibí de " + emisor.getNombre() + " a mi entera y absoluta conformidad las percepciones\n" +
"y deducciones aplicadas a mi salario, así como la cantidad neta que ampara este recibo\n" +
"por lo que no se me adeuda cantidad alguna por los conceptos indicados" , 0, "J");
        
        this.setXY(115, max+8);
        this.line(this.getX(), this.getY()-1, this.getX()+60, this.getY()-1);
        this.cell("FIRMA DEL TRABAJADOR" , 60, "C", "", 2);
        
        this.setTextColor(0, 0, 0);
        this.ln();
        float y_qrcode = this.getY()-2;
        
        this.setY(y_qrcode);

        this.setFont("", "B",6);
        this.setFill(true);
        this.setTextColor(255,255,255);
        this.cell("CADENA ORIGINAL DEL COMPLEMENTO DE CERTIFICACION DIGITAL DEL SAT", 160, "L", "", 1);
        this.setTextColor(0,0,0);
        this.setFill(false);
        this.setFont("", "",5);
        this.multiCell(aTimbreFiscal.getCadenaOriginal(), 160, "L","1");

        
        this.setFont("", "B",6);
        this.setFill(true);
        this.setTextColor(255,255,255);
        this.cell("SELLO DIGITAL DEL SAT", 160, "L", "", 1);
        this.setTextColor(0,0,0);
        this.setFill(false);
        this.setFont("", "",5);
        this.multiCell(aTimbreFiscal.getSelloSAT(), 160, "L","1");

        
        this.setFont("", "B");
        this.setFill(true);
        this.setTextColor(255,255,255);
        this.cell("SELLO DIGITAL DEL EMISOR", 160, "L", "", 1);
        this.setTextColor(0,0,0);
        this.setFill(false);
        this.setFont("", "",5);
        this.multiCell(aTimbreFiscal.getSelloCFD(), 160, "L","1");


        float y1=this.getY();

        this.image(qrcode, 170, y_qrcode + 6.8f , 78);
        this.setFont("", "");
        this.cell("Este es una representación impresa de un comprobante fiscal en CFDI 3.2", 0, "C", "", 1);
        
        //FIN FOOTER
    }
    
    private StringBuffer cargarDato(StringBuffer sb, String dato, String str){
        if (dato != null && !dato.isEmpty())
            sb.append(str).append(dato.trim());
        return sb;
    }
    
    public static void main(String[] args) throws Exception {
        NominaExtPDF12 pdf = new NominaExtPDF12("", "Letter", "mm");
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
}