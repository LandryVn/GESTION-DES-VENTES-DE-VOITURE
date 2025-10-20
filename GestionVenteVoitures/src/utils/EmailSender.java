package utils;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.*;

public class EmailSender {

    public static void envoyerEmailAvecFacture(String destinataire, String cheminPDF) throws Exception {
        
        final String expediteur = "landryvoavy@gmail.com"; 
        final String motDePasse = "hdfg agat kkoa bhwy "; 

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(expediteur, motDePasse);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(expediteur));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinataire));
        message.setSubject("Votre facture");

        
        BodyPart messageBodyPart = new MimeBodyPart();
        messageBodyPart.setText("Bonjour, veuillez trouver ci-joint votre facture au format PDF.");

       
        MimeBodyPart pieceJointe = new MimeBodyPart();
        DataSource source = new FileDataSource(cheminPDF);
        pieceJointe.setDataHandler(new DataHandler(source));
        pieceJointe.setFileName("facture.pdf");

        
        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(messageBodyPart);
        multipart.addBodyPart(pieceJointe);

        message.setContent(multipart);

        Transport.send(message);
    }
}
