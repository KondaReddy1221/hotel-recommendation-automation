package stepdefinitions;

import DriverFactory.Factory;
import io.cucumber.java.en.*;
import org.testng.Assert;
import pages.ModalFlowPage;

public class TC005_ModalFlowSteps {

    ModalFlowPage page;

    @Given("user navigates to the Responsive tab")
    public void navigateToResponsiveTab() {
        page = new ModalFlowPage(Factory.getDriver());
        page.openResponsiveTab();
    }

    @When("user clicks Open Modal")
    public void userClicksOpenModal() {
        page.clickOpenModal();
    }

    @And("user clicks Show Details inside the modal")
    public void userClicksShowDetailsInsideTheModal() {
        page.clickShowDetails();
    }

    @And("user clicks Confirm in nested modal")
    public void userClicksConfirmInNestedModal() {
        page.clickNestedConfirm();
    }

    @Then("both modals should be closed")
    public void bothModalsShouldBeClosed() {
        Assert.assertTrue(page.areBothModalsClosed(), "Expected both modals to be closed");
    }

    @And("result should show confirmed")
    public void resultShouldShowConfirmed() {
        Assert.assertEquals(page.getResultText(), "confirmed", "Expected result to be 'confirmed'");
    }
}
