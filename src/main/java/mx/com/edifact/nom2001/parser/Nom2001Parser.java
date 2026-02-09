package mx.com.edifact.nom2001.parser;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import java.io.StringReader;
import mx.com.edifact.nom2001.dto.request.NOM2001;

/**
 *
 * @author rgarcia
 */
public class Nom2001Parser implements Parser<String> {

    private static final JAXBContext CONTEXT;
    
    static {
        try {
            CONTEXT = JAXBContext.newInstance(NOM2001.class);
        } catch (JAXBException ex) {
            ex.printStackTrace();
            throw new ExceptionInInitializerError ("Error crítico de JAXB: " + ex.getMessage());
            
        }
    }
    
    @Override
    public NOM2001 parse(String sRequest) {
        try {
            Unmarshaller aUnmarshaller = CONTEXT.createUnmarshaller ();
            return (NOM2001) aUnmarshaller.unmarshal(new StringReader(sRequest));
        } catch (JAXBException ex) {
            throw new RuntimeException("Error al procesar XML en esta petición", ex);
        }
    }

    
}
