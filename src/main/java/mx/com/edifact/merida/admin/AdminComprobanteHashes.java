/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.admin;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import mx.com.edifact.merida.utilerias.ConnectionManager;
import org.apache.log4j.Logger;

/**
 *
 * @author robinsongarcia
 */
public class AdminComprobanteHashes {
    
    private final static Logger LOG = Logger.getLogger(AdminComprobanteHashes.class);
    /**
     * @param hash
     * @return true si el hash es unico o ha sido cancelado previamente
     */
    public boolean consultarHashUnico(String hash) {
        ConnectionManager connection = new ConnectionManager();
        connection.connect();
        String query = "SELECT count(id) as total FROM comprobante_hashes WHERE hash = ? AND cancelacion_status <> ?";
        try {
            PreparedStatement pst = connection.conn.prepareStatement(query);
            pst.setString(1, hash);
            pst.setString(2, "C");
            ResultSet resultConsulta = pst.executeQuery();
            
            if (resultConsulta != null && resultConsulta.next()) {
                int total = resultConsulta.getInt("total");
                return total == 0;
            }
            
        } catch (Exception ex) {
            LOG.error("Error al consultar la unicidad del comprobante.", ex);
        } finally {
            connection.disconnect();
        }
        return true;
    }
}
