package apolyakov;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Properties;

/**
 * Точка входу в застосунок для запуску генерації таблиці множення.
 */
public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    private static final String CONFIG_FILE_KEY = "CONFIG_FILE";
    private static final String DEFAULT_CONFIG_FILE = "config.properties";
    private static final String DATA_TYPE_KEY = "DATA_TYPE";
    private static final String DEFAULT_DATA_TYPE = "int";

    /**
     * Головний метод застосунку (Java 25 compact source / instance-less main).
     * Зчитує налаштування, завантажує конфігураційний файл та виводить таблицю множення в лог.
     */
    public static void main() {
        // Отримання типу даних та шляху до конфігу з параметрів запуску або змінних оточення
        String dataType = resolveSetting(DATA_TYPE_KEY, DEFAULT_DATA_TYPE).toLowerCase(Locale.ROOT);
        String configFile = resolveSetting(CONFIG_FILE_KEY, DEFAULT_CONFIG_FILE);

        LOGGER.debug("Запуск генерації таблиці множення (тип: '{}', конфіг: '{}')", dataType, configFile);

        Practice2 tableGenerator = new Practice2();

        try {
            // Завантаження властивостей із зовнішнього файлу або ресурсів (classpath)
            Properties props = tableGenerator.loadProperties(configFile);

            // Генерація таблиці множення із підстановкою значень за замовчуванням для відсутніх ключів
            String table = tableGenerator.generateTable(
                    dataType,
                    props.getProperty("min", "1"),
                    props.getProperty("max", "5"),
                    props.getProperty("increment", "1")
            );

            // Виведення згенерованої таблиці з нового рядка для читабельності в логах
            LOGGER.info("{}{}", System.lineSeparator(), table);

        } catch (IllegalArgumentException | UncheckedIOException e) {
            // Логування помилки валідації або читання файлу та завершення процесу з кодом помилки 1
            LOGGER.error("Помилка під час генерації таблиці (тип: '{}'): {}", dataType, e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Визначає значення параметра із системної властивості JVM (-DKEY=...)
     * або змінної оточення ОС, повертаючи значення за замовчуванням, якщо нічого не задано.
     *
     * @param key          назва ключа налаштування
     * @param defaultValue значення за замовчуванням, якщо ключ не знайдено або він порожній
     * @return очищене від зайвих пробілів значення параметра
     */
    private static String resolveSetting(String key, String defaultValue) {
        // 1. Найвищий пріоритет: системна властивість JVM (-DKEY=value)
        String value = System.getProperty(key);

        // 2. Fallback: змінна оточення операційної системи
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }

        // 3. Якщо нічого не задано — використовуємо значення за замовчуванням
        if (value == null || value.isBlank()) {
            value = defaultValue;
        }

        return value.trim();
    }
}
