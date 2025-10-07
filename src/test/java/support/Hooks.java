package support;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class Hooks {

    @Before
    public void beforeScenario() {
        // Garante um driver válido (recria se a sessão anterior foi encerrada)
        WebDriver d = DriverFactory.getDriver();
        try {
            d.manage().deleteAllCookies();
            ((JavascriptExecutor) d)
                .executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        } catch (Exception ignored) { }
    }

    @After
    public void afterScenario() {
        try {
            WebDriver d = DriverFactory.getDriver();
            try {
                d.manage().deleteAllCookies();
                ((JavascriptExecutor) d)
                    .executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
            } catch (Exception ignored) { }
        } finally {
            // Fecha e zera a referência; no próximo cenário o getDriver() cria outro
            DriverFactory.quit();
        }
    }
}
