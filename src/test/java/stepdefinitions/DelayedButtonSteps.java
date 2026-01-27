package stepdefinitions;

import base.DriverFactory;
import pages.TimingChallengesPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.testng.Assert;
import utils.LoggerUtil;

public class DelayedButtonSteps {

    TimingChallengesPage page = new TimingChallengesPage();

    @Given("user is on Timing Challenges page")
    public void openPage() {
        DriverFactory.getDriver().get(
                "https://claude.ai/public/artifacts/1e02a9a5-4f20-4f19-a7ba-6c3f16c6eab9");
        LoggerUtil.info("Opened application");
    }

    @When("user starts the process")
    public void startProcess() {
        page.startProcess();
    }

    @When("user confirms the action")
    public void confirmAction() {
        page.confirmAction();
    }

    @Then("success message should be displayed")
    public void verifySuccess() {
        Assert.assertTrue(page.isSuccessDisplayed());
        LoggerUtil.info("Success message verified");
    }
}
