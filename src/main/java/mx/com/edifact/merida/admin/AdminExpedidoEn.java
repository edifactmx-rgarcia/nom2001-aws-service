package mx.com.edifact.merida.admin;

import Beans.ExpedidoEn;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import mx.com.edifact.nom2001.config.DataSourceProvider;
import org.apache.log4j.Logger;

/**
 *
 * @author RobinsonGarcia
 */
public class AdminExpedidoEn {
    private final static Logger LOG = Logger.getLogger(AdminExpedidoEn.class);
    String serie;
    String rfc;
    
    public AdminExpedidoEn(String serie, String rfc) {
        this.serie = serie;
        this.rfc = rfc;
    }
    
    public ExpedidoEn cargar() {
        
        ExpedidoEn expedidoEn = null;
        String query = "SELECT folio.* FROM folio "
                + "INNER JOIN emisor ON folio.portal_id = emisor.portal_id "
                + "WHERE folio.serie = ? AND rfc = ?";
        
        try (Connection conn = DataSourceProvider.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement (query)) {
            
            ps.setString(1, serie);
            ps.setString(2, rfc);
            
            try (ResultSet rs = ps.executeQuery()) { 
        
                if (rs.next()) {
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
            }
        } catch (SQLException ex) {
            LOG.error(ex.getMessage());
        }
        return expedidoEn;
    }
}
