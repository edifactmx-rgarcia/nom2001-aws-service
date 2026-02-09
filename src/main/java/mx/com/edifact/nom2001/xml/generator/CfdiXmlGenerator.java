package mx.com.edifact.nom2001.xml.generator;

import java.util.List;
import mx.gob.sat.cfd._4.Comprobante;
import mx.gob.sat.cfd._4.Comprobante.Complemento;

/**
 *
 * @author rgarcia
 */
public class CfdiXmlGenerator {

    public void assemble(Comprobante comprobante, List<Object> listaComplementos) throws Exception {
        if (listaComplementos == null || listaComplementos.isEmpty()) {
            return;
        }

        if (comprobante.getComplemento() == null) {
            comprobante.setComplemento(new Complemento());
        }

        comprobante.getComplemento().getAny().addAll(listaComplementos);
    }
}
