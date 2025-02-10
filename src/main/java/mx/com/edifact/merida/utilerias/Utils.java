/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import java.math.BigDecimal;

/**
 *
 * @author robinsongarcia
 */
public class Utils {
    
    
    public static boolean strInArray(String key, String[] array) {
        for (String value : array) {
            if (key.contains(value))
                return true;
        }
        return false;
    }
    
    public static BigDecimal getDecimal(String value) {
        if (value != null && !value.isEmpty()) {
            try {
                return new BigDecimal(value);
            } catch(Exception ex) {
                return null;
            }
        }
        return null;
    }
}
