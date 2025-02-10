/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.docsservice;

/**
 *
 * @author rgarcia
 */
public class DocsServiceClient {

    private SaveDocument m_aService;
    
    public boolean saveFile (String sPath, String sFileName, String sXmlB64, String sPdfB64) {
        SaveDocumentPortType aPort = m_aService.getSaveDocumentPort();
        final Document aDoc = new Document();
        aDoc.setPath (sPath);
        aDoc.setFileName (sFileName);
        aDoc.setXmlB64 (sXmlB64);
        aDoc.setPdfB64 (sPdfB64);
        
        SavingResponse aResponse = aPort.saveDocumentsService (aDoc);
        return aResponse.isSaveResult ();
    }
    
}
