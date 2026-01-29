package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.Properties;

@SuppressWarnings({"unused","FieldMayBeFinal"})
public class TimingChallengesPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public TimingChallengesPage(WebDriver driver) {
        this.driver = driver;

        // Read configured explicit wait from config (fall back to 5s)
        Properties prop = ConfigReader.initializeProperties();
        int waitSeconds = 5;
        try {
            String s = prop.getProperty("implicitlyWait");
            if (s != null) waitSeconds = Integer.parseInt(s);
        } catch (Exception ignored) {
        }

        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Math.max(3, waitSeconds)));
        PageFactory.initElements(driver, this);
    }

    // These fields are initialized by PageFactory.initElements(...)
    @SuppressWarnings("unused")
    @FindBy(id = "timingTab")
    private WebElement timingTab = null;

    @SuppressWarnings("unused")
    @FindBy(id = "startBtn")
    private WebElement startBtn = null;

    @SuppressWarnings("unused")
    @FindBy(id = "confirmBtn")
    private WebElement confirmBtn = null;

    @SuppressWarnings("unused")
    @FindBy(id = "successMsg")
    private WebElement successMsg = null;

    public boolean isHumanVerificationDisplayed() {
        String source = driver.getPageSource();
        if (source == null) return false;
        source = source.toLowerCase();
        return source.contains("verify you are human")
                || source.contains("cf-challenge")
                || source.contains("attention required")
                || source.contains("cloudflare");
    }

    public void openTimingTabAndWait() {
        // try to hide any modal backdrops that may block clicks
        try {
            ((JavascriptExecutor) driver).executeScript("var e=document.getElementById('modal2Backdrop'); if(e) e.style.display='none'; var f=document.getElementById('modal1Backdrop'); if(f) f.style.display='none';");
        } catch (Exception ignored) {}

        // ensure any modal backdrops are not blocking
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("modal2Backdrop")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("modal1Backdrop")));

        // use JS click to avoid overlay interception
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", timingTab);
        wait.until(ExpectedConditions.elementToBeClickable(startBtn));
    }

    public void clickStartButton() {
        startBtn.click();
    }

    public void waitForConfirmButton() {
        // Wait until confirm button is clickable (this will poll and finish as soon as enabled)
        wait.until(ExpectedConditions.elementToBeClickable(confirmBtn));
    }

    public void clickConfirm() {
        confirmBtn.click();
    }

    public boolean isSuccessDisplayed() {
        WebElement el = wait.until(ExpectedConditions.visibilityOf(successMsg));
        return el != null && el.isDisplayed();
    }
}