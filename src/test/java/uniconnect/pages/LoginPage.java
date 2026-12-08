package uniconnect.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private final By email = By.id("email");
    private final By password = By.id("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By toast = By.cssSelector("[data-sonner-toast]");

    public LoginPage(WebDriver driver) { super(driver); }

    public void openPage() { open("/login"); visible(email); }

    public void fill(String mail, String pass) {
        type(email, mail);
        type(password, pass);
    }

    public void submit() { click(loginButton); }

    public void loginAs(String mail, String pass) { fill(mail, pass); submit(); }

    public boolean isLoginButtonDisabled() {
        return !driver.findElement(loginButton).isEnabled();
    }

    public String toastText() { return visible(toast).getText(); }
}
