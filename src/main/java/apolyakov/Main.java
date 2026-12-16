package apolyakov;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.Properties;

/**
 * Точка входу в застосунок для запуску генерації таблиці множення.
 */
public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    private static final String DEFAULT_CONFIG_FILE = "config.properties";
    private static final String DATA_TYPE_KEY = "DATA_TYPE";
    private static final String DEFAULT_DATA_TYPE = "int";

    static void main() {
        String dataType = resolveDataType();
        LOGGER.debug("Запуск генерації таблиці множення для типу: {}", dataType);

        Practice2 tableGenerator = new Practice2();

        try {
            // Завантажуємо параметри діапазону з файлу config.properties у ресурсах
            Properties props = tableGenerator.loadProperties(DEFAULT_CONFIG_FILE);

            // Генеруємо таблицю (зі значеннями за замовчуванням, якщо ключі відсутні у файлі)
            String table = tableGenerator.generateTable(
                    dataType,
                    props.getProperty("min", "1"),
                    props.getProperty("max", "5"),
                    props.getProperty("increment", "1")
            );

            // Виводимо таблицю з нового рядка, щоб форматування не з'їжджало через префікс логера
            LOGGER.info(table);

        } catch (IllegalArgumentException e) {
            // Перехоплюємо помилки конфігурації та формату чисел (NumberFormatException)
            LOGGER.error("Помилка під час генерації таблиці (тип: '{}'): {}", dataType, e.getMessage());
        }
    }

    /**
     * Визначає тип даних із системної властивості JVM (-DDATA_TYPE=...)
     * або змінної оточення ОС {@code DATA_TYPE}.
     */
    private static String resolveDataType() {
        // 1. Спочатку перевіряємо системну властивість JVM (-DDATA_TYPE=...), оскільки вона має вищий пріоритет
        String dataType = System.getProperty(DATA_TYPE_KEY);

        // 2. Якщо властивість JVM не задана або порожня, беремо змінну оточення ОС
        if (dataType == null || dataType.isBlank()) {
            dataType = System.getenv(DATA_TYPE_KEY);
        }

        // 3. Якщо нічого не задано, використовуємо "int" за замовчуванням
        if (dataType == null || dataType.isBlank()) {
            dataType = DEFAULT_DATA_TYPE;
        }

        return dataType.trim().toLowerCase(Locale.ROOT);
    }
}
