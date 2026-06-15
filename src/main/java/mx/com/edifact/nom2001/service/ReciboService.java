package mx.com.edifact.nom2001.service;

import Beans.Comprobante;
import Beans.TimbreFiscal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import mx.com.edifact.nom2001.config.DataSourceProvider;
import mx.com.edifact.nom2001.dao.DigitalStampDAO;
import mx.com.edifact.nom2001.dao.DocumentComplementDAO;
import mx.com.edifact.nom2001.dao.DocumentDAO;
import mx.com.edifact.nom2001.dao.EmployeeDAO;
import mx.com.edifact.nom2001.dao.ReceiverDAO;
import mx.com.edifact.nom2001.dto.database.DocumentComplementDTO;
import mx.com.edifact.nom2001.dto.database.DocumentDTO;
import mx.com.edifact.nom2001.dto.database.EmployeeDTO;
import mx.com.edifact.nom2001.dto.database.ReceiverDTO;
import mx.com.edifact.nom2001.entity.Emisor;
import mx.com.edifact.nom2001.mapper.DocumentComplementMapper;
import mx.com.edifact.nom2001.mapper.DocumentMapper;
import mx.com.edifact.nom2001.mapper.EmployeeMapper;
import mx.com.edifact.nom2001.mapper.ReceiverMapper;

/**
 *
 * @author rgarcia
 */
public class ReciboService {
    
    private final DocumentDAO aDocumentDAO = new DocumentDAO();
    private final DigitalStampDAO aDigitalStampDAO = new DigitalStampDAO();
    private final DocumentComplementDAO aDocumentComplementDAO = new DocumentComplementDAO();
    private final EmployeeDAO aEmployeeDAO = new EmployeeDAO();
    private final ReceiverDAO aReceiverDAO = new ReceiverDAO();
    private final DocumentMapper aDocumentMapper = new DocumentMapper();
    private final DocumentComplementMapper aDocumentComplementMapper = new DocumentComplementMapper();
    private final EmployeeMapper aEmployeeMapper = new EmployeeMapper();
    private final ReceiverMapper aReceiverMapper = new ReceiverMapper();
    
    public void saveDocument (Comprobante aComprobante, TimbreFiscal aTimbreFiscal, Emisor aEmisorEntity) throws SQLException {
        try (Connection conn = DataSourceProvider.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                DocumentDTO aDocumentDTO = aDocumentMapper.toDTO(aComprobante, aEmisorEntity, aTimbreFiscal.getUUID());
                List<DocumentComplementDTO> listaDocumentComplement = aDocumentComplementMapper.toDTO(aComprobante);
                EmployeeDTO aEmployeeDTO = aEmployeeMapper.toDTO (aComprobante, aEmisorEntity);
                ReceiverDTO aReceiverDTO = aReceiverMapper.toDTO (aComprobante);
                
                int nDocumentId = aDocumentDAO.save(aDocumentDTO, conn);
                aDigitalStampDAO.save(aTimbreFiscal, nDocumentId, conn);
                aDocumentComplementDAO.save(listaDocumentComplement, nDocumentId, conn);
                int nEmployeeId = aEmployeeDAO.save (aEmployeeDTO, conn);
                aReceiverDAO.save (aReceiverDTO, nEmployeeId, nDocumentId, conn);
                
                conn.commit();
            } catch(SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } 
    }
    
    public boolean existsByUuid (Integer nCompanyId, String sUuid) throws SQLException {
        try (Connection conn = DataSourceProvider.getDataSource().getConnection()) {
            return aDocumentDAO.existsByUuid(nCompanyId, sUuid, conn);
        }
    }
}
