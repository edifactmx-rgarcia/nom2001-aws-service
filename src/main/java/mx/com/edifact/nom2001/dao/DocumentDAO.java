package mx.com.edifact.nom2001.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import mx.com.edifact.nom2001.dto.database.DocumentDTO;

/**
 *
 * @author rgarcia
 */
public class DocumentDAO {
    
    public int save(DocumentDTO aDocument, Connection conn) throws SQLException {
    
        String sQuery = """
                        INSERT INTO documents(company_id, folio_erp, serie, folio, date, payment_method, payment_way, subtotal, discount, currency, total, cfdi_type, document_type, place_of_issue, tax_regime, registro_patronal, status)
                        VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """;
        
        try (PreparedStatement pst = conn.prepareStatement(sQuery, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, aDocument.getCompanyId());
            pst.setString(2, aDocument.getFolioErp());
            pst.setString(3, aDocument.getSerie());
            pst.setString(4, aDocument.getFolio());
            pst.setString(5, aDocument.getDate());
            pst.setString(6, aDocument.getPaymentMethod());
            pst.setString(7, aDocument.getPaymentWay());
            pst.setString(8, aDocument.getSubtotal());
            pst.setString(9, aDocument.getDiscount());
            pst.setString(10, aDocument.getCurrency());
            pst.setString(11, aDocument.getTotal());
            pst.setString(12, aDocument.getCfdiType());
            pst.setString(13, aDocument.getDocumentType());
            pst.setString(14, aDocument.getPlaceOfIssue());
            pst.setString(15, aDocument.getTaxRegime());
            pst.setString(16, aDocument.getRegistroPatronal());
            pst.setString(17, aDocument.getStatus());
            
            pst.execute();
            
            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se generó el Document ID");
            }
        }
    }
}
