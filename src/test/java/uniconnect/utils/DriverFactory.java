package uniconnect.utils;

import java.io.File;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import uniconnect.config.Config;

/** Creates the browser. Selenium Manager (built into Selenium 4) downloads the driver by itself. */
public class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    public static WebDriver start() {
        WebDriver driver;
        boolean headless = Config.headless();
        String binary = Config.get("browserBinary", "");
        switch (Config.browser()) {
            case "firefox":
                FirefoxOptions ff = new FirefoxOptions();
                if (headless) ff.addArguments("-headless");
                if (!binary.isEmpty()) ff.setBinary(new File(binary).toPath());
                driver = new FirefoxDriver(ff);
                break;
            case "edge":
                EdgeOptions edge = new EdgeOptions();
                if (headless) edge.addArguments("--headless=new");
                edge.addArguments("--no-sandbox");
                if (!binary.isEmpty()) edge.setBinary(new File(binary));
                driver = new EdgeDriver(edge);
                break;
            default:
                ChromeOptions chrome = new ChromeOptions();
                if (headless) chrome.addArguments("--headless=new");
                chrome.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
                if (!binary.isEmpty()) chrome.setBinary(new File(binary));
                driver = new ChromeDriver(chrome);
        }
        driver.manage().window().setSize(new Dimension(1366, 900));
        DRIVER.set(driver);
        return driver;
    }

    public static WebDriver get() { return DRIVER.get(); }

    public static void stop() {
        WebDriver d = DRIVER.get();
        if (d != null) { d.quit(); DRIVER.remove(); }
    }
}
