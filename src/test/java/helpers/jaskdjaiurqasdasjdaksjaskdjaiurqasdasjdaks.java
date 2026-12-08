
package helpers;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.sheets.v4.Sheets;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.util.Collections;

public class jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks {

    private static final String APPLICATION_NAME =
            "OnestTechAutomation";

    private static final JsonFactory JSON_FACTORY =
            JacksonFactory.getDefaultInstance();

    private static final String CURRENT_DIR =
            System.getProperty("user.dir");

    private static final String SERVICE_ACCOUNT_KEY_PATH =
            Paths.get(CURRENT_DIR,
                    "src", "test", "resources",
                    "service-account.json").toString();

    // Create Google Drive service
    public static Drive getDriveService()
            throws IOException, GeneralSecurityException {

        HttpTransport httpTransport =
                GoogleNetHttpTransport.newTrustedTransport();

        GoogleCredential credential;

        try (FileInputStream inputStream =
                     new FileInputStream(SERVICE_ACCOUNT_KEY_PATH)) {

            credential = GoogleCredential
                    .fromStream(inputStream)
                    .createScoped(
                            Collections.singleton(DriveScopes.DRIVE)
                    );
        }

        return new Drive.Builder(
                httpTransport,
                JSON_FACTORY,
                credential
        )
                .setApplicationName(APPLICATION_NAME)
                .build();
    }


    public static Sheets getSheetsService()
            throws IOException, GeneralSecurityException {

        HttpTransport httpTransport =
                GoogleNetHttpTransport.newTrustedTransport();

        GoogleCredential credential;

        try (FileInputStream inputStream =
                     new FileInputStream(SERVICE_ACCOUNT_KEY_PATH)) {

            credential = GoogleCredential
                    .fromStream(inputStream)
                    .createScoped(
                            Collections.singleton(
                                    "https://www.googleapis.com/auth/spreadsheets"
                            )
                    );
        }

        return new Sheets.Builder(
                httpTransport,
                JSON_FACTORY,
                credential
        )
                .setApplicationName(APPLICATION_NAME)
                .build();
    }


    // Download Google Sheet as Excel
    public static void getSheet(String fileId, String filePath)
            throws IOException, GeneralSecurityException {

        Drive service = getDriveService();

        String exportMimeType =
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

        Path destination = Paths.get(filePath).toAbsolutePath();

        try {

            Files.createDirectories(destination.getParent());

            try (FileOutputStream outputStream =
                         new FileOutputStream(destination.toFile())) {

                service.files()
                        .export(fileId, exportMimeType)
                        .executeMediaAndDownloadTo(outputStream);
            }

            long fileSize = Files.size(destination);

            if (fileSize == 0) {
                throw new IOException(
                        "Downloaded XLSX file is empty!");
            }

            System.out.println(
                    "Download completed successfully!");

            System.out.println(
                    "File size: " + fileSize + " bytes");

            System.out.println(
                    "Saved at: " + destination);

        } catch (Exception e) {

            System.err.println(
                    "Google Sheet download failed!");

            e.printStackTrace();

            throw e;
        }
    }
}
