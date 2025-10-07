package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ProfilePage extends BasePage {

    private final WebDriver driver;
    private final WebDriverWait waitLong;
    private final WebDriverWait waitMed;

    private static final By GRID_BODY    = By.cssSelector(".rt-tbody");
    private static final By GRID_ROWS    = By.cssSelector(".rt-tbody .rt-tr-group");
    private static final By PROFILE_USER = By.id("userName-value");
    private static final By LOGOUT_BTN   = By.id("submit");
    
    private final String BASE = System.getProperty("BASE_URL", "https://demoqa.com");

    public ProfilePage(WebDriver driver) {
        super(driver);
        this.driver   = driver;
        this.waitLong = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.waitMed  = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    public void open() {
        driver.get(BASE + "/profile");
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(d -> {
                String url = d.getCurrentUrl();
                return url.contains("/profile") || url.contains("/login");
            });
    }


    public String displayedUser() {
        try { return driver.findElement(PROFILE_USER).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    public boolean hasBook(String title) {
        try {
            By link = By.xpath("//div[@class='rt-tbody']//a[normalize-space()='" + escape(title) + "']");
            waitMed.until(ExpectedConditions.visibilityOfElementLocated(link));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void removeBook(String title) {
        By linkBy  = By.xpath("//div[@class='rt-tbody']//a[normalize-space()='" + escape(title) + "']");
        By trashBy = By.xpath("//a[normalize-space()='" + escape(title) + "']" +
                "/ancestor::div[contains(@class,'rt-tr')]" +
                "//span[@title='Delete' or contains(@class,'delete')]");

        WebElement link = waitLong.until(ExpectedConditions.visibilityOfElementLocated(linkBy));
        try { ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", link); }
        catch (Exception ignored) {}

        try {
            WebElement trash = waitLong.until(ExpectedConditions.presenceOfElementLocated(trashBy));
            try { waitMed.until(ExpectedConditions.elementToBeClickable(trash)).click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", trash); }
        } catch (Exception ignored) {}

        By ok = By.id("closeSmallModal-ok");
        try { waitMed.until(ExpectedConditions.elementToBeClickable(ok)).click(); }
        catch (Exception e) { try { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(ok)); } catch (Exception ignored) {} }

        try { new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.alertIsPresent()).accept(); }
        catch (Exception ignored) {}

        waitMed.until(ExpectedConditions.invisibilityOfElementLocated(linkBy));
    }

    public void logout() {
        try { driver.findElement(LOGOUT_BTN).click(); }
        catch (Exception e) { try { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(LOGOUT_BTN)); } catch (Exception ignored) {} }
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(d -> d.getCurrentUrl().contains("/login") || d.findElements(PROFILE_USER).isEmpty());
    }

    private static String escape(String s) {
        if (!s.contains("'")) return s;
        String[] parts = s.split("'");
        StringBuilder out = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            out.append("'").append(parts[i]).append("'");
            if (i < parts.length - 1) out.append(", \"'\", ");
        }
        out.append(")");
        return out.toString();
    }
    
    
    
}


