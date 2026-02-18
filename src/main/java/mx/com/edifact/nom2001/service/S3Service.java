package mx.com.edifact.nom2001.service;

import mx.com.edifact.nom2001.cloudstorage.S3FileManager;

/**
 *
 * @author rgarcia
 */
public class S3Service {

    private static final String PREFIX = "facturas";
    private static final S3FileManager s3FileManager;

    static {
        s3FileManager = S3FileManager.getInstance();
    }

    public void uploadFiles(String sRfcEmisor, String sFecha, String sUuid, byte[] nXmlContent, byte[] nPdfContent) {
        String sXmlPath = buildS3Key(sRfcEmisor, sFecha, "xml", sUuid);
        String sPdfPath = buildS3Key(sRfcEmisor, sFecha, "pdf", sUuid);

        processUpload(sXmlPath, nXmlContent);
        processUpload(sPdfPath, nPdfContent);

    }

    private void processUpload(String sPath, byte[] content) {
        if (content == null || content.length == 0) {
            System.out.println("Omitiendo " + sPath + ": Contenido vacío.");
            return;
        }

        
        s3FileManager.uploadFile(sPath, content);
    }

    private String buildS3Key(String sRfcEmisor, String date, String type, String uuid) {
        String sDatePath = date.replace("-", "").substring(0, 6);
        return String.join("/", PREFIX, sRfcEmisor, sDatePath, type, uuid + "." + type);
    }
}
