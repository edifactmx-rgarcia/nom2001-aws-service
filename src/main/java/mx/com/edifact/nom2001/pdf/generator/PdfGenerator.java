package mx.com.edifact.nom2001.pdf.generator;

import Beans.Comprobante;
import Beans.Conceptos;
import Beans.Percepcion;
import Beans.TimbreFiscal;
import Beans.Totales;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfPTable;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;
import mx.com.edifact.merida.facturacion.NominaExtPDF12;
import mx.com.edifact.merida.facturacion.NominaExtPDF12_2;
import mx.com.edifact.merida.facturacion.NominaExtPDFJace;
import mx.com.edifact.merida.facturacion.PDFNominaProa;
import mx.com.edifact.merida.utilerias.Utils;
import mx.com.edifact.nom2001.entity.Emisor;

/**
 *
 * @author rgarcia
 */
public class PdfGenerator {
    
    public ByteArrayOutputStream createPdf (Emisor aEmisorEntity, 
            Comprobante aNom2001Comprobante, 
            TimbreFiscal aTimbreFiscal, 
            byte[] nQrCode) {
        String[] rfcGpoIntercam = {"IFO9409288P6","ISE010920PDA","ATI940216V37","IAS061003HI3","IAP101028JI3","ICB061106G80","IBI061030GD4","COM0410285B5","GIN1003041G9","QSB1205281J3","ITO1007059L2","EPO1605318U9","LSP150422AJ3","VBE1808069P3","IPR100514TUA","CRE1902014M6","DCO9305206Y2"};
        String[] rfcGpoProa = {"LMC741212JN6", "URA930831KB3", "LMU010112UV5", "PPE9805222M1", "RIE060628HD6", "IVD920810GU2"};
        
        // Fusionar los elementos conceptos antes de formar el PDF
        
        List<Conceptos> listaConceptos = aNom2001Comprobante.getConceptos();
        int totalListaConceptos = listaConceptos.size();
        if (totalListaConceptos > 1) {
            for (int i = 1; i < totalListaConceptos; i++) {
                Conceptos conceptos = listaConceptos.get(i);
                List<Percepcion> listaPercepciones = conceptos.getPercepciones().getPercepcion();
                listaConceptos.get(0).getPercepciones().getPercepcion().addAll(listaPercepciones);
            }
        }
        
        //Fusionar totales
        List<Totales> listaTotales = aNom2001Comprobante.getTotales();
        int totalListaTotales = listaTotales.size();
        if (totalListaTotales > 1) {
            for (int i = 1; i < totalListaTotales; i++) {
                Totales totales = listaTotales.get(i);
                Totales totalesControl = listaTotales.get(0);
                totalesControl.setSubtotal(new BigDecimal(totalesControl.getSubtotal()).add(new BigDecimal(totales.getSubtotal())).toString());
                totalesControl.setDescuento(new BigDecimal(totalesControl.getDescuento()).add(new BigDecimal(totales.getDescuento())).toString());
                totalesControl.setTotal(new BigDecimal(totalesControl.getTotal()).add(new BigDecimal(totales.getTotal())).toString());
                totalesControl.setTotalDeduccion(new BigDecimal(totalesControl.getTotalDeduccion()).add(new BigDecimal(totales.getTotalDeduccion())).toString());
                totalesControl.setTotalOtrasDeducciones(new BigDecimal(totalesControl.getTotalOtrasDeducciones()).add(new BigDecimal(totales.getTotalOtrasDeducciones())).toString());
                totalesControl.setTotalOtrosPagos(new BigDecimal(totalesControl.getTotalOtrosPagos()).add(new BigDecimal(totales.getTotalOtrosPagos())).toString());
                totalesControl.setTotalPercepcion(new BigDecimal(totalesControl.getTotalPercepcion()).add(new BigDecimal(totales.getTotalPercepcion())).toString());
                totalesControl.setPTotalGravado(new BigDecimal(totalesControl.getPTotalGravado()).add(new BigDecimal(totales.getPTotalGravado())).toString());
                totalesControl.setPTotalExento(new BigDecimal(totalesControl.getPTotalExento()).add(new BigDecimal(totales.getPTotalExento())).toString());
                totalesControl.setPTotalSueldos(new BigDecimal(totalesControl.getPTotalSueldos()).add(new BigDecimal(totales.getPTotalSueldos())).toString());
                totalesControl.setDTotalImpuestosRetenidos(new BigDecimal(totalesControl.getDTotalImpuestosRetenidos()).add(new BigDecimal(totales.getDTotalImpuestosRetenidos())).toString());
            }
        }

        String sRfcEmpresa = aEmisorEntity.getRFC();
        try {
            if (aNom2001Comprobante.getEmision().isLeyendasFiscales()) {
                NominaExtPDFJace pdf = new NominaExtPDFJace("", "Letter", "mm"); 
                pdf.createPDF();
                pdf.setMargin(10, 10, 10);
                pdf.addFont(getClass().getResource("/fonts/LiberationSans-Regular.ttf").toString(), "LiberationSans");
                pdf.setFont("LiberationSans", "", 12);
                pdf.setData(aNom2001Comprobante, aEmisorEntity, aTimbreFiscal, nQrCode);
                pdf.setLeyendaTemporal(aNom2001Comprobante.getEmision().getLeyenda());
                pdf.addPage();
                pdf.setPageBreak(10);
                pdf.body();
                return pdf.getPDF();
            }
            
            if (sRfcEmpresa.equals("MFA840320DX0")) {
                NominaExtPDF12_2 pdf = new NominaExtPDF12_2("", "Letter", "mm");
                pdf.createPDF();
                pdf.setMargin(10, 10, 10);
                pdf.addFont(getClass().getResource("/fonts/LiberationSans-Regular.ttf").toString(), "LiberationSans");
                pdf.setFont("LiberationSans", "", 12);
                pdf.setData(aNom2001Comprobante, aEmisorEntity, aTimbreFiscal, nQrCode);
                pdf.addPage();
                //pdf.setPageBreak(102);
                pdf.body();
                PdfPTable table = pdf.numberOfPage("", Element.ALIGN_CENTER);
                // this.totalAXO = pdf.getTotalAXO();
                return pdf.getPDF(table, "footer");
            }
            
            // PDF para grupo intercam
            if (Utils.strInArray(sRfcEmpresa, rfcGpoIntercam)) {
                float pageBreak = 132;
                float bottom = 274 - pageBreak;
                NominaExtPDF12 pdf = new NominaExtPDF12("", "Letter", "mm");
                pdf.createPDF();
                pdf.setMargin(10, 10, 10);
                pdf.addFont(getClass().getResource("/fonts/LiberationSans-Regular.ttf").toString(), "LiberationSans");
                pdf.setFont("LiberationSans", "", 12);
                pdf.setData(aNom2001Comprobante, aEmisorEntity, aTimbreFiscal, nQrCode);
                pdf.setBottom(bottom);
                pdf.addPage();
                pdf.setPageBreak(pageBreak);
                pdf.body();
                PdfPTable table = pdf.numberOfPage("Página %d de %d", Element.ALIGN_CENTER);
                ByteArrayOutputStream pdfGenrado = pdf.getPDF(table, "footer");
                // this.totalAXO = pdf.getTotalAXO();
                return pdfGenrado;
            }
            
            // PDF para grupo PROA
            if (Utils.strInArray(sRfcEmpresa, rfcGpoProa)) {
                float pageBreak = 132;
                float bottom = 274 - pageBreak;
                PDFNominaProa pdf = new PDFNominaProa("", "Letter", "mm");
                pdf.createPDF();
                pdf.setMargin(10, 10, 10);
                pdf.addFont(getClass().getResource("/fonts/LiberationSans-Regular.ttf").toString(), "LiberationSans");
                pdf.setFont("LiberationSans", "", 12);
                pdf.setData(aNom2001Comprobante, aEmisorEntity, aTimbreFiscal, nQrCode);
                pdf.setBottom(bottom);
                pdf.addPage();
                pdf.setPageBreak(pageBreak);
                pdf.body();
                PdfPTable table = pdf.numberOfPage("Página %d de %d", Element.ALIGN_CENTER);
                ByteArrayOutputStream pdfGenrado = pdf.getPDF(table, "footer");
                // this.totalAXO = pdf.getTotalAXO();
                return pdfGenrado;
            }
            
            {
                NominaExtPDF12 pdf = new NominaExtPDF12("", "Letter", "mm");
                pdf.createPDF();
                pdf.setMargin(10, 10, 10);
                pdf.addFont(getClass().getResource("/fonts/LiberationSans-Regular.ttf").toString(), "LiberationSans");
                pdf.setFont("LiberationSans", "", 12);
                pdf.setData(aNom2001Comprobante, aEmisorEntity, aTimbreFiscal, nQrCode);
                pdf.addPage();
                pdf.setPageBreak(122);
                pdf.body();
                PdfPTable table = pdf.numberOfPage("Página %d de %d", Element.ALIGN_CENTER);
                ByteArrayOutputStream pdfOutputStream = pdf.getPDF(table, "footer");
                // this.totalAXO = pdf.getTotalAXO();
                return pdfOutputStream;
            }
        } catch (Exception ex) {
            throw new RuntimeException("Error al generar el PDF: " + ex.getMessage());
        }
    }
}
