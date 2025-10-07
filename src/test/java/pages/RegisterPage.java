package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage extends BasePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By FIRST_NAME = By.id("firstname");
    private static final By LAST_NAME  = By.id("lastname");
    private static final By USER_NAME  = By.id("userName");
    private static final By PASSWORD   = By.id("password");
    private static final By REGISTER   = By.id("register");
    private static final By BACK_LOGIN = By.id("gotologin");

    // sinais de captcha
    private static final By CAPTCHA_IFRAME = By.cssSelector("iframe[src*='recaptcha' i], iframe[title*='recaptcha' i], #g-recaptcha");

    public RegisterPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean captchaVisible() {
        try { return !driver.findElements(CAPTCHA_IFRAME).isEmpty(); }
        catch (Exception e) { return false; }
    }

    public void fillValid(String first, String last, String user, String pass) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_NAME)).sendKeys(first);
        driver.findElement(LAST_NAME).sendKeys(last);
        driver.findElement(USER_NAME).sendKeys(user);
        driver.findElement(PASSWORD).sendKeys(pass);
    }

    public void submit() {
        try { driver.findElement(REGISTER).click(); }
        catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(REGISTER)); }
    }

    public void backToLogin() {
        try { driver.findElement(BACK_LOGIN).click(); }
        catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(BACK_LOGIN)); }
    }
}

