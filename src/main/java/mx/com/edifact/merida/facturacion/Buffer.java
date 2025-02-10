package mx.com.edifact.merida.facturacion;

import java.util.ArrayList;

/**
 *
 * @author RobinsonGarcia
 */
public class Buffer {
    private int limit;
    private ArrayList documentos;
    
    public Buffer(int limit){
        this.limit = limit;
        documentos = new ArrayList();
    }
    
    public void agregar(Object o){
        if (!isFull())
            documentos.add(o);
    }
    
    public Object extraer(){
        Object o = documentos.get(0);
        documentos.remove(0);
        return o;
    }
    
    public boolean isFull(){
        if (documentos.size() >= limit)
            return true;
        else 
            return false;
    }
    
    public boolean isEmpty(){
        if (documentos.isEmpty()){
            return true;
        } else {
            return false;
        }
    }
}
