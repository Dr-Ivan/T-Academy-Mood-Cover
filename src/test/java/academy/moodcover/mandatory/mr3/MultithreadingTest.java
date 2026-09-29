package academy.moodcover.mandatory.mr3;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: многопоточность и benchmark. */
@DisplayName("MR3. Многопоточность и benchmark")
class MultithreadingTest {

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    @Disabled("MR3: реализуй тест и удали эту строку")
    @DisplayName("Рендер на {0} потоках завершается успешно и даёт непустое изображение")
    void multithreadedRenderProducesNonEmptyImage(int threads) {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR3: реализуй тест и удали эту строку")
    @DisplayName("Многопоточный рендер не приводит к исключениям конкурентного доступа")
    void noConcurrencyExceptions() {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR3: реализуй тест и удали эту строку")
    @DisplayName("Одинаковые конфиг, seed и число потоков дают одинаковый результат")
    void resultIsReproducibleForFixedThreadCount() {
        fail("Тест не реализован");
    }

    @Test
    @Disabled("MR3: реализуй тест и удали эту строку")
    @DisplayName("Benchmark-отчёт содержит строки для 1, 2, 4 и 8 потоков со временем и speedup")
    void benchmarkReportHasAllThreadCounts() {
        fail("Тест не реализован");
    }
}
