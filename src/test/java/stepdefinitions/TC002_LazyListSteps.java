package stepdefinitions;

import DriverFactory.Factory;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pages.LazyListPage;

public class TC002_LazyListSteps {

    LazyListPage page;

    @When("user clicks Load More Items {int} times")
    public void userClicksLoadMoreItemsTimes(int times) {

        // Defensive init if Given didn't run
        if (page == null) {
            page = new LazyListPage(Factory.getDriver());
            page.openTimingTab();
        }

        for (int i = 1; i <= times; i++) {
            System.out.println("[TC002] Before click #" + i + ", count=" + page.getItemCount());
            page.clickLoadMoreAndWait();
            System.out.println("[TC002] After click #" + i + ", count=" + page.getItemCount());
        }
    }

    @Then("exactly {int} items should be displayed")
    public void exactlyItemsShouldBeDisplayed(int expectedCount) {

        System.out.println("[TC002] Final item count=" + page.getItemCount());

        Assert.assertEquals(
                page.getItemCount(),
                expectedCount,
                "Mismatch in lazy-loaded item count"
        );
    }

    @And("at least one item status should be {string}")
    public void atLeastOneItemStatusShouldBe(String status) {

        boolean result;

        if (status.equalsIgnoreCase("active")) {
            result = page.hasActiveItem();
        } else if (status.equalsIgnoreCase("pending")) {
            result = page.hasPendingItem();
        } else {
            throw new IllegalArgumentException("Unsupported status: " + status);
        }

        Assert.assertTrue(
                result,
                "No item found with status: " + status
        );
    }
}
