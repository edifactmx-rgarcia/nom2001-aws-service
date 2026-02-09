package mx.com.edifact.merida.admin;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import mx.com.edifact.nom2001.config.DataSourceProvider;
import org.apache.log4j.Logger;

/**
 *
 * @author RobinsonGarcia
 */
public class AdminParametros {
    
    private final static Logger LOG = Logger.getLogger(AdminParametros.class);;
    
    public ArrayList getParametros(){
        
        ArrayList valores = null;
        String query = "SELECT valor FROM portal_parametro WHERE parametro_id IN (1, 2, 3, 4, 5, 6) "
                + "AND portal_id = 1";
        
        try (Connection conn = DataSourceProvider.getDataSource().getConnection();
                Statement st = conn.createStatement ()) {
            
            try (ResultSet rs = st.executeQuery(query)) {
                if (rs != null){
                    valores = new ArrayList();
                    while(rs.next()){
                        valores.add(rs.getString(1));
                    }
                }
            }
        } catch (SQLException ex) {
            LOG.error("Error al obtener los parámetros del sistema principal.", ex);
        }
        
        return valores;
    }
}
