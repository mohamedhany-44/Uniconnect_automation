package uniconnect.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/** The entry point: tells Cucumber where the features and steps are and which reports to write. */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"uniconnect.steps"},
        plugin = {
                "pretty",
                "html:target/reports/cucumber-report.html",
                "json:target/reports/cucumber.json"
        }
)
public class TestRunner extends AbstractTestNGCucumberTests {
}
