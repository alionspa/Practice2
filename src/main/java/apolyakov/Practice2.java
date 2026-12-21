package apolyakov;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Properties;
import java.util.StringJoiner;

/**
 * Клас для генерації таблиці множення для різних числових типів даних
 * на основі налаштувань із конфігураційного файлу та змінних оточення.
 */
public class Practice2 {
    private static final Logger LOGGER = LoggerFactory.getLogger(Practice2.class);

    /**
     * Завантажує файл налаштувань (.properties) із теки ресурсів (classpath).
     *
     * @param fileName ім'я файлу конфігурації
     * @return об'єкт {@link Properties} із завантаженими парами ключ-значення
     * @throws IllegalArgumentException якщо ім'я файлу порожнє/null або файл не знайдено в ресурсах
     * @throws UncheckedIOException     якщо сталася помилка вводу-виводу під час читання
     */
    public Properties loadProperties(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Ім'я файлу конфігурації не може бути null або порожнім");
        }

        String trimmedName = fileName.trim();
        String normalizedFileName = trimmedName.startsWith("/")
                ? trimmedName.substring(1)
                : trimmedName;

        Properties props = new Properties();
        try (InputStream input = Practice2.class.getClassLoader().getResourceAsStream(normalizedFileName)) {
            if (input == null) {
                LOGGER.error("Файл конфігурації не знайдено: {}", normalizedFileName);
                throw new IllegalArgumentException("Файл не знайдено: " + normalizedFileName);
            }
            props.load(input);
            LOGGER.debug("Конфігурацію успішно завантажено з {}", normalizedFileName);
        } catch (IOException e) {
            LOGGER.error("Помилка читання файлу властивостей: {}", normalizedFileName, e);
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
     * @throws IllegalArgumentException якщо дані некоректні, крок <= 0, min > max або сталося переповнення типу
     */
    public String generateTable(String type, String minStr, String maxStr, String incStr) {
        if (type == null || minStr == null || maxStr == null || incStr == null) {
            throw new IllegalArgumentException("Параметри (type, min, max, increment) не можуть бути null");
        }

        String normalizedType = type.trim().toLowerCase(Locale.ROOT);

        BigDecimal min = parseAndValidate(normalizedType, minStr);
        BigDecimal max = parseAndValidate(normalizedType, maxStr);
        BigDecimal inc = parseAndValidate(normalizedType, incStr);

        if (inc.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Інкремент має бути більшим за 0");
        }
        if (min.compareTo(max) > 0) {
            throw new IllegalArgumentException("Мінімум не може перевищувати максимум");
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Таблиця множення (тип: %s)%n", normalizedType));

        for (BigDecimal i = min; i.compareTo(max) <= 0; i = i.add(inc)) {
            StringJoiner rowJoiner = new StringJoiner("\t");
            for (BigDecimal j = min; j.compareTo(max) <= 0; j = j.add(inc)) {
                rowJoiner.add(formatNumber(normalizedType, i.multiply(j)));
            }
            sb.append(rowJoiner).append(System.lineSeparator());
        }
        return sb.toString();
    }

    private BigDecimal parseAndValidate(String type, String value) {
        String trimmedValue = value.trim();

        return switch (type) {
            case "byte" -> BigDecimal.valueOf(Byte.parseByte(trimmedValue));
            case "short" -> BigDecimal.valueOf(Short.parseShort(trimmedValue));
            case "int" -> BigDecimal.valueOf(Integer.parseInt(trimmedValue));
            case "long" -> BigDecimal.valueOf(Long.parseLong(trimmedValue));
            case "float" -> {
                float parsedFloat = Float.parseFloat(trimmedValue);
                if (!Float.isFinite(parsedFloat)) {
                    throw new NumberFormatException("Значення float має бути скінченним числом: " + trimmedValue);
                }
                yield BigDecimal.valueOf(parsedFloat);
            }
            case "double" -> {
                double parsedDouble = Double.parseDouble(trimmedValue);
                if (!Double.isFinite(parsedDouble)) {
                    throw new NumberFormatException("Значення double має бути скінченним числом: " + trimmedValue);
                }
                yield BigDecimal.valueOf(parsedDouble);
            }
            default -> throw new IllegalArgumentException("Непідтримуваний тип даних: " + type);
        };
    }

    private String formatNumber(String type, BigDecimal val) {
        try {
            return switch (type) {
                case "byte" -> String.valueOf(val.byteValueExact());
                case "short" -> String.valueOf(val.shortValueExact());
                case "int" -> String.valueOf(val.intValueExact());
                case "long" -> String.valueOf(val.longValueExact());
                case "float" -> {
                    float f = val.floatValue();
                    if (!Float.isFinite(f)) {
                        throw new ArithmeticException("Float overflow");
                    }
                    yield String.format(Locale.US, "%.2f", f);
                }
                case "double" -> {
                    double d = val.doubleValue();
                    if (!Double.isFinite(d)) {
                        throw new ArithmeticException("Double overflow");
                    }
                    yield String.format(Locale.US, "%.2f", d);
                }
                default -> throw new IllegalArgumentException("Непідтримуваний тип даних: " + type);
            };
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    String.format("Переповнення типу %s при множенні: %s", type, val), e
            );
        }
    }
}
