package mx.com.edifact.nom2001.xml.builder;

import Beans.ConsultaHoraBO;
import Beans.Emision;
import Beans.Empleado;
import Beans.ExpedidoEn;
import java.math.BigDecimal;
import java.util.List;
import mx.com.edifact.merida.utilerias.ConsultaHora;
import mx.com.edifact.nom2001.entity.Emisor;
import mx.com.edifact.nom2001.xml.util.CfdiValueUtils;
import mx.gob.sat.cfd._4.Comprobante;
import mx.gob.sat.cfd._4.ObjectFactory;
import mx.gob.sat.sitio_internet.cfd.catalogos.CMetodoPago;
import mx.gob.sat.sitio_internet.cfd.catalogos.CMoneda;
import mx.gob.sat.sitio_internet.cfd.catalogos.CTipoDeComprobante;
import mx.gob.sat.sitio_internet.cfd.catalogos.CUsoCFDI;

/**
 *
 * @author rgarcia
 */
public class ComprobanteBuilder {
    
    private final ObjectFactory factory = new ObjectFactory();
    
    public Comprobante build(Emisor emisorBO, Beans.Comprobante bComprobante) {
        Comprobante comprobante = factory.createComprobante();
        
        Emision emision = bComprobante.getEmision();
        //Totales totales = bComprobante.getTotales().get(0); //RAMON
        BigDecimal subtotal = new  BigDecimal(0);
        BigDecimal descuento = new  BigDecimal(0);
        BigDecimal total = new  BigDecimal(0);
        
        for (int i = 0; i < bComprobante.getTotales().size(); i++) {
            subtotal = subtotal.add(CfdiValueUtils.getDecimal(bComprobante.getTotales().get(i).getSubtotal()));
            BigDecimal descuentoTemp = CfdiValueUtils.getDecimal(bComprobante.getTotales().get(i).getDescuento());
            if (descuentoTemp != null)
                descuento = descuento.add(descuentoTemp);
        }
        total=total.add(subtotal);
        
        // Completar información de totales
        bComprobante.setSubtotal(subtotal.toString());
        bComprobante.setDescuento(descuento.toString());
        bComprobante.setTotal(total.toString());
        
        ObjectFactory factory = new ObjectFactory();
        
        //Nodo comprobante
        comprobante.setVersion("4.0");
        comprobante.setSerie(CfdiValueUtils.getString(emision.getSerie()));
        comprobante.setFolio(CfdiValueUtils.getString(emision.getFolio()));
        comprobante.setNoCertificado(CfdiValueUtils.getString(emisorBO.getCsd().getSerial()));
        comprobante.setCertificado(CfdiValueUtils.getString(emisorBO.getCsd().getCertificate()));
        comprobante.setTipoDeComprobante(CTipoDeComprobante.N);
        
        comprobante.setSubTotal(subtotal);
        comprobante.setDescuento(CfdiValueUtils.getDecimalDiffCero(descuento.toString()));
        comprobante.setMoneda(CMoneda.MXN);
        comprobante.setTotal(total.subtract(descuento));
        
        comprobante.setMetodoPago(CMetodoPago.PUE);
        comprobante.setExportacion("01");
        
        String lugarExpedicion;
        ExpedidoEn expedidoEn = bComprobante.getExpedidoEn();
        if (expedidoEn != null && !expedidoEn.getCodigopostal().isEmpty()) {
            lugarExpedicion = expedidoEn.getCodigopostal();
        } else {
            lugarExpedicion = emisorBO.getCodigoPostal();
        }
        emisorBO.setLugarExpedicion(lugarExpedicion);
        comprobante.setLugarExpedicion(CfdiValueUtils.getString(lugarExpedicion));
        
        // Se hace un reemplazo de la fecha de emisión con respecto al lugar de expedición
        try {
            ConsultaHora consultaHora = new ConsultaHora(lugarExpedicion, emision.getFechaEmision());
            ConsultaHoraBO obtenerHora = consultaHora.obtener();
            if (obtenerHora != null) {
                comprobante.setFecha( CfdiValueUtils.getDate(obtenerHora.getFecha()) );
            } else {
                throw new Exception("Error al consultar la fecha: " + consultaHora.getError());
            }
        } catch (Exception ex) {
            comprobante.setFecha( CfdiValueUtils.getDate(emision.getFechaEmision()) );
        }
        
        //Atributo confirmación
        comprobante.setConfirmacion(CfdiValueUtils.getString(emision.getConfirmacion()));
        
        // Nodo CfdiRelacionados
        List<String> listaCfdiRelacionados = bComprobante.getListaCfdiRelacionados();
        if (!listaCfdiRelacionados.isEmpty()) {
            Comprobante.CfdiRelacionados comprobanteCfdiRelacionados = factory.createComprobanteCfdiRelacionados();
            comprobante.getCfdiRelacionados().add(comprobanteCfdiRelacionados);
            comprobanteCfdiRelacionados.setTipoRelacion("04");
            
            for (String uuid : listaCfdiRelacionados) {
                Comprobante.CfdiRelacionados.CfdiRelacionado cfdiRelacionado = factory.createComprobanteCfdiRelacionadosCfdiRelacionado();
                comprobanteCfdiRelacionados.getCfdiRelacionado().add(cfdiRelacionado);
                cfdiRelacionado.setUUID(CfdiValueUtils.getString(uuid));
            }
        }
        
        //Nodo emisor
        Comprobante.Emisor emisor = factory.createComprobanteEmisor();
        emisor.setRfc(CfdiValueUtils.getString(emisorBO.getRFC()));
        emisor.setNombre(CfdiValueUtils.getString(emisorBO.getNombre()));
        //RegimenFiscal
        emisor.setRegimenFiscal(CfdiValueUtils.getString(emisorBO.getRegimenfiscal()));
        comprobante.setEmisor(emisor);
        
        // Nodo receptor
        Empleado receptorBO = bComprobante.getEmpleado();
        Comprobante.Receptor receptor = factory.createComprobanteReceptor();
        receptor.setRfc(CfdiValueUtils.getString(receptorBO.getRfcEmpleado()));
        receptor.setNombre(CfdiValueUtils.getString(receptorBO.getNombreEmpleado()));
        receptor.setDomicilioFiscalReceptor(CfdiValueUtils.getString(receptorBO.getCodigoPostal()));
        receptor.setRegimenFiscalReceptor("605");
        receptor.setUsoCFDI(CUsoCFDI.CN_01);
        comprobante.setReceptor(receptor);
        
        //Nodo Conceptos
        Comprobante.Conceptos conceptos = factory.createComprobanteConceptos();
        Comprobante.Conceptos.Concepto concepto = factory.createComprobanteConceptosConcepto();
        
        concepto.setClaveProdServ("84111505");
        concepto.setNoIdentificacion(null);
        concepto.setCantidad(CfdiValueUtils.getDecimal("1"));
        concepto.setClaveUnidad("ACT");
        concepto.setUnidad(null);
        concepto.setDescripcion("Pago de nómina");
        concepto.setValorUnitario(subtotal);
        concepto.setImporte(subtotal);
        concepto.setDescuento(CfdiValueUtils.getDecimalDiffCero(descuento.toString()));
        concepto.setObjetoImp("01");
        
        conceptos.getConcepto().add(concepto);
        comprobante.setConceptos(conceptos);
        
        return comprobante;
    }
}
