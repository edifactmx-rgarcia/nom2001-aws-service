package mx.com.edifact.merida.admin;

import Beans.Conceptos;
import Beans.Deduccion;
import Beans.Empleado;
import Beans.N9000;
import Beans.Percepcion;
import java.io.ByteArrayOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import mx.com.edifact.nom2001.config.DataSourceProvider;
import mx.com.edifact.nom2001.entity.Emisor;
import org.apache.log4j.Logger;

/**
 *
 * @author RobinsonGarcia
 */
public class AdminDocumento extends Thread {
    private N9000 n9000;
    private Emisor emisor;
    private int idReceptor = 0;
    private int idCotizacion = 0;
    private String XML;
    private ByteArrayOutputStream PDF;
    private static final Logger log = Logger.getLogger(AdminDocumento.class);
        
    public AdminDocumento(N9000 n9000, Emisor emisor, String XML, ByteArrayOutputStream PDF) {
        this.n9000 = n9000;
        this.emisor = emisor;
        this.XML = XML;
        this.PDF = PDF;
    }
    
    @Override
    public void run() {
        insertar();
    }
    
    private void insertar() {
        try (Connection conn = DataSourceProvider.getDataSource().getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                receptor (conn);
                cotizacion (conn);
                cotregistro (conn);
                concepto (conn);
                complemento (conn);
                insertarComprobanteHashes(conn);
                
                conn.commit();
            } catch (Exception ex) {
                try {
                    conn.rollback();
                } catch (SQLException rbEx) {
                    log.error("Error al hacer rollback.", rbEx);
                }

                log.error(
                    n9000.getComprobante()
                          .getEmision()
                          .getRfcEmpresa()
                    + ". Error al insertar o actualizar registros.",
                    ex
                );

                throw ex; // IMPORTANTE: propaga para SOAP fault si aplica
            }
        } catch (Exception ex) {
            log.error("Error general en inserción de comprobante.", ex);
        }
    }
    
    private void receptor(Connection conn) throws SQLException{
        Empleado receptor = n9000.getComprobante().getEmpleado();
        String consulta = "SELECT receptor_id FROM receptor WHERE rfc = ?";
        
        try (PreparedStatement pstconsulta = conn.prepareStatement(consulta)) {
        
            pstconsulta.setString(1, receptor.getRfcEmpleado());
            
            try (ResultSet rsconsulta = pstconsulta.executeQuery ()) {
            
                if (rsconsulta != null && rsconsulta.next()) {
                    idReceptor = rsconsulta.getInt(1);
                }
                String query;
                if (idReceptor == 0){
                    query = "INSERT INTO receptor ("
                      /*01*/+ "clave_receptor,"
                      /*02*/+ "nombre,"
                      /*03*/+ "calle,"
                      /*04*/+ "noexterior,"
                      /*05*/+ "nointerior,"
                      /*06*/+ "colonia,"
                      /*07*/+ "localidad,"
                      /*08*/+ "referencia,"
                      /*09*/+ "municipio,"
                      /*10*/+ "estado,"
                      /*11*/+ "pais,"
                      /*12*/+ "codigopostal,"
                      /*13*/+ "correoelectronico,"
                      /*14*/+ "telefono,"
                      /*15*/+ "contacto,"
                      /*16*/+ "portal_id,"
                      /*17*/+ "rfc"

                            + ") VALUES ("
                            + "?, ?, ?, ?, ?, ?, ?, ?, ?, ?,"
                            + "?, ?, ?, ?, ?, ?, ?"
                            + ")";
                } else {
                    query = "UPDATE receptor SET "
                      /*01*/+ "clave_receptor = ?,"
                      /*02*/+ "nombre = ?,"
                      /*03*/+ "calle = ?,"
                      /*04*/+ "noexterior = ?,"
                      /*05*/+ "nointerior = ?,"
                      /*06*/+ "colonia = ?,"
                      /*07*/+ "localidad = ?,"
                      /*08*/+ "referencia = ?,"
                      /*09*/+ "municipio = ?,"
                      /*10*/+ "estado = ?,"
                      /*11*/+ "pais = ?,"
                      /*12*/+ "codigopostal = ?,"
                      /*13*/+ "correoelectronico = ?,"
                      /*14*/+ "telefono = ?,"
                      /*15*/+ "contacto = ?,"
                      /*16*/+ "portal_id = ? "
                      /*17*/+ "WHERE rfc = ?";
                }

                try (PreparedStatement pst = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

                    pst.setString(1, receptor.getNumEmpleado());
                    pst.setString(2, receptor.getNombreEmpleado());
                    pst.setString(3, receptor.getCalle());
                    pst.setString(4, receptor.getNumeroExterior());
                    pst.setString(5, receptor.getNumeroInterior());
                    pst.setString(6, receptor.getColonia());
                    pst.setString(7, receptor.getLocalidad());
                    pst.setString(8, "");
                    pst.setString(9, receptor.getMunicipio());
                    pst.setString(10, receptor.getEstado());
                    pst.setString(11, receptor.getPais());
                    pst.setString(12, receptor.getCodigoPostal());
                    pst.setString(13, "");
                    pst.setString(14, "");
                    pst.setString(15, "");
                    pst.setInt(16, emisor.getPortal());
                    pst.setString(17, receptor.getRfcEmpleado());

                    pst.execute();

                    if (idReceptor == 0){
                        try (ResultSet rs = pst.getGeneratedKeys() ) {
                            if (rs != null && rs.next ()) {
                                idReceptor = rs.getInt(1);
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void cotizacion(Connection conn) throws SQLException{    
        String query = "INSERT INTO cotizacion ("
          /*01*/+ "receptor_id,"
          /*02*/+ "clave_cotizacion,"
          /*03*/+ "serie,"
          /*04*/+ "folio,"
          /*05*/+ "fecha,"
          /*06*/+ "formadepago,"
          /*07*/+ "condicionesdepago,"
          /*08*/+ "subtotal,"
          /*09*/+ "iva,"
          /*10*/+ "pctiva,"
          /*11*/+ "descuento,"
          /*12*/+ "motivodescuento,"
          /*13*/+ "tipocambio,"
          /*14*/+ "moneda,"
          /*15*/+ "total,"
          /*16*/+ "totalenletras,"
          /*17*/+ "tipodecomprobante,"
          /*18*/+ "metododepago,"
          /*19*/+ "lugarexpedicion,"
          /*20*/+ "numctapago,"
          /*21*/+ "foliofiscalorig,"
          /*22*/+ "seriefoliofiscalorig,"
          /*23*/+ "fechafoliofiscalorig,"
          /*24*/+ "montofoliofiscalorig,"
          /*25*/+ "regimenfiscal,"
          /*26*/+ "portal_id,"
          /*27*/+ "tipocfdi_id,"
          /*28*/+ "idNom2001,"
          /*29*/+ "hashNom2001"
                + ") VALUES ("
                + "?, ?, ?, ?, ?, ?, ?, ?, ?, ?,"
                + "?, ?, ?, ?, ?, ?, ?, ?, ?, ?,"
                + "?, ?, ?, ?, ?, ?, ?, ?, ?"
                + ")";

        try (PreparedStatement pst = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);) {
        
            pst.setInt(1, idReceptor);
            pst.setString(2, "");
            pst.setString(3, n9000.getComprobante().getEmision().getSerie());
            pst.setString(4, n9000.getComprobante().getEmision().getFolio());
            pst.setString(5, n9000.getComprobante().getEmision().getFechaEmision());
            pst.setString(6, "PAGO EN UNA SOLA EXHIBICION");
            pst.setString(7, "");
            pst.setDouble(8, Double.valueOf(n9000.getComprobante().getTotales().get(0).getSubtotal())); //RAMON
            pst.setDouble(9, null != null ? Double.valueOf(0.0d) : 0.0d);
            pst.setDouble(10, 0.0d);
            pst.setDouble(11, Double.valueOf(n9000.getComprobante().getTotales().get(0).getDescuento())); //RAMON
            pst.setString(12, "Deducciones nomina");
            pst.setDouble(13, 1.0000d);
            pst.setString(14, "MXN");
            pst.setDouble(15, Double.valueOf(n9000.getComprobante().getTotales().get(0).getTotal()));//RAMON
            pst.setString(16, ""); //Total en letras pendiente
            pst.setString(17, "egreso");
            pst.setString(18, defmdpago(n9000.getComprobante().getEmpleado().getBanco()));
            pst.setString(19, emisor.getEstado() + ", " + emisor.getPais());
            pst.setString(20, "NO IDENTIFICADO");
            pst.setString(21, "0");//Folio Fiscal Original
            pst.setString(22, "");//Serie Folio Fiscal Original
            pst.setString(23, "");//Monto Folio Fiscal Original
            pst.setDouble(24, 0.0d);//Monto Folio Fiscal Original
            pst.setString(25, emisor.getRegimenfiscal());
            pst.setInt(26, emisor.getPortal());
            pst.setInt(27, 9);
            // Datos de identificación Nom2001
            String idNom2001 = (n9000.getComprobante().getEmision().getIdNom2001() != null && !n9000.getComprobante().getEmision().getIdNom2001().isEmpty()) ? n9000.getComprobante().getEmision().getIdNom2001() : null;
            String hashNom2001 = (n9000.getComprobante().getHashNom2001() != null && !n9000.getComprobante().getHashNom2001().isEmpty()) ? n9000.getComprobante().getHashNom2001() : null;
            pst.setString(28, idNom2001);
            pst.setString(29, hashNom2001);

            pst.execute();
            try (ResultSet rs = pst.getGeneratedKeys()) {
                if(rs != null && rs.next()){
                    idCotizacion = rs.getInt(1);
                }
            }
        }
    }    
    
    private void cotregistro (Connection conn) throws SQLException{
        String query = "INSERT INTO digital_stamps("
          /*01*/+ "document_id,"
          /*02*/+ "version,"
          /*03*/+ "issuer_stamp_number,"
          /*04*/+ "uuid,"
          /*05*/+ "stamp_date"
                + ") VALUES("
                + "?, ?, ?, ?, ?"
                + ")";
        
        try (PreparedStatement pst = conn.prepareStatement(query)) {
        
            pst.setInt(1, idCotizacion);
            pst.setString(2, "4.0");
            pst.setString(3, "");
            pst.setString(4, n9000.getTimbreFiscal().getUUID());
            pst.setString(5, n9000.getTimbreFiscal().getFechaTimbrado());

            pst.execute();
        }
    }
    
    private void insertarComprobanteHashes(Connection conn) throws SQLException {
        String query = "INSERT INTO comprobante_hashes (hash, cancelacion_status, cotizacion_id) values (?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement (query)) {
            pst.setString(1, n9000.getComprobante().getHashUnico());
            pst.setString(2, "N");
            pst.setInt(3, idCotizacion);
            pst.execute();
        }
    }
    
    private void concepto(Connection conn) throws SQLException{
            
        String query = "INSERT INTO detallecotizacion ("
          /*01*/+ "cotizacion_id,"
          /*02*/+ "cantidad,"
          /*03*/+ "unidad,"
          /*04*/+ "noidentificacion,"
          /*05*/+ "descripcion,"
          /*06*/+ "valorunitario,"
          /*07*/+ "importe"
                + ") VALUES("
                + "?, ?, ?, ?, ?, ?, ?"
                + ")";

        try (PreparedStatement pst = conn.prepareStatement (query) ) {
            pst.setInt(1, idCotizacion);
            pst.setString(2, "1");
            pst.setString(3, "Servicio");
            pst.setString(4, "");
            pst.setString(5, n9000.getComprobante().getTotales().get(0).getLotedenomina()); //RAMON
            pst.setDouble(6, Double.valueOf(n9000.getComprobante().getTotales().get(0).getSubtotal())); //RAMON
            pst.setDouble(7, Double.valueOf(n9000.getComprobante().getTotales().get(0).getSubtotal())); //RAMON

            pst.execute();
        }
    }
    
    private void complemento(Connection conn) throws SQLException {
        Conceptos conceptos = n9000.getComprobante().getConceptos().get(0); //RAMON
        /*punidad*/
        StringBuilder pUnidad = new StringBuilder();
        List<Percepcion> percepciones = conceptos.getPercepciones().getPercepcion();
        int totalPercepciones = percepciones.size();
        for (int i = 0; i < totalPercepciones; i++)
        {
            String unidad = percepciones.get(i).getPUnidad();
            pUnidad.append(unidad.isEmpty() ? " " : unidad).append("|");
        }
        /*punidad*/
        StringBuilder dUnidad = new StringBuilder();
        List<Deduccion> deducciones = conceptos.getListaDeducciones();
        int totalDeducciones = deducciones.size();
        for (int i = 0; i < totalDeducciones; i++)
        { 
            String unidad = deducciones.get(i).getDUnidad();
            dUnidad.append(unidad.isEmpty() ? " " : unidad).append("|");
        }
        String query = "INSERT INTO complemento ("
          /*01*/+ "cotizacion_id,"
          /*02*/+ "salariodiario,"
          /*03*/+ "tiposalario,"
          /*04*/+ "leyenda,"
          /*05*/+ "punidad,"
          /*06*/+ "dunidad,"
          /*07*/+ "fecha_inicio_rel_laboral_pdf,"
          /*08*/+ "antiguedad_pdf,"
          /*09*/+ "sdi_pdf"
                + ") VALUES ("
                + "?, ?, ?, ?, ?, ?, ?, ?, ?"
                + ")";
        
        Empleado empleado = n9000.getComprobante().getEmpleado();
        
        try (PreparedStatement pst = conn.prepareStatement (query)) {
            pst.setInt(1, idCotizacion);
            pst.setString(2, empleado.getSalarioDiario().isEmpty() ? null : empleado.getSalarioDiario());
            pst.setString(3, empleado.getTipoSalario());
            pst.setString(4, n9000.getComprobante().getEmision().getLeyenda());
            pst.setString(5, pUnidad.toString());
            pst.setString(6, dUnidad.toString());
            pst.setBoolean(7, empleado.isFechaInicioRelLaboralPDF());
            pst.setBoolean(8, empleado.isAntiguedadPDF());
            pst.setString(9, empleado.getSalarioDiarioIntegrado());

            pst.execute();
        }
    }
    
    
    
    private String defmdpago(String banco) {
        String metodoDePago = "NO IDENTIFICADO";
        if (banco != null && !banco.trim().equals("")) 
            metodoDePago = "TRANSFERENCIA BANCARIA";
        return metodoDePago;
    }
}

