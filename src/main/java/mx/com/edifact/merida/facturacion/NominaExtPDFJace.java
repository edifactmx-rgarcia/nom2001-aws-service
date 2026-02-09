/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.facturacion;

import Beans.Comprobante;
import mx.com.edifact.nom2001.entity.Emisor;
import Beans.Empleado;
import Beans.N9000;
import Beans.TimbreFiscal;
import com.lowagie.text.DocumentException;
import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import mx.com.edifact.merida.utilerias.Format;
import mx.com.edifact.merida.utilerias.JPDF;
import mx.com.edifact.merida.utilerias.NumberToLetterConverter;
import mx.com.edifact.merida.utilerias.Parametros;

/**
 *
 * @author robinsongarcia
 */
public class NominaExtPDFJace extends JPDF {
    
    private Comprobante aNom2001Comprobante;
    private byte[] qrcode;
    private TimbreFiscal aTimbreFiscal;
    private Emisor emisor;
    private Empleado empleado;
    private String leyendaTemporal;

    public void setLeyendaTemporal(String leyendaTemporal) {
        this.leyendaTemporal = leyendaTemporal;
    }
    
    public NominaExtPDFJace(String orientation, String format, String unit) {
        super(orientation, format, unit);
    }
    
    public NominaExtPDFJace(){
        super();
    }
    
    public void setData(Comprobante aNom2001Comprobante, Emisor emisor, TimbreFiscal aTimbreFiscal, InputStream qrcode){
        this.aNom2001Comprobante = aNom2001Comprobante;
        this.emisor = emisor;
        this.aTimbreFiscal = aTimbreFiscal;
        try {
            this.qrcode = qrcode.readAllBytes();
        } catch (IOException ex) {
        }
        this.empleado = aNom2001Comprobante.getEmpleado();
    }
    
    public void setData(Comprobante aNom2001Comprobante, Emisor emisor, TimbreFiscal aTimbreFiscal, byte[] qrcode){
        this.aNom2001Comprobante = aNom2001Comprobante;
        this.emisor = emisor;
        this.aTimbreFiscal = aTimbreFiscal;
        this.qrcode = qrcode;
        this.empleado = aNom2001Comprobante.getEmpleado();
    }
    
    
    @Override
    public void header() throws DocumentException {
        this.setFont("", "B", 16);
        this.cell("Recibo de Alimentos", 140, "L", "B", 2);
        
        this.logo(emisor.getLogo(), 150, 10);
        
        this.ln(4);
        this.setFont("", "B", 9);
        this.cell(emisor.getNombre(), 120, "L", "0", 2);
        this.setFont("", "", 9);
        this.cell(emisor.getRFC(), 120, "L", "0", 2);
        
        this.ln(2);
        this.setFont("", "B", 7);
        this.cell("DOMICILIO FISCAL:", 120, "L", "0", 2);
        this.ln(1);
        this.setFont("", "", 6);
        this.multiCell("CALLE " + emisor.getCalle() + " " + emisor.getNoExterior() + " " + emisor.getNoInterior() + "\n"
                + "COLONIA " + emisor.getColonia() + " C.P. " + emisor.getCodigoPostal() + "\n"
                + emisor.getMunicipio() + ", " + emisor.getEstado(), 120, "L", "0");
        this.ln(1);
        this.setFont("", "B", 7);
        this.cell("REGIMEN FISCAL:" + getRegimenFiscal(emisor.getRegimenfiscal()), 120, "L", "0", 2);
        
        this.setXY(7, this.getY() + 15);
        this.setTextColor(Color.RED);
        this.cell("SERIE: " +  aNom2001Comprobante.getEmision().getSerie() + "   FOLIO: " + aNom2001Comprobante.getEmision().getFolio());
        this.ln();
        this.setXY(7, this.getY()   );
        this.setTextColor(Color.BLACK);
        this.cell("SOCIO INDUSTRIAL: " + empleado.getNumEmpleado() +  " - " + empleado.getNombreEmpleado(), 120, "L", "0", 2);
        
        this.setXY(30, this.getY() + 3);
        this.setFont("", "", 7);
        this.cell("   RFC: " + empleado.getRfcEmpleado(), 60, "L", "0", 1);
        this.cell("CURP: " + empleado.getCURP(), 60, "L", "0", 0);
        
        this.cell("PERIODO  DEL " + Format.date(empleado.getFechaInicialPago(), "dd/MM/yyyy") + " AL " + Format.date(empleado.getFechaFinalPago(), "dd/MM/yyyy"), 0, "R", "0", 2);
        
    }
    
    @Override
    public void body() {
        this.setXY(24, this.getY() + 15);
        this.setFont("", "", 7);
        String total = aNom2001Comprobante.getTotales().get(0).getTotal(); //RAMON
        this.multiCell("RECIBÍ DE LA SOCIEDAD DENOMINADA " + emisor.getNombre() + ", EN MI CARACTER DE SOCIO INDUSTRIAL, LA CANTIDAD NETA DE " + total + " (*** " + NumberToLetterConverter.convertNumberToLetter(Format.number(total, 2, ".", ""), "M.N.") + " ***) POR CONCEPTO DE ALIMENTOS COMO LO ESTABLECE EL CODIGO CIVIL DEL ESTADO DE YUCATAN Y CONFORME A LAS DISPOSICIONES ESTATUTARIAS DE ESTA SOCIEDAD.", 140, "J", "0");
        this.ln(20);
        this.cell(emisor.getMunicipio() + ", " + emisor.getEstado() + " - " + Format.date(empleado.getFechaPago(), "dd/MM/yyyy") , 0, "C", "0", 2);
        this.ln(2);
        this.cell("Recibí", 0, "C", "0", 2);
        this.ln(20);
        this.cell("NOMBRE Y FIRMA DEL SOCIO", 0, "C", "0", 2);
        this.ln(30);
        this.setFont("", "B", 7);
        this.cell("EROGACIÓN A TRAVÉS DE TERCERO, CONFORME AL ARTÍCULO 41 DEL REGLAMENTO DE LA LEY DEL IMPUESTO SOBRE LA RENTA", 0, "C", "0", 2);
        
    }
    
    @Override
    public void footer() {
        TimbreFiscal timbreFiscal = aTimbreFiscal;
        
        this.setY(-120);
        this.setFont("", "B", 7);
        this.cell("FECHA Y HORA DE CERTIFICACION: " + timbreFiscal.getFechaTimbrado(), 0, "L", "0", 2);
        this.ln(5);
        this.cell("FOLIO FISCAL: " + timbreFiscal.getUUID(), 0, "L", "0", 2);
        this.ln(5);
        this.cell("CERTIFICADO DEL SAT: " + timbreFiscal.getNoCertificadoSAT(), 0, "L", "0", 2);
        this.ln(5);
        this.cell("SELLO DIGITAL DEL EMISOR:", 0, "L", "0", 2);
        this.ln(2);
        
        this.setFont("", "", 6);
        this.multiCell(timbreFiscal.getSelloCFD(), 0, "L", "0");
        this.ln(2);
        
        this.setFont("", "B", 7);
        this.cell("SELLO DIGITAL DEL SAT:", 0, "L", "0", 2);
        this.ln(2);
        
        this.setFont("", "", 6);
        this.multiCell(timbreFiscal.getSelloSAT(), 0, "L", "0");
        this.ln(2);
        
        this.setFont("", "B", 7);
        this.cell("CADENA ORIGINAL:", 0, "L", "0", 2);
        this.ln(2);
        
        this.setFont("", "", 6);
        this.multiCell(timbreFiscal.getCadenaOriginal(), 0, "L", "0");
        this.ln(2);
        
        float y_qrcode = this.getY() + 5;
        this.image(qrcode, 7, y_qrcode + 6.8f , 78);
        this.image(Parametros.getInstance().getWorkDir() + File.separator + "CIF_jace.jpg", 47, y_qrcode + 12f, 50);
        
        this.setXY(45, y_qrcode);
        boolean leyendasFiscalesTemporal = aNom2001Comprobante.getEmision().isLeyendasFiscalesTemporal();
        if (leyendasFiscalesTemporal && this.leyendaTemporal != null && !this.leyendaTemporal.isEmpty()) {
            this.multiCell(this.leyendaTemporal, 100, "J");
        }
        this.setY(-20);
        this.setFont("", "B", 7);
        this.cell("ESTE DOCUMENTO ES UNA REPRESENTACION IMPRESA DE UN CFDI", 0, "C", "0", 2);
    }
    
    public static void main(String[] args) throws Exception {
        NominaExtPDFJace pdf = new NominaExtPDFJace("", "Letter", "mm");
        pdf.createPDF("factura.pdf");
        pdf.setMargin(5, 10, 5);
        pdf.addFont("fonts/LiberationSans-Regular.ttf", "LiberationSans");
        pdf.setFont("LiberationSans", "", 12);
        pdf.addPage();
        pdf.body();
        pdf.closePDF();
    }
    
    private String getRegimenFiscal(String code) {
        Map<String, String> regimenFiscal = new HashMap<>();
        
        regimenFiscal.put("601", "601 GENERAL DE LEY PERSONAS MORALES");
        regimenFiscal.put("603", "603 PERSONAS MORALES CON FINES NO LUCRATIVOS");
        regimenFiscal.put("605", "605 SUELDOS Y SALARIOS E INGRESOS ASIMILADOS A SALARIOS");
        regimenFiscal.put("606", "606 ARRENDAMIENTO");
        regimenFiscal.put("608", "608 DEMÁS INGRESOS");
        regimenFiscal.put("609", "609 CONSOLIDACIÓN");
        regimenFiscal.put("610", "610 RESIDENTES EN EL EXTRANJERO SIN ESTABLECIMIENTO PERMANENTE EN MÉXICO");
        regimenFiscal.put("611", "611 INGRESOS POR DIVIDENDOS (SOCIOS Y ACCIONISTAS)");
        regimenFiscal.put("612", "612 PERSONAS FÍSICAS CON ACTIVIDADES EMPRESARIALES Y PROFESIONALES");
        regimenFiscal.put("614", "614 INGRESOS POR INTERESES");
        regimenFiscal.put("616", "616 SIN OBLIGACIONES FISCALES");
        regimenFiscal.put("620", "620 SOCIEDADES COOPERATIVAS DE PRODUCCIÓN QUE OPTAN POR DIFERIR SUS INGRESOS");
        regimenFiscal.put("621", "621 INCORPORACIÓN FISCAL");
        regimenFiscal.put("622", "622 ACTIVIDADES AGRÍCOLAS, GANADERAS, SILVÍCOLAS Y PESQUERAS");
        regimenFiscal.put("623", "623 OPCIONAL PARA GRUPOS DE SOCIEDADES");
        regimenFiscal.put("624", "624 COORDINADOS");
        regimenFiscal.put("628", "628 HIDROCARBUROS");
        regimenFiscal.put("607", "607 RÉGIMEN DE ENAJENACIÓN O ADQUISICIÓN DE BIENES");
        regimenFiscal.put("629", "629 DE LOS REGÍMENES FISCALES PREFERENTES Y DE LAS EMPRESAS MULTINACIONALES");
        regimenFiscal.put("630", "630 ENAJENACIÓN DE ACCIONES EN BOLSA DE VALORES");
        regimenFiscal.put("615", "615 RÉGIMEN DE LOS INGRESOS POR OBTENCIÓN DE PREMIOS");
        
        return regimenFiscal.containsKey(code) ? regimenFiscal.get(code) : code;
    }
}
