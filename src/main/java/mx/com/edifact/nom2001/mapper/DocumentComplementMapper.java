package mx.com.edifact.nom2001.mapper;

import Beans.Comprobante;
import Beans.Empleado;
import Beans.Totales;
import java.util.ArrayList;
import java.util.List;
import mx.com.edifact.nom2001.dto.database.DocumentComplementDTO;

/**
 *
 * @author rgarcia
 */
public class DocumentComplementMapper {

    public List<DocumentComplementDTO> toDTO(Comprobante aComprobante) {
        
        List<DocumentComplementDTO> listaDocumentComplementDTO = new ArrayList<>();
        Empleado aEmpleado = aComprobante.getEmpleado();
        List<Totales> aListaTotales = aComprobante.getTotales();
        
        aListaTotales.forEach(aTotales -> {
            DocumentComplementDTO aDocumentComplementDTO = DocumentComplementDTO.builder()
                    .version("1.2")
                    .tipoNomina(aTotales.getTipoNomina())
                    .numDiasPagados(aEmpleado.getNumDiasPagados())
                    .fechaPago(aEmpleado.getFechaPago())
                    .fechaInicialPago(aEmpleado.getFechaInicialPago())
                    .fechaFinalPago(aEmpleado.getFechaFinalPago())
                    .totalDeducciones(aTotales.getTotalDeduccion())
                    .totalPercepciones(aTotales.getTotalPercepcion())
                    .totalOtrosPagos(aTotales.getTotalOtrosPagos())
                    .jsonDetalle("{}")
                    .build();
            listaDocumentComplementDTO.add(aDocumentComplementDTO);
        });
        return listaDocumentComplementDTO;
    }
}
