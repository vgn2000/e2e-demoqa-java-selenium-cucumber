package pages;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BookStorePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // -------- Locators (grid/lista) --------
    private static final By SEARCH_INPUT   = By.id("searchBox");
    private static final By GRID_TITLES_ANY= By.cssSelector(".rt-tbody a");
    private static final By GRID_NO_DATA   = By.cssSelector(".rt-noData");

    // -------- Locators (detalhe do livro) --------
    private static final By ADD_TO_COLLECTION     = By.id("addNewRecordButton");
    private static final By DETAILS_TITLE_WRAPPER = By.cssSelector("#title-wrapper");

    public BookStorePage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ===================== Busca =====================
    /** Digita no campo de busca e espera a grid reagir. */
    public void searchByTitle(String term) {
        WebElement input = wait.until(visibilityOfElementLocated(SEARCH_INPUT));
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(Keys.DELETE);
        if (term != null && !term.isBlank()) input.sendKeys(term);

        // aguarda a grid renderizar (tanto resultado quanto "No rows found")
        wait.until(or(presenceOfElementLocated(GRID_TITLES_ANY),
                      presenceOfElementLocated(GRID_NO_DATA)));
    }

    // ================= Detalhes do livro =================
    /** Abre a tela de detalhes do livro pelo título. Retorna true se conseguiu. */
    public boolean openBookByTitle(String title) {
        searchByTitle(title);

        String xp = "//div[contains(@class,'rt-tbody')]//a[normalize-space()=" + escapeXpath(title) + "]";
        By linkBy = By.xpath(xp);

        WebElement link = wait.until(presenceOfElementLocated(linkBy));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", link);

        // tenta navegar pelo href (mais estável que click quando há overlay)
        String href = link.getAttribute("href");
        if (href == null || href.isBlank()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
        } else {
            driver.navigate().to(href);
        }

        removeAdsIfPresent();

        // confirma que estamos na tela de detalhes
        try {
            wait.until(or(
                urlContains("/books?book="),
                presenceOfElementLocated(DETAILS_TITLE_WRAPPER),
                presenceOfElementLocated(ADD_TO_COLLECTION)
            ));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Clica no botão "Add To Your Collection" na tela de detalhes. */
    public void clickAddToYourCollection() {
        removeAdsIfPresent();

        // Se por algum motivo ainda não estivermos na tela de detalhes, tenta abrir o 1º resultado
        if (!driver.getCurrentUrl().contains("/books?book=")) {
            try {
                WebElement first = wait.until(presenceOfElementLocated(GRID_TITLES_ANY));
                String href = first.getAttribute("href");
                if (href != null && !href.isBlank()) driver.navigate().to(href);
            } catch (Exception ignored) {}
        }

        WebElement btn = wait.until(presenceOfElementLocated(ADD_TO_COLLECTION));
        wait.until(elementToBeClickable(btn));
        safeClick(btn);
    }

    // ===================== Util =====================
    private void safeClick(WebElement el) {
        try {
            el.click();
        } catch (Exception e) {
            try { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el); }
            catch (Exception ignored) {}
        }
    }

    /** Remove/oculta anúncios e interstitials que às vezes cobrem a tela. */
    public void removeAdsIfPresent() {
        String js =
            "const hide=e=>{try{let a=document.querySelector(e);if(a){a.style.display='none';a.remove&&a.remove();}}catch(_){}};"
          + "hide('#fixedban');hide('#adplus-anchor');"
          + "document.querySelectorAll(\"iframe,[id^='google_ads'],[id^='aswift']\").forEach(e=>{try{e.remove()}catch(_){}});";
        try { ((JavascriptExecutor) driver).executeScript(js); } catch (Exception ignored) {}
    }

    /** Escapa string para uso em XPath literal. */
    private String escapeXpath(String s) {
        if (s == null) return "''";
        if (!s.contains("'"))  return "'" + s + "'";
        if (!s.contains("\"")) return "\"" + s + "\"";
        String[] parts = s.split("'");
        StringBuilder sb = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append(",\"'\",");
            sb.append("'").append(parts[i]).append("'");
        }
        sb.append(")");
        return sb.toString();
    }

    // Apoio para outros passos
    public boolean gridHasResults() {
        return !driver.findElements(GRID_TITLES_ANY).isEmpty();
    }
    
 // --- Métodos LEGADOS usados pelos Steps antigos -----------------

    /** Aguarda haver pelo menos 1 resultado na grid (compat. com Steps antigos). */
    public void waitHasResults() {
        wait.until(presenceOfElementLocated(GRID_TITLES_ANY));
    }

    /** Aguarda a grid exibir o estado "sem dados" (compat. com Steps antigos). */
    public void waitNoResults() {
        wait.until(presenceOfElementLocated(GRID_NO_DATA));
    }

    /** Retorna true se a grid estiver vazia (compat. com Steps antigos). */
    public boolean isGridEmpty() {
        // vazio quando não há links de livros OU quando o placeholder "No rows found" está presente
        boolean noLinks = driver.findElements(GRID_TITLES_ANY).isEmpty();
        boolean hasNoData = !driver.findElements(GRID_NO_DATA).isEmpty();
        return noLinks || hasNoData;
    }

}

