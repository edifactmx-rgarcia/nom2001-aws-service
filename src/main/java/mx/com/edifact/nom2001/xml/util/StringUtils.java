package mx.com.edifact.nom2001.xml.util;

/**
 *
 * @author rgarcia
 */
public final class StringUtils {
    
    public static boolean isNotEmpty(String sValue) {
        return sValue != null && !sValue.isBlank();
    }
}
