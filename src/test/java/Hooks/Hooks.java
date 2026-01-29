package Hooks;

import DriverFactory.Factory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import utils.ConfigReader;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public class Hooks {

    @Before
    public void setUp() {

        Properties prop = ConfigReader.initializeProperties();

        if (prop.getProperty("browser") == null ||
                prop.getProperty("url") == null ||
                prop.getProperty("implicitlyWait") == null) {

            throw new RuntimeException("Missing required properties in config.properties");
        }

        Factory.initDriver(prop.getProperty("browser"));

        Factory.getDriver().manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(
                        Integer.parseInt(prop.getProperty("implicitlyWait"))
                ));

        // 1) Try classpath resource first
        try (InputStream is = Hooks.class.getClassLoader().getResourceAsStream("testpages/timing_challenge_stub.html")) {
            if (is != null) {
                File temp = Files.createTempFile("timing_challenge_stub", ".html").toFile();
                try (FileOutputStream fos = new FileOutputStream(temp)) {
                    byte[] buffer = new byte[8192];
                    int r;
                    while ((r = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, r);
                    }
                }
                String fileUrl = temp.toURI().toString();
                System.out.println("[Hooks] Extracted classpath stub to temp file. Opening: " + fileUrl);
                Factory.getDriver().get(fileUrl);
                return;
            } else {
                System.out.println("[Hooks] classpath stub not found");
            }
        } catch (Exception e) {
            System.out.println("[Hooks] Failed to extract local stub from classpath: " + e.getMessage());
        }

        // 2) Try working-dir file
        String localPath = System.getProperty("user.dir") + "/src/test/resources/testpages/timing_challenge_stub.html";
        localPath = localPath.replace("\\", "/");
        File localFile = new File(localPath);

        if (localFile.exists()) {
            String fileUrl = "file:///" + localPath;
            System.out.println("[Hooks] Local stub found in working dir. Opening: " + fileUrl);
            Factory.getDriver().get(fileUrl);
            return;
        }

        // 3) Fall back to config/system property
        String configUseLocal = prop.getProperty("useLocalFixture");
        String sysUseLocal = System.getProperty("useLocalFixture");
        String useLocal;
        if (sysUseLocal != null) {
            useLocal = sysUseLocal;
            System.out.println("[Hooks] system useLocalFixture=" + sysUseLocal + " (overrides config: " + configUseLocal + ")");
        } else {
            useLocal = configUseLocal;
            System.out.println("[Hooks] system useLocalFixture is not set, using config useLocalFixture=" + configUseLocal);
        }

        if (useLocal != null && useLocal.equalsIgnoreCase("true")) {
            String fileUrl = "file:///" + localPath;
            System.out.println("[Hooks] Using local fixture per config. Opening: " + fileUrl);
            Factory.getDriver().get(fileUrl);
        } else {
            String targetUrl = prop.getProperty("url");
            System.out.println("[Hooks] Using remote URL. Opening: " + targetUrl);
            Factory.getDriver().get(targetUrl);
        }
    }

    @After
    public void tearDown(Scenario scenario) {

        if (scenario.isFailed()) {
            try {
                // prepare log directory: target/test-logs/<timestamp>_<sanitizedScenarioName>/
                String ts = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
                String rawName = scenario.getName() == null ? "scenario" : scenario.getName();
                String safeName = sanitizeFileName(rawName);
                Path baseDir = Paths.get(System.getProperty("user.dir"), "target", "test-logs", ts + "_" + safeName);
                Files.createDirectories(baseDir);

                // 1) screenshot
                byte[] screenshot = ((TakesScreenshot) Factory.getDriver()).getScreenshotAs(OutputType.BYTES);
                Path screenshotPath = baseDir.resolve("screenshot.png");
                Files.write(screenshotPath, screenshot);

                // attach to cucumber report as before
                scenario.attach(screenshot, "image/png", scenario.getName());

                // 2) page source
                try {
                    String pageSource = Factory.getDriver().getPageSource();
                    Path pagePath = baseDir.resolve("page_source.html");
                    Files.writeString(pagePath, pageSource, StandardCharsets.UTF_8);
                } catch (Exception ignored) {
                    // ignore if page source not available
                }

                // 3) browser logs (console)
                try {
                    LogEntries logs = Factory.getDriver().manage().logs().get(LogType.BROWSER);
                    StringBuilder sb = new StringBuilder();
                    for (LogEntry le : logs) {
                        sb.append(new Date(le.getTimestamp())).append(" ")
                                .append(le.getLevel()).append(" ")
                                .append(le.getMessage()).append(System.lineSeparator());
                    }
                    Path logPath = baseDir.resolve("browser_console.log");
                    Files.writeString(logPath, sb.toString(), StandardCharsets.UTF_8);
                } catch (Exception ignored) {
                    // not all drivers support browser logs
                }

                // 4) textual summary
                try {
                    String meta = "Scenario: " + rawName + System.lineSeparator()
                            + "Time: " + ts + System.lineSeparator()
                            + "URI/Tags: " + scenario.getSourceTagNames() + System.lineSeparator()
                            + "Status: FAILED" + System.lineSeparator();
                    Path metaPath = baseDir.resolve("summary.txt");
                    Files.writeString(metaPath, meta, StandardCharsets.UTF_8);
                } catch (Exception ignored) {}

                System.out.println("[Hooks] Saved failure artifacts to: " + baseDir.toAbsolutePath());

            } catch (Exception e) {
                System.out.println("[Hooks] Failed to save failure artifacts: " + e.getMessage());
            }
        }

        Factory.quitDriver();
    }

    private String sanitizeFileName(String name) {
        String s = name.replaceAll("[^a-zA-Z0-9_\\-\\. ]", "_");
        if (s.length() > 100) s = s.substring(0, 100);
        return s.replaceAll("\\s+", "_");
    }
}
