package mx.com.edifact.merida.utilerias;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import org.apache.log4j.Logger;

/**
 *
 * @author Robinson Garcia
 * @version 0.2
 *
 *
 */
public class ConnectionManager {

    private static final Logger log = Logger.getLogger(ConnectionManager.class);
    private static final String MYSQL = "com.mysql.cj.jdbc.Driver";
    private DataSource ds;
    /*
    private final String type;
    private final String dsn;
    private final String user;
    private final String passwd;
     */
    private String error;

    public Connection conn;

    public ConnectionManager() {
        try {
            InitialContext cxt = new InitialContext();
            if (cxt == null) {
                throw new Exception("Uh oh -- no context!");
            }
            ds = (DataSource) cxt.lookup("java:/comp/env/edifactmx/mysql");

            if (ds == null) {
                throw new Exception("Data source not found!");
            }
        } catch (Exception ex) {
            this.error = ex.getMessage();
            log.error("Error al inicial contexto: ", ex);
        }
    }

    /*
    public static ConnectionManager getInstance() {
        return EmisorHolder.INSTANCE;
    }
    
    private static class EmisorHolder {
        private static final ConnectionManager INSTANCE = new ConnectionManager();
    }
     */
    public void connect() {
        try {
//            iniciarClase(MYSQL);
            conn = ds.getConnection();
        } catch (Exception ex) {
            error = ex.getMessage();
            log.error("Error.", ex);
        }
    }

    public ResultSet exec(String query) {
        ResultSet rs = null;
        try {
            if (conn == null) {
                connect();
            }
            Statement stm = conn.createStatement();
            rs = stm.executeQuery(query);
        } catch (Exception ex) {
            error = ex.getMessage();
            log.error("Error. " + query + " ***", ex);
        }
        return rs;
    }

    public ResultSet search() {
        ResultSet rs = null;
        String query = "SELECT * FROM conn_encabezado LIMIT 0,1";
        rs = exec(query);
        return rs;
    }

    public ResultSet execute() {
        return null;
    }

    public void disconnect() {
        try {
            conn.close();
            conn = null;
        } catch (Exception ignore) {
        }
    }

    public String errorInfo() {
        return error;
    }

    private void iniciarClase(String clase) {
        try {
            Class.forName(clase);
        } catch (ClassNotFoundException ex) {
            error = ex.getMessage();
        }
    }
}
