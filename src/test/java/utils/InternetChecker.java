package utils;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class InternetChecker {

    public static boolean waitForInternet(int checkIntervalSeconds, int timeoutMinutes) {
        long startTime = System.currentTimeMillis();
        long timeoutMillis = timeoutMinutes * 60L * 1000L;

        while (System.currentTimeMillis() - startTime < timeoutMillis) {
            if (isInternetAvailable()) {
                System.out.println("✅ Internet connection available.");
                return true;
            } else {
                System.out.println("❌ Internet not available. Retrying in " + checkIntervalSeconds + " seconds...");
                try {
                    Thread.sleep(checkIntervalSeconds * 1000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }

        System.out.println("⏳ Timeout reached. Internet connection not available after " + timeoutMinutes + " minutes.");
        return false;
    }

    private static boolean isInternetAvailable() {
        try (Socket socket = new Socket()) {
            // Try to connect to Google's public DNS server
            socket.connect(new InetSocketAddress("8.8.8.8", 53), 2000);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        boolean connected = waitForInternet(10, 120); // check every 10s, timeout after 120 minutes
        System.out.println("Result: " + (connected ? "Connected" : "Not connected"));
    }
}
