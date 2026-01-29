package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.Properties;

public class ConditionalLoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ConditionalLoginPage(WebDriver driver) {
        this.driver = driver;
        Properties prop = ConfigReader.initializeProperties();
        int waitSeconds = 5;
        try {
            String s = prop.getProperty("implicitlyWait");
            if (s != null) waitSeconds = Integer.parseInt(s);
        } catch (Exception ignored) {}
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Math.max(3, waitSeconds)));
        PageFactory.initElements(driver, this);
    }

    private final By flakyTab = By.id("flakyTab");
    private final By loginAdmin = By.id("loginAdmin");
    private final By loginStandard = By.id("loginStandard");
    private final By logoutBtn = By.id("logoutBtn");
    private final By adminPanel = By.id("adminPanel");
    private final By standardPanel = By.id("standardPanel");

    public void openFlakySelectorsTab() {
        try {
            ((JavascriptExecutor) driver).executeScript("var e=document.getElementById('modal2Backdrop'); if(e) e.style.display='none'; var f=document.getElementById('modal1Backdrop'); if(f) f.style.display='none';");
        } catch (Exception ignored) {}

        // ensure any modal backdrops are not blocking
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("modal2Backdrop")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("modal1Backdrop")));

        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(flakyTab));
        if (tab == null) throw new RuntimeException("Flaky tab not found");
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("flakySection")));
    }

    public void loginAsAdmin() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(loginAdmin));
        btn.click();
        // wait for admin panel visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(adminPanel));
    }

    public void loginAsStandard() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(loginStandard));
        btn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(standardPanel));
    }

    public void logout() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(logoutBtn));
        btn.click();
        // wait for panels hidden
        wait.until(ExpectedConditions.invisibilityOfElementLocated(adminPanel));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(standardPanel));
    }

    public boolean isAdminPanelVisible() {
        try {
            WebElement el = driver.findElement(adminPanel);
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isStandardPanelVisible() {
        try {
            WebElement el = driver.findElement(standardPanel);
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
