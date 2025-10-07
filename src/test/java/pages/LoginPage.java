
package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage extends BasePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // base URL (pode vir de -DBASE_URL=... ou variável de ambiente)
    private final String BASE = System.getProperty(
            "BASE_URL",
            System.getenv().getOrDefault("BASE_URL", "https://demoqa.com")
    );

    // Locators
    private final By userField        = By.id("userName");
    private final By passField        = By.id("password");
    private final By loginBtn         = By.id("login");     // existe na página de login e também em /books
    private final By newUserBtn       = By.id("newUser");
    private final By errorBox         = By.id("name");      // mensagem de erro de login
    private final By profileUserValue = By.id("userName-value"); // presente no /profile quando logado

    public LoginPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    /* ========================= helpers ========================= */

    private void waitDomReady() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(d -> "complete".equals(
                ((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    private WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /* ========================= navegação ========================= */

    /** Abre a tela de login de forma resiliente. */
    public void openDirect() {
        // tenta abrir diretamente /login
        driver.get(BASE + "/login");
        waitDomReady();
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(userField));
            return;
        } catch (TimeoutException ignore) {
            // segue para fallback
        }

        // fallback: vai para /books e usa o botão "Login"
        driver.get(BASE + "/books");
        waitDomReady();
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(15));
        try {
            w.until(ExpectedConditions.elementToBeClickable(loginBtn)).click();
            w.until(ExpectedConditions.presenceOfElementLocated(userField));
        } catch (TimeoutException e) {
            // propaga para deixar claro que a tela não abriu
            throw e;
        }
    }

    /** Vai para a tela de registro a partir do login. */
    public void goToNewUser() {
        // garante que estamos na tela de login
        try { wait.until(ExpectedConditions.presenceOfElementLocated(userField)); }
        catch (Exception e) { openDirect(); }
        wait.until(ExpectedConditions.elementToBeClickable(newUserBtn)).click();
    }

    /* ========================= ações ========================= */

    /** Fluxo completo de login (preenche, clica e espera resultado). */
    public void login(String user, String pass) {
        // pressupõe que já está na tela de login; se não estiver, tenta abrir
        try { wait.until(ExpectedConditions.presenceOfElementLocated(userField)); }
        catch (Exception e) { openDirect(); }

        WebElement u = visible(userField);
        u.clear(); u.sendKeys(user);

        WebElement p = driver.findElement(passField);
        p.clear(); p.sendKeys(pass);

        safeClick(loginBtn);


        // espera ir para /profile ou aparecer mensagem de erro
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(d -> d.getCurrentUrl().contains("/profile") || isErrorVisible());
    }

    /* ========================= consultas ========================= */

    public boolean isLoggedIn() {
        return driver.getCurrentUrl().contains("/profile")
                && !driver.findElements(profileUserValue).isEmpty();
    }

    public boolean isErrorVisible() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(errorBox))
                    .isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }

    public String getErrorMessage() {
        try { return driver.findElement(errorBox).getText(); }
        catch (NoSuchElementException e) { return ""; }
    }

    /** Alias usado nos steps. */
    public String errorMessage() {
        return getErrorMessage();
    }
    
    private void safeClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        try {
            el.click();
        } catch (ElementClickInterceptedException ex) {
            // remove iframes de ads que costumam cobrir o botão
            try {
                ((JavascriptExecutor) driver).executeScript(
                    "document.querySelectorAll('iframe[id^=\"google_ads_iframe\"]').forEach(e=>e.remove());"
                );
            } catch (Exception ignore) {}

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    
}
