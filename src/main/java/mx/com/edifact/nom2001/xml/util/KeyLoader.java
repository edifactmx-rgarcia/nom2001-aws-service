package mx.com.edifact.nom2001.xml.util;

import Beans.Certificado;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.com.edifact.merida.utilerias.DecryptWithIV;
import mx.com.edifact.nom2001.exception.DecryptWithIVException;
import mx.com.edifact.nom2001.exception.ErrorCode;
import mx.com.edifact.nom2001.exception.ServiceException;
import org.apache.commons.ssl.PKCS8Key;

/**
 *
 * @author rgarcia
 */
public class KeyLoader {

    private static final String MASTER_ENCODE = System.getenv("EE_Passphrase");

    public static PrivateKey loadWithIv(Certificado csd) {
        try {
            byte[] derKeyBytes = DecryptWithIV.decryptToBytes(csd.getPrivateKey(), csd.getIvPrivateKey(), MASTER_ENCODE);
            String password = DecryptWithIV.decryptToString(csd.getPassword(), csd.getIvPassword(), MASTER_ENCODE);

            PKCS8Key key = new PKCS8Key(derKeyBytes, password.toCharArray());
            // Construimos la PrivateKey
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(key.getDecryptedBytes());
            return KeyFactory.getInstance("RSA").generatePrivate(keySpec);

        } catch (DecryptWithIVException ex) {
            throw new ServiceException(ErrorCode.ERROR_DESCIFRADO_CSD, "Error al descifrar con AES/IV: " + ex.getMessage(), ex);
        } catch (GeneralSecurityException ex) {
            throw new ServiceException(ErrorCode.ERROR_CARGANDO_CSD, ex);
        }
    }
}
