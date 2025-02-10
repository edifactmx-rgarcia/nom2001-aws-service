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
public class CadenaOriginalTFD11 {
    private Templates cachedXSLT;
    
    private CadenaOriginalTFD11() {
        try {
            File workDir = new File(Parametros.getInstance().getWorkDir());
            Source xsltSource = new StreamSource(
                    new File(workDir + File.separator + "xslt_xsd33" + File.separator + "cadenaoriginal_TFD_1_1.xslt").getAbsoluteFile()
            );
            TransformerFactory transFact = TransformerFactory.newInstance();
            cachedXSLT = transFact.newTemplates(xsltSource);
        } catch (TransformerConfigurationException ex) {
            
        }
    }
    
    public static CadenaOriginalTFD11 getInstance() {
        return CadenaOriginalTFD11Holder.INSTANCE;
    }
    
    private static class CadenaOriginalTFD11Holder {

        private static final CadenaOriginalTFD11 INSTANCE = new CadenaOriginalTFD11();
    }

    public Templates getCachedXSLT() {
        return cachedXSLT;
    }
}
