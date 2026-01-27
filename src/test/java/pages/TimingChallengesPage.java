package pages;

import org.openqa.selenium.By;

import base.DriverFactory;
import utils.LoggerUtil;
import utils.WaitUtils;

public class TimingChallengesPage
{
    By startBtn = By.xpath("//button[text()='Start Process']");
    By confirmBtn = By.xpath("//button[text()='Confirm Action']");
    By successMsg = By.xpath("//*[contains(text(),'Success')]");

    public void startProcess() {
        DriverFactory.getDriver().findElement(startBtn).click();
        LoggerUtil.info("Clicked Start Process");
    }

    public void confirmAction() {
        WaitUtils.waitForEnabled(confirmBtn).click();
        LoggerUtil.info("Clicked Confirm Action");
    }

    public boolean isSuccessDisplayed() {
        WaitUtils.waitForVisible(successMsg);
        return DriverFactory.getDriver().findElement(successMsg).isDisplayed();
    }
}
