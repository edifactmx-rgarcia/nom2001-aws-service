/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.nom2001;

import jakarta.xml.ws.WebServiceRef;
import java.net.Authenticator;
import java.net.PasswordAuthentication;
import mx.com.edifact.merida.docsservice.Document;
import mx.com.edifact.merida.docsservice.SaveDocument;
import mx.com.edifact.merida.docsservice.SaveDocumentPortType;
import mx.com.edifact.merida.docsservice.SavingResponse;

/**
 *
 * @author rgarcia
 */
public class SendDocsTest {
    
    
    public boolean saveFile (String sPath, String sFileName, String sXmlB64, String sPdfB64) {
        final String sUsername = "edifactmx-nom2001";
        final String sPassword = "SDar45art3";
        Authenticator.setDefault(new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                        sUsername,
                        sPassword.toCharArray());
            }
        });

        SaveDocument aService = new SaveDocument();
        SaveDocumentPortType aPort = aService.getSaveDocumentPort();

        final Document aDoc = new Document();
        aDoc.setPath(sPath);
        aDoc.setFileName(sFileName);
        aDoc.setXmlB64(sXmlB64);
        aDoc.setPdfB64(sPdfB64);

        SavingResponse aResponse = aPort.saveDocumentsService(aDoc);
        return aResponse.isSaveResult();
    }
    
    public static void main(String[] args) {
        SendDocsTest aDocsClient = new SendDocsTest ();
        System.out.println (aDocsClient.saveFile("/", "hello", "", ""));
    }
}
