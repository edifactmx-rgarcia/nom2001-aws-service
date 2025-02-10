/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import java.io.File;
import javax.xml.transform.Source;
import javax.xml.transform.Templates;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamSource;

/**
 *
 * @author robinsongarcia
 */
public class CadenaOriginal32 {
    
    private Templates cachedXSLT;
    
    private CadenaOriginal32() {
        try {
            File workDir = new File(Parametros.getInstance().getWorkDir());
            Source xsltSource = new StreamSource(
                    new File(workDir + File.separator + "xslt_xsd" + File.separator + "cadenaoriginal_3_2.xslt").getAbsoluteFile()
            );
            TransformerFactory transFact = TransformerFactory.newInstance();
            cachedXSLT = transFact.newTemplates(xsltSource);
        } catch (TransformerConfigurationException ex) {
            
        }
    }
    
    public static CadenaOriginal32 getInstance() {
        return CadenaOriginal32Holder.INSTANCE;
    }
    
    private static class CadenaOriginal32Holder {

        private static final CadenaOriginal32 INSTANCE = new CadenaOriginal32();
    }

    public Templates getCachedXSLT() {
        return cachedXSLT;
    }
}
