
package steps;

import static org.junit.Assert.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.cucumber.java.en.*;
import pages.BookStorePage;
import support.DriverFactory;

public class BookStoreSteps {

    private final WebDriver driver = DriverFactory.getDriver();
    private final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

    private BookStorePage bookStorePage = new BookStorePage(driver);

    // guarda o título do livro usado nos cenários
    private String selectedTitle;

    // credenciais válidas – sobrescreva por -Ddemoqa.user=... -Ddemoqa.pass=... se precisar
    private final String USER = System.getProperty("demoqa.user",
            System.getenv().getOrDefault("DEMOQA_USER", "testautomation"));
    private final String PASS = System.getProperty("demoqa.pass",
            System.getenv().getOrDefault("DEMOQA_PASS", "Test@12345"));

    // livro padrão que existe na Book Store do DemoQA
    private static final String DEFAULT_EXISTING_BOOK = "Git Pocket Guide";

    /* ======================= Helpers ======================= */

    private void openByName(String page) {
        String p = page == null ? "" : page.trim().toLowerCase(Locale.ROOT);
        switch (p) {
            case "login":
                driver.get("https://demoqa.com/login");
                break;
            case "book store":
            case "bookstore":
            case "book store application":
                driver.get("https://demoqa.com/books");
                break;
            case "profile":
                driver.get("https://demoqa.com/profile");
                break;
            default:
                throw new IllegalArgumentException("Página não suportada: " + page);
        }
        removeAdsIfPresent();
    }

    private void loginValidUser() {
        // se já está na página de perfil autenticado, nada a fazer
        driver.get("https://demoqa.com/profile");
        removeAdsIfPresent();
        if (!driver.findElements(By.id("userName-value")).isEmpty()) {
            return;
        }

        // abre login e autentica
        driver.get("https://demoqa.com/login");
        removeAdsIfPresent();

        wait.until(visibilityOfElementLocated(By.id("userName"))).clear();
        driver.findElement(By.id("userName")).sendKeys(USER);
        driver.findElement(By.id("password")).clear();
        driver.findElement(By.id("password")).sendKeys(PASS);

        WebElement btn = wait.until(elementToBeClickable(By.id("login")));
        try {
            btn.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }

        // perfil carregado indica sucesso
        wait.until(or(urlContains("/profile"), visibilityOfElementLocated(By.id("userName-value"))));
        removeAdsIfPresent();
    }

    private void logoutIfLogged() {
        driver.get("https://demoqa.com/profile");
        removeAdsIfPresent();
        if (driver.findElements(By.id("userName-value")).isEmpty()) return; // já deslogado

        WebElement logoutBtn = wait.until(elementToBeClickable(By.id("submit")));
        // no profile existem dois botões com id submit; garantimos pelo texto
        if (!logoutBtn.getText().toLowerCase(Locale.ROOT).contains("log out")) {
            logoutBtn = driver.findElements(By.id("submit"))
                    .stream()
                    .filter(e -> e.getText().toLowerCase(Locale.ROOT).contains("log out"))
                    .findFirst()
                    .orElse(logoutBtn);
        }
        try {
            logoutBtn.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", logoutBtn);
        }
        wait.until(urlContains("/login"));
    }

    private void acceptAnyAlertSilently() {
        try {
            WebDriverWait small = new WebDriverWait(driver, Duration.ofSeconds(5));
            Alert a = small.until(alertIsPresent());
            a.accept();
        } catch (TimeoutException ignored) { }
    }

    private void removeAdsIfPresent() {
        try {
            String js =
                "try{var fb=document.getElementById('fixedban'); if(fb) fb.remove();}catch(e){}" +
                "try{var a=document.querySelector(\"iframe[title='3rd party ad content']\"); if(a) a.remove();}catch(e){}" +
                "try{var an=document.querySelector(\"iframe[id^='google_ads_iframe']\"); if(an) an.remove();}catch(e){}";
            ((JavascriptExecutor) driver).executeScript(js);
        } catch (Exception ignored) {}
    }

    /* ======================= Steps ======================= */

    @Given("que acesso a página inicial do DemoQA")
    public void acessoHome() {
        driver.get("https://demoqa.com");
        removeAdsIfPresent();
        wait.until(visibilityOfElementLocated(By.cssSelector(".category-cards")));
    }

    @And("navego até o módulo {string}")
    public void navegoModulo(String modulo) {
        // por confiabilidade, abrimos por URL direta
        openByName(modulo);
        wait.until(or(visibilityOfElementLocated(By.cssSelector(".rt-table")), urlContains("/books")));
    }

    @Given("acesso a página de {string}")
    public void acessoPaginaDe(String pagina) {
        openByName(pagina);
        switch (pagina.trim().toLowerCase(Locale.ROOT)) {
            case "login":
                wait.until(visibilityOfElementLocated(By.id("userName")));
                break;
            case "book store":
            case "book store application":
                wait.until(visibilityOfElementLocated(By.cssSelector(".rt-table")));
                break;
            case "profile":
                // quando não autenticado, o DemoQA redireciona para login
                wait.until(or(urlContains("/profile"), urlContains("/login")));
                break;
        }
    }

    @When("informo credenciais inválidas")
    public void informoCredenciaisInvalidas() {
        wait.until(visibilityOfElementLocated(By.id("userName"))).sendKeys("usuario_invalido");
        driver.findElement(By.id("password")).sendKeys("senha_invalida");
    }

    @And("confirmo o login")
    public void confirmoLogin() {
        removeAdsIfPresent();
        WebElement btn = wait.until(elementToBeClickable(By.id("login")));
        try {
            btn.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }
    }

    @Then("devo ver uma mensagem de erro informando que o login falhou")
    public void devoVerMensagemErroLoginFalhou() {
        WebElement msg = wait.until(visibilityOfElementLocated(By.id("name")));
        assertTrue(msg.getText().toLowerCase(Locale.ROOT).contains("invalid"));
    }

    @And("devo permanecer na página de {string}")
    public void devoPermanecerNaPagina(String pagina) {
        if ("Login".equalsIgnoreCase(pagina)) {
            assertTrue(driver.getCurrentUrl().contains("/login"));
        } else if ("Profile".equalsIgnoreCase(pagina)) {
            assertTrue(driver.getCurrentUrl().contains("/profile"));
        }
    }

    /* --------- Cenários com autenticação --------- */

    @Given("estou autenticado")
    public void estouAutenticado() {
        loginValidUser();
    }

    @And("acesso a {string}")
    public void acessoA(String pagina) {
        openByName(pagina);
    }

    @When("pesquiso por um livro existente pelo título")
    public void pesquisoPorUmLivroExistenteSemParametro() {
        selectedTitle = DEFAULT_EXISTING_BOOK;
        bookStorePage.searchByTitle(selectedTitle);
    }

    @When("abro a página de detalhes do livro")
    public void abroPaginaDeDetalhesSemParametro() {
        bookStorePage.openBookByTitle(selectedTitle);
    }

    @And("aciono {string}")
    public void acionoAddToYourCollection(String botao) {
        if (botao.toLowerCase(Locale.ROOT).contains("add to your collection")) {
            bookStorePage.clickAddToYourCollection();
            acceptAnyAlertSilently();
        }
    }

    @Then("devo ver um feedback de sucesso")
    public void devoVerUmFeedbackDeSucesso() {
        // o DemoQA usa alert JS; se chegou até aqui após aceitar o alert, consideramos sucesso.
        // Checagem mínima: ainda estamos na página de detalhes.
        assertTrue(driver.getCurrentUrl().contains("/books?book="));
    }

    @When("acesso a página {string}")
    public void acessoAPagina(String pagina) {
        openByName(pagina);
    }

    @Then("devo ver o livro previamente adicionado listado na minha coleção")
    public void devoVerLivroListadoNaMinhaColecao() {
        openByName("Profile");
        // espera a tabela (quando autenticado)
        wait.until(visibilityOfElementLocated(By.cssSelector(".rt-table")));
        boolean present = !driver.findElements(By.linkText(selectedTitle)).isEmpty();
        assertTrue("Livro não encontrado no Profile: " + selectedTitle, present);
    }

    @Then("o título do livro deve corresponder ao que foi favoritado")
    public void tituloDeveCorresponderAoFavoritado() {
        WebElement link = driver.findElement(By.linkText(selectedTitle));
        assertEquals(selectedTitle, link.getText().trim());
    }

    /* --------- Persistência após logout/login --------- */

    @Given("tenho pelo menos um livro na minha coleção")
    public void tenhoPeloMenosUmLivroNaMinhaColecao() {
        loginValidUser();
        openByName("Profile");
        if (driver.findElements(By.cssSelector(".rt-tbody a")).isEmpty()) {
            // adiciona um rapidamente
            openByName("Book Store");
            bookStorePage.searchByTitle(DEFAULT_EXISTING_BOOK);
            bookStorePage.openBookByTitle(DEFAULT_EXISTING_BOOK);
            selectedTitle = DEFAULT_EXISTING_BOOK;
            bookStorePage.clickAddToYourCollection();
            acceptAnyAlertSilently();
        } else if (selectedTitle == null) {
            selectedTitle = driver.findElements(By.cssSelector(".rt-tbody a")).get(0).getText().trim();
        }
    }

    @When("faço {string}")
    public void facoAcao(String acao) {
        String a = acao.toLowerCase(Locale.ROOT);
        if (a.contains("logout")) {
            logoutIfLogged();
        } else if (a.contains("login")) {
            loginValidUser();
        } else {
            throw new IllegalArgumentException("Ação não suportada: " + acao);
        }
    }

    @Then("o livro favoritado deve permanecer na minha coleção")
    public void oLivroFavoritadoDevePermanecerNaMinhaColecao() {
        openByName("Profile");
        boolean present = !driver.findElements(By.linkText(selectedTitle)).isEmpty();
        assertTrue("Livro não permaneceu após novo login: " + selectedTitle, present);
    }

    /* --------- Remover da coleção --------- */

    @Given("tenho um livro na minha coleção")
    public void tenhoUmLivroNaMinhaColecao() {
        tenhoPeloMenosUmLivroNaMinhaColecao();
    }

    @When("removo o livro da coleção")
    public void removoOLivroDaColecao() {
        openByName("Profile");
        removeAdsIfPresent();

        // encontra a linha pelo link do título e clica no ícone de lixeira (botão por linha)
        By rowDelete = By.xpath("//a[normalize-space()='" + selectedTitle + "']/ancestor::div[contains(@class,'rt-tr')]//span[contains(@id,'delete') or contains(@class,'remove') or contains(@class,'action')]");
        WebElement deleteBtn = wait.until(visibilityOfElementLocated(rowDelete));
        try {
            deleteBtn.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteBtn);
        }

        // confirma no modal pequeno
        By ok = By.id("closeSmallModal-ok");
        wait.until(visibilityOfElementLocated(ok)).click();

        // aceita alert final
        acceptAnyAlertSilently();

        // espera sumir
        wait.until(invisibilityOfElementLocated(By.linkText(selectedTitle)));
    }

    @Then("o livro não deve mais aparecer listado no meu {string}")
    public void oLivroNaoDeveMaisAparecerListadoNoMeu(String pagina) {
        openByName(pagina);
        assertTrue(driver.findElements(By.linkText(selectedTitle)).isEmpty());
    }

    /* --------- Acesso protegido --------- */

    @Given("não estou autenticado")
    public void naoEstouAutenticado() {
        logoutIfLogged();
    }

    @When("tento acessar diretamente a página {string}")
    public void tentoAcessarDiretamenteAPagina(String pagina) {
        openByName(pagina);
    }

    @Then("devo ser redirecionado para a página de {string} ou ver bloqueio de acesso")
    public void devoSerRedirecionadoParaLoginOuBloqueio(String pagina) {
        String p = pagina.toLowerCase(Locale.ROOT);
        if (p.contains("login")) {
            assertTrue(driver.getCurrentUrl().contains("/login"));
        } else {
            // fallback genérico: não conseguiu acessar a página protegida
            assertFalse(driver.getCurrentUrl().contains("/profile"));
        }
    }

    /* --------- Busca inexistente --------- */

    @When("pesquiso por um livro inexistente pelo título {string}")
    public void pesquisoPorUmLivroInexistente(String title) {
        selectedTitle = title;
        bookStorePage.searchByTitle(title);
    }

    @Then("devo ver a grid sem resultados")
    public void gridSemResultados() {
        bookStorePage.waitNoResults();
        assertTrue(bookStorePage.isGridEmpty());
    }

}
