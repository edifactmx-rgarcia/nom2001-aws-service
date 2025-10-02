/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.codec.binary.Base64;

/**
 *
 * @author rgarcia
 */
public class DecryptWithIV {

    public static String decrypt(String base64Encrypted, String base64IV, String key) throws Exception {
        byte[] encryptedBytes = Base64.decodeBase64(base64Encrypted);
        byte[] ivBytes = Base64.decodeBase64(base64IV);
        byte[] finalKey = normalizeKey(key);

        SecretKeySpec secretKey = new SecretKeySpec(finalKey, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        return new String(decryptedBytes, "UTF-8");
    }

    public static byte[] normalizeKey(String key) {
        byte[] keyBytes = key.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] finalKey = new byte[32]; // default all to NUL (\0)

        // Copy up to 32 bytes
        System.arraycopy(keyBytes, 0, finalKey, 0, Math.min(keyBytes.length, 32));
        return finalKey;
    }
}
