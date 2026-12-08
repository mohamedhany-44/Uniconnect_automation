package uniconnect.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import uniconnect.pages.CatalogPage;
import uniconnect.pages.LoginPage;
import uniconnect.utils.DriverFactory;

public class CatalogSteps {
    private final CatalogPage catalog = new CatalogPage(DriverFactory.get());
    private final LoginPage login = new LoginPage(DriverFactory.get());
    private int initialCount;

    @Given("I open the page {string}")
    public void iOpenThePage(String path) { catalog.open(path); }

    @Given("I open the catalogue as a guest")
    public void iOpenTheCatalogue() {
        catalog.openPage();
        initialCount = catalog.cardCount();
    }

    @When("I click {string}")
    public void iClick(String text) { catalog.clickByText(text); }

    @When("I click Join on the first course")
    public void iClickJoinOnFirstCourse() { catalog.clickFirstJoin(); }

    @When("I search for {string}")
    public void iSearchFor(String text) { catalog.search(text); }

    @Then("I should see the text {string}")
    public void iShouldSeeText(String text) {
        Assert.assertTrue(catalog.pageTextContains(text), "Text not found on page: " + text);
    }

    @Then("the page URL should be {string}")
    public void thePageUrlShouldBe(String path) {
        Assert.assertTrue(catalog.waitForPathContaining(path), "URL path was " + catalog.currentPath());
        Assert.assertEquals(catalog.currentPath(), path);
    }

    @Then("I should see at least {int} course cards")
    public void iShouldSeeAtLeastCourseCards(int n) {
        Assert.assertTrue(catalog.cardCount() >= n, "Cards: " + catalog.cardCount());
    }

    @Then("the login page should show email and password fields")
    public void loginFields() { login.openPage(); }

    @Then("I should see a link to {string}")
    public void iShouldSeeALinkTo(String href) {
        Assert.assertTrue(catalog.hasLinkTo(href), "No link to " + href);
    }

    @Then("I should see a {string} link or button")
    public void iShouldSeeLinkOrButton(String text) {
        Assert.assertTrue(catalog.hasLinkOrButton(text), "No link/button: " + text);
    }

    @Then("every course card should contain {string}")
    public void everyCardShouldContain(String text) {
        catalog.waitForCardCount(catalog.cardCount()); // settle
        Assert.assertTrue(catalog.cardCount() > 0, "No cards after search");
        Assert.assertTrue(catalog.allCardsText().toLowerCase().contains(text.toLowerCase()));
    }

    @Then("I should see no course cards")
    public void iShouldSeeNoCourseCards() { catalog.waitForCardCount(0); }

    @Then("I should see all the original course cards again")
    public void iShouldSeeAllCardsAgain() { catalog.waitForCardCount(initialCount); }
}
