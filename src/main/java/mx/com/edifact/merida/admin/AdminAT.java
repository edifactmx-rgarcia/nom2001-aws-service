package mx.com.edifact.merida.admin;

import java.sql.ResultSet;
import java.sql.SQLException;
import mx.com.edifact.merida.utilerias.ConnectionManager;

/**
 *
 * @author RobinsonGarcia
 */
public class AdminAT {
    
    public static String ambienteTimbrado(String rfc){
        String ambiente = "PRUEBAS";
        ConnectionManager con = new ConnectionManager();
        con.connect();
        String query = "SELECT valor FROM portal_parametro "
                + "INNER JOIN emisor ON emisor.portal_id = portal_parametro.portal_id "
                + "WHERE parametro_id = 10 AND emisor.rfc = '" + rfc + "'";
        ResultSet rs = con.exec(query);
        try {
            if (rs != null && rs.next()){
                ambiente = rs.getString("valor");
            }
        } catch (SQLException ignore) {
            
        }
        con.disconnect();
        return ambiente;
    }
}
