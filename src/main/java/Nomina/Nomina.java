package Nomina;

import Beans.N9000;
import Beans.Response;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import mx.com.edifact.merida.facturacion.ServicioFacturacion;
import mx.com.edifact.merida.nom2001.Doms;

/**
 *
 * @author rgarcia
 */
@WebService(serviceName = "Nomina")
public class Nomina {

    private Response resultado;

    @WebMethod(operationName = "CertificacionNomina")
    @WebResult(name = "factura")
    public Response CertificacionNomina(@WebParam(name = "name") String txt) {
        Doms dom = new Doms();
        dom.aDom(txt);
        N9000 n9000 = dom.getN9000();
        ServicioFacturacion facturacion = new ServicioFacturacion(n9000);
        facturacion.iniciar();
        this.resultado = facturacion.getResultado();
        return this.resultado;
    }
}
