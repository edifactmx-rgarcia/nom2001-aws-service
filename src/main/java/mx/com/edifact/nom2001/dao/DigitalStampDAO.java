package mx.com.edifact.nom2001.dao;

import Beans.TimbreFiscal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 *
 * @author rgarcia
 */
public class DigitalStampDAO {

    public void save(TimbreFiscal aTimbreFiscal, int nDocumentId, Connection conn) throws SQLException {
        final String sQuery = """
                              INSERT INTO digital_stamps(document_id, version, uuid, issuer_cert_number, stamp_date)
                              VALUES (?, ?, ?, ?, ?)
                              """;
        
        try (PreparedStatement pst = conn.prepareStatement(sQuery)) {
            pst.setInt(1, nDocumentId);
            pst.setString(2, "4.0");
            pst.setString(3, aTimbreFiscal.getUUID());
            pst.setString(4, aTimbreFiscal.getNoCertificadoSAT());
            pst.setString(5, aTimbreFiscal.getFechaTimbrado());
            pst.execute();
        }
    }
}
