package helpers.mail;

import javax.mail.*;
import javax.mail.search.SearchTerm;
import javax.mail.search.SubjectTerm;
import java.io.IOException;
import java.util.*;

public class EmailBodyReader {

    private final String host;
    private final String username;
    private final String password;
    private final String protocol;
    private final int port;

    public EmailBodyReader(String host, String username, String password, String protocol, int port) {
        this.host = host;
        this.username = username;
        this.password = password;
        this.protocol = protocol;
        this.port = port;
    }

    public static void main(String[] args) {
        try {
            // Configure with your email server details
            EmailBodyReader reader = new EmailBodyReader(
                    "imap.gmail.com",  // IMAP host
                    "noreply.technonext@gmail.com",   // username
                    "ewtvtcdasnyogjrc",     // password or app password
                    "imap",            // protocol
                    993                // port
            );

            // Search for email with this subject
            String subjectToFind = "Tentative Tour Booking Dates for Your Upcoming Adventure";
            EmailContent content = reader.getEmailBodyBySubject(subjectToFind);

            // Print the complete email content
            System.out.println("Found email:");
            System.out.println(content);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public EmailContent getEmailBodyBySubject(String subjectToFind) throws MessagingException, IOException {
        Properties props = new Properties();
        props.put("mail.store.protocol", protocol);
        props.put("mail." + protocol + ".host", host);
        props.put("mail." + protocol + ".port", port);
        props.put("mail." + protocol + ".ssl.enable", "true");

        Session session = Session.getInstance(props, null);
        Store store = session.getStore(protocol);
        store.connect(username, password);

        try {
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            // Create search term for the subject (case-insensitive)
            SearchTerm term = new SubjectTerm(subjectToFind);
            Message[] messages = inbox.search(term);

            if (messages.length == 0) {
                throw new MessagingException("No email found with subject: " + subjectToFind);
            }

            // Get the most recent matching email
            Message message = messages[messages.length - 1];
            return extractEmailContent(message);

        } finally {
            store.close();
        }
    }

    private EmailContent extractEmailContent(Message message) throws MessagingException, IOException {
        EmailContent content = new EmailContent();
        content.setSubject(message.getSubject());
        content.setFrom(Arrays.toString(message.getFrom()));
        content.setSentDate(message.getSentDate());
        content.setContentType(message.getContentType());

        Object msgContent = message.getContent();

        if (msgContent instanceof String) {
            // Simple text or HTML email
            content.setText((String) msgContent);
        } else if (msgContent instanceof Multipart) {
            // Multipart email (text + HTML + attachments)
            processMultipartContent((Multipart) msgContent, content);
        }

        return content;
    }

    private void processMultipartContent(Multipart multipart, EmailContent content)
            throws MessagingException, IOException {
        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart bodyPart = multipart.getBodyPart(i);
            String disposition = bodyPart.getDisposition();

            if (bodyPart.isMimeType("text/*")) {
                // Handle text content (plain or HTML)
                String text = (String) bodyPart.getContent();
                if (bodyPart.isMimeType("text/plain")) {
                    content.setText(text);
                } else if (bodyPart.isMimeType("text/html")) {
                    content.setHtml(text);
                }
            } else if (Part.ATTACHMENT.equalsIgnoreCase(disposition)) {
                // Handle attachment
                content.addAttachment(bodyPart.getFileName());
            } else if (bodyPart.getContent() instanceof Multipart) {
                // Handle nested multipart
                processMultipartContent((Multipart) bodyPart.getContent(), content);
            }
        }
    }

    public static class EmailContent {
        private String subject;
        private String from;
        private Date sentDate;
        private String text;
        private String html;
        private String contentType;
        private final List<String> attachments = new ArrayList<>();

        // Getters and Setters
        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public Date getSentDate() {
            return sentDate;
        }

        public void setSentDate(Date sentDate) {
            this.sentDate = sentDate;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getHtml() {
            return html;
        }

        public void setHtml(String html) {
            this.html = html;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }

        public List<String> getAttachments() {
            return attachments;
        }

        public void addAttachment(String filename) {
            this.attachments.add(filename);
        }

        public String getCombinedBody() {
            if (html != null && !html.isEmpty()) {
                return html;
            }
            return text != null ? text : "";
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Subject: ").append(subject).append("\n");
            sb.append("From: ").append(from).append("\n");
            sb.append("Date: ").append(sentDate).append("\n");
            sb.append("Content Type: ").append(contentType).append("\n");
            sb.append("Body:\n").append(getCombinedBody()).append("\n");
            if (!attachments.isEmpty()) {
                sb.append("Attachments: ").append(attachments);
            }
            return sb.toString();
        }
    }

}