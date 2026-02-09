package mx.com.edifact.nom2001.xml.util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.GregorianCalendar;
import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

/**
 *
 * @author rgarcia
 */
public final class CfdiValueUtils {

    private CfdiValueUtils() {
    }

    public static String getString(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    public static XMLGregorianCalendar getDate(String date) {
        try {
            LocalDateTime ldt = LocalDateTime.parse(
                    date,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
            );

            GregorianCalendar cal = GregorianCalendar.from(
                    ldt.atZone(ZoneId.systemDefault())
            );
            XMLGregorianCalendar xmlCal = DatatypeFactory.newInstance().newXMLGregorianCalendar(cal);

            xmlCal.setTimezone(DatatypeConstants.FIELD_UNDEFINED);
            xmlCal.setFractionalSecond(BigDecimal.ZERO);

            return xmlCal;
        } catch (Exception ex) {
            return null;
        }
    }

    public static BigDecimal getDecimal(String value) {
        try {
            String v = getString(value);
            return v == null ? null : new BigDecimal(v);
        } catch (Exception ex) {
            return null;
        }
    }

    public static BigDecimal getDecimalDiffCero(String value) {
        BigDecimal decimal = getDecimal(value);
        return (decimal == null || decimal.compareTo(BigDecimal.ZERO) == 0) ? null : decimal;
    }
}
