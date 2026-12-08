package uniconnect.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import uniconnect.config.Config;

import java.time.Duration;

/** Parent of all pages: shared helpers (open, click, type, wait). */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeout()));
    }

    public void open(String path) { driver.get(Config.baseUrl() + path); }

    protected WebElement visible(By by) { return wait.until(ExpectedConditions.visibilityOfElementLocated(by)); }

    protected void click(By by) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(by));
        // scroll to the middle of the screen so sticky headers do not cover the element
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        try {
            el.click();
        } catch (org.openqa.selenium.ElementClickInterceptedException e) {
            // something (a banner, a toast) covers the element: click it with JavaScript instead
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    protected void type(By by, String text) {
        WebElement el = visible(by);
        el.clear();
        el.sendKeys(text);
    }

    public String currentPath() { return java.net.URI.create(driver.getCurrentUrl()).getPath(); }

    public boolean waitForPathContaining(String part) {
        try {
            wait.until(ExpectedConditions.urlContains(part));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean pageTextContains(String text) {
        try {
            wait.until(d -> d.findElement(By.tagName("body")).getText().toLowerCase().contains(text.toLowerCase()));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
