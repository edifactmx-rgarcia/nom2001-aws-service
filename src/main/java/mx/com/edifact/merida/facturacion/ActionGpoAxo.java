/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package mx.com.edifact.merida.facturacion;

import Beans.Conceptos;
import Beans.Deduccion;
import Beans.Emision;
import mx.com.edifact.nom2001.entity.Emisor;
import Beans.Empleado;
import Beans.N9000;
import Beans.Percepcion;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import mx.com.edifact.merida.utilerias.Format;
import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
/**
 *
 * @author LuisSulu
 */
public class ActionGpoAxo {
    private N9000 n9000;
    private Emisor emisor;
    private int idReceptor = 0;
    private int idCotizacion = 0;
    private String sqlReceptor;
    private String sqlCotizacion;
    private String sqlCotRegistro;
    private String sqlConcepto;
    private String sqlTotEandG;
    Logger log = Logger.getLogger(ActionGpoAxo.class);
    
    private static final String URL_GPO_AXO = "https://recibosdenomina.grupoaxo.com/gpoaxo/request/xml/";
    
    public ActionGpoAxo(N9000 n9000,Emisor emisor){
        this.n9000 = n9000;
        this.emisor = emisor;
    }
    
     public void generarObjt(String totalNeto){
        try {
            receptor();
            cotizacion(totalNeto);
            cotregistro();
            concepto();
            totExGr();
        } catch (Exception ex) {
            log.error("AXO. No se pudo enviar la petición del empleado "
                    + n9000.getComprobante().getEmpleado().getRfcEmpleado(), ex);
        }
    }
    
    private void receptor(){
        JSONObject receptor = new JSONObject();
        Empleado empleado = n9000.getComprobante().getEmpleado();
        receptor.put("rfc", empleado.getRfcEmpleado());
        receptor.put("clave_receptor", empleado.getRfcEmpleado());
        receptor.put("nombre", empleado.getNombreEmpleado());
        receptor.put("calle", empleado.getCalle());
        receptor.put("noexterior", empleado.getNumeroExterior());
        receptor.put("nointerior", empleado.getNumeroInterior());
        receptor.put("colonia", empleado.getColonia());
        receptor.put("localidad", empleado.getLocalidad());
        receptor.put("municipio", empleado.getMunicipio());
        receptor.put("estado", empleado.getEstado());
        receptor.put("pais", empleado.getPais());
        receptor.put("codigopostal", empleado.getCodigoPostal());
        receptor.put("email", empleado.getEmail());
        receptor.put("num_empleado", empleado.getNumEmpleado());
        sqlReceptor = receptor.toJSONString();
 
    }
    
    private void cotizacion(String TotalNeto){    
        JSONObject cotizacion = new JSONObject();
        Emision emision = n9000.getComprobante().getEmision();
        cotizacion.put("serie", emision.getSerie());
        cotizacion.put("folio", emision.getFolio());
        cotizacion.put("fecha", emision.getFechaEmision());
        cotizacion.put("formadepago", "PAGO EN UNA SOLA EXHIBICION");
        cotizacion.put("condicionesdepago", "");
        cotizacion.put("subtotal", Double.valueOf(n9000.getComprobante().getTotales().get(0).getSubtotal())); //RAMON
        cotizacion.put("iva", null != null ? Double.valueOf(0.0d) : 0.0d);
        cotizacion.put("pctiva", 0.0d);
        cotizacion.put("descuento",  Double.valueOf(n9000.getComprobante().getTotales().get(0).getDescuento())); //RAMON
        cotizacion.put("motivodescuento", "Deducciones nomina");
        cotizacion.put("tipocambio", 1.0000d);
        cotizacion.put("moneda", "MXN");
        cotizacion.put("total", Double.valueOf(TotalNeto));
        cotizacion.put("tipodecomprobante", "egreso");
        cotizacion.put("metododepago", defmdpago(n9000.getComprobante().getEmpleado().getBanco()));
        cotizacion.put("lugarexpedicion", emisor.getEstado() + ", " + emisor.getPais());
        cotizacion.put("numctapago", "NO IDENTIFICADO");
        cotizacion.put("regimenfiscal", emisor.getRegimenfiscal());
        
        sqlCotizacion = cotizacion.toJSONString();
                
    }
    
     private void concepto(){  
         JSONObject concepto = new JSONObject();
         
         concepto.put("cantidad", "1");
         concepto.put("unidad", "Servicio");
         concepto.put("noidentificacion", "");
         concepto.put("descripcion", n9000.getComprobante().getTotales().get(0).getLotedenomina()); //RAMON
         concepto.put("valorunitario", Double.valueOf(n9000.getComprobante().getTotales().get(0).getSubtotal())); //RAMON
         concepto.put("importe", Double.valueOf(n9000.getComprobante().getTotales().get(0).getSubtotal())); //RAMON
         
         sqlConcepto = concepto.toJSONString();
     }
    
    private void cotregistro(){ 
         JSONObject cotregistro = new JSONObject();
         
         cotregistro.put("version", "3.2");
         cotregistro.put("fecha", n9000.getTimbreFiscal().getFechaTimbrado());
         cotregistro.put("nocertificado", emisor.getCsd().getSerial());
         cotregistro.put("sello", n9000.getTimbreFiscal().getSelloCFD());
         cotregistro.put("certificado", emisor.getCsd().getCertificate());
         cotregistro.put("uuid", n9000.getTimbreFiscal().getUUID());
         cotregistro.put("nocertificadosat", n9000.getTimbreFiscal().getNoCertificadoSAT());
         cotregistro.put("sellosat", n9000.getTimbreFiscal().getSelloSAT());
         cotregistro.put("fechatimbrado", n9000.getTimbreFiscal().getFechaTimbrado());
         cotregistro.put("cadenaoriginal", n9000.getTimbreFiscal().getCadenaOriginal());
         cotregistro.put("estatus", emisor.getUrlTimbrado().equals("PRODUCCION") ? "1" : "0");
         cotregistro.put("enviado", "N");
         cotregistro.put("cancelado", "N");
        
         sqlCotRegistro = cotregistro.toJSONString();
     }
    
    private void totExGr(){
        Conceptos conceptos = n9000.getComprobante().getConceptos().get(0); //RAMON
        double totPExento = 0.0;
        double totPGravado = 0.0;
        double totIsr = 0.0;
        StringBuilder pUnidad = new StringBuilder();
        List<Percepcion> percepciones = conceptos.getPercepciones().getPercepcion();
        int totalPercepciones = percepciones.size();
        for (int i = 0; i < totalPercepciones; i++)
        {
            double pImporteExento = Double.parseDouble(percepciones.get(i).getPImporteExento());
            double pImporteGravado = Double.parseDouble(percepciones.get(i).getPImporteGravado());
           // percepciones.get(i).getHImportePagado();
            totPExento += pImporteExento;
            totPGravado += pImporteGravado;
        }
        

         JSONObject totEandG = new JSONObject();
         
         totEandG.put("totPE", totPExento);
         totEandG.put("totPG", totPGravado);
         if (n9000.getComprobante().getTotales().get(0).getTipoNomina() == null) { //RAMON
             totEandG.put("isr", n9000.getComprobante().getTotales().get(0).getIsr()); //RAMON
         }else{
             /* INICIO Deducciones */
            List<Deduccion> deducciones = conceptos.getListaDeducciones();
            int totalDeducciones = deducciones.size();
            for (int i = 0; i < totalDeducciones; i++)
            {
                String tipo = deducciones.get(i).getDTipoDeduccion();
                if(tipo.equals("002")){
                    double pImporte = Double.parseDouble(deducciones.get(i).getDImporte());
                    // percepciones.get(i).getHImportePagado();
                     totIsr += pImporte;
                }
                
            }
            /* FIN Deducciones */
             totEandG.put("isr", totIsr);
         }
         totEandG.put("periodo", "Periodo del: "+Format.date(n9000.getComprobante().getEmpleado().getFechaInicialPago(), "dd-MM-yyyy")+" al: "+Format.date(n9000.getComprobante().getEmpleado().getFechaFinalPago(), "dd-MM-yyyy"));
        
         sqlTotEandG = totEandG.toJSONString();
     }
    
    public int sendFileHttp(String base64XML, String base64PDF, String UUID, String fechaTim, String Rfc){
        int valor = 0;
        try {
            //System.out.println(sqlReceptor);
            //System.out.println(sqlConcepto);
            //System.out.println(sqlCotizacion);
            //System.out.println(sqlCotRegistro);
            //String urlCadena = Parametros.parametros.getProperty("wsArchivos");
            //URL url= new URL(urlCadena+"/"+Rfc+"/"+ UUID);
            
//            URL url = new URL("http://108.166.39.210:8080/gpoaxo/request/xml/"+Rfc+"/" + UUID);
            URL url = new URL(URL_GPO_AXO + Rfc + "/" + UUID);
            //URL url = new URL("http://localhost/~Luissulu/gpoaxo/request/xml/"+Rfc+"/" + UUID);
            String urlParameters = "fecha="+fechaTim+"&xml="+URLEncoder.encode(base64XML,"UTF-8")+"&pdf="+URLEncoder.encode(base64PDF,"UTF-8")+"&receptor="+sqlReceptor+"&cotizacion="+sqlCotizacion+"&concepto="+sqlConcepto+"&cotregistro="+sqlCotRegistro+"&totge="+sqlTotEandG;
            //String urlParameters = "fecha="+fechaTim+"&receptor="+sqlReceptor+"&xml="+"&pdf=";
            
            //log.info(urlParameters);
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.setRequestProperty("Authorization", "Basic "+this.getB64("usuario:Master100."));
            connection.setRequestProperty("User-Agent", "lsulu/1.0");
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);

            DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
            wr.writeBytes(urlParameters);
            wr.flush();
            wr.close();

            int responseCode = connection.getResponseCode();

            if(responseCode==200){
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuffer response = new StringBuffer();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                log.info(response.toString());
            }
        } catch (MalformedURLException | UnsupportedEncodingException e) {
            //Log.getInstance().set("error").write(e.getMessage(),this.getClass().getName());
            log.info(e.getMessage());
        } catch (IOException e) {
            // Log.getInstance().set("error").write(e.getMessage(),this.getClass().getName());
            log.info(e.getMessage());
        }
        return valor;
    }
    
    private String getB64(String Valor) {
        String  retvalor = Base64.encodeBase64String(Valor.getBytes(StandardCharsets.UTF_8));
        //Base64.encode(Valor.getBytes()).toString(); //To change body of generated methods, choose Tools | Templates.
        return retvalor;
    }
    private String defmdpago(String banco) {
        String metodoDePago = "NO IDENTIFICADO";
        if (banco != null && !banco.trim().equals("")) 
            metodoDePago = "TRANSFERENCIA BANCARIA";
        return metodoDePago;
    }
}
