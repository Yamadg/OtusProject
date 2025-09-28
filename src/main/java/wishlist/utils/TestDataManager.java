package wishlist.utils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Утилита для работы с тестовыми данными и пользователями
 */
public class TestDataManager {
    private static final String TEST_DATA_FILE = "testdata.properties";
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties properties = new Properties();

    static {
        loadProperties();
    }

    /**
     * Загружает свойства из файлов
     */
    private static void loadProperties() {
        try {
            // Пытаемся загрузить из config.properties
            properties.load(new FileInputStream(CONFIG_FILE));
        } catch (IOException e) {
            // Файл не существует, пробуем testdata.properties
            try {
                properties.load(new FileInputStream(TEST_DATA_FILE));
            } catch (IOException e2) {
                // Оба файла не существуют, это нормально - будем использовать системные свойства
                System.out.println("Файлы конфигурации не найдены, используются системные свойства");
            }
        }
    }

    /**
     * Получает тестового пользователя из системных свойств или файла
     */
    public static TestUser getTestUser() {
        String username = getProperty("test.username");
        String password = getProperty("test.password", "Password123!");
        String email = getProperty("test.email");

        // Если пользователь не указан, генерируем нового
        if (username == null || username.isEmpty()) {
            username = "testUser" + System.currentTimeMillis();
            email = username + "@example.com";

            // Сохраняем для последующих запусков
            properties.setProperty("test.username", username);
            properties.setProperty("test.email", email);
            saveProperties();
        }

        // Если email не указан, генерируем на основе username
        if (email == null || email.isEmpty()) {
            email = username + "@example.com";
        }

        return new TestUser(username, password, email);
    }

    /**
     * Получает базовый URL из конфигурации
     */
    public static String getBaseUrl() {
        return getProperty("base.url", "https://wishlist.otus.kartushin.su");
    }

    /**
     * Получает свойство с приоритетом: системные свойства > файл конфигурации > значение по умолчанию
     */
    public static String getProperty(String key) {
        return getProperty(key, null);
    }

    public static String getProperty(String key, String defaultValue) {
        // Сначала проверяем системные свойства
        String systemProperty = System.getProperty(key);
        if (systemProperty != null && !systemProperty.isEmpty()) {
            return systemProperty;
        }

        // Затем проверяем свойства из файла
        String fileProperty = properties.getProperty(key);
        if (fileProperty != null && !fileProperty.isEmpty()) {
            return fileProperty;
        }

        // Возвращаем значение по умолчанию
        return defaultValue;
    }

    /**
     * Сохраняет свойства в файл
     */
    private static void saveProperties() {
        try (FileOutputStream output = new FileOutputStream(TEST_DATA_FILE)) {
            properties.store(output, "Test Data");
        } catch (IOException e) {
            System.err.println("Не удалось сохранить тестовые данные: " + e.getMessage());
        }
    }


    /**
     * Класс для хранения данных пользователя
     */
    public static class TestUser {
        public final String username;
        public final String password;
        public final String email;

        public TestUser(String username, String password, String email) {
            this.username = username;
            this.password = password;
            this.email = email;
        }

        @Override
        public String toString() {
            return "TestUser{username='" + username + "', email='" + email + "'}";
        }
    }

    /**
     * Класс для хранения данных подарка
     */
    public static class TestGift {
        public final String name;
        public final String description;
        public final String storeLink;
        public final String price;
        public final String imageLink;

        public TestGift(String name, String description, String storeLink, String price, String imageLink) {
            this.name = name;
            this.description = description;
            this.storeLink = storeLink;
            this.price = price;
            this.imageLink = imageLink;
        }

        @Override
        public String toString() {
            return String.format("TestGift{name='%s', description='%s'}", name, description);
        }
    }
}