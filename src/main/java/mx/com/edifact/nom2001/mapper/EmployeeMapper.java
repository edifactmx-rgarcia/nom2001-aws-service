package mx.com.edifact.nom2001.mapper;

import Beans.Comprobante;
import Beans.Empleado;
import mx.com.edifact.nom2001.dto.database.EmployeeDTO;
import mx.com.edifact.nom2001.entity.Emisor;

/**
 *
 * @author rgarcia
 */
public class EmployeeMapper {
    
    public EmployeeDTO toDTO (Comprobante aComprobante, Emisor aEmisorEntity) {
        Empleado aEmpleado = aComprobante.getEmpleado ();
        return EmployeeDTO.builder ()
                .companyId (aEmisorEntity.getId ())
                .rfc (aEmpleado.getRfcEmpleado ())
                .name (aEmpleado.getNombreEmpleado ())
                .taxRegime ("616")
                .fiscalZipCode (aEmpleado.getCodigoPostal ())
                .email (aEmpleado.getEmail ())
                .street (aEmpleado.getCalle ())
                .extNumber (aEmpleado.getNumeroExterior ())
                .intNumber (aEmpleado.getNumeroInterior ())
                .colony (aEmpleado.getColonia ())
                .city (aEmpleado.getMunicipio ())
                .state (aEmpleado.getEstado ())
                .country (aEmpleado.getPais ())
                .build ();
    }
}
