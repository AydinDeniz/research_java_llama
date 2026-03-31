import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Properties;
import java.util.Scanner;

public class EmailUtility {
    private static final String JSON_FILE = "email_config.json";

    public static void sendEmail(String templateName, String[] recipients, String[] attachments) {
        try {
            JSONObject jsonConfig = readJsonConfig(JSON_FILE);
            JSONArray recipientsArray = jsonConfig.getJSONArray("recipients");
            JSONArray attachmentsArray = jsonConfig.getJSONArray("attachments");

            // Load SMTP credentials
            String smtpHost = jsonConfig.getString("smtpHost");
            String smtpPort = jsonConfig.getString("smtpPort");
            String smtpUsername = jsonConfig.getString("smtpUsername");
            String smtpPassword = jsonConfig.getString("smtpPassword");

            // Create email message
            Properties props = new Properties();
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(smtpUsername, smtpPassword);
                }
            });

            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(smtpUsername));

            // Add recipients
            for (String recipient : recipients) {
                message.addRecipient(Message.RecipientType.TO, new InternetAddress(recipient));
            }

            // Add attachments
            Multipart multipart = new MimeMultipart();
            for (String attachment : attachments) {
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.attachFile(new File(attachment));
                multipart.addBodyPart(attachmentPart);
            }

            // Load HTML template
            String htmlTemplate = loadHtmlTemplate(templateName);

            // Add HTML body
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(htmlTemplate, "text/html");
            multipart.addBodyPart(htmlPart);

            message.setContent(multipart);

            // Send email
            Transport.send(message);
        } catch (Exception e) {
            System.out.println("Error sending email: " + e.getMessage());
        }
    }

    private static JSONObject readJsonConfig(String jsonFile) throws FileNotFoundException, JSONException {
        Scanner scanner = new Scanner(new File(jsonFile));
        String jsonString = scanner.useDelimiter("\\Z").next();
        scanner.close();
        return new JSONObject(jsonString);
    }

    private static String loadHtmlTemplate(String templateName) throws FileNotFoundException {
        Scanner scanner = new Scanner(new File(templateName + ".html"));
        String htmlTemplate = scanner.useDelimiter("\\Z").next();
        scanner.close();
        return htmlTemplate;
    }
}