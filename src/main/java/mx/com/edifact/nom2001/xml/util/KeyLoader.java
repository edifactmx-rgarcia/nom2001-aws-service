package mx.com.edifact.nom2001.xml.util;

import Beans.Certificado;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import mx.com.edifact.merida.utilerias.DecryptWithIV;
import org.apache.commons.ssl.PKCS8Key;

/**
 *
 * @author rgarcia
 */
public class KeyLoader {

    private static final String MASTER_ENCODE = System.getenv("EE_Passphrase");

    public static PrivateKey loadWithIv(Certificado csd) throws Exception {
        try {
            byte[] derKeyBytes = DecryptWithIV.decryptToBytes(csd.getPrivateKey(), csd.getIvPrivateKey(), MASTER_ENCODE);
            String password = DecryptWithIV.decryptToString(csd.getPassword(), csd.getIvPassword(), MASTER_ENCODE);

            PKCS8Key key = new PKCS8Key(derKeyBytes, password.toCharArray());
            // Construimos la PrivateKey
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(key.getDecryptedBytes());
            return KeyFactory.getInstance("RSA").generatePrivate(keySpec);

        } catch (Exception e) {
            throw new Exception("Error al descifrar con AES/IV: " + e.getMessage(), e);
        }
    }
}
