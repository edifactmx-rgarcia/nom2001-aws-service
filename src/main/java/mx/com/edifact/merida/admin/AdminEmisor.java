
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
import java.sql.ResultSet;
import java.sql.SQLException;
import mx.com.edifact.merida.utilerias.ConnectionManager;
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
        String query = "SELECT emisor.*, elpp100.elpp100_id, elpp100.certificado, elpp100.privada, "
                + "elpp100.contrasenia, elpp100.serial, valor, portal.status "
                + "FROM emisor INNER JOIN elpp100 ON emisor.emisor_id = elpp100.emisor_id "
                + "INNER JOIN portal_parametro ON emisor.portal_id = portal_parametro.portal_id "
                + "INNER JOIN portal ON emisor.portal_id = portal.portal_id "
                + "WHERE emisor.rfc = '" + rfcEmisor + "' AND parametro_id = 10";
//        System.out.println(query);
        
        ResultSet rs = connection.exec(query);
        try {
            while (rs.next()){
                emisor = new Emisor();
                emisor.setRFC(rs.getString("rfc"));
                emisor.setNombre(rs.getString("nombre"));
                emisor.setCalle(rs.getString("calle"));
                emisor.setNoExterior(rs.getString("noexterior"));
                emisor.setNoInterior(rs.getString("nointerior"));
                emisor.setColonia(rs.getString("colonia"));
                emisor.setLocalidad(rs.getString("localidad"));
                emisor.setReferencia(rs.getString("referencia"));
                emisor.setMunicipio(rs.getString("municipio"));
                emisor.setEstado(rs.getString("estado"));
                emisor.setPais(rs.getString("pais"));
                emisor.setCodigoPostal(rs.getString("codigopostal"));
                String certificado = Base64.encodeBase64String(rs.getBytes("certificado"));
                emisor.setCertificado(certificado);
                emisor.setRegimenfiscal(rs.getString("regimenfiscal"));
                emisor.setNocertificado(rs.getString("serial"));
                emisor.setPortal(Integer.valueOf(rs.getString("portal_id")));
                emisor.setVersion40(rs.getInt("version40"));
                String image = rs.getString("logo");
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
                emisor.setUrlTimbrado(rs.getString("valor"));
                emisor.setStatus(rs.getInt("status"));
                emisor.setLlave(loadLlave(rs.getBytes("privada"), rs.getString("contrasenia")));
                
                Certificado csd = new Certificado();
                csd.setId(rs.getDouble("elpp100_id"));
                csd.setCer(rs.getBytes("certificado"));
                csd.setKey(rs.getBytes("privada"));
                csd.setPassword(rs.getString("contrasenia"));
                csd.setSerial(rs.getString("serial"));
                emisor.setCsd(csd);
            }
        } catch (NullPointerException | SQLException ex) {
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
