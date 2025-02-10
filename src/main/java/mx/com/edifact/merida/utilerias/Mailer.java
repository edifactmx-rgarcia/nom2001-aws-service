/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.edifact.merida.utilerias;

import java.io.File;
import java.util.ArrayList;
import java.util.Properties;
import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

/**
 *
 * @author RobinsonGarcia
 */
public class Mailer {
    
    private Session session;
    
    private String from;
    private ArrayList to;
    private String subject;
    private String body;
    private String type;
    private ArrayList attachments;
    
    //Datos del servidor
    private String protocol;
    private String host;
    private int port;
    private boolean auth;
    private String user;
    private String passwd;
    
    private String error;
    
    public Mailer(){
        port = 25;
        protocol = "smtp";
        auth = true;
        error = null;
    }
    
    public boolean send(){
        try {
            open();
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            
            if (to != null){
                int totalTo = to.size();
                for (int i = 0; i < totalTo; i++){
                    //Local to
                    String lto = to.get(i).toString();
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(lto));
                }
            }
            message.setSubject(subject);
            
            BodyPart textoBody = new MimeBodyPart();
           
            MimeMultipart multiParte = new MimeMultipart();
            if (type != null && type.equals("html"))
                textoBody.setContent(body, "text/html");
            else
                textoBody.setText(body);    
            multiParte.addBodyPart(textoBody);
            
            if(attachments != null){
                int totalAttachments = attachments.size();
                for (int i = 0; i < totalAttachments; i++){
                    ArrayList attachment = (ArrayList) attachments.get(i);
                    BodyPart fileAdjunto = new MimeBodyPart();
                    fileAdjunto.setDataHandler(new DataHandler(new FileDataSource((File) attachment.get(0))));
                    fileAdjunto.setFileName(attachment.get(1).toString());
                    multiParte.addBodyPart(fileAdjunto);
                }
            }
            
            message.setContent(multiParte);
            
            Transport t = session.getTransport(protocol);
            if (auth)
                t.connect(host, port, user, passwd);
            else
                t.connect();
            t.sendMessage(message, message.getAllRecipients());
            t.close();
            
            return true;
        } catch (MessagingException ex) {
            error = ex.getMessage();
            return false;
        }
    }
    
    private void open(){
        Properties props = new Properties();
        props.put("mail.transport.protocol", protocol);
        props.put("mail.smtp.host", host);
        props.setProperty("mail.smtp.port", Integer.toString(port));
        props.put("mail.smtp.auth", Boolean.toString(auth));
        session = Session.getDefaultInstance(props);
    }
    
    public void addTo(String to){
        if(this.to == null){
            this.to = new ArrayList();
        }
        this.to.add(to);
    }
    
    public void addAttachment(String route){
        if(attachments == null){
            attachments = new ArrayList();
        }
        File attach = new File(route);
        String name = attach.getName();
        ArrayList arrayAttachment = new ArrayList(2);
        arrayAttachment.add(attach);
        arrayAttachment.add(name);
        attachments.add(arrayAttachment);
    }
    
    public void addAttachment(String route, String name){
        if(attachments == null){
            attachments = new ArrayList();
        }
        File attach = new File(route);
        ArrayList arrayAttachment = new ArrayList(2);
        arrayAttachment.add(attach);
        arrayAttachment.add(name);
        attachments.add(arrayAttachment);
    }
    
    public void addSubject(String subject){
        this.subject = subject;
    }
    
    public void addBody(String body){
        this.body = body;
    }
    
    public void addBody(String body, String type) {
        this.body = body;
        this.type = type;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public void setAuth(boolean auth) {
        this.auth = auth;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    public String getError() {
        return error;
    }
}
