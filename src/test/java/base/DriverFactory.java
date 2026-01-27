package base;

// src/main/java/DriverFactory/Factory.java

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.logging.LogType;

import java.util.logging.Level;

import io.github.bonigarcia.wdm.WebDriverManager;

// Lightweight driver factory helpers (init/get/quit) to match existing callers
public class DriverFactory {

    public static WebDriver driver;

    public static WebDriver initializeDriver(String browserName) {
        if (browserName == null) {
            throw new RuntimeException("Browser name is null. check config.properties");
        }

        switch (browserName.trim().toLowerCase()) {
            case "chrome": {
                // ensure driver binary is available and enable console logs
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logPrefs = new LoggingPreferences();
                logPrefs.enable(LogType.BROWSER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logPrefs);

                driver = new ChromeDriver(options);
                break;
            }
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver();
                break;
            case "edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
                break;
            default:
                throw new RuntimeException("Invalid browser name: " + browserName);
        }
        return driver;
    }

    // Initialize the shared driver if not already created. Uses system property 'browser' if available.
    public static void initDriver() {
        if (driver == null) {
            String browser = System.getProperty("browser");
            if (browser == null || browser.trim().isEmpty()) {
                browser = "chrome";
            }
            initializeDriver(browser);
        }
    }

    public static WebDriver getDriver() {
        if (driver == null) {
            initDriver();
        }
        return driver;
    }

    public static void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
            }
            driver = null;
        }
    }
}
