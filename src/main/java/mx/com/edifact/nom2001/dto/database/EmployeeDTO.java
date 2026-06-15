package mx.com.edifact.nom2001.dto.database;

import lombok.Builder;
import lombok.Getter;

/**
 *
 * @author rgarcia
 */
@Getter
@Builder
public class EmployeeDTO {
    
    private Integer companyId;
    private String rfc;
    private String name;
    private String taxRegime;
    private String fiscalZipCode;
    private String email;
    private String street;
    private String extNumber;
    private String intNumber;
    private String colony;
    private String city;
    private String state;
    private String country;
    
}
