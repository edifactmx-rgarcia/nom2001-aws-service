/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.admin;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.com.edifact.merida.utilerias.ConnectionManager;

/**
 *
 * @author RobinsonGarcia
 */
public class AdminParametros {
    
    ConnectionManager connection;
    
    public AdminParametros(){
        connection = new ConnectionManager();
    }
    
    public ArrayList getParametros(){
        connection.connect();
        ArrayList valores = null;
        String query = "SELECT valor FROM portal_parametro WHERE parametro_id IN (1, 2, 3, 4, 5, 6) "
                + "AND portal_id = 1";
        ResultSet rs = connection.exec(query);
        if (rs != null){
            valores = new ArrayList();
            try {
                while(rs.next()){
                    valores.add(rs.getString(1));
                }
            } catch (SQLException ex) {
                Logger.getLogger(AdminParametros.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        connection.disconnect();
        return valores;
    }
}
