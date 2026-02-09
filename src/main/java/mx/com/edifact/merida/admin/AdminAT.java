package mx.com.edifact.merida.admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import mx.com.edifact.nom2001.config.DataSourceProvider;

/**
 *
 * @author RobinsonGarcia
 */
public class AdminAT {
    
    public static String ambienteTimbrado(String sRfc){
        String sAmbiente = "PRUEBAS";
        String sQuery = "SELECT valor FROM portal_parametro "
                + "INNER JOIN emisor ON emisor.portal_id = portal_parametro.portal_id "
                + "WHERE parametro_id = 10 AND emisor.rfc = ?";
        
        try (Connection conn = DataSourceProvider.getDataSource().getConnection();
                PreparedStatement pst = conn.prepareStatement(sQuery)) {
            pst.setString(1, sRfc);
            
            try (ResultSet rs = pst.executeQuery ()) {
                if (rs != null && rs.next()){
                    sAmbiente = rs.getString("valor");
                }
            }
        } catch (SQLException ignore) {
            
        }
        return sAmbiente;
    }
}
