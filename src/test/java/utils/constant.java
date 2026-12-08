package utils;

import java.io.IOException;

import static test.BaseTest.property;

public class constant {
    public static String Resource_folder_path = "/src/test/resources/";
    public static String locatorsPageName = "Sheet1";
    static String BaseDir = System.getProperty("user.dir");
    public static String config() {
        String envVarValue = System.getenv("onesttech_automation");
        try {
            if (envVarValue.equals("true")) {
                return BaseDir + "/config_final.properties";
            } else {
                return BaseDir + "/config.properties";
            }
        } catch (NullPointerException e) {
            return BaseDir + "/config.properties";
        }


    }
}
