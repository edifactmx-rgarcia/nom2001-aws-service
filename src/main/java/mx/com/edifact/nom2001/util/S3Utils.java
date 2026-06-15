package mx.com.edifact.nom2001.util;

/**
 *
 * @author rgarcia
 */
public class S3Utils {
    
    private static final String PREFIX = "facturas";
    public enum FileType {
        XML ("xml"),
        PDF ("pdf");
        
        private String sType;
        
        private FileType (String sType) {
            this.sType = sType;
        }
        
        public String getType () {
            return sType;
        }
    }
    
    public static String buildS3Path (String sRfcEmisor, String sDate, FileType aFileType, String sUuid) {
        String sShortDate = sDate.replace("-", "").substring(0, 6);
        String sType = aFileType.getType();
        return String.join("/", PREFIX, sRfcEmisor, sShortDate, sType, sUuid + "." + sType);
    }
}
