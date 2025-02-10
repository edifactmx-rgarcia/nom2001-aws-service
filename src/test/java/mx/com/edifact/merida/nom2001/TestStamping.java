/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.nom2001;

import Beans.Emisor;
import java.lang.management.ManagementFactory;
import java.util.Set;
import javax.management.MBeanAttributeInfo;
import javax.management.MBeanInfo;
import javax.management.MBeanServer;
import javax.management.ObjectName;
import mx.com.edifact.merida.admin.AdminEmisor;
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
        AdminEmisor aEmisorDao = new AdminEmisor ();
        Emisor aEmisor = aEmisorDao.cargar ("IIA040805DZ4");
        
        assertNotNull (aEmisor); 
    }
}
