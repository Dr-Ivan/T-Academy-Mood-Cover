package academy.moodcover.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: конфигурация. */
@DisplayName("MR2. Конфигурация")
class ConfigTest {

    @ParameterizedTest
    @ValueSource(strings = {"--width", "--height", "--iterations", "--threads"})
    @Disabled("MR2: реализуй тест и удали эту строку")
    @DisplayName("Значение <= 0 для \"{0}\" отклоняется")
    void nonPositiveNumbersAreRejected(String option) {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR2: реализуй тест и удали эту строку")
    @DisplayName("Пустой список трансформаций отклоняется")
    void emptyFunctionListIsRejected() {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR2: реализуй тест и удали эту строку")
    @DisplayName("Неизвестная трансформация отклоняется с понятным сообщением")
    void unknownFunctionIsRejected() {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR2: реализуй тест и удали эту строку")
    @DisplayName("Файл вывода без расширения .png отклоняется")
    void outputWithoutPngExtensionIsRejected() {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR2: реализуй тест и удали эту строку")
    @DisplayName("Параметры читаются из JSON-конфига")
    void parametersAreReadFromJson() {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR2: реализуй тест и удали эту строку")
    @DisplayName("Невалидный JSON отклоняется")
    void invalidJsonIsRejected() {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR2: реализуй тест и удали эту строку")
    @DisplayName("Пропущенные в конфиге поля заполняются значениями по умолчанию")
    void defaultsFillTheGaps() {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR2: реализуй тест и удали эту строку")
    @DisplayName("CLI важнее конфига: JSON threads=2 плюс --threads 4 дают 4")
    void cliOverridesJson() {
        fail("Тест не реализован");
    }
}
