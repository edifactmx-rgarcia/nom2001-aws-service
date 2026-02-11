package mx.com.edifact.nom2001.dto.database;

import lombok.Builder;
import lombok.Getter;

/**
 *
 * @author rgarcia
 */
@Getter
@Builder
public class DocumentComplementDTO {

    private String version;
    private String tipoNomina;
    private String numDiasPagados;
    private String fechaPago;
    private String fechaInicialPago;
    private String fechaFinalPago;
    private String totalDeducciones;
    private String totalPercepciones;
    private String totalOtrosPagos;
    private String jsonDetalle;
}
