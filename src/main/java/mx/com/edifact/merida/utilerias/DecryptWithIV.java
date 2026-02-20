/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import mx.com.edifact.nom2001.exception.DecryptWithIVException;
import mx.com.edifact.nom2001.exception.ErrorCode;

/**
 *
 * @author rgarcia
 */
public class DecryptWithIV {

    public static byte[] decryptToBytes(String base64Encrypted, String base64IV, String key) throws DecryptWithIVException {
        try {
            byte[] encryptedBytes = Base64.getDecoder().decode(base64Encrypted);
            byte[] ivBytes = Base64.getDecoder().decode(base64IV);
            byte[] finalKey = normalizeKey(key);

            SecretKeySpec secretKey = new SecretKeySpec(finalKey, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

            byte[] plainKeyBytes = cipher.doFinal(encryptedBytes);
            return Base64.getDecoder().decode(plainKeyBytes);
        } catch (InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException ex) {
            throw new DecryptWithIVException(ErrorCode.ERROR_DESCIFRADO_CSD);
        }
    }

    public static String decryptToString(String base64Encrypted, String base64IV, String key) {
        try {
            byte[] encryptedBytes = Base64.getDecoder().decode(base64Encrypted);
            byte[] ivBytes = Base64.getDecoder().decode(base64IV);
            byte[] finalKey = normalizeKey(key);

            SecretKeySpec secretKey = new SecretKeySpec(finalKey, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes, "UTF-8");
        } catch (UnsupportedEncodingException | InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException ex) {
            throw new DecryptWithIVException(ErrorCode.ERROR_DESCIFRADO_CSD);
        }
    }

    public static byte[] normalizeKey(String key) {
        byte[] keyBytes = key.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] finalKey = new byte[32]; // default all to NUL (\0)

        // Copy up to 32 bytes
        System.arraycopy(keyBytes, 0, finalKey, 0, Math.min(keyBytes.length, 32));
        return finalKey;
    }
}
