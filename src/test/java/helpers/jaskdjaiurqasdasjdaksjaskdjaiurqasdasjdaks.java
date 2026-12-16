package helpers;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;

import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.sheets.v4.Sheets;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.NoSuchElementException;

import static utils.constant.Resource_folder_path;

public class jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks {

    private static final String APPLICATION_NAME = "OnestTechAutomation";

    private static final JsonFactory JSON_FACTORY =
            JacksonFactory.getDefaultInstance();

    private static final String CURRENT_DIR =
            Resource_folder_path;

    private static final String SERVICE_ACCOUNT_KEY_PATH =
            Paths.get(
                    "C:/Users/imprint/Pictures/EvidencesOnest/AutomationProjects/Essentials" +"/service-account.json"
            ).toString();

    // Default worksheet to activate after downloading


    private static final String XLSX_MIME =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    // =========================================================
    // GOOGLE DRIVE SERVICE
    // =========================================================
    public static Drive getDriveService()
            throws IOException, GeneralSecurityException {

        HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

        GoogleCredential credential;
        try (FileInputStream inputStream = new FileInputStream(SERVICE_ACCOUNT_KEY_PATH)) {
            credential = GoogleCredential.fromStream(inputStream)
                    .createScoped(Collections.singleton(DriveScopes.DRIVE_READONLY));
        }

        return new Drive.Builder(httpTransport, JSON_FACTORY, credential)
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    // =========================================================
    // GOOGLE SHEETS SERVICE
    // =========================================================
    public static Sheets getSheetsService()
            throws IOException, GeneralSecurityException {

        HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

        GoogleCredential credential;
        try (FileInputStream inputStream = new FileInputStream(SERVICE_ACCOUNT_KEY_PATH)) {
            credential = GoogleCredential.fromStream(inputStream)
                    .createScoped(Collections.singleton(
                            "https://www.googleapis.com/auth/spreadsheets"));
        }

        return new Sheets.Builder(httpTransport, JSON_FACTORY, credential)
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    // =========================================================
    // DOWNLOAD -> VALIDATE -> REPLACE LOCAL FILE
    // The old local file is replaced ONLY if everything succeeds.
    // =========================================================
    public static void getSheet(String fileId, String filePath, String sheetName)
            throws IOException, GeneralSecurityException {

        if (fileId == null || fileId.trim().isEmpty()) {
            throw new IllegalArgumentException("Google Spreadsheet ID cannot be empty.");
        }
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Excel file path cannot be empty.");
        }
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Sheet name cannot be empty.");
        }

        Drive service = getDriveService();

        File metadata = service.files()
                .get(fileId.trim())
                .setFields("id, name, mimeType, modifiedTime")
                .execute();

        System.out.println("Drive File Name: " + metadata.getName());
        System.out.println("Drive File MIME Type: " + metadata.getMimeType());
        System.out.println("Google Sheet last modified: " + metadata.getModifiedTime());

        Path destination = Paths.get(filePath).toAbsolutePath();
        Path folder = destination.getParent();
        if (folder != null) {
            Files.createDirectories(folder);
        }

        Path downloaded = Files.createTempFile(folder, "locators_dl_", ".tmp");
        Path ready = Files.createTempFile(folder, "locators_ok_", ".tmp");

        try {
            // 1) Download the COMPLETE spreadsheet into a TEMP file
            try (OutputStream out = Files.newOutputStream(downloaded)) {
                service.files()
                        .export(fileId.trim(), XLSX_MIME)
                        .executeMediaAndDownloadTo(out);
            }

            long downloadedSize = Files.size(downloaded);
            if (downloadedSize == 0) {
                throw new IOException("Downloaded XLSX file is empty!");
            }
            System.out.println("Google Spreadsheet downloaded successfully!");
            System.out.println("Downloaded size: " + downloadedSize + " bytes");

            // 2) Validate it, select the tab, write result to a second TEMP file
            try (InputStream in = Files.newInputStream(downloaded);
                 XSSFWorkbook workbook = new XSSFWorkbook(in)) {

                int sheetIndex = findSheetIndex(workbook, sheetName);

                if (sheetIndex < 0) {
                    throw new NoSuchElementException(
                            "Sheet '" + sheetName + "' not found. Available sheets: "
                                    + listSheetNames(workbook));
                }

                workbook.setActiveSheet(sheetIndex);
                workbook.setSelectedTab(sheetIndex);

                System.out.println("Selected worksheet: " + workbook.getSheetName(sheetIndex));
                System.out.println("Active worksheet index: " + sheetIndex);
                System.out.println("Total worksheets: " + workbook.getNumberOfSheets());

                try (OutputStream out = Files.newOutputStream(ready)) {
                    workbook.write(out);
                }
            }

            // 3) Only now replace the local file
            try {
                Files.move(ready, destination, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new IOException(
                        "Could not replace " + destination
                                + ". Close locators.xlsx if it is open in Excel.", e);
            }

            System.out.println("Local sheet REPLACED with latest Google Sheet.");
            System.out.println("File size: " + Files.size(destination) + " bytes");
            System.out.println("Saved at: " + destination);

        } catch (IOException e) {
            System.err.println("Google Sheet download/replace failed! Old local file kept.");
            throw e;
        } finally {
            Files.deleteIfExists(downloaded);
            Files.deleteIfExists(ready);
        }
    }

    // =========================================================
    // TAB NAME MATCH (ignores case and extra spaces)
    // =========================================================
    private static int findSheetIndex(XSSFWorkbook workbook, String wanted) {
        String target = wanted.trim().replaceAll("\\s+", " ");
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            String actual = workbook.getSheetName(i).trim().replaceAll("\\s+", " ");
            if (actual.equalsIgnoreCase(target)) {
                return i;
            }
        }
        return -1;
    }

    private static String listSheetNames(XSSFWorkbook workbook) {
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            names.append("[").append(workbook.getSheetName(i)).append("] ");
        }
        return names.toString().trim();
    }

    // =========================================================
    // GET DOWNLOADED EXCEL FILE PATH
    // =========================================================
    public static String getExcelFilePath(String fileName) {
        return Paths.get(CURRENT_DIR, fileName).toString();
    }
}