package mx.com.edifact.nom2001.dto.database;

import lombok.Builder;
import lombok.Getter;

/**
 *
 * @author rgarcia
 */
@Getter
@Builder
public class DocumentDTO {

    private Integer companyId;
    private String folioErp;
    private String serie;
    private String folio;
    private String date;
    private String paymentMethod;
    private String paymentWay;
    private String subtotal;
    private String discount;
    private String currency;
    private String exchangeRate;
    private String total;
    private String cfdiType;
    private String documentType;
    private String placeOfIssue;
    private String taxRegime;
    private String registroPatronal;
    private String status;
    private String uuid;
    private String xmlPath;
    private String pdfPath;
    
}
