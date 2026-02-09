package mx.com.edifact.nom2001.parser;

import mx.com.edifact.nom2001.dto.request.NOM2001;

/**
 *
 * @author rgarcia
 */
public interface Parser<T> {
    
    NOM2001 parse(T input);
}
