/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Beans;

/**
 *
 * @author robinsongarcia
 */
public class Certificado {
    private double id;
    private byte[] cer;
    private byte[] key;
    private String password;
    private String serial;
    private String certificado;

    public double getId() {
        return id;
    }

    public void setId(double id) {
        this.id = id;
    }

    public byte[] getCer() {
        return cer;
    }

    public void setCer(byte[] cer) {
        this.cer = cer;
    }

    public byte[] getKey() {
        return key;
    }

    public void setKey(byte[] key) {
        this.key = key;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getCertificado() {
        return certificado;
    }

    public void setCertificado(String certificado) {
        this.certificado = certificado;
    }
}
