package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HomePage extends BasePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By BOOK_STORE_CARD =
            By.xpath("//h5[normalize-space()='Book Store Application']/ancestor::div[contains(@class,'card')]");

    public HomePage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(BOOK_STORE_CARD));
    }

    public void goToBookStoreApp() {
        WebElement card = wait.until(ExpectedConditions.elementToBeClickable(BOOK_STORE_CARD));
        try { card.click(); }
        catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", card); }
    }
}

