package apolyakov;



//Основные задачи, которые он решает:
//
//        1. Чтение конфигурации извне (без правки кода):
//        • Тип данных считывается из переменной окружения ОС (DATA_TYPE) или системного свойства JVM (-DDATA_TYPE=...).
//        • Границы диапазона (min, max) и шаг (increment) загружаются из файла config.properties.
//        2. Валидация и защита от ошибок:
//        • Проверяет, что переданные числа укладываются в границы выбранного типа (например, не превышают 127 для byte), что шаг больше нуля, а минимум не больше максимума.
//        3. Точные вычисления (BigDecimal):
//        • Использует BigDecimal при прибавлении шага и умножении, чтобы избежать накопления погрешностей округления, характерных для float и double в циклах.
//        4. Форматирование вывода:
//        • Выводит целые числа без дробной части, а числа с плавающей точкой (float/double) округляет до 2 знаков после точки и выстраивает их в виде таблицы с табуляцией.




import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Properties;

/**
 * Клас для генерації таблиці множення для різних числових типів даних
 * на основі налаштувань із конфігураційного файлу та змінних оточення.
 */
public class Practice2 {
    // Логер для запису службових повідомлень та помилок класу
    private static final Logger LOGGER = LoggerFactory.getLogger(Practice2.class);

    /**
     * Завантажує файл налаштувань (.properties) із теки ресурсів (classpath).
     *
     * @param fileName ім'я файлу конфігурації
     * @return об'єкт {@link Properties} із завантаженими парами ключ-значення
     * @throws IllegalArgumentException якщо ім'я файлу порожнє/null або файл не знайдено в ресурсах
     * @throws RuntimeException         якщо сталася помилка вводу-виводу під час читання
     */
    public  Properties loadProperties(String fileName) {
        // Захист від null або порожнього імені файлу
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Ім'я файлу конфігурації не може бути null або порожнім");
        }

        Properties props = new Properties();
        // Використовуємо try-with-resources для автоматичного закриття потоку InputStream
        try (InputStream input = Practice2.class.getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                // Логування критичної помилки
                LOGGER.error("Файл конфігурації не знайдено: {}", fileName);
                throw new IllegalArgumentException("Файл не знайдено: " + fileName);
            }
            props.load(input);
            LOGGER.debug("Конфігурацію успішно завантажено з {}", fileName);
        } catch (IOException e) {
            LOGGER.error("Помилка читання файлу властивостей: {}", fileName, e);
            throw new UncheckedIOException("Помилка читання властивостей", e);
        }
        return props;
    }

    /**
     * Генерує текстову таблицю множення в заданому діапазоні з певним кроком.
     * Для точних обчислень без втрати точності (особливо для float/double) використовується {@link BigDecimal}.
     *
     * @param type   назва числового типу даних ("byte", "short", "int", "long", "float", "double")
     * @param minStr початкове значення діапазону у вигляді рядка
     * @param maxStr кінцеве значення діапазону у вигляді рядка
     * @param incStr крок (інкремент) у вигляді рядка
     * @return відформатована таблиця множення у вигляді рядка
     * @throws IllegalArgumentException якщо дані некоректні, крок <= 0 або min > max
     */
    public String generateTable(String type, String minStr, String maxStr, String incStr) {
        if (type == null || minStr == null || maxStr == null || incStr == null) {
            throw new IllegalArgumentException("Параметри (type, min, max, increment) не можуть бути null");
        }

        String normalizedType = type.trim().toLowerCase(Locale.ROOT);

        // Парсимо та валідуємо вхідні рядки відповідно до вказаного типу даних
        BigDecimal min = parseAndValidate(normalizedType, minStr);
        BigDecimal max = parseAndValidate(normalizedType, maxStr);
        BigDecimal inc = parseAndValidate(normalizedType, incStr);

        // Перевіряємо логічну коректність меж та кроку, щоб уникнути нескінченного циклу
        if (inc.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Інкремент має бути більшим за 0");
        }
        if (min.compareTo(max) > 0) {
            throw new IllegalArgumentException("Мінімум не може перевищувати максимум");
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Таблиця множення (тип: %s)%n", normalizedType));

        // Вкладені цикли для обчислення добутків усіх комбінацій чисел від min до max з кроком inc
        for (BigDecimal i = min; i.compareTo(max) <= 0; i = i.add(inc)) {
            boolean first = true;
            for (BigDecimal j = min; j.compareTo(max) <= 0; j = j.add(inc)) {
                if (!first) sb.append("\t");
                sb.append(formatNumber(normalizedType, i.multiply(j)));
                first = false;
            }
            // Перехід на новий рядок після завершення кожного рядка таблиці
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }

    /**
     * Перевіряє, чи відповідає рядок межам і формату вказаного примітивного типу,
     * та конвертує його у {@link BigDecimal}.
     *
     * @param type  тип даних
     * @param value рядкове представлення числа
     * @return число у форматі {@link BigDecimal}
     * @throws NumberFormatException    якщо рядок не є числом або виходить за межі типу (наприклад, > 127 для byte)
     * @throws IllegalArgumentException якщо передано непідтримуваний тип даних
     */
    private BigDecimal parseAndValidate(String type, String value) {
        //  Обрізаємо випадкові пробіли на початку та в кінці рядка перед парсингом
        String trimmedValue = value.trim();

        return switch (type) {
            case "byte" -> BigDecimal.valueOf(Byte.parseByte(trimmedValue));
            case "short" -> BigDecimal.valueOf(Short.parseShort(trimmedValue));
            case "int" -> BigDecimal.valueOf(Integer.parseInt(trimmedValue));
            case "long" -> BigDecimal.valueOf(Long.parseLong(trimmedValue));
            case "float" -> BigDecimal.valueOf(Float.parseFloat(trimmedValue));
            case "double" -> BigDecimal.valueOf(Double.parseDouble(trimmedValue));
            default -> throw new IllegalArgumentException("Непідтримуваний тип даних: " + type);
        };
    }

    /**
     * Форматує результат множення для виводу: цілі числа виводить без дробової частини,
     * а числа з плаваючою крапкою округлює до 2 знаків після крапки.
     *
     * @param type тип даних
     * @param val  обчислене значення добутку
     * @return відформатований рядок
     */
    private String formatNumber(String type, BigDecimal val) {
        return switch (type) {
            case "byte", "short", "int", "long" -> String.valueOf(val.longValue());
            // Правка 4: Фіксуємо Locale.US, щоб роздільником завжди була крапка (0.25), незалежно від ОС
            case "float", "double" -> String.format(Locale.US, "%.2f", val.doubleValue());
            default -> val.toString();
        };
    }
}
