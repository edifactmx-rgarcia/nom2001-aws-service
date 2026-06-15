package mx.com.edifact.nom2001.mapper;

import Beans.Comprobante;
import Beans.Empleado;
import mx.com.edifact.nom2001.dto.database.ReceiverDTO;

/**
 *
 * @author rgarcia
 */
public class ReceiverMapper {
    
    public ReceiverDTO toDTO (Comprobante aComprobante) {
        Empleado aEmpleado = aComprobante.getEmpleado ();
        return ReceiverDTO.builder()
                .rfc (aEmpleado.getRfcEmpleado ())
                .name (aEmpleado.getNombreEmpleado ())
                .taxRegime ("616")
                .fiscalZipCode (aEmpleado.getCodigoPostal ())
                .email (aEmpleado.getEmail ())
                .numEmpleado (aEmpleado.getNumEmpleado ())
                .curp (aEmpleado.getCURP ())
                .numSeguridadSocial (aEmpleado.getNumSeguridadSocial ())
                .build ();
    }
}
