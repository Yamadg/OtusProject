package wishlist.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import java.net.URL;
import java.time.Duration;

/**
 * Утилита для создания экземпляра WebDriver.
 */
public class WebDriverFactory {
    public static WebDriver createDriver() {
        String browser = TestDataManager.getProperty("browser", "chrome");
        boolean isRemote = Boolean.parseBoolean(TestDataManager.getProperty("remote", "false"));
        String remoteUrl = TestDataManager.getProperty("remote.url", "http://localhost:4444/wd/hub");

        WebDriver driver;

        try {
            if (isRemote) {
                driver = createRemoteDriver(browser, remoteUrl);
            } else {
                driver = createLocalDriver(browser);
            }

            // Общие настройки для всех драйверов
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
            driver.manage().window().maximize();

            return driver;

        } catch (Exception e) {
            throw new RuntimeException("Не удалось создать WebDriver: " + e.getMessage(), e);
        }
    }

    private static WebDriver createLocalDriver(String browser) {
        switch (browser.toLowerCase()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--disable-notifications");
                return new ChromeDriver(chromeOptions);

            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                return new FirefoxDriver(firefoxOptions);

            default:
                throw new IllegalArgumentException("Неподдерживаемый браузер: " + browser);
        }
    }

    private static WebDriver createRemoteDriver(String browser, String remoteUrl) throws Exception {
        switch (browser.toLowerCase()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                return new RemoteWebDriver(new URL(remoteUrl), chromeOptions);

            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                return new RemoteWebDriver(new URL(remoteUrl), firefoxOptions);

            default:
                throw new IllegalArgumentException("Неподдерживаемый браузер для удаленного запуска: " + browser);
        }
    }
}