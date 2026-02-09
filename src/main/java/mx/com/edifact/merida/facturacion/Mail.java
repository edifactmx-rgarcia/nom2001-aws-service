package mx.com.edifact.merida.facturacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import mx.com.edifact.merida.admin.AdminParametros;
import mx.com.edifact.merida.utilerias.Mailer;
import mx.com.edifact.nom2001.config.DataSourceProvider;
import org.apache.log4j.Logger;

/**
 *
 * @author RobinsonGarcia
 */
public class Mail {

    Logger log = Logger.getLogger(Mail.class);

    public void enviar(String ruta, String name, String uuid) {
        String sXml = name;
        String sPdf = name.replace(".xml", ".pdf");

        String sQuery = "SELECT receptor.nombre, receptor.correoelectronico FROM cotizacion "
                + "INNER JOIN cotregistro ON cotizacion.cotizacion_id = cotregistro.cotizacion_id "
                + "INNER JOIN receptor ON cotizacion.receptor_id = receptor.receptor_id "
                + "WHERE cotregistro.uuid = ?";
        try (Connection conn = DataSourceProvider.getDataSource().getConnection();
                PreparedStatement pst = conn.prepareStatement(sQuery)) {

            pst.setString(1, uuid);

            String nombre = null;
            String correoelectronico = null;
            try (ResultSet registro = pst.executeQuery()) {

                if (registro != null && registro.next()) {
                    nombre = registro.getString("nombre");
                    correoelectronico = null;//Parametros.parametros.getProperty("email");
                }
            }

            String sQueryEmisor = "SELECT * FROM emisor WHERE emisor_id = 1";
            try (Statement st = conn.createStatement()) {
                try (ResultSet emisor = st.executeQuery(sQueryEmisor)) {
                    if (emisor.next()) {
                        AdminParametros param = new AdminParametros();
                        ArrayList row_parametros = param.getParametros();
                        String tipoServidor = row_parametros.get(0).toString();
                        String servidorDeCorreo = row_parametros.get(1).toString();
                        String cuentaCorreoElectronico = row_parametros.get(2).toString();
                        String usuarioCorreoElectronico = row_parametros.get(3).toString();
                        String contrasenaCorreoElectronico = row_parametros.get(4).toString();
                        boolean autenticacion = row_parametros.get(5).toString().equals("S");

                        Mailer mailer = new Mailer();
                        mailer.setProtocol(tipoServidor);
                        mailer.setHost(servidorDeCorreo);
                        mailer.setUser(usuarioCorreoElectronico);
                        mailer.setPasswd(contrasenaCorreoElectronico);
                        mailer.setPort(25);
                        mailer.setAuth(autenticacion);
                        mailer.setFrom(cuentaCorreoElectronico);

                        String[] correos = correoelectronico.split(";");
                        int tcorreos = correos.length;
                        for (int i = 0; i < tcorreos; i++) {
                            mailer.addTo(correos[i]);
                        }

                        mailer.addSubject("Ha recibido una factura electrónica para " + nombre);

                        String str_body = "<b>Estimado cliente: </b><br/>"
                                + "Usted est&aacute; recibiendo un CFDI (Factura Electr&oacute;nica) de " + emisor.getString("nombre")
                                + "<p>De acuerdo a la reglamentaci&oacute;n del Servicio de Administraci&oacute;n Tributaria (SAT) publicada en el "
                                + "Diario Oficial de la Federaci&oacute;n (RMISC 2004) el 31 de mayo del 2004, la factura  electr&oacute;nica es "
                                + "100% valida y legal.</p>"
                                + "<p>A partir de ahora la entrega del documento fiscal (FACTURA  ELECTRONICA) ser&aacute;; emitida y entregada "
                                + "por correo electr&oacute;nico a nuestros socios de negocio.</p>"
                                + "<p>Cabe destacar que la factura electr&oacute;nica se entregar&aacute; en formato PDF y archivo XML, el "
                                + "cual podr&aacute; imprimir libremente e incluirla en su contabilidad (Articulo 29, Fracci&oacute;n IV de "
                                + "CFF), resguardar la impresi&oacute;n y archivo XML por un periodo de 5 a&ntilde;os.</p>"
                                + "<p>Importante: Contenido de la Factura Electr&oacute;nica</p>"
                                + "<p>En el anexo 20 del  Diario Oficial de la Federaci&oacute;n, publicado el 1 de septiembre de 2004, en "
                                + "p&aacute;rrafo 2.22.8, se estipula que la impresi&oacute;n de la factura electr&oacute;nica, que  "
                                + "adem&aacute;s de los datos fiscales y comerciales, deber&aacute; contener la cadena original, el "
                                + "certificado de sello digital, el sello digital y la leyenda: \"Este documento es una representaci&oacute;n "
                                + "impresa de un CFDI\".</p>"
                                + "<p><a href=\"http://edifact.com.mx\"><h2>Sistema de facturacion electr&oacute;nica - EdifactMx</h2></a></p>"
                                + "<p>Si usted desea que llegue el comprobante fiscal a otro correo electr&oacute;nico notifiquelo a: "
                                + limpiar(emisor.getString("correoelectronico")) + "</p>"
                                + "<p>Saludos</p>"
                                + "<p>" + emisor.getString("nombre") + ""
                                + "<br/>" + emisor.getString("calle") + ", " + emisor.getString("noexterior") + " " + limpiar(emisor.getString("nointerior")) + ", COL. " + emisor.getString("colonia") + ""
                                + "<br/>" + emisor.getString("municipio") + ", " + emisor.getString("estado") + ", " + emisor.getString("pais") + ", C.P. " + emisor.getString("codigopostal") + "</p>";

                        mailer.addBody(str_body, "html");

                        mailer.addAttachment(ruta + "/" + sXml, sXml);
                        mailer.addAttachment(ruta.replace("xml", "pdf") + "/" + sPdf, sPdf);

                        if (!mailer.send()) {
                            log.error(mailer.getError());
                        } else {
                            String sQueryUpdate = "UPDATE cotregistro SET enviado = 'S' WHERE uuid = ?";
                            try (PreparedStatement pst2 = conn.prepareStatement(sQueryUpdate)) {
                                pst2.setString(1, uuid);
                                pst2.execute();
                            }
                        }
                    }
                }
            }

        } catch (SQLException ex) {
            log.error(ex.getMessage());
        }
    }

    private String limpiar(String cadena) {
        if (cadena == null || cadena.isEmpty()) {
            return "";
        } else {
            return cadena.trim();
        }
    }
}
