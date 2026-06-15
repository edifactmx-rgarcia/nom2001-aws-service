package mx.com.edifact.nom2001.service;

import mx.com.edifact.nom2001.cloudstorage.S3FileManager;

/**
 *
 * @author rgarcia
 */
public class S3Service {

    private static final S3FileManager s3FileManager;

    static {
        s3FileManager = S3FileManager.getInstance();
    }

    public void uploadFiles(String sXmlPath, String sPdfPath, byte[] nXmlContent, byte[] nPdfContent) {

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
}
