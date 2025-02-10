/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import Beans.ConsultaHoraBO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 *
 * @author robinsongarcia
 */
public class ConsultaHora {

    private static final String URL_CALCULAR_HORA = "https://cfdiee.com/cfdiee/calcular_hora.php";
    private String codigoPostal;
    private String fecha;
    private String error;

    public ConsultaHora(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public ConsultaHora(String codigoPostal, String fecha) {
        this.codigoPostal = codigoPostal;
        this.fecha = fecha;
    }

    public ConsultaHoraBO obtener() throws IOException {
        StringBuilder parametros = new StringBuilder("?codigo_postal=").append(codigoPostal);
        if (fecha != null && !fecha.isEmpty()) {
            parametros.append("&fecha=").append(fecha);
        }
        URL calcular_hora = new URL(URL_CALCULAR_HORA + parametros.toString());

        HttpURLConnection con = (HttpURLConnection) calcular_hora.openConnection();
        con.setRequestMethod("GET");
        con.setRequestProperty("Content-length", "3905");
        con.setDoOutput(true);

        ConsultaHoraBO respuesta = null;

        int responseCode = con.getResponseCode();
        if (responseCode == 200) {
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            Gson gsonp = new GsonBuilder().create();
            try {
                respuesta = gsonp.fromJson(response.toString(), ConsultaHoraBO.class);
            } catch (JsonSyntaxException ex) {
                error = response + " => " + ex.getMessage();
            }

        } else {
            error = "Error al consultar el servicio calcular_hora " + String.valueOf(responseCode);
        }
        return respuesta;
    }

    public String getError() {
        return error;
    }

    public static void main(String[] args) {
        try {
            ConsultaHora consultaHora = new ConsultaHora("97314", "2025-01-24T15:37:25");
            ConsultaHoraBO obtenerHora = consultaHora.obtener();
            if (obtenerHora != null) {
                System.out.println("La fecha actual es " + obtenerHora.getFecha());
            } else {
                System.out.println("Error al consultar la fecha: " + consultaHora.getError());
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
