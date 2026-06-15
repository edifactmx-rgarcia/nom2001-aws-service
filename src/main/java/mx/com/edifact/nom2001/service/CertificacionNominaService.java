package mx.com.edifact.nom2001.service;

import Beans.TimbreFiscal;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.PrivateKey;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;
import javax.xml.transform.TransformerConfigurationException;
import mx.com.edifact.nom2001.dao.EmisorDAO;
import mx.com.edifact.nom2001.dto.CertificacionResult;
import mx.com.edifact.nom2001.dto.request.NOM2001;
import mx.com.edifact.nom2001.entity.Emisor;
import mx.com.edifact.nom2001.exception.ErrorCode;
import mx.com.edifact.nom2001.exception.ServiceException;
import mx.com.edifact.nom2001.pdf.generator.PdfGenerator;
import mx.com.edifact.nom2001.pdf.generator.QRUtils;
import mx.com.edifact.nom2001.util.S3Utils;
import mx.com.edifact.nom2001.xml.builder.ComplementoNomina12Builder;
import mx.com.edifact.nom2001.xml.builder.ComprobanteBuilder;
import mx.com.edifact.nom2001.xml.generator.CfdiXmlGenerator;
import mx.com.edifact.nom2001.xml.generator.EdifactProvider;
import mx.com.edifact.nom2001.xml.generator.SelloDigitalGenerator;
import mx.com.edifact.nom2001.xml.util.KeyLoader;
import mx.com.edifact.nom2001.xml.util.TimbreFiscalSaxUtils;
import mx.com.edifact.nom2001.xml.writer.JaxbXmlWriter;
import mx.gob.sat.cfd._4.Comprobante;
import org.w3c.dom.Document;

/**
 *
 * @author rgarcia
 */
public class CertificacionNominaService {

    private final JaxbXmlWriter writer;
    private final ComprobanteBuilder aComprobanteBuilder;
    private final CfdiXmlGenerator aCfdiXmlGenerator;
    private final ComplementoNomina12Builder aComplementoBuilder;
    private final SelloDigitalGenerator aSelloDigitalGenerator;
    private final TimbradoService timbradoService;
    private final ReciboService aReciboService;
    private final S3Service aS3Service;

    public CertificacionNominaService(JaxbXmlWriter writer) {
        this.writer = writer;
        aComprobanteBuilder = new ComprobanteBuilder();
        aCfdiXmlGenerator = new CfdiXmlGenerator();
        aComplementoBuilder = new ComplementoNomina12Builder();
        try {
            aSelloDigitalGenerator = new SelloDigitalGenerator();
        } catch (TransformerConfigurationException | IOException e) {
            throw new RuntimeException("Error crítico al inicializar SelloDigitalGenerator: " + e.getMessage(), e);
        }
        EdifactProvider edifact = new EdifactProvider();
        timbradoService = new TimbradoService(edifact);
        aReciboService = new ReciboService();
        aS3Service = new S3Service();
    }

    public CertificacionResult procesar(NOM2001 nom2001)throws ServiceException, SQLException {

        Beans.Comprobante aNom2001Comprobante = nom2001.getComprobante();
        Beans.Emision aEmision = aNom2001Comprobante.getEmision();
        String sRfcEmisor = aEmision.getRfcEmpresa();
        EmisorDAO aEmisorDAO = new EmisorDAO();
        Emisor emisorEntity = aEmisorDAO.buscarPorRfc(sRfcEmisor);

        Comprobante aCfdiComprobante = aComprobanteBuilder.build(emisorEntity, aNom2001Comprobante);

        List<Object> listaComplementos = aComplementoBuilder.build(aNom2001Comprobante);

        aCfdiXmlGenerator.assemble(aCfdiComprobante, listaComplementos);

        StringBuilder xmlBase64 = new StringBuilder();
        {
            Document aXmlDocument = writer.convertToDocument(aCfdiComprobante);
            PrivateKey aPrivateKey = KeyLoader.loadWithIv(emisorEntity.getCsd());
            aSelloDigitalGenerator.generateDigitalSignature(aXmlDocument, aPrivateKey);

            xmlBase64.append(writer.convertToBase64(aXmlDocument));

        }

        CertificacionResult aCertResult = timbradoService.stamp (emisorEntity, xmlBase64.toString());
        if ("100".equals(aCertResult.getCode())) {
            TimbreFiscal aTimbreFiscal = TimbreFiscalSaxUtils.extractExtraData(aCertResult.getXml());

            if (aReciboService.existsByUuid (emisorEntity.getId(), aTimbreFiscal.getUUID())) {
                throw new ServiceException (ErrorCode.DOCUMENTO_DUPLICADO);
            }
            String sReceptorRfc = aNom2001Comprobante.getEmpleado().getRfcEmpleado();
            String sTotal = aCfdiComprobante.getTotal().toString();
            String sFechaEmision = aNom2001Comprobante.getEmision().getFechaEmision();
            String sUuid = aTimbreFiscal.getUUID();
            byte[] qrImage = QRUtils.generateImage(sRfcEmisor, sReceptorRfc, sTotal, aTimbreFiscal);
            PdfGenerator aPdfGenerator = new PdfGenerator();
            ByteArrayOutputStream aPdfStream = aPdfGenerator.createPdf(emisorEntity, aNom2001Comprobante, aTimbreFiscal, qrImage);
            aCertResult.setPdf(Base64.getEncoder().encodeToString(aPdfStream.toByteArray()));
            aCertResult.setUuid(aTimbreFiscal.getUUID());
            
            String sXmlPath = S3Utils.buildS3Path(sRfcEmisor, sFechaEmision, S3Utils.FileType.XML, sUuid);
            String sPdfPath = S3Utils.buildS3Path(sRfcEmisor, sFechaEmision, S3Utils.FileType.PDF, sUuid);
            aNom2001Comprobante.setXmlPath(sXmlPath);
            aNom2001Comprobante.setPdfPath(sPdfPath);

            // Proceso para almacenar documento en base de datos
            try {
                aReciboService.saveDocument(aNom2001Comprobante, aTimbreFiscal, emisorEntity);
            } catch(SQLException ex) {
                throw new ServiceException(ErrorCode.RECIBO_GUARDAR_DB, ex);
            }

            // Proceso para almacenar documento en buckets
            {
                byte[] xmlContent = Base64.getDecoder().decode(aCertResult.getXml());
                aS3Service.uploadFiles(sXmlPath, sPdfPath, xmlContent, aPdfStream.toByteArray());
            }
        }
        // Aquí posiblemente se podría enviar un registro a la base de datos con el error

        return aCertResult;

    }
}
