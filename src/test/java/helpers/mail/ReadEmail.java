package helpers.mail;

import javax.mail.*;
import javax.mail.Flags.Flag;
import javax.mail.search.AndTerm;
import javax.mail.search.FlagTerm;
import javax.mail.search.SubjectTerm;
import java.util.HashMap;
import java.util.Properties;

public class ReadEmail {
    public static HashMap<String, String> check(String host, String Type, String user, String password, String subject) {
        HashMap<String, String> map = new HashMap<>();
        String body = null;
        String emailSubject = null;

        try {
            // Create properties
            Properties properties = new Properties();
            properties.put("mail.imap.host", host);
            properties.put("mail.imap.port", "993");
            properties.put("mail.imap.starttls.enable", "true");
            properties.put("mail.imap.ssl.trust", host);
            properties.put("mail.imap.auth", "true");

            Session emailSession = Session.getInstance(properties);

            // Create the IMAP store object and connect
            Store store = emailSession.getStore("imaps");
            store.connect(host, user, password);

            // Open the inbox
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);

            // Search for unseen messages with matching subject
            Message[] messages = inbox.search(
                    new AndTerm(
                            new FlagTerm(new Flags(Flag.SEEN), false),
                            new SubjectTerm(subject)
                    )
            );

            if (messages.length > 0) {
                Message message = messages[0]; // Get first matching message
                message.setFlag(Flag.DELETED, true);
                emailSubject = message.getSubject();

                // Extract body content
                body = extractBodyFromMessage(message);
            }

            inbox.close(false);
            store.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        map.put("Subject", emailSubject != null ? emailSubject : "");
        map.put("Body", body != null ? body : "");
        return map;
    }

    private static String extractBodyFromMessage(Message message) throws Exception {
        Object content = message.getContent();
        String body = "";

        if (content instanceof String) {
            // Simple text email
            body = (String) content;
        } else if (content instanceof Multipart) {
            // Multipart email (text, html, attachments)
            body = extractBodyFromMultipart((Multipart) content);
        }

        return body.trim();
    }

    private static String extractBodyFromMultipart(Multipart multipart) throws Exception {
        StringBuilder body = new StringBuilder();

        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart bodyPart = multipart.getBodyPart(i);
            String disposition = bodyPart.getDisposition();

            if (disposition == null || Part.INLINE.equalsIgnoreCase(disposition)) {
                if (bodyPart.isMimeType("text/plain")) {
                    String text = getTextFromBodyPart(bodyPart);
                    if (!text.isEmpty()) {
                        body.append(text).append("\n");
                    }
                } else if (bodyPart.isMimeType("text/html")) {
                    String html = getTextFromBodyPart(bodyPart);
                    if (!html.isEmpty()) {
                        body.append(html).append("\n");
                    }
                } else if (bodyPart.getContent() instanceof Multipart) {
                    // Handle nested multipart
                    body.append(extractBodyFromMultipart((Multipart) bodyPart.getContent()));
                }
            }
        }

        return body.toString().trim();
    }

    private static String getTextFromBodyPart(BodyPart bodyPart) throws Exception {
        try {
            Object content = bodyPart.getContent();
            return content != null ? content.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    public static void deleteAllEmails(String host, String user, String password) {
        try {
            // Create properties
            Properties properties = new Properties();
            properties.put("mail.imap.host", host);
            properties.put("mail.imap.port", "993");
            properties.put("mail.imap.starttls.enable", "true");
            properties.put("mail.imap.ssl.trust", host);
            properties.put("mail.imap.auth", "true");

            Session emailSession = Session.getInstance(properties);

            // Create the IMAP store object and connect
            Store store = emailSession.getStore("imaps");
            store.connect(host, user, password);

            // Open the inbox
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);

            // Retrieve all messages
            Message[] messages = inbox.getMessages();

            // Mark all messages for deletion
            for (Message message : messages) {
                //message.setFlag(Flag.DELETED, true);
                message.setFlag(Flag.DELETED, true);
            }

            // Close the folder and expunge deleted messages
            inbox.close(true);
            store.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
