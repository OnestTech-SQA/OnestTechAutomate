package helpers;

import java.io.IOException;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;

import static utils.constant.Resource_folder_path;
import static utils.constant.locatorsPageName;

public class download {
    public static final String fileId = "1cA4rgJEkuvpAYWVLD2IKyyp15UkL4VZ-MUbdnj22dp4";
    private static final String DEFAULT_SHEET_NAME = locatorsPageName;
    private static String filePath = Resource_folder_path;

    public static void Locators()
            throws IOException, InterruptedException, GeneralSecurityException {

        jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks.getSheet(fileId, filePath, DEFAULT_SHEET_NAME);

        System.out.println("Full Google Sheet downloaded successfully!");
        System.out.println("File location: " + filePath);
    }

    public static void main(String[] args)
            throws IOException, GeneralSecurityException, InterruptedException {

        Locators();
    }
}