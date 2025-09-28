package wishlist.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import wishlist.utils.TestDataManager;
import wishlist.utils.WebDriverFactory;

import java.time.Duration;

/**
 * Базовый класс для всех автотестов.
 * Содержит общую логику инициализации и завершения WebDriver.
 */
public abstract class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String baseUrl;

    protected static final Logger logger = LogManager.getLogger(BaseTest.class);

    /**
     * Инициализация WebDriver перед каждым тестом.
     */
    @BeforeEach
    public void setUp() {
        driver = WebDriverFactory.createDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        baseUrl = TestDataManager.getBaseUrl();
        logger.info("Драйвер инициализирован. Базовый URL: {}", baseUrl);
    }

    /**
     * Завершение работы WebDriver после каждого теста.
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            logger.info("Драйвер корректно закрыт");
        }
    }
}
