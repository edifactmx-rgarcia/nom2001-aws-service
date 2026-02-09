package mx.com.edifact.nom2001.config;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 *
 * @author rgarcia
 *
 */
public class DataSourceProvider {

    private DataSourceProvider() {
    }
    
    private static class Holder {
        private static final DataSource DATA_SOURCE;
        
        static {
            try {
                Context ctx = new InitialContext();
                DATA_SOURCE = (DataSource) ctx.lookup("java:/comp/env/edifactmx/mysql");
            } catch (NamingException e) {
                throw new ExceptionInInitializerError("Fallo al localizar el DataSource: " + e.getMessage());
            }
        }
    }
    
    public static DataSource getDataSource() {
        return Holder.DATA_SOURCE;
    }
}
