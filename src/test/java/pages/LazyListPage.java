package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.List;
import java.util.Properties;

@SuppressWarnings({"unused","FieldMayBeFinal"})
public class LazyListPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public LazyListPage(WebDriver driver) {
        this.driver = driver;

        Properties prop = ConfigReader.initializeProperties();
        int waitSeconds = 5;

        try {
            String s = prop.getProperty("implicitlyWait");
            if (s != null) {
                waitSeconds = Integer.parseInt(s);
            }
        } catch (Exception ignored) {}

        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Math.max(3, waitSeconds)));
        PageFactory.initElements(driver, this);
    }

    // ---------------- ACTION METHODS ----------------

    public void openTimingTab() {
        // Click the tab and wait for lazy list container to be present
        wait.until(ExpectedConditions.elementToBeClickable(By.id("timingTab"))).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("lazyList")));
        // also wait for load more button to be present and clickable
        wait.until(ExpectedConditions.elementToBeClickable(By.id("loadMoreBtn")));
    }

    public void clickLoadMoreAndWait() {

        int currentCount = getItemCount();
        int expected = currentCount + 5;
        System.out.println("[LazyListPage] Current count before clicking: " + currentCount + ", expecting at least: " + expected);

        // Retry clicking the button a few times to handle transient issues
        int attempts = 0;
        boolean clicked = false;
        while (attempts < 3 && !clicked) {
            try {
                WebElement loadMoreButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("loadMoreBtn")));
                loadMoreButton.click();
                clicked = true;
            } catch (StaleElementReferenceException | ElementClickInterceptedException ex) {
                attempts++;
                System.out.println("[LazyListPage] Click attempt " + attempts + " failed due to transient exception: " + ex.getClass().getSimpleName());
                // continue loop to retry (no Thread.sleep)
            }
        }

        if (!clicked) {
            throw new RuntimeException("Failed to click Load More button after retries");
        }

        // Wait until at least 5 new items are loaded
        wait.until(drv -> {
            int size = drv.findElements(By.cssSelector("#lazyList .lazy-item")).size();
            boolean done = size >= expected;
            if (done) System.out.println("[LazyListPage] New count after click: " + size);
            return done;
        });
    }

    public int getItemCount() {
        return driver.findElements(By.cssSelector("#lazyList .lazy-item")).size();
    }

    public boolean hasPendingItem() {
        return driver.findElements(By.cssSelector("#lazyList .status")).stream()
                .map(WebElement::getText)
                .anyMatch(t -> t != null && t.trim().equalsIgnoreCase("pending"));
    }

    public boolean hasActiveItem() {
        return driver.findElements(By.cssSelector("#lazyList .status")).stream()
                .map(WebElement::getText)
                .anyMatch(t -> t != null && t.trim().equalsIgnoreCase("active"));
    }
}
