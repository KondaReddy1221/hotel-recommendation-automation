package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepdefinitions", "Hooks"},
        monochrome = true,
        plugin = {
                "pretty",
                "html:target/cucumber-report.html"
        }
)
public class CucumberTestRunner extends AbstractTestNGCucumberTests {
}
