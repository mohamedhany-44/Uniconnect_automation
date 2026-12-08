package uniconnect.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Any page shown after login (student/instructor/admin workspace). */
public class WorkspacePage extends BasePage {
    public WorkspacePage(WebDriver driver) { super(driver); }

    /** Opens the user menu and clicks "Log out". */
    public void logout() {
        // Some layouts have the user menu in the sidebar, some in the header: try each menu button.
        for (int attempt = 0; attempt < 2; attempt++) {
            List<WebElement> logout = driver.findElements(By.xpath("//*[normalize-space()='Log out']"));
            if (!logout.isEmpty() && logout.get(0).isDisplayed()) { logout.get(0).click(); return; }
            for (WebElement trigger : driver.findElements(By.cssSelector("[aria-haspopup='menu']"))) {
                try {
                    trigger.click();
                    List<WebElement> item = driver.findElements(By.xpath("//*[normalize-space()='Log out']"));
                    if (!item.isEmpty() && item.get(0).isDisplayed()) { item.get(0).click(); return; }
                    driver.switchTo().activeElement().sendKeys(org.openqa.selenium.Keys.ESCAPE);
                } catch (Exception ignored) { }
            }
        }
        throw new IllegalStateException("Could not find the Log out control");
    }
}
