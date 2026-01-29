package DriverFactory;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import utils.ConfigReader;
import org.openqa.selenium.logging.LoggingPreferences;

import java.time.Duration;
import java.util.Properties;
import java.util.logging.Level;

public class Factory {

    private static WebDriver driver;

    public static synchronized WebDriver getDriver() {
        if (driver == null) {
            // lazy-init using config browser (default to chrome)
            Properties prop = ConfigReader.initializeProperties();
            String browser = prop.getProperty("browser");
            if (browser == null || browser.isEmpty()) {
                System.out.println("[Factory] 'browser' not set in config; defaulting to 'chrome'");
                browser = "chrome";
            }
            initDriver(browser);
        }
        return driver;
    }

    public static synchronized void initDriver(String browser) {

        if (driver == null) {
            if (browser == null || browser.isEmpty()) {
                browser = "chrome";
            }

            if (browser.equalsIgnoreCase("chrome")) {
                WebDriverManager.chromedriver().setup();

                // Read headless flag from config
                Properties prop = ConfigReader.initializeProperties();
                boolean headless = false;
                try {
                    String h = prop.getProperty("headless");
                    if (h != null) headless = Boolean.parseBoolean(h);
                } catch (Exception ignored) {}

                ChromeOptions options = new ChromeOptions();
                options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--disable-extensions", "--disable-gpu");
                options.addArguments("--window-size=1920,1080");
                if (headless) options.addArguments("--headless=new");

                // Enable browser console logging
                try {
                    LoggingPreferences logPrefs = new LoggingPreferences();
                    logPrefs.enable("browser", Level.ALL);
                    options.setCapability("goog:loggingPrefs", logPrefs);
                } catch (Exception ignored) {}

                driver = new ChromeDriver(options);

            } else {
                throw new RuntimeException("Unsupported browser: " + browser);
            }
            try {
                driver.manage().window().maximize();
                driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
            } catch (Exception e) {
                System.out.println("[Factory] Warning: failed to maximize or set timeouts: " + e.getMessage());
            }
        }
    }

    public static synchronized void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {}
            driver = null;
        }
    }
}
