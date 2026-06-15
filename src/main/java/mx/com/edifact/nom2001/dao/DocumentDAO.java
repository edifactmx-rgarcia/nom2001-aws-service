package mx.com.edifact.nom2001.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import mx.com.edifact.nom2001.dto.database.DocumentDTO;

/**
 *
 * @author rgarcia
 */
public class DocumentDAO {
    
    public int save(DocumentDTO aDocument, Connection conn) throws SQLException {
    
        String sQuery = """
                        INSERT INTO documents(company_id, folio_erp, serie, folio, date, payment_method, payment_way, subtotal, discount, currency, total, cfdi_type, document_type, place_of_issue, tax_regime, registro_patronal, status, uuid, xml_path, pdf_path)
                        VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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
            pst.setString(18, aDocument.getUuid());
            pst.setString(19, aDocument.getXmlPath());
            pst.setString(20, aDocument.getPdfPath());
            
            pst.execute();
            
            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se generó el Document ID");
            }
        }
    }
    
    public boolean existsByUuid(Integer nCompanyId, String sUuid, Connection conn) throws SQLException {
        String sQuery = """
                        SELECT 1 FROM documents WHERE company_id = ? AND uuid = ?
                        """;
        try (PreparedStatement pst = conn.prepareStatement(sQuery)) {
            pst.setInt(1, nCompanyId);
            pst.setString(2, sUuid);
            
            ResultSet rs = pst.executeQuery();
            return rs.next();
        }
    }
    
    public Optional<String> findStatusByUuid (Integer nCompanyId, String sUuid, Connection conn) throws SQLException {
        String sQuery = """
                        SELECT status FROM documents WHERE company_id = ? AND uuid = ?
                        """;
        try (PreparedStatement pst = conn.prepareStatement(sQuery)) {
            pst.setInt(1, nCompanyId);
            pst.setString(2, sUuid);
            
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return Optional.of(rs.getString("status"));
            }
            return Optional.empty();
        }
    }
}
