package mx.com.edifact.nom2001.parser;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

/**
 *
 * @author rgarcia
 */
public class BooleanSNAdapter extends XmlAdapter<String, Boolean> {

    @Override
    public Boolean unmarshal(String v) {
        // Si el tag no viene, es nulo o no es "Si", devolvemos false por defecto
        if (v == null || v.trim().isEmpty()) {
            return false;
        }
        return "S".equalsIgnoreCase(v.trim());
    }

    @Override
    public String marshal(Boolean v) {
        // Al generar XML, si es null o false, ponemos "No"
        return (v != null && v) ? "S" : "N";
    }
}
