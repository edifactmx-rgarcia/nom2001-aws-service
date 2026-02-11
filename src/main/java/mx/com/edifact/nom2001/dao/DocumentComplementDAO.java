package mx.com.edifact.nom2001.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import mx.com.edifact.merida.utilerias.Utils;
import mx.com.edifact.nom2001.dto.database.DocumentComplementDTO;

/**
 *
 * @author rgarcia
 */
public class DocumentComplementDAO {
    
    public void save(List<DocumentComplementDTO> aListaDocumentComplement, int nDocumentId, Connection conn) throws SQLException {
        String sQuery = """
                        INSERT INTO document_complements(document_id, version, tipo_nomina, num_dias_pagados, fecha_pago, fecha_inicial_pago, fecha_final_pago, total_deducciones, total_percepciones, total_otros_pagos, json_detalle)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """;
        try (PreparedStatement pst = conn.prepareStatement(sQuery)) {
            
            for (DocumentComplementDTO aDocumentComplement : aListaDocumentComplement ) {
                pst.setInt(1, nDocumentId);
                pst.setString(2, aDocumentComplement.getVersion());
                pst.setString(3, aDocumentComplement.getTipoNomina());
                pst.setBigDecimal(4, Utils.getDecimal(aDocumentComplement.getNumDiasPagados()));
                pst.setString(5, aDocumentComplement.getFechaPago());
                pst.setString(6, aDocumentComplement.getFechaInicialPago());
                pst.setString(7, aDocumentComplement.getFechaFinalPago());
                pst.setString(8, aDocumentComplement.getTotalDeducciones());
                pst.setString(9, aDocumentComplement.getTotalPercepciones());
                pst.setString(10, aDocumentComplement.getTotalOtrosPagos());
                pst.setString(11, aDocumentComplement.getJsonDetalle());
                pst.addBatch();                
            }
            pst.executeBatch();
            
        }
    }
}
