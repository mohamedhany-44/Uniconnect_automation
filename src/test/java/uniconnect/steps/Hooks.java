package uniconnect.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import uniconnect.utils.DriverFactory;

/** Runs before/after EVERY scenario: opens a fresh browser, closes it, screenshots failures. */
public class Hooks {
    @Before
    public void setUp() { DriverFactory.start(); }

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed() && DriverFactory.get() != null) {
            byte[] png = ((TakesScreenshot) DriverFactory.get()).getScreenshotAs(OutputType.BYTES);
            scenario.attach(png, "image/png", "screenshot-on-failure");
        }
        DriverFactory.stop();
    }
}
