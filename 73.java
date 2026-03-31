73
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.mail.HtmlEmail;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class EmailUtility {

    public static void main(String[] args) {
        try {
            Map<String, Object> config = loadConfig("config.json");
            List<String> recipients = (List<String>) config.get("recipients");
            String smtpHost = (String) config.get("smtpHost");
            int smtpPort = (Integer) config.get("smtpPort");
            String smtpUsername = (String) config.get("smtpUsername");
            String smtpPassword = (String) config.get("smtpPassword");
            String subject = (String) config.get("subject");
            String htmlTemplate = (String) config.get("htmlTemplate");
            String attachmentPath = (String) config.get("attachmentPath");

            sendEmail(recipients, smtpHost, smtpPort, smtpUsername, smtpPassword, subject, htmlTemplate, attachmentPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Map<String, Object> loadConfig(String configFile) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(new File(configFile), Map.class);
    }

    private static void sendEmail(List<String> recipients, String smtpHost, int smtpPort, String smtpUsername,
                                  String smtpPassword, String subject, String htmlTemplate, String attachmentPath) {
        HtmlEmail email = new HtmlEmail();
        email.setHostName(smtpHost);
        email.setSmtpPort(smtpPort);
        email.setAuthentication(smtpUsername, smtpPassword);
        email.setSSLOnConnect(true);

        try {
            for (String recipient : recipients) {
                email.addTo(recipient);
            }
            email.setFrom(smtpUsername);
            email.setSubject(subject);
            email.setHtmlMsg(htmlTemplate);

            if (attachmentPath != null && !attachmentPath.isEmpty()) {
                email.attach(new File(attachmentPath));
            }

            email.send();
            System.out.println("Email sent successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}