package academy.moodcover.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

@DisplayName("Запуск benchmark из CLI")
class BenchmarkCommandTest {

    @Test
    @DisplayName("HTML содержит базовый замер, выбранные потоки и путь к PNG")
    void writesHtmlReportForCustomThreadList(@TempDir Path tempDir) throws IOException {
        var config = Files.writeString(tempDir.resolve("benchmark.json"), """
                {"width":48,"height":32,"iterations":1001,"seed":-42}
                """);
        var report = tempDir.resolve("warm & cold.html");
        var errors = new StringWriter();
        var commandLine = new CommandLine(new RenderCommand());
        commandLine.setOut(new PrintWriter(new StringWriter()));
        commandLine.setErr(new PrintWriter(errors));

        int exitCode = commandLine.execute(
                "benchmark", "--config", config.toString(), "--threads", "2", "--output", report.toString());

        assertThat(exitCode).as("%s", errors).isZero();
        assertThat(Files.readString(report))
                .startsWith("<!doctype html>")
                .contains(
                        "<th>Speedup</th>",
                        "<tr><td>1</td>",
                        "<tr><td>2</td>",
                        "<h2>Файл изображения</h2>\n  <p><code>",
                        "warm &amp; cold.png</code></p>\n  <h2>Конфиг</h2>",
                        "\"seed\" : -42",
                        "\"output\" :");
        assertThat(tempDir.resolve("warm & cold.png")).isRegularFile();
    }
}
