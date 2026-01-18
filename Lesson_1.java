package Java;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Collections;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;

public class Lesson_1 {

    private static final List<String> DEFAULT_LINES = Arrays.asList(
            "Первая строка: UTF-8 encoding test",
            "Вторая строка: данные для обработки",
            "12.5 -3.14 0.0 7.8 -15.2"
    );

    private static final String INPUT_FILE = "input.txt";
    private static final String OUTPUT_FILE = "output.txt";
    private static final int REQUIRED_LINES = 3;
    private static final int REQUIRED_NUMBERS = 5;

    public static void main(String[] args) {
        try {
            executeFileProcessing();
            System.out.println("\nОбработка завершена успешно!");
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Ошибка формата числа: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Непредвиденная ошибка: " + e.getMessage());
        }
    }

    private static void executeFileProcessing() throws IOException {
        Path inputPath = Paths.get(INPUT_FILE);
        Path outputPath = Paths.get(OUTPUT_FILE);

        createInputFile(inputPath);
        System.out.println("Исходный файл создан: " + inputPath.toAbsolutePath());

        FileData result = processInputFile(inputPath);
        writeOutputFile(outputPath, result);

        printStatistics(result);
        System.out.println("Результат записан в файл: " + outputPath.toAbsolutePath());
    }

    private static void createInputFile(Path path) throws IOException {
        Files.write(path, DEFAULT_LINES, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static FileData processInputFile(Path inputPath) throws IOException {
        List<String> lines = Files.readAllLines(inputPath, StandardCharsets.UTF_8);

        validateFileStructure(lines);

        String secondLine = lines.get(1);
        List<Double> numbers = parseNumbers(lines.get(2));
        List<Double> positiveNumbers = filterPositiveNumbers(numbers);

        return new FileData(secondLine, numbers, positiveNumbers);
    }

    private static void validateFileStructure(List<String> lines) throws IOException {
        if (lines.size() < REQUIRED_LINES) {
            throw new IOException(String.format(
                    "Файл должен содержать минимум %d строки. Найдено: %d",
                    REQUIRED_LINES, lines.size()));
        }
    }

    private static List<Double> parseNumbers(String numbersLine) throws IOException {
        String[] numberStrings = numbersLine.split("\\s+");

        if (numberStrings.length < REQUIRED_NUMBERS) {
            throw new IOException(String.format(
                    "Требуется минимум %d чисел. Найдено: %d",
                    REQUIRED_NUMBERS, numberStrings.length));
        }

        return Arrays.stream(numberStrings, 0, Math.min(REQUIRED_NUMBERS, numberStrings.length))
                .map(Double::parseDouble)
                .collect(Collectors.toList());
    }

    private static List<Double> filterPositiveNumbers(List<Double> numbers) {
        return numbers.stream()
                .filter(num -> num > 0)
                .collect(Collectors.toList());
    }

    private static void writeOutputFile(Path outputPath, FileData data) throws IOException {
        List<String> outputLines = Arrays.asList(
                data.getSecondLine(),
                formatNumbers(data.getPositiveNumbers())
        );

        Files.write(outputPath, outputLines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static String formatNumbers(List<Double> numbers) {
        return numbers.stream()
                .map(num -> String.format("%.2f", num))
                .collect(Collectors.joining(" "));
    }

    private static void printStatistics(FileData data) {
        System.out.println("\n=== Статистика обработки ===");
        System.out.printf("Вторая строка: %s%n", data.getSecondLine());
        System.out.printf("Всего чисел: %d%n", data.getAllNumbers().size());
        System.out.printf("Положительных чисел: %d%n", data.getPositiveNumbers().size());

        if (!data.getPositiveNumbers().isEmpty()) {
            System.out.printf("Положительные числа: %s%n",
                    data.getPositiveNumbers().stream()
                            .map(num -> String.format("%.2f", num))
                            .collect(Collectors.joining(", ")));
        }

        DoubleSummaryStatistics stats = data.getAllNumbers().stream()
                .mapToDouble(Double::doubleValue)
                .summaryStatistics();

        System.out.printf("Диапазон чисел: [%.2f, %.2f]%n",
                stats.getMin(), stats.getMax());
        System.out.printf("Среднее значение: %.2f%n", stats.getAverage());
    }

    private static class FileData {
        private final String secondLine;
        private final List<Double> allNumbers;
        private final List<Double> positiveNumbers;

        public FileData(String secondLine, List<Double> allNumbers, List<Double> positiveNumbers) {
            this.secondLine = secondLine;
            this.allNumbers = allNumbers;
            this.positiveNumbers = positiveNumbers;
        }

        public String getSecondLine() {
            return secondLine;
        }

        public List<Double> getAllNumbers() {
            return Collections.unmodifiableList(allNumbers);
        }

        public List<Double> getPositiveNumbers() {
            return Collections.unmodifiableList(positiveNumbers);
        }
    }


}
