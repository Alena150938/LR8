package Java;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Lesson_2 {

    private static final Set<Character> CONSONANTS_SET = createConsonantsSet();
    private static final String CONSONANTS_REGEX = "[бвгджзйклмнпрстфхцчшщБВГДЖЗЙКЛМНПРСТФХЦЧШЩ]";

    private static final Pattern CONSONANT_PATTERN = Pattern.compile("^" + CONSONANTS_REGEX + ".*");
    private static final Pattern WORD_SPLIT_PATTERN = Pattern.compile("[\\s\\p{Punct}&&[^-]]+");
    private static final Pattern PUNCTUATION_PATTERN = Pattern.compile("[.,;:!?\"«»—]");

    private static final String INPUT_FILE = "input.txt";
    private static final String OUTPUT_FILE = "output.txt";
    private static final String STATS_FILE = "statistics.txt";

    private static final List<String> LERMONTOV_LINES = List.of(
            "Белеет парус одинокой",
            "В тумане моря голубом!..",
            "Что ищет он в стране далекой?",
            "Что кинул он в краю родном?..",
            "",
            "Играют волны — ветер свищет,",
            "И мачта гнется и скрыпит...",
            "Увы! он счастия не ищет",
            "И не от счастия бежит!",
            "",
            "Под ним струя светлей лазури,",
            "Над ним луч солнца золотой...",
            "А он, мятежный, просит бури,",
            "Как будто в бурях есть покой!"
    );

    public static void main(String[] args) {
        try {
            long startTime = System.currentTimeMillis();

            createInputFile();
            System.out.printf("Исходный файл создан: %s%n", INPUT_FILE);

            List<LineResult> results = processTextFile();
            writeOutputFiles(results);

            printStatistics(results);

            long elapsedTime = System.currentTimeMillis() - startTime;
            System.out.printf("%n⏱  Время выполнения: %d мс%n", elapsedTime);

        } catch (IOException e) {
            System.err.printf("❌ Ошибка ввода-вывода: %s%n", e.getMessage());
        } catch (Exception e) {
            System.err.printf("❌ Ошибка: %s%n", e.getMessage());
        }
    }

    private static Set<Character> createConsonantsSet() {
        String consonants = "бвгджзйклмнпрстфхцчшщБВГДЖЗЙКЛМНПРСТФХЦЧШЩ";
        Set<Character> set = new HashSet<>(consonants.length() * 2);
        for (char c : consonants.toCharArray()) {
            set.add(c);
        }
        return Collections.unmodifiableSet(set);
    }

    private static boolean startsWithConsonant(String word) {
        if (word == null || word.isEmpty()) {
            return false;
        }
        return CONSONANTS_SET.contains(word.charAt(0));
    }

    private static void createInputFile() throws IOException {
        Files.write(
                Paths.get(INPUT_FILE),
                LERMONTOV_LINES,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    private static List<LineResult> processTextFile() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(INPUT_FILE), StandardCharsets.UTF_8);

        return IntStream.range(0, lines.size())
                .parallel()  // Параллельная обработка для больших файлов
                .mapToObj(i -> new LineResult(i + 1, lines.get(i)))
                .collect(Collectors.toList());
    }

    private static void writeOutputFiles(List<LineResult> results) throws IOException {
        writeResultsFile(results);
        writeStatisticsFile(results);
    }

    private static void writeResultsFile(List<LineResult> results) throws IOException {
        List<String> outputLines = new ArrayList<>(results.size() * 3);

        for (LineResult result : results) {
            List<String> words = result.getConsonantWords();
            if (!words.isEmpty()) {
                outputLines.add(result.getFormattedLineInfo());
                outputLines.add(result.getFormattedWordsInfo());
                outputLines.add(""); // Разделитель
            }
        }

        if (outputLines.isEmpty()) {
            outputLines.add("Слова, начинающиеся с согласных букв, не найдены.");
        }

        writeFile(OUTPUT_FILE, outputLines);
    }

    private static void writeStatisticsFile(List<LineResult> results) throws IOException {
        List<String> statsLines = new ArrayList<>();

        statsLines.add("=== ДЕТАЛЬНАЯ СТАТИСТИКА ОБРАБОТКИ ТЕКСТА ===");
        statsLines.add("");

        addGeneralStatistics(statsLines, results);

        addLineStatistics(statsLines, results);

        addWordFrequencyStatistics(statsLines, results);

        writeFile(STATS_FILE, statsLines);
    }

    private static void addGeneralStatistics(List<String> statsLines, List<LineResult> results) {
        long totalLines = results.size();
        long linesWithConsonants = results.stream()
                .filter(r -> !r.getConsonantWords().isEmpty())
                .count();
        long totalConsonantWords = results.stream()
                .mapToInt(LineResult::getWordCount)
                .sum();

        statsLines.add("📊 ОБЩАЯ СТАТИСТИКА:");
        statsLines.add(String.format("Всего строк в файле: %d", totalLines));
        statsLines.add(String.format("Строк со словами на согласные: %d (%.1f%%)",
                linesWithConsonants, (linesWithConsonants * 100.0 / totalLines)));
        statsLines.add(String.format("Всего слов на согласные: %d", totalConsonantWords));
        statsLines.add("");
    }

    private static void addLineStatistics(List<String> statsLines, List<LineResult> results) {
        statsLines.add("📈 СТАТИСТИКА ПО СТРОКАМ:");
        results.stream()
                .filter(r -> !r.getConsonantWords().isEmpty())
                .forEach(r -> statsLines.add(r.getFormattedStatistic()));
        statsLines.add("");
    }

    private static void addWordFrequencyStatistics(List<String> statsLines, List<LineResult> results) {
        statsLines.add("🏆 ТОП-10 САМЫХ ЧАСТЫХ СЛОВ:");

        Map<String, Long> wordFrequency = results.stream()
                .flatMap(r -> r.getConsonantWords().stream())
                .map(String::toLowerCase)
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()));

        AtomicInt rank = new AtomicInt(1);
        wordFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> {
                    statsLines.add(String.format("%2d. '%s' - %d раз",
                            rank.getAndIncrement(), entry.getKey(), entry.getValue()));
                });
    }

    private static class AtomicInt {
        private int value;

        public AtomicInt(int initial) {
            this.value = initial;
        }

        public int getAndIncrement() {
            return value++;
        }

        public int get() {
            return value;
        }
    }

    private static void writeFile(String fileName, List<String> lines) throws IOException {
        Files.write(
                Paths.get(fileName),
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    private static void printStatistics(List<LineResult> results) {
        long totalConsonantWords = results.stream()
                .mapToInt(LineResult::getWordCount)
                .sum();

        System.out.printf("%n📊 КРАТКАЯ СТАТИСТИКА:%n");
        System.out.printf("Обработано строк: %d%n", results.size());
        System.out.printf("Найдено слов на согласные: %d%n", totalConsonantWords);

        // Самые длинные слова
        List<String> longestWords = results.stream()
                .flatMap(r -> r.getConsonantWords().stream())
                .distinct()
                .sorted(Comparator.comparingInt(String::length).reversed())
                .limit(5)
                .collect(Collectors.toList());

        if (!longestWords.isEmpty()) {
            System.out.printf("%n🔠 Самые длинные слова на согласные:%n");
            longestWords.forEach(w -> System.out.printf("  '%s' (%d букв)%n", w, w.length()));
        }

        Map<Integer, Long> lengthDistribution = results.stream()
                .flatMap(r -> r.getConsonantWords().stream())
                .collect(Collectors.groupingBy(String::length, Collectors.counting()));

        if (!lengthDistribution.isEmpty()) {
            System.out.printf("%n📏 Распределение слов по длине:%n");
            lengthDistribution.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> System.out.printf("  %d букв: %d слов%n",
                            entry.getKey(), entry.getValue()));
        }
    }

    private static class LineResult {
        private final int lineNumber;
        private final String originalLine;
        private volatile List<String> consonantWords;
        private volatile int wordCount = -1;

        public LineResult(int lineNumber, String originalLine) {
            this.lineNumber = lineNumber;
            this.originalLine = originalLine;
        }

        public int getLineNumber() {
            return lineNumber;
        }

        public String getOriginalLine() {
            return originalLine;
        }

        public List<String> getConsonantWords() {
            if (consonantWords == null) {
                synchronized (this) {
                    if (consonantWords == null) {
                        consonantWords = extractConsonantWords();
                        wordCount = consonantWords.size();
                    }
                }
            }
            return consonantWords;
        }

        public int getWordCount() {
            if (wordCount == -1) {
                getConsonantWords();
            }
            return wordCount;
        }

        public String getFormattedLineInfo() {
            return String.format("Строка %d: %s", lineNumber, originalLine);
        }

        public String getFormattedWordsInfo() {
            List<String> words = getConsonantWords();
            return String.format("  Слова: %s (всего: %d)",
                    String.join(", ", words), words.size());
        }

        public String getFormattedStatistic() {
            List<String> words = getConsonantWords();
            return String.format("Строка %d: %d слов - %s",
                    lineNumber, words.size(), String.join(", ", words));
        }

        private List<String> extractConsonantWords() {
            if (originalLine == null || originalLine.trim().isEmpty()) {
                return Collections.emptyList();
            }

            if (originalLine.length() < 50) {
                return extractConsonantWordsSimple();
            }

            return Arrays.stream(WORD_SPLIT_PATTERN.split(originalLine))
                    .filter(word -> !word.isEmpty() && startsWithConsonant(word))
                    .collect(Collectors.toList());
        }

        private List<String> extractConsonantWordsSimple() {
            List<String> words = new ArrayList<>();
            StringBuilder currentWord = new StringBuilder();

            for (char c : originalLine.toCharArray()) {
                if (Character.isLetter(c) || c == '-') {
                    currentWord.append(c);
                } else if (currentWord.length() > 0) {
                    String word = currentWord.toString();
                    if (startsWithConsonant(word)) {
                        words.add(word);
                    }
                    currentWord.setLength(0);
                }
            }

            if (currentWord.length() > 0) {
                String word = currentWord.toString();
                if (startsWithConsonant(word)) {
                    words.add(word);
                }
            }

            return words;
        }
    }

}
