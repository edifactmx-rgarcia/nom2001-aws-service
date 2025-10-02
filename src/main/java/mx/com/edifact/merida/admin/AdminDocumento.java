package mx.com.edifact.merida.admin;

import Beans.Conceptos;
import Beans.Deduccion;
import Beans.Emisor;
import Beans.Empleado;
import Beans.N9000;
import Beans.Percepcion;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import mx.com.edifact.merida.utilerias.ConnectionManager;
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
    Logger log = Logger.getLogger(AdminDocumento.class);;
    ConnectionManager connection = new ConnectionManager();
        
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
        connection.connect();
        try {
            connection.conn.setAutoCommit(false);
            cotizacion();
            receptor();
            cotregistro();
            complemento();
            insertarComprobanteHashes();
            connection.conn.commit();
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error(n9000.getComprobante().getEmision().getRfcEmpresa() +". Error al insertar o actualizar los registros. " + ex.getMessage());
            try {
                connection.conn.rollback();
            } catch (SQLException ex1) {
                log.error("Error al hacer rollback a los registros. " + ex1.getMessage());
            }
        }
        connection.disconnect();
    }
    
    private void receptor() throws SQLException {
        Empleado receptor = n9000.getComprobante().getEmpleado();
        String sql = "INSERT INTO employees (" +
                "company_id, rfc, name, tax_regime, fiscal_zip_code, email," +
                "street, ext_number, int_number, colony, city, state, country) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "id = LAST_INSERT_ID(id)," +
                "name = VALUES(name)," +
                "tax_regime = VALUES(tax_regime)," +
                "fiscal_zip_code = VALUES(fiscal_zip_code)," +
                "email = VALUES(email)," +
                "street = VALUES(street)," +
                "ext_number = VALUES(ext_number)," +
                "int_number = VALUES(int_number)," +
                "colony = VALUES(colony)," +
                "city = VALUES(city)," +
                "state = VALUES(state)," +
                "country = VALUES(country)";
        
        PreparedStatement stmt = this.connection.conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        stmt.setInt(1, emisor.getId());                   // company_id
        stmt.setString(2, receptor.getRfcEmpleado());     // rfc
        stmt.setString(3, receptor.getNombreEmpleado());  // name
        stmt.setString(4, "605");                         // tax_regime
        stmt.setString(5, receptor.getCodigoPostal());    // fiscal_zip_code
        stmt.setString(6, receptor.getEmail());           // email
        stmt.setString(7, receptor.getCalle());           // street
        stmt.setString(8, receptor.getNumeroExterior());  // ext_number
        stmt.setString(9, receptor.getNumeroInterior());  // int_number
        stmt.setString(10, receptor.getColonia());        // colony
        stmt.setString(11, receptor.getMunicipio());      // city
        stmt.setString(12, receptor.getEstado());         // state
        stmt.setString(13, receptor.getPais());           // country

        stmt.executeUpdate();

        // Obtener el ID (insertado o actualizado)
        try (ResultSet rs = stmt.getGeneratedKeys()) {
            if (rs.next()) {
                long employeeId = rs.getLong(1);


                // insertar registro de receivers
                String receiverQuery = "INSERT INTO receivers(employee_id, rfc, name, tax_regime, fiscal_zip_code, address, document_id) VALUES (?,?,?,?,?,?,?)";
                PreparedStatement receiverPstm = this.connection.conn.prepareStatement(receiverQuery, Statement.RETURN_GENERATED_KEYS);
                
                receiverPstm.setLong(1, employeeId);                       // employee_id
                receiverPstm.setString(2, receptor.getRfcEmpleado());     // rfc
                receiverPstm.setString(3, receptor.getNombreEmpleado());  // name
                receiverPstm.setString(4, "605");                         // tax_regime
                receiverPstm.setString(5, receptor.getCodigoPostal());    // fiscal_zip_code
                receiverPstm.setString(6, null);                          // address
                receiverPstm.setInt(7, idCotizacion);                     // address
            
                receiverPstm.execute();
                ResultSet receiverResult = receiverPstm.getGeneratedKeys();
                if(receiverResult != null && receiverResult.next()) {
                    idReceptor = receiverResult.getInt(1);
                }
            }
        }
    }
    
    private void cotizacion() throws SQLException{    
        String query = "INSERT INTO documents(company_id, folio_erp, serie, folio, date, payment_method, payment_way, subtotal, discount, currency, exchange_rate, total, cfdi_type, document_type, place_of_issue, tax_regime, status) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        String idNom2001 = (n9000.getComprobante().getEmision().getIdNom2001() != null && !n9000.getComprobante().getEmision().getIdNom2001().isEmpty()) ? n9000.getComprobante().getEmision().getIdNom2001() : null;
        PreparedStatement pst = connection.conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
        pst.setInt(1, emisor.getId());
        pst.setString(2, idNom2001);
        pst.setString(3, n9000.getComprobante().getEmision().getSerie());
        pst.setString(4, n9000.getComprobante().getEmision().getFolio());
        pst.setString(5, n9000.getComprobante().getEmision().getFechaEmision());
        pst.setString(6, "");
        pst.setString(7, "PUE");
        pst.setDouble(8, Double.valueOf(n9000.getComprobante().getTotales().get(0).getSubtotal()));
        pst.setDouble(9, Double.valueOf(n9000.getComprobante().getTotales().get(0).getDescuento()));
        pst.setString(10, "MXN");
        pst.setString(11, null);
        pst.setDouble(12, Double.valueOf(n9000.getComprobante().getTotales().get(0).getTotal()));
        pst.setString(13, "N");
        pst.setString(14, "Nómina");
        pst.setString(15, emisor.getCodigoPostal());
        pst.setString(16, emisor.getRegimenfiscal());
        pst.setString(17, "STAMPED");

        pst.execute();
        ResultSet rs = pst.getGeneratedKeys();
        if(rs != null && rs.next()){
            idCotizacion = rs.getInt(1);
        }
    }    
    
    private void cotregistro() throws SQLException{
        String query = "INSERT INTO digital_stamps(document_id, version, uuid, sat_cert_number, issuer_cert_number, sat_seal, cfdi_seal, stamp_date) "
                + "VALUES (?,?,?,?,?,?,?,?)";

        PreparedStatement pst = connection.conn.prepareStatement(query);
        pst.setInt(1, idCotizacion);
        pst.setString(2, "4.0");
        pst.setString(3, n9000.getTimbreFiscal().getUUID());
        pst.setString(4, n9000.getTimbreFiscal().getNoCertificadoSAT());
        pst.setString(5, emisor.getCsd().getSerial());
        pst.setString(6, n9000.getTimbreFiscal().getSelloSAT());
        pst.setString(7, n9000.getTimbreFiscal().getSelloCFD());
        pst.setString(8, n9000.getTimbreFiscal().getFechaTimbrado());
        
        pst.execute();
    }
    
    private void insertarComprobanteHashes() throws SQLException {
        String query = "INSERT INTO hashes (document_id, hash, cancellation_status) values (?, ?, ?)";
        PreparedStatement pst = connection.conn.prepareStatement(query);
        pst.setInt(1, idCotizacion);
        pst.setString(2, n9000.getComprobante().getHashUnico());
        pst.setString(3, "N");
        
        pst.execute();
    }
    
    private void concepto() throws SQLException{
            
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

        PreparedStatement pst = connection.conn.prepareStatement(query);
        pst.setInt(1, idCotizacion);
        pst.setString(2, "1");
        pst.setString(3, "Servicio");
        pst.setString(4, "");
        pst.setString(5, n9000.getComprobante().getTotales().get(0).getLotedenomina()); //RAMON
        pst.setDouble(6, Double.valueOf(n9000.getComprobante().getTotales().get(0).getSubtotal())); //RAMON
        pst.setDouble(7, Double.valueOf(n9000.getComprobante().getTotales().get(0).getSubtotal())); //RAMON

        pst.execute();
    }
    
    private void complemento() throws SQLException {
        Conceptos conceptos = n9000.getComprobante().getConceptos().get(0); //RAMON
        /*punidad*/
        StringBuilder pUnidad = new StringBuilder();
        ArrayList<Percepcion> percepciones = conceptos.getPercepciones().getPercepcion();
        int totalPercepciones = percepciones.size();
        for (int i = 0; i < totalPercepciones; i++)
        {
            String unidad = percepciones.get(i).getPUnidad();
            pUnidad.append(unidad.isEmpty() ? " " : unidad).append("|");
        }
        /*punidad*/
        StringBuilder dUnidad = new StringBuilder();
        ArrayList<Deduccion> deducciones = conceptos.getDeducciones().getDeduccion();
        int totalDeducciones = deducciones.size();
        for (int i = 0; i < totalDeducciones; i++)
        { 
            String unidad = deducciones.get(i).getDUnidad();
            dUnidad.append(unidad.isEmpty() ? " " : unidad).append("|");
        }
        String query = "INSERT INTO additional_data(document_id, daily_salary, salary_type, legend, earnings_unit, deductions_unit, print_employment_start_date, print_seniority, print_sdi) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";
        
        Empleado empleado = n9000.getComprobante().getEmpleado();
        
        PreparedStatement pst = connection.conn.prepareStatement(query);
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
    
    
    
    private String defmdpago(String banco) {
        String metodoDePago = "NO IDENTIFICADO";
        if (banco != null && !banco.trim().equals("")) 
            metodoDePago = "TRANSFERENCIA BANCARIA";
        return metodoDePago;
    }
}

