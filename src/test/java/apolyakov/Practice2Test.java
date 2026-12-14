package apolyakov;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Locale;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class Practice2Test {

    private Practice2 calculator;

    @BeforeEach
    void setUp() {
        calculator = new Practice2();
    }

    // Тестуємо всі підтримувані типи даних, а також стійкість до пробілів і регістру
    @ParameterizedTest(name = "{0}: [{2}..{3}] з кроком {4}")
    @DisplayName("Успішна генерація таблиці множення для всіх підтримуваних типів")
    @CsvSource(delimiter = '|', value = {
            // Формат: Назва кейсу | тип | min | max | крок | очікувані фрагменти (через ';')
            "Цілі byte            | byte   | 2   | 3   | 1   | 4\t6 ; 6\t9",
            "Цілі short           | short  | 10  | 11  | 1   | 100\t110 ; 110\t121",
            "Цілі int             | int    | 1   | 3   | 1   | 1\t2\t3 ; 2\t4\t6 ; 3\t6\t9",
            "Цілі long            | long   | 100 | 101 | 1   | 10000\t10100 ; 10100\t10201",
            "Дробові float        | float  | 0.5 | 1.0 | 0.5 | 0.25 ; 1.00",
            "Дробові double       | double | 0.5 | 1.5 | 0.5 | 0.25 ; 2.25",
            "Від'ємні int         | int    | -2  | -1  | 1   | 4\t2 ; 2\t1",
            "Верхній регістр і пробіли | ' INT ' | ' 1 ' | ' 2 ' | ' 1 ' | 1\t2 ; 2\t4"
    })
    void testValidTableGeneration(
            String caseName, String type, String min, String max, String inc, String expectedParts) {

        String result = calculator.generateTable(type, min, max, inc);
        String expectedHeaderType = type.trim().toLowerCase(Locale.ROOT);

        // Перевіряємо наявність заголовка з нормалізованим типом даних
        assertTrue(
                result.contains("Таблиця множення (тип: " + expectedHeaderType + ")"),
                () -> String.format("[%s] Відсутній або неправильний заголовок таблиці:%n%s", caseName, result)
        );


        // Перевіряємо кожен очікуваний рядок/значення (завдяки Locale.US для дробових завжди крапка)
        for (String part : expectedParts.split(";")) {
            String trimmed = part.trim();
            assertTrue(
                    result.contains(trimmed),
                    () -> String.format("[%s] Очікувалося '%s', але отримано:%n%s", caseName, trimmed, result)
            );
        }
    }

    // Тестуємо валідацію вхідних параметрів (NumberFormatException також є підкласом IllegalArgumentException)
    @ParameterizedTest(name = "{0} -> ({1}, {2}, {3}, {4})")
    @DisplayName("Викидання IllegalArgumentException при некоректних або null вхідних даних")
    @CsvSource(nullValues = "NULL", value = {
            "Початкове > кінцевого,   int,    5,    1,    1",
            "Порожній тип даних,      '',     1,    5,    1",
            "Тип із одних пробілів,   '   ',  1,    5,    1",
            "Порожній min,            int,    '',   5,    1",
            "Min із одних пробілів,   int,    '  ', 5,    1",
            "Нечисловий ввід,         int,    abc,  5,    1",
            "Неприпустимий тип,       string, 1,    5,    1",
            "Нульовий крок,           int,    1,    5,    0",
            "Від'ємний крок,          int,    1,    5,   -1",
            "Переповнення byte (>127),byte,   1,    200,  1",
            "Дробове число для int,   int,    1.5,  5,    1",
            "Null замість типу,       NULL,   1,    5,    1",
            "Null замість min,        int,    NULL, 5,    1",
            "Null замість max,        int,    1,    NULL, 1",
            "Null замість кроку,      int,    1,    5,    NULL"
    })
    void testInvalidInputsThrowException(
            String reason, String type, String min, String max, String inc) {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.generateTable(type, min, max, inc),
                () -> String.format("Має викидатися IllegalArgumentException для кейсу: %s", reason)
        );
    }

    @ParameterizedTest(name = "Некоректне ім'я файлу: \"{0}\"")
    @DisplayName("Викидання IllegalArgumentException при null або порожньому імені файлу")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void testLoadPropertiesNullOrBlankFileName(String invalidFileName) {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.loadProperties(invalidFileName),
                "Має викидатися IllegalArgumentException для null або порожнього імені файлу"
        );
    }

    @Test
    @DisplayName("Викидання винятку, якщо файл конфігурації не знайдено")
    void testLoadPropertiesFileNotFound() {
        String nonExistentFile = "non_existent_config.properties";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.loadProperties(nonExistentFile),
                "Має викидатися IllegalArgumentException при відсутності файлу"
        );

        assertTrue(
                exception.getMessage().contains(nonExistentFile),
                "Повідомлення винятку має містити ім'я відсутнього файлу"
        );
    }

    @Test
    @DisplayName("Успішне завантаження існуючого config.properties")
    void testLoadExistingProperties() {
        assertDoesNotThrow(() -> {
            Properties props = calculator.loadProperties("config.properties");
            assertNotNull(props, "Об'єкт Properties не повинен бути null");
        }, "Файл config.properties має успішно завантажуватися з ресурсів");
    }
}
