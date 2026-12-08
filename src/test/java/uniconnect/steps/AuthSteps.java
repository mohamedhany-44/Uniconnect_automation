package uniconnect.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import uniconnect.config.Config;
import uniconnect.pages.LoginPage;
import uniconnect.pages.WorkspacePage;
import uniconnect.utils.DriverFactory;

/** Step definitions = the Java code behind each sentence in the .feature files. */
public class AuthSteps {
    private final LoginPage login = new LoginPage(DriverFactory.get());
    private final WorkspacePage workspace = new WorkspacePage(DriverFactory.get());

    @Given("I open the login page")
    public void iOpenTheLoginPage() { login.openPage(); }

    @Given("I am logged in as the {word}")
    public void iAmLoggedInAs(String role) {
        login.openPage();
        login.loginAs(Config.emailFor(role), Config.password());
        Assert.assertTrue(login.waitForPathContaining("/" + role + "/") || !login.currentPath().equals("/login"),
                "Login did not leave /login");
    }

    @When("I log in as the {word}")
    public void iLogInAs(String role) {
        login.loginAs(Config.emailFor(role), Config.password());
    }

    @When("I log in with email {string} and password {string}")
    public void iLogInWith(String email, String password) {
        login.loginAs(resolve(email), resolve(password));
    }

    @When("I type email {string} and password {string} without submitting")
    public void iTypeWithoutSubmitting(String email, String password) {
        login.fill(resolve(email), resolve(password));
    }

    /** Replaces {password} and {student.email} in feature files with the configured values. */
    private static String resolve(String value) {
        return value.replace("{password}", Config.password())
                    .replace("{student.email}", Config.emailFor("student"));
    }

    @When("I reload the page")
    public void iReloadThePage() { DriverFactory.get().navigate().refresh(); }

    @When("I log out")
    public void iLogOut() { workspace.logout(); }

    @When("I go back in the browser")
    public void iGoBack() { DriverFactory.get().navigate().back(); }

    @Then("I should be inside the {word} workspace")
    public void iShouldBeInsideTheWorkspace(String role) {
        Assert.assertTrue(login.waitForPathContaining("/" + role + "/"),
                "Expected a /" + role + "/ page but URL path was " + login.currentPath());
    }

    @Then("I should still be on the login page")
    public void iShouldStillBeOnTheLoginPage() {
        Assert.assertEquals(login.currentPath(), "/login");
    }

    @Then("I should see an error message containing {string}")
    public void iShouldSeeAnErrorContaining(String text) {
        String toast = login.toastText();
        Assert.assertTrue(toast.toLowerCase().contains(text.toLowerCase()),
                "Toast was: '" + toast + "' but expected it to contain '" + text + "'");
    }

    @Then("I should see an error message")
    public void iShouldSeeAnErrorMessage() {
        Assert.assertFalse(login.toastText().isEmpty());
    }

    @Then("the Login button should be disabled")
    public void theLoginButtonShouldBeDisabled() { Assert.assertTrue(login.isLoginButtonDisabled()); }

    @When("I open the protected page {string}")
    public void iOpenTheProtectedPage(String path) { login.open(path); }

    @Then("I should be sent to the login page")
    public void iShouldBeSentToTheLoginPage() {
        Assert.assertTrue(login.waitForPathContaining("/login"), "URL path was " + login.currentPath());
    }

    @Then("I should not see the {word} workspace")
    public void iShouldNotSeeTheWorkspace(String role) {
        // The guard runs in the browser after the session loads, so give it up to
        // timeout.seconds to move us out of the area before failing.
        String prefix = "/" + role + "/";
        long deadline = System.currentTimeMillis() + Config.timeout() * 1000L;
        while (login.currentPath().startsWith(prefix) && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        Assert.assertFalse(login.currentPath().startsWith(prefix),
                "Access was NOT denied, URL path is " + login.currentPath());
    }
}
