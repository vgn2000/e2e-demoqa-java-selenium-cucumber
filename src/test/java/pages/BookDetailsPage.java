
package pages;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BookDetailsPage extends BasePage {

    private final WebDriver driver;

    // timeouts
    private static final Duration SHORT  = Duration.ofSeconds(5);
    private static final Duration MEDIUM = Duration.ofSeconds(15);
    private static final Duration LONG   = Duration.ofSeconds(30);

    // âncoras do detalhe
    private static final By A_ISBN      = By.xpath("//*[normalize-space()='ISBN :' or contains(normalize-space(),'ISBN')]");
    private static final By A_TITLELBL  = By.xpath("//*[normalize-space()='Title :' or contains(normalize-space(),'Title')]");
    private static final By A_AUTHOR    = By.xpath("//*[normalize-space()='Author :' or contains(normalize-space(),'Author')]");
    private static final By A_PUBLISHER = By.xpath("//*[normalize-space()='Publisher :' or contains(normalize-space(),'Publisher')]");
    private static final By IMG_COVER   = By.cssSelector("img[class*='image' i], .profile-wrapper img, img[src*='BookStore' i]");

    // botão "Add To Your Collection" (vários fallbacks)
    private static final List<By> ADD_BUTTON_CANDIDATES = Arrays.asList(
            By.id("addNewRecordButton"),
            By.xpath("//button[@id='addNewRecordButton']"),
            By.xpath("//button[normalize-space()='Add To Your Collection']"),
            By.xpath("//div[contains(@class,'text-right')]/button[contains(.,'Add')]"),
            By.xpath("//button[contains(@class,'btn') and (contains(.,'Add To Your Collection') or contains(@id,'addNewRecordButton'))]")
    );

    // título do livro no detalhe
    private static final By TITLE_VALUE = By.cssSelector("#title-wrapper #userName-value");

    public BookDetailsPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
    }

    /* ========================= AÇÕES ========================= */

    public void addToCollection() {
        waitDetailsDom();
        WebElement addBtn = findAddToCollectionButton();
        safeScrollIntoView(addBtn);
        safeClick(addBtn);
        acceptPossibleAlert();
    }

    /** Lê o título exibido no detalhe (ou null) */
    public String getTitle() {
        try {
            WebElement el = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(TITLE_VALUE));
            String t = el.getText();
            return t == null ? null : t.trim();
        } catch (Exception e) {
            return null;
        }
    }

    /* ========================= ESPERAS/UTILS ========================= */

    private void waitDetailsDom() {
        waitForDocumentReady();
        WebDriverWait wait = new WebDriverWait(driver, LONG);
        try {
            wait.until(anchorsAndButtonPresent());
        } catch (TimeoutException e) {
            throw new TimeoutException("[BookDetailsPage] Não encontrei âncoras do detalhe. URL: " + safeUrl());
        }
    }

    private WebElement findAddToCollectionButton() {
        WebDriverWait wait = new WebDriverWait(driver, LONG);
        for (By by : ADD_BUTTON_CANDIDATES) {
            try {
                WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(by));
                try { wait.until(ExpectedConditions.visibilityOf(el)); } catch (Exception ignored) {}
                try { wait.until(ExpectedConditions.elementToBeClickable(el)); } catch (Exception ignored) {}
                return el;
            } catch (TimeoutException ignored) { /* tenta próximo */ }
        }
        throw new TimeoutException("Não encontrei botão 'Add To Your Collection'. URL: " + safeUrl());
    }

    private void safeClick(WebElement el) {
        try {
            el.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException | TimeoutException ex) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
            } catch (Exception ex2) {
                new WebDriverWait(driver, MEDIUM).until(ExpectedConditions.elementToBeClickable(el)).click();
            }
        }
    }

    private void safeScrollIntoView(WebElement el) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'center'});", el);
        } catch (Exception ignored) { }
    }

    private void waitForDocumentReady() {
        WebDriverWait wait = new WebDriverWait(driver, LONG);
        try {
            wait.until((ExpectedCondition<Boolean>) wd -> {
                try {
                    return "complete".equals(((JavascriptExecutor) wd).executeScript("return document.readyState"));
                } catch (Exception e) {
                    return false;
                }
            });
        } catch (TimeoutException ignored) { }
    }

    private ExpectedCondition<Boolean> anchorsAndButtonPresent() {
        return wd -> {
            try {
                boolean hasTitle     = isPresentVisible(A_TITLELBL);
                boolean hasAuthor    = isPresentVisible(A_AUTHOR);
                boolean hasIsbn      = isPresentVisible(A_ISBN);
                boolean hasPublisher = isPresentVisible(A_PUBLISHER);
                boolean hasImg       = isPresentVisible(IMG_COVER);
                boolean hasAdd       = ADD_BUTTON_CANDIDATES.stream().anyMatch(this::isPresent);
                return (hasTitle && hasAuthor && hasIsbn && hasAdd) ||
                       (hasTitle && hasAdd && (hasPublisher || hasImg));
            } catch (StaleElementReferenceException e) {
                return false;
            }
        };
    }

 
    private boolean isPresentVisible(By by) {
        try {
            WebElement el = driver.findElement(by);
            return el != null && el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    private void acceptPossibleAlert() {
        try {
            WebDriverWait w = new WebDriverWait(driver, SHORT);
            Alert a = w.until(ExpectedConditions.alertIsPresent());
            a.accept();
        } catch (TimeoutException | NoAlertPresentException ignored) {
            // alguns ambientes não exibem alert — ok
        }
    }

    private String safeUrl() {
        try { return driver.getCurrentUrl(); }
        catch (Exception e) { return "null"; }
    }
}
