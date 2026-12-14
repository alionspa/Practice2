package apolyakov;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Locale;
import java.util.Properties;

//java -DDATA_TYPE=double -jar target/multiplication-table-1.0-SNAPSHOT.jar

/**
 * Точка входу в застосунок для запуску генерації таблиці множення.
 */
public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    private static final String DEFAULT_CONFIG_FILE = "config.properties";

    public static void main(String[] args) {
        String dataType = resolveDataType();
        LOGGER.debug("Запуск генерації таблиці множення для типу: {}", dataType);

        Practice2 tableGenerator = new Practice2();
        // Завантажуємо параметри діапазону з файлу config.properties у ресурсах
        Properties props = tableGenerator.loadProperties(DEFAULT_CONFIG_FILE);

        // Генеруємо таблицю (з нормалізацією регістру типу даних та значеннями за замовчуванням)
        String table = tableGenerator.generateTable(
                dataType,
                props.getProperty("min", "1"),
                props.getProperty("max", "5"),
                props.getProperty("increment", "1")
        );

        LOGGER.info(table);

    }

    /**
     * Визначає тип даних зі змінної оточення {@code DATA_TYPE} або системної властивості JVM.
     */
    private static String resolveDataType() {
        // Отримуємо тип даних зі змінної оточення ОС
        String dataType = System.getenv("DATA_TYPE");

        // Якщо змінна оточення не задана або порожня, беремо системну властивість JVM (-DDATA_TYPE=...)
        // або використовуємо "int" як значення за замовчуванням
        if (dataType == null || dataType.isBlank()) {
            dataType = System.getProperty("DATA_TYPE", "int");
        }
        return dataType.trim().toLowerCase(Locale.ROOT);
    }
}
