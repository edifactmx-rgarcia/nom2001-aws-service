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
    private String serial;
    private String certificate;
    private String privateKey;
    private String password;
    private String ivPrivateKey;
    private String ivPassword;

    public double getId() {
        return id;
    }

    public void setId(double id) {
        this.id = id;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getCertificate() {
        return certificate;
    }

    public void setCertificate(String certificate) {
        this.certificate = certificate;
    }

    public String getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(String privateKey) {
        this.privateKey = privateKey;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getIvPrivateKey() {
        return ivPrivateKey;
    }

    public void setIvPrivateKey(String ivPrivateKey) {
        this.ivPrivateKey = ivPrivateKey;
    }

    public String getIvPassword() {
        return ivPassword;
    }

    public void setIvPassword(String ivPassword) {
        this.ivPassword = ivPassword;
    }
}
