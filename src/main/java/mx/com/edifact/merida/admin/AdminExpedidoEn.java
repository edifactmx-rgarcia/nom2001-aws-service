package mx.com.edifact.merida.admin;

import Beans.ExpedidoEn;
import java.sql.ResultSet;
import java.sql.SQLException;
import mx.com.edifact.merida.facturacion.ServicioFacturacion;
import mx.com.edifact.merida.utilerias.ConnectionManager;
import org.apache.log4j.Logger;

/**
 *
 * @author RobinsonGarcia
 */
public class AdminExpedidoEn {
    private Logger log = Logger.getLogger(ServicioFacturacion.class);
    ConnectionManager connection = null;
    String serie;
    String rfc;
    
    public AdminExpedidoEn(String serie, String rfc) {
        this.serie = serie;
        this.rfc = rfc;
    }
    
    public ExpedidoEn cargar() {
        connection = new ConnectionManager();
        connection.connect();
        ExpedidoEn expedidoEn = null;
        String query = "SELECT folio.* FROM folio "
                + "INNER JOIN emisor ON folio.portal_id = emisor.portal_id "
                + "WHERE folio.serie = '" + serie + "' AND rfc='" + rfc + "'" ;
        ResultSet rs = connection.exec(query);
        try {
            while (rs.next()) {
                if (rs.getString("pais") != null && !rs.getString("pais").equals("")) {
                    expedidoEn = new ExpedidoEn();
                    expedidoEn.setCalle(rs.getString("calle"));
                    expedidoEn.setNoexterior(rs.getString("noexterior"));
                    expedidoEn.setNointerior(rs.getString("nointerior"));
                    expedidoEn.setColonia(rs.getString("colonia"));
                    expedidoEn.setLocalidad(rs.getString("localidad"));
                    expedidoEn.setReferencia(rs.getString("referencia"));
                    expedidoEn.setMunicipio(rs.getString("municipio"));
                    expedidoEn.setEstado(rs.getString("estado"));
                    expedidoEn.setPais(rs.getString("pais"));
                    expedidoEn.setCodigopostal(rs.getString("codigopostal"));
                }
            }
        } catch (SQLException ex) {
            log.error(ex.getMessage());
        }
        connection.disconnect();
        return expedidoEn;
    }
}
