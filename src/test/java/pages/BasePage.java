package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
// ...

import java.time.Duration;

public abstract class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    // --- NOVO: esconder banners/rodapé que ficam sobre os botões ---
    protected void hideBanners() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript(
                "const sel = ['#fixedban','footer','.fc-consent-root'];" +
                "sel.forEach(s=>{ const el = document.querySelector(s); if(el){ el.style.display='none'; el.remove && el.remove(); }});"
            );
        } catch (Exception ignored) {}
    }

    // --- NOVO: rolar para o elemento e clicar com fallback por JS ---
    protected void click(By locator) {
        WebElement el = waitClickable(locator);
        try {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", el);
            new Actions(driver).moveToElement(el).pause(Duration.ofMillis(100)).perform();
            el.click();
        } catch (ElementClickInterceptedException e) {
            hideBanners();
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    protected void type(By locator, String text) {
        WebElement el = waitVisible(locator);
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'});", el);
        el.clear();
        el.sendKeys(text);
    }

    protected boolean isPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
