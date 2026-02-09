/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.nom2001;

import mx.com.edifact.nom2001.dao.EmisorDAO;
import mx.com.edifact.nom2001.entity.Emisor;
import org.apache.log4j.Logger;
import static org.junit.Assert.assertNotNull;

/**
 *
 * @author rgarcia
 */
public class TestStamping {
    
    private final static Logger LOG = Logger.getLogger (TestStamping.class);
    
    public static void main(String[] args) throws Exception {
        // Primero cargar la info del emisor
        EmisorDAO aEmisorDao = new EmisorDAO ();
        Emisor aEmisor = aEmisorDao.buscarPorRfc("IIA040805DZ4");
        
        assertNotNull (aEmisor); 
    }
}
