package mx.com.edifact.nom2001.mapper;

import Beans.Comprobante;
import Beans.Emision;
import mx.com.edifact.nom2001.dto.database.DocumentDTO;
import mx.com.edifact.nom2001.entity.Emisor;

/**
 *
 * @author rgarcia
 */
public class DocumentMapper {
    
    public DocumentDTO toDTO(Comprobante aComprobante, Emisor aEmisorEntity, String sUuid) {
        Emision aEmision = aComprobante.getEmision();
        return DocumentDTO.builder()
                .companyId(aEmisorEntity.getId())
                .folioErp(aEmision.getIdNom2001())
                .serie(aEmision.getSerie())
                .folio(aEmision.getFolio())
                .date(aEmision.getFechaEmision())
                .paymentMethod("PUE")
                .paymentWay("")
                .subtotal(aComprobante.getSubtotal())
                .discount(aComprobante.getDescuento())
                .currency("MXN")
                .total(aComprobante.getTotal())
                .cfdiType("N")
                .documentType("Nómina")
                .placeOfIssue(aEmisorEntity.getLugarExpedicion())
                .taxRegime(aEmisorEntity.getRegimenfiscal())
                .registroPatronal(aEmision.getRegPatronal())
                .status("STAMPED")
                .uuid(sUuid)
                .xmlPath(aComprobante.getXmlPath())
                .pdfPath(aComprobante.getPdfPath())
                .build();
    }
}
