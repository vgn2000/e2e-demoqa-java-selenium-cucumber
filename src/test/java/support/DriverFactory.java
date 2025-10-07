package support;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.time.Duration;

public class DriverFactory {

    private static WebDriver driver;

    public static synchronized WebDriver getDriver() {
        if (driver == null || !isAlive(driver)) {
            start();
        }
        return driver;
    }

    private static boolean isAlive(WebDriver d) {
        try {
            return (d instanceof RemoteWebDriver)
                    && ((RemoteWebDriver) d).getSessionId() != null;
        } catch (Exception e) {
            return false;
        }
    }

    private static void start() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        // Adicione args se precisar: options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().window().maximize();
    }

    public static synchronized void quit() {
        try { if (driver != null) driver.quit(); } catch (Exception ignored) {}
        driver = null; // *** importante: evita reutilizar sessão fechada
    }
}

