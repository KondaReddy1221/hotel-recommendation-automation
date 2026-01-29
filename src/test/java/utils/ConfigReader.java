package utils;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    public static Properties initializeProperties() {

        Properties prop = new Properties();

        String filePath = System.getProperty("user.dir") + "/src/test/resources/config/config.properties";
        try {
            FileInputStream fis = new FileInputStream(filePath);
            prop.load(fis);
            System.out.println("[ConfigReader] Loaded config from file: " + filePath);
        } catch (Exception e) {
            // Fallback to classpath resource
            try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream("config/config.properties")) {
                if (is != null) {
                    prop.load(is);
                    System.out.println("[ConfigReader] Loaded config from classpath resource: config/config.properties");
                } else {
                    throw new RuntimeException("Failed to load config.properties from file and classpath");
                }
            } catch (Exception ex) {
                throw new RuntimeException("Failed to load config.properties", ex);
            }
        }

        System.out.println("[ConfigReader] useLocalFixture=" + prop.getProperty("useLocalFixture"));
        return prop;
    }
}
