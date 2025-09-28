package wishlist.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import wishlist.pages.*;
import wishlist.utils.TestDataManager;


public class WishlistTest extends BaseTest {

    private static TestDataManager.TestUser testUser;

    /**
     * Инициализация тестовых данных для всех тестов класса.
     */
    @BeforeAll
    public static void setupClass() {
        testUser = TestDataManager.getTestUser();
        logger.info("Используется тестовый пользователь: {}", testUser.username);
    }

    /**
     * Авторизация пользователя перед каждым тестом.
     */
    @BeforeEach
    public void loginUser() {
        super.setUp();

        driver.get(baseUrl + "/login");
        LoginPage loginPage = new LoginPage(driver);

        // Попытка регистрации (на случай если пользователь ещё не создан)
        try {
            driver.get(baseUrl + "/register");
            RegistrationPage registrationPage = new RegistrationPage(driver);
            registrationPage.registerUser(testUser.username, testUser.email, testUser.password);
        } catch (Exception e) {
            logger.warn("Регистрация не удалась (возможно, пользователь уже существует): {}", e.getMessage());
        }

        driver.get(baseUrl + "/login");
        loginPage.login(testUser.username, testUser.password);

        wait.until(ExpectedConditions.urlToBe(baseUrl + "/wishlists"));
        logger.info("Авторизация пользователя {} прошла успешно", testUser.username);
    }

    /**
     * Проверка создания нового списка желаний.
     */
    @Test
    public void testCreateNewWishlist() {
        WishlistsPage wishlistsPage = new WishlistsPage(driver);

        String wishlistName = "Мой список " + System.currentTimeMillis();
        String wishlistDescription = "Описание тестового списка";

        int initialCount = wishlistsPage.getWishlistsCount();
        logger.info("Начальное количество списков: {}", initialCount);

        wishlistsPage.clickCreateNewList();
        new CreateWishlistModal(driver).createWishlist(wishlistName, wishlistDescription);

        wait.until(ExpectedConditions.urlToBe(baseUrl + "/wishlists"));
        boolean isListAppeared = wishlistsPage.waitForWishlistToAppear(wishlistName, 10);

        Assertions.assertTrue(isListAppeared, "Список не появился после создания");

        int finalCount = wishlistsPage.getWishlistsCount();
        Assertions.assertEquals(initialCount + 1, finalCount, "Количество списков не увеличилось");

        logger.info("Тест создания списка успешно завершен");
    }

    /**
     * Проверка добавления подарка в список.
     */

    @Test
    public void testOpenWishlistAndAddGift() {
        WishlistsPage wishlistsPage = new WishlistsPage(driver);

        // Создаем новый список
        String wishlistName = "Список для подарков";
        wishlistsPage.clickCreateNewList();
        CreateWishlistModal createModal = new CreateWishlistModal(driver);
        createModal.createWishlist(wishlistName, "Описание списка");

        Assertions.assertTrue(
                wishlistsPage.waitForWishlistToAppear(wishlistName, 15),
                "Список не появился на странице"
        );
        logger.info("Список '{}' успешно создан", wishlistName);

        // Открываем список
        wishlistsPage.openWishlist(wishlistName);
        wait.until(ExpectedConditions.urlContains("/wishlists/"));
        WishlistDetailsPage detailsPage = new WishlistDetailsPage(driver);

        int initialGifts = detailsPage.getGiftsCount();
        logger.info("Начальное количество подарков: {}", initialGifts);

        // Добавляем подарок с фиксированным именем
        detailsPage.clickAddGift();
        CreateGiftModal giftModal = new CreateGiftModal(driver);
        String giftName = "Тестовый подарок"; // фиксированное имя
        giftModal.createGift(
                giftName,
                "Описание подарка",
                "https://knigli.ru/",
                "500",
                "https://static.fotogora.ru/fotogora/wysiwyg/img/blog/big/2022/5/25/21013.jpg"
        );

        // Проверяем ошибки сразу
        if (detailsPage.isErrorVisible()) {
            String errorText = detailsPage.getErrorText();
            logger.error("Ошибка при добавлении подарка: {}", errorText);
            Assertions.fail("Ошибка при добавлении подарка: " + errorText);
        }

        // Ждём появления нового подарка
        boolean isGiftVisible = detailsPage.waitForNewGift(initialGifts, 5);
        Assertions.assertTrue(isGiftVisible, "Подарок не появился на странице");

        int finalGifts = detailsPage.getGiftsCount();
        Assertions.assertEquals(initialGifts + 1, finalGifts, "Количество подарков не увеличилось");

        logger.info("Подарок '{}' успешно добавлен", giftName);
    }
}
