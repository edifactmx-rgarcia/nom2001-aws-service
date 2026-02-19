package mx.com.edifact.nom2001.service;

import Beans.TimbreFiscal;
import jakarta.xml.bind.JAXBException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.PrivateKey;
import java.util.Base64;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerConfigurationException;
import mx.com.edifact.nom2001.dao.EmisorDAO;
import mx.com.edifact.nom2001.dto.request.NOM2001;
import mx.com.edifact.nom2001.dto.response.CertificacionNominaResponse;
import mx.com.edifact.nom2001.entity.Emisor;
import mx.com.edifact.nom2001.exception.EntityNotFoundException;
import mx.com.edifact.nom2001.pdf.generator.PdfGenerator;
import mx.com.edifact.nom2001.pdf.generator.QRUtils;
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

    public CertificacionNominaResponse procesar(NOM2001 nom2001) {

        Beans.Comprobante aNom2001Comprobante = nom2001.getComprobante();
        Beans.Emision aEmision = aNom2001Comprobante.getEmision();
        String sRfcEmisor = aEmision.getRfcEmpresa();
        try {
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
            
            CertificacionNominaResponse response = timbradoService.stamp (emisorEntity, xmlBase64.toString());
            if ("100".equals(response.getCodigo())) {
                TimbreFiscal aTimbreFiscal = TimbreFiscalSaxUtils.extractExtraData(response.getXml());
                if (aReciboService.existsByUuid (emisorEntity.getId(), aTimbreFiscal.getUUID())) {
                    return new CertificacionNominaResponse("2100", "El documento ya fue generado previamente");
                }
                String sReceptorRfc = aNom2001Comprobante.getEmpleado().getRfcEmpleado();
                String sTotal = aCfdiComprobante.getTotal().toString();
                String sFechaEmision = aNom2001Comprobante.getEmision().getFechaEmision();
                byte[] qrImage = QRUtils.generateImage(sRfcEmisor, sReceptorRfc, sTotal, aTimbreFiscal);
                PdfGenerator aPdfGenerator = new PdfGenerator();
                ByteArrayOutputStream baos = aPdfGenerator.createPdf(emisorEntity, aNom2001Comprobante, aTimbreFiscal, qrImage);
                response.setPdf(Base64.getEncoder().encodeToString(baos.toByteArray()));
                response.setUuid(aTimbreFiscal.getUUID());
                
                // Proceso para almacenar documento en base de datos
                aReciboService.saveDocument(aNom2001Comprobante, aTimbreFiscal, emisorEntity);
                
                // Proceso para almacenar documento en buckets
                {
                    byte[] xmlContent = Base64.getDecoder().decode(response.getXml());
                    aS3Service.uploadFiles(sRfcEmisor, sFechaEmision, aTimbreFiscal.getUUID(), xmlContent, baos.toByteArray());
                }
            }
            // Aquí posiblemente se podría enviar un registro a la base de datos con el error
            
            return response;
        } catch (EntityNotFoundException ex) {
            return new CertificacionNominaResponse("2100", ex.getMessage());
        } catch (ParserConfigurationException ex) {
            Logger.getLogger(CertificacionNominaService.class.getName()).log(Level.SEVERE, null, ex);
            return new CertificacionNominaResponse("2100", ex.getMessage());
        } catch (JAXBException ex) {
            Logger.getLogger(CertificacionNominaService.class.getName()).log(Level.SEVERE, null, ex);
            return new CertificacionNominaResponse("2100", ex.getMessage());
        } catch (Exception ex) {
            Logger.getLogger(CertificacionNominaService.class.getName()).log(Level.SEVERE, null, ex);
            return new CertificacionNominaResponse("2100", ex.getMessage());
        }

    }
}
