
package mx.com.edifact.merida.admin;

import Beans.Certificado;
import Beans.Emisor;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import mx.com.edifact.merida.utilerias.ConnectionManager;
import mx.com.edifact.merida.utilerias.DecryptWithIV;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.ssl.PKCS8Key;
import org.apache.log4j.Logger;

/**
 *
 * @author RobinsonGarcia
 */
public class AdminEmisor {
    
    Logger log = Logger.getLogger(AdminEmisor.class);
    private ConnectionManager connection;
    
    public InputStream cargarImagen(String rfcEmisor) {
        connection = new ConnectionManager();
        connection.connect();
        InputStream  logo = null;
        String query = "SELECT logo FROM emisor "
                + "WHERE rfc = '" + rfcEmisor + "'";
        ResultSet rs = connection.exec(query);
        try {
            while (rs.next()){
                String image = rs.getString("logo");
                byte[] decodeBase64 = Base64.decodeBase64(image);
                logo = new ByteArrayInputStream(decodeBase64);
            }
        } catch (SQLException ex) {
            log.error(ex.getMessage());
        }
        connection.disconnect();
        return logo;
    }
    
    public Emisor cargar(String rfcEmisor) {
        connection = new ConnectionManager();
        connection.connect();
        Emisor emisor = null;
        try {
            String companyQuery = "SELECT * FROM companies WHERE rfc = ? LIMIT 1";
            PreparedStatement companyStatement = connection.conn.prepareStatement(companyQuery);
            companyStatement.setString(1, rfcEmisor);
            
            ResultSet companyRestult = companyStatement.executeQuery();
            if (companyRestult != null && companyRestult.next()) {
                int nCompanyId = companyRestult.getInt("id");
                emisor = new Emisor();
                emisor.setId(nCompanyId);
                emisor.setRFC(companyRestult.getString("rfc"));
                emisor.setNombre(companyRestult.getString("name"));
                /*emisor.setCalle(companyRestult.getString("calle"));
                emisor.setNoExterior(companyRestult.getString("noexterior"));
                emisor.setNoInterior(companyRestult.getString("nointerior"));
                emisor.setColonia(companyRestult.getString("colonia"));
                emisor.setLocalidad(companyRestult.getString("localidad"));
                emisor.setReferencia(companyRestult.getString("referencia"));
                emisor.setMunicipio(companyRestult.getString("municipio"));
                emisor.setEstado(companyRestult.getString("estado"));
                emisor.setPais(companyRestult.getString("pais"));*/
                emisor.setCodigoPostal(companyRestult.getString("place_of_issue"));
                emisor.setRegimenfiscal(companyRestult.getString("tax_regime"));
                emisor.setStatus(companyRestult.getInt("status"));
                
                String configsQuery = "SELECT config_key, config_value FROM configs WHERE company_id = ?";
                PreparedStatement configsStatement = connection.conn.prepareStatement(configsQuery);
                configsStatement.setInt(1, nCompanyId);
                ResultSet configsResult = configsStatement.executeQuery();
                
                if (configsResult != null) {
                    while (configsResult.next())
                    {
                        String configKey = configsResult.getString("config_key");
                        switch(configKey) {
                            case "environment":
                                emisor.setUrlTimbrado(configsResult.getString("config_value"));
                                break;
                            case "logo":
                                String image = configsResult.getString("config_value");
                                byte[] decodeBase64 = Base64.decodeBase64(image);
                                if (decodeBase64 != null) {
                                    try {
                                        InputStream logo = new ByteArrayInputStream(decodeBase64);
                                        emisor.setLogo(logo); 
                                    } catch (Exception ex) {
                                        System.out.println(rfcEmisor);
                                        ex.printStackTrace();
                                    }
                                }
                        }
                    }
                }
                
                String certificatesQuery = "SELECT id, serial, certificate, private_key, password, iv_private_key, iv_password "
                        + "FROM company_certificates "
                        + "WHERE company_id = ?";
                PreparedStatement certificatesStatement = connection.conn.prepareStatement(certificatesQuery);
                certificatesStatement.setInt(1, nCompanyId);
                ResultSet certificatesResult = certificatesStatement.executeQuery();
                
                if (certificatesResult != null) {
                    while (certificatesResult.next())
                    {
                        Certificado csd = new Certificado();
                        //csd.setId(certificatesResult.getInt("id"));
                        csd.setSerial(certificatesResult.getString("serial"));
                        
                        String sCertificate = certificatesResult.getString("certificate");
                        String sPrivateKey = certificatesResult.getString("private_key");
                        String sIVPrivateKey = certificatesResult.getString("iv_private_key");
                        String sPassword = certificatesResult.getString("password");
                        String sIVPassword = certificatesResult.getString("iv_password");
                        String sPassphrase = System.getenv("EE_Passphrase");
                        
                        String sDecryptedKey = DecryptWithIV.decrypt(sPrivateKey, sIVPrivateKey, sPassphrase);
                        String sDecryptedPass = DecryptWithIV.decrypt(sPassword, sIVPassword, sPassphrase);
                        byte[] cer = org.apache.commons.ssl.Base64.decodeBase64 (sCertificate);
                        byte[] key = org.apache.commons.ssl.Base64.decodeBase64 (sDecryptedKey);
                        csd.setCer(cer);
                        csd.setKey(key);
                        csd.setPassword(sDecryptedPass);
                        
                        emisor.setCertificado(sCertificate);
                        emisor.setCsd(csd);
                    }
                }
            }
        } catch (NullPointerException | SQLException ex) {
            ex.printStackTrace ();
            log.error(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace ();
            log.error(ex.getMessage());
        }
        connection.disconnect();
        return emisor;
    }

    private PrivateKey loadLlave(byte[] llave, String pass) {
        try{
            InputStream bis = new ByteArrayInputStream(llave);
            PKCS8Key key = new PKCS8Key(bis, pass.toCharArray());
            PKCS8EncodedKeySpec privKeySpec = new PKCS8EncodedKeySpec(key.getDecryptedBytes());
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PrivateKey llavePrivada = kf.generatePrivate(privKeySpec);
            return llavePrivada;
        } catch(GeneralSecurityException | IOException ex){
            log.error("No es posible obtener la Llave privada. Error " + ex.getMessage());
            return null;
        }
    }
}
