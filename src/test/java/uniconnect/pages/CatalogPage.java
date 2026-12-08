package uniconnect.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CatalogPage extends BasePage {
    private final By searchBox = By.cssSelector("input[aria-label='Search courses']");
    private final By courseCards = By.cssSelector("article");

    public CatalogPage(WebDriver driver) { super(driver); }

    public void openPage() {
        open("/catalog");
        visible(searchBox);
        waitForCards();
    }

    private void waitForCards() {
        wait.until(d -> d.findElements(courseCards).size() > 0 || d.findElement(By.tagName("body")).getText().toLowerCase().contains("no matching"));
    }

    public int cardCount() { return driver.findElements(courseCards).size(); }

    public String allCardsText() {
        StringBuilder sb = new StringBuilder();
        driver.findElements(courseCards).forEach(c -> sb.append(c.getText()).append("\n"));
        return sb.toString();
    }

    public void search(String text) {
        type(searchBox, text);
    }

    public void clickByText(String text) {
        click(By.xpath("//*[(self::a or self::button) and normalize-space()='" + text + "']"));
    }

    public boolean hasLinkOrButton(String text) {
        return !driver.findElements(By.xpath("//*[(self::a or self::button) and contains(normalize-space(),'" + text + "')]")).isEmpty();
    }

    public boolean hasLinkTo(String href) {
        return !driver.findElements(By.cssSelector("a[href='" + href + "']")).isEmpty();
    }

    public void clickFirstJoin() {
        click(By.xpath("(//article//a[contains(.,'Join')])[1]"));
    }

    public void waitForCardCount(int expected) {
        wait.until(d -> d.findElements(courseCards).size() == expected);
    }
}
