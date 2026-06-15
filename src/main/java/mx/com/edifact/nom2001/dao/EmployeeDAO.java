package mx.com.edifact.nom2001.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import mx.com.edifact.nom2001.dto.database.EmployeeDTO;

/**
 *
 * @author rgarcia
 */
public class EmployeeDAO {
    
    public int save (EmployeeDTO aEmployeeDTO, Connection conn) throws SQLException {
        String sQuery = """
                        INSERT INTO employees(company_id, rfc, name, tax_regime, fiscal_zip_code, email, street, ext_number, int_number, colony, city, state, country)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        ON DUPLICATE KEY UPDATE
                            name = VALUES(name),
                            tax_regime = VALUES(tax_regime),
                            fiscal_zip_code = VALUES(fiscal_zip_code),
                            email = VALUES(email),
                            street = VALUES(street),
                            ext_number = VALUES(ext_number),
                            int_number = VALUES(int_number),
                            colony = VALUES(colony),
                            city = VALUES(city),
                            state = VALUES(state),
                            country = VALUES(country),
                            id = LAST_INSERT_ID(id)
                        """;
        
        try (PreparedStatement pst = conn.prepareStatement(sQuery, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, aEmployeeDTO.getCompanyId ());
            pst.setString(2, aEmployeeDTO.getRfc ());
            pst.setString(3, aEmployeeDTO.getName ());
            pst.setString(4, aEmployeeDTO.getTaxRegime ());
            pst.setString(5, aEmployeeDTO.getFiscalZipCode ());
            pst.setString(6, aEmployeeDTO.getEmail ());
            pst.setString(7, aEmployeeDTO.getStreet ());
            pst.setString(8, aEmployeeDTO.getExtNumber ());
            pst.setString(9, aEmployeeDTO.getIntNumber ());
            pst.setString(10, aEmployeeDTO.getColony ());
            pst.setString(11, aEmployeeDTO.getCity ());
            pst.setString(12, aEmployeeDTO.getState ());
            pst.setString(13, aEmployeeDTO.getCountry ());
            
            pst.executeUpdate ();
            
            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se generó el Employee ID");
            }
        }
    
    }
}
