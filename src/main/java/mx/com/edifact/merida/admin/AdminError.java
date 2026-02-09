/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import mx.com.edifact.nom2001.config.DataSourceProvider;

/**
 *
 * @author RobinsonGarcia
 */
public class AdminError {
    
    private int codigo;
    private String mensaje;
    private String folioERP;
    private String uuid;
    private int error;
    
    public AdminError(int codigo, String mensaje){
        this.codigo = codigo;
        this.mensaje = mensaje;
        error = 1;
    }
    
    public AdminError(int codigo, String mensaje, String uuid){
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.uuid = uuid;
        error = 2;
    }
    
    public void insertar () {
        
        String query = "INSERT INTO error ("
              /*01*/+ "portal_id, "
              /*02*/+ "folioerp, "
              /*03*/+ "codigo, "
              /*04*/+ "descripcion, "
              /*05*/+ "fecha, "
              /*06*/+ "serie, "
              /*07*/+ "folio, "
              /*08*/+ "fechacotizacion"
                    + ") VALUES ("
                    + "?, ?, ?, ?, ?, ?, ?, ?"
                    + ")";
        try (Connection conn = DataSourceProvider.getDataSource().getConnection();
                PreparedStatement pst = conn.prepareStatement(query)) {
            
            if (error == 1){
                pst.setInt(1, 1);
                pst.setString(2, folioERP);
                pst.setString(3, Integer.toString(codigo));
                pst.setString(4, mensaje);
                pst.setString(5, getFecha());
                pst.setString(6, "");
                pst.setString(7, "");
                pst.setString(8, "");
            } else if (error == 2) {
                String query2 = "SELECT cotizacion.clave_cotizacion, "
                        + "cotizacion.serie, cotizacion.folio, cotizacion.fecha FROM cotizacion "
                        + "INNER JOIN cotregistro ON cotizacion.cotizacion_id = cotregistro.cotizacion_id "
                        + "WHERE cotregistro.uuid = ?";
                
                try (PreparedStatement pst2 = conn.prepareStatement(query2)) {
                    pst2.setString(1, uuid);
                    
                    try (ResultSet rs = pst2.executeQuery()) {
                        if (rs != null && rs.next()){
                            pst.setInt(1, 1);
                            pst.setString(2, rs.getString("clave_cotizacion"));
                            pst.setString(3, Integer.toString(codigo));
                            pst.setString(4, mensaje);
                            pst.setString(5, getFecha());
                            pst.setString(6, rs.getString("serie"));
                            pst.setString(7, rs.getString("folio"));
                            pst.setString(8, rs.getString("fecha"));
                        }
                    }
                }
            }
            
            pst.execute();
            
        } catch(SQLException ex){
            System.out.println(ex.getMessage());
        }
    }
    
    private String getFecha(){
        Date date = new Date();
        SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        return formatoFecha.format(date);
    }
}
