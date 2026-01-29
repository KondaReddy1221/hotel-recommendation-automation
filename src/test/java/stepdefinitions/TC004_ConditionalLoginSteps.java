package stepdefinitions;

import DriverFactory.Factory;
import io.cucumber.java.en.*;
import org.testng.Assert;
import pages.ConditionalLoginPage;

public class TC004_ConditionalLoginSteps {

    ConditionalLoginPage page;

    private void ensurePage() {
        if (page == null) {
            System.out.println("[TC004] ensurePage(): initializing page and opening Flaky Selectors tab");
            page = new ConditionalLoginPage(Factory.getDriver());
            try {
                page.openFlakySelectorsTab();
            } catch (Exception e) {
                System.out.println("[TC004] ensurePage(): openFlakySelectorsTab threw: " + e.getMessage());
            }
        }
    }

    @Given("user navigates to Flaky Selectors tab")
    public void navigateToFlakySelectorsTab() {
        ensurePage();
    }

    @When("user logs in as {string}")
    public void userLogsInAs(String userType) {
        ensurePage();
        System.out.println("[TC004] Logging in as: " + userType);
        if (userType.equalsIgnoreCase("Admin User") || userType.equalsIgnoreCase("Admin")) {
            page.loginAsAdmin();
        } else if (userType.equalsIgnoreCase("Standard User") || userType.equalsIgnoreCase("Standard")) {
            page.loginAsStandard();
        } else {
            throw new IllegalArgumentException("Unknown user type: " + userType);
        }
    }

    @Then("Admin Panel should be visible")
    public void adminPanelShouldBeVisible() {
        ensurePage();
        Assert.assertTrue(page.isAdminPanelVisible(), "Admin panel should be visible");
    }

    @Then("Standard Panel should be visible")
    public void standardPanelShouldBeVisible() {
        ensurePage();
        Assert.assertTrue(page.isStandardPanelVisible(), "Standard panel should be visible");
    }

    @Then("Admin Panel should not be visible")
    public void adminPanelShouldNotBeVisible() {
        ensurePage();
        Assert.assertFalse(page.isAdminPanelVisible(), "Admin panel should not be visible");
    }

    @Then("Standard Panel should not be visible")
    public void standardPanelShouldNotBeVisible() {
        ensurePage();
        Assert.assertFalse(page.isStandardPanelVisible(), "Standard panel should not be visible");
    }

    @When("user logs out")
    public void userLogsOut() {
        ensurePage();
        page.logout();
    }
}
