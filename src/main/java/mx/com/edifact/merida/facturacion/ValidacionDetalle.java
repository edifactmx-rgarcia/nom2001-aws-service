package mx.com.edifact.merida.facturacion;

import java.util.ArrayList;

/**
 *
 * @author RobinsonGarcia
 */
public class ValidacionDetalle {
    ArrayList detalle;
    
    public ValidacionDetalle(){
        detalle = new ArrayList();
        detalle.add("POSICION");
        detalle.add("CODIGO");
        detalle.add("CANTIDAD ORDENADA");
        detalle.add("CANTIDAD ENVIADA");
        detalle.add("DESCRIPCION PARTIDA");
        detalle.add("NOTAL");
        detalle.add("UNIDAD DE MEDIDA");
        detalle.add("PRECIO UNITARIO");
        detalle.add("IMPORTE PARTIDA");
        detalle.add("PEDIMENTO");
        detalle.add("FECHA PEDIMENTO");
        detalle.add("ADUANA");
        detalle.add("CANTIDAD");
    }
    
    public boolean esdetalle(String etiqueta){
        return detalle.contains(etiqueta);
    }
}
