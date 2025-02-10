package mx.com.edifact.merida.utilerias;

import java.util.Properties;
import org.apache.log4j.Logger;

/**
 *
 * @author RobinsonGarcia
 */
public class Parametros {

    private final Logger log = Logger.getLogger(Parametros.class);
    private String workDir;
    private String htdocs;

    private Parametros() {
        try {
            Properties properties = new Properties();
            properties.load(this.getClass().getResourceAsStream("/conf.properties"));
            workDir = properties.getProperty("workdir");
            htdocs = properties.getProperty("htdocs");
        } catch (Exception ex) {
            log.error("Error al cargar el archivo de configuración.", ex);
        }
    }

    public static Parametros getInstance() {
        return ParametrosHolder.INSTANCE;
    }

    private static class ParametrosHolder {

        private static final Parametros INSTANCE = new Parametros();
    }

    public String getHtdocs() {
        return htdocs;
    }

    public String getWorkDir() {
        return workDir;
    }
}
