package Beans;

import java.io.ByteArrayOutputStream;

/**
 *
 * @author Uxmal
 */
public class N9000 {
    private Comprobante Comprobante;
    private TimbreFiscal timbreFiscal;
    private String XML;
    private ByteArrayOutputStream PDF;
    
    public Comprobante getComprobante() {
        return Comprobante;
    }

    public void setComprobante(Comprobante Comprobante) {
        this.Comprobante = Comprobante;
    }

    public TimbreFiscal getTimbreFiscal() {
        return timbreFiscal;
    }

    public void setTimbreFiscal(TimbreFiscal timbreFiscal) {
        this.timbreFiscal = timbreFiscal;
    }

    public String getXML() {
        return XML;
    }

    public void setXML(String XML) {
        this.XML = XML;
    }

    public ByteArrayOutputStream getPDF() {
        return PDF;
    }

    public void setPDF(ByteArrayOutputStream PDF) {
        this.PDF = PDF;
    }
}
