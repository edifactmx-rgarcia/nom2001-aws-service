/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;



/**
 *
 * @author RobinsonGarcia
 */
public class Format {
    
    public static String number(String number){
        return Format.number(number, 0);
    }
    
    public static String number(String number, int decimals){
        return Format.number(number, decimals, ".", ",");
    }
    
    public static String number(String number, int decimals, String dec_point, String thousands_sep){
        StringBuilder format = new StringBuilder();
        format.append("###").append(thousands_sep).append("###").append(thousands_sep).append("##0");
        if (decimals > 0){
            format.append(dec_point);
        }
        for (int i = 0; i < decimals; i++){
            format.append("0");
        }
        DecimalFormat decimalFormat = new DecimalFormat(format.toString());
        String num = decimalFormat.format(Double.parseDouble(number));
        return num;
    }
    
    /**
     * 
     * @return 
     */
    public static String getCurrentDate() {
        Date date = new Date();
        SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        return formatoFecha.format(date);
    }
    
    public static String date(String date, String format) {
        if(!date.equals("")){
            try {
                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
                Date dt = formatter.parse(date);
                SimpleDateFormat formatoFecha = new SimpleDateFormat(format);
                return formatoFecha.format(dt);
            } catch (ParseException ex) {
                return date;
            }
        }else{
            return null;
        } 
    }
    
    public static XMLGregorianCalendar dateXmlGregorianCalendar(String date, String format) {
        try {
            Date dob;
            DateFormat df = new SimpleDateFormat(format);
            dob = df.parse( date );
            
            GregorianCalendar cal = new GregorianCalendar();
            cal.setTime(dob);
            /**
             * @EdgarMorales (Tanis)
             */
            XMLGregorianCalendar xmlDate2 = DatatypeFactory.newInstance().newXMLGregorianCalendar(df.format(dob));
            xmlDate2.setTimezone(DatatypeConstants.FIELD_UNDEFINED);
            xmlDate2.setFractionalSecond(BigDecimal.ZERO);
            return xmlDate2;
        } catch (Exception ex) {
            //Logger.getLogger(Xml.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }
}
