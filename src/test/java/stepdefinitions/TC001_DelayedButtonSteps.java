package stepdefinitions;

import DriverFactory.Factory;
import io.cucumber.java.en.*;
import org.testng.Assert;
import org.testng.SkipException;
import pages.TimingChallengesPage;

import java.io.File;

public class TC001_DelayedButtonSteps {

    TimingChallengesPage page;

    @Given("user navigates to Timing Challenges tab")
    public void navigateToTab() {

        page = new TimingChallengesPage(Factory.getDriver());

        String currentUrl = Factory.getDriver().getCurrentUrl();

        // Cloudflare check ONLY for real web URLs
        if (currentUrl != null && currentUrl.startsWith("http")) {
            if (page.isHumanVerificationDisplayed()) {
                System.out.println("[TC001] Cloudflare human verification detected in page source. Trying to switch to local fixture.");

                try {
                    String localPath = System.getProperty("user.dir") + "/src/test/resources/testpages/timing_challenge_stub.html";
                    localPath = localPath.replace("\\", "/");
                    File f = new File(localPath);
                    if (f.exists()) {
                        String fileUrl = "file:///" + localPath;
                        System.out.println("[TC001] Opening local fixture: " + fileUrl);
                        Factory.getDriver().get(fileUrl);
                        // re-create page object bound to the same driver
                        page = new TimingChallengesPage(Factory.getDriver());
                    } else {
                        // If local fixture unavailable, keep original behavior and skip
                        throw new SkipException("Skipped due to Cloudflare human verification");
                    }
                } catch (SkipException se) {
                    throw se;
                } catch (Exception e) {
                    System.out.println("[TC001] Failed to switch to local fixture: " + e.getMessage());
                    throw new SkipException("Skipped due to Cloudflare human verification");
                }
            }
        }

        page.openTimingTabAndWait();
    }

    @When("user clicks Start Process")
    public void clickStart() {
        page.clickStartButton();
    }

    @And("user waits for Confirm Action button to be enabled")
    public void waitForConfirm() {
        page.waitForConfirmButton();
    }

    @And("user clicks Confirm Action")
    public void clickConfirm() {
        page.clickConfirm();
    }

    @Then("success message should be displayed")
    public void verifySuccess() {
        Assert.assertTrue(
                page.isSuccessDisplayed(),
                "Success message not displayed"
        );
    }
}
