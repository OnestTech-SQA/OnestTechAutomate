package helpers.mail;

import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static helpers.mail.ReadEmail.check;
import static helpers.mail.ReadEmail.deleteAllEmails;

public class EmailService {

    public static HashMap<String, String> email(String subject) throws InterruptedException {
        Thread.sleep(15000);
        String host = "imap.gmail.com";
        String username = "noreply.technonext@gmail.com";
        String password = "ewtvtcdasnyogjrc";
        HashMap<String, String> email = check(host, "verification_code", username, password, subject);
        // System.out.println(email.get("Body"));
        return email;
    }

    public static String umrahCustomPaymentLink() throws InterruptedException {
        String regex = "http://\\d{1,3}(?:\\.\\d{1,3}){3}:\\d+/direct-payment\\?id=[a-z0-9]+";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(email("Tentative Tour Booking Dates for Your Upcoming Adventure").get("Body"));

        if (matcher.find()) {
            return matcher.group();
        }
        return null; // or throw exception if preferred
    }

    public static void deleteEmail() {
        String host = "imap.gmail.com";
        String username = "noreply.technonext@gmail.com";
        String password = "ewtvtcdasnyogjrc";
        deleteAllEmails(host, username, password);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(umrahCustomPaymentLink());
        System.out.println(visaCustomPaymentLink());
    }

    public static String visaCustomPaymentLink() throws InterruptedException {
        String regex = "http://\\d{1,3}(?:\\.\\d{1,3}){3}:\\d+/direct-payment\\?id=[a-z0-9]+";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(email("Payment Details for Visa Services - Your Upcoming Travel Plans").get("Body"));

        if (matcher.find()) {
            return matcher.group();
        }
        return null; // or throw exception if preferred
    }

    public static String getPaymentLinkFromBody(String body) {
        String regex = "http:\\/\\/\\d{1,3}(?:\\.\\d{1,3}){3}:\\d+\\/direct-payment\\?id=[a-z0-9]+";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(body);

        if (matcher.find()) {
            return matcher.group();
        }
        return null; // or throw exception if preferred
    }


}
