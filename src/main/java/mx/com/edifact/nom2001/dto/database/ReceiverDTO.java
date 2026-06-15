package mx.com.edifact.nom2001.dto.database;

import lombok.Builder;
import lombok.Getter;

/**
 *
 * @author rgarcia
 */
@Getter
@Builder
public class ReceiverDTO {
    
    private String rfc;
    private String name;
    private String taxRegime;
    private String fiscalZipCode;
    private String email;
    private String numEmpleado;
    private String curp;
    private String numSeguridadSocial;
}
