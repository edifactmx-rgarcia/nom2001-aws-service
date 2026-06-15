package mx.com.edifact.nom2001.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import mx.com.edifact.nom2001.dto.database.ReceiverDTO;

/**
 *
 * @author rgarcia
 */
public class ReceiverDAO {
    
    public void save (ReceiverDTO aReceiverDTO, int nEmployeeId, int nDocumentId, Connection conn) throws SQLException {
        String sQuery = """
                        INSERT INTO receivers(employee_id, document_id, rfc, name, tax_regime, fiscal_zip_code, email, num_empleado, curp, num_seguridad_social) 
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """;
        
        try (PreparedStatement pst = conn.prepareStatement(sQuery, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, nEmployeeId);
            pst.setInt(2, nDocumentId);
            pst.setString(3, aReceiverDTO.getRfc ());
            pst.setString(4, aReceiverDTO.getName ());
            pst.setString(5, aReceiverDTO.getTaxRegime ());
            pst.setString(6, aReceiverDTO.getFiscalZipCode ());
            pst.setString(7, aReceiverDTO.getEmail ());
            pst.setString(8, aReceiverDTO.getNumEmpleado ());
            pst.setString(9, aReceiverDTO.getCurp ());
            pst.setString(10, aReceiverDTO.getNumSeguridadSocial ());
            
            pst.executeUpdate ();
            
        }
    
    }
}
