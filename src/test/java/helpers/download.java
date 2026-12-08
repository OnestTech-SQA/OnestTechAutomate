package helpers;

import java.io.IOException;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;




public class download {
    public static void Locators()
            throws IOException, InterruptedException, GeneralSecurityException {

        String currentDir = System.getProperty("user.dir");

        String filePath = Paths.get(
                currentDir,
                "src",
                "test",
                "resources",
                "locators.xlsx"
        ).toString();

        String fileId = "1cA4rgJEkuvpAYWVLD2IKyyp15UkL4VZ-MUbdnj22dp4";

        jaskdjaiurqasdasjdaksjaskdjaiurqasdasjdaks.getSheet(fileId, filePath);
    }

    public static void main(String[] args)
            throws IOException, GeneralSecurityException, InterruptedException {

        Locators();

    }
}
