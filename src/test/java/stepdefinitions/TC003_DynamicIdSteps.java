package stepdefinitions;

import DriverFactory.Factory;
import io.cucumber.java.en.*;
import org.testng.Assert;
import pages.DynamicIdsPage;

public class TC003_DynamicIdSteps {

    DynamicIdsPage page;

    private void ensurePage() {
        if (page == null) {
            page = new DynamicIdsPage(Factory.getDriver());
            page.openFlakySelectorsTab();
        }
    }

    @When("user clicks Regenerate All IDs")
    public void userClicksRegenerateAllIds() {
        ensurePage();
        System.out.println("[TC003] Clicking regenerate ids");
        page.clickRegenerateIds();
    }

    @And("user selects item {string}")
    public void userSelectsItem(String itemName) {
        ensurePage();
        System.out.println("[TC003] Selecting item: " + itemName);
        page.selectItemByName(itemName);
    }

    @Then("item {string} should be selected")
    public void itemShouldBeSelected(String itemName) {
        ensurePage();
        System.out.println("[TC003] Verifying item selected: " + itemName);
        boolean selected = page.isItemSelected(itemName);
        Assert.assertTrue(selected, "Expected item to be selected: " + itemName);
    }
}
