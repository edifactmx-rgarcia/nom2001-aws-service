
package mx.com.edifact.nom2001.dao;

import Beans.Certificado;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import mx.com.edifact.nom2001.cache.EmisorCache;
import mx.com.edifact.nom2001.config.DataSourceProvider;
import mx.com.edifact.nom2001.entity.Emisor;
import mx.com.edifact.nom2001.exception.EntityNotFoundException;
import mx.com.edifact.nom2001.exception.ErrorCode;
import mx.com.edifact.nom2001.exception.ServiceException;
import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;

/**
 *
 * @author rgarcia
 */
public class EmisorDAO {
    
    public static final Logger LOG = Logger.getLogger(EmisorDAO.class);
    
    public Emisor buscarPorRfc(String sRfc) {
        
        Emisor cached = EmisorCache.get (sRfc);
        if (cached != null) {
            return cached;
        }
        
        Emisor emisor = null;
        
        String query = """
                       SELECT c.*, cprofile.environment, cprofile.logo_path, 
                              cc.id as cc_id, cc.serial, cc.certificate, cc.private_key, cc.password, cc.iv_private_key, cc.iv_password
                       FROM companies c 
                       INNER JOIN company_profile cprofile on c.id = cprofile.company_id
                       LEFT JOIN company_certificates cc on c.id = cc.company_id
                       WHERE c.rfc = ?
                       """;
        
        try (Connection conn = DataSourceProvider.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement (query)) 
        {
            ps.setString(1, sRfc);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    emisor = new Emisor();
                    emisor.setId(rs.getInt("id"));
                    emisor.setRFC(rs.getString("rfc"));
                    emisor.setNombre(rs.getString("name"));
                    emisor.setCalle(rs.getString("street"));
                    emisor.setNoExterior(rs.getString("ext_number"));
                    emisor.setNoInterior(rs.getString("int_number"));
                    emisor.setColonia(rs.getString("colony"));
                    emisor.setLocalidad(rs.getString("locality"));
                    //emisor.setReferencia(rs.getString("referencia")); /*revisar si aún se usara*/
                    emisor.setMunicipio(rs.getString("city")); 
                    emisor.setEstado(rs.getString("state"));
                    emisor.setPais(rs.getString("country"));
                    emisor.setCodigoPostal(rs.getString("place_of_issue"));
                    emisor.setRegimenfiscal(rs.getString("tax_regime"));
                    
                    // emisor.setPortal(Integer.valueOf(rs.getString("portal_id"))); /*revisar si aún se usara*/
                    // emisor.setVersion40(rs.getInt("version40")); /*revisar si aún se usara*/
                    
                    String image = rs.getString("logo_path");
                    byte[] decodeBase64 = Base64.decodeBase64(image);
                    if (decodeBase64 != null) {
                        try {
                            InputStream logo = new ByteArrayInputStream(decodeBase64);
                            emisor.setLogo(logo); 
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                    emisor.setUrlTimbrado(rs.getString("environment"));
                    emisor.setStatus(1);

                    Certificado csd = new Certificado();
                    csd.setId(rs.getDouble("cc_id"));
                    csd.setSerial(rs.getString("serial"));
                    csd.setCertificate(rs.getString("certificate"));
                    csd.setPrivateKey(rs.getString("private_key"));
                    csd.setPassword(rs.getString("password"));
                    csd.setIvPrivateKey(rs.getString("iv_private_key"));
                    csd.setIvPassword(rs.getString("iv_password"));
                    emisor.setCsd(csd);
                } else {
                    throw new ServiceException (ErrorCode.EMISOR_NO_EXISTE, "No se encontró el emisor con RFC: " + sRfc);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar emisor por RFC: " + sRfc, e);
        }
        
        if (emisor != null) {
            EmisorCache.put(sRfc, emisor);
        }

        return emisor;
    }
}
