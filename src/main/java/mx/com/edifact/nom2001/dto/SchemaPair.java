package mx.com.edifact.nom2001.dto;

/**
 *
 * @author rgarcia
 */
public class SchemaPair {

    private final String namespace;
    private final String location;

    public SchemaPair(String namespace, String location) {
        this.namespace = namespace;
        this.location = location;
    }
    
    public String getPair() {
        return namespace + " " + location;
    }
}
