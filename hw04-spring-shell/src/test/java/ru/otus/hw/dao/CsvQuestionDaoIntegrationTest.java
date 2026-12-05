package ru.otus.hw.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.otus.hw.config.AppProperties;
import ru.otus.hw.domain.Question;
import ru.otus.hw.exceptions.QuestionReadException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CsvQuestionDaoIntegrationTest {

    /**
     * Тестирует чтение CSV-файлов для всех локалей из test.fileNameByLocaleTag.
     * Проверяет, что для каждой локали загружается корректное количество вопросов.
     */
    @Test
    @DisplayName("Должен читать вопросы для всех локалей из fileNameByLocaleTag")
    void findAll_shouldLoadQuestionsForAllLocales() {
        AppProperties properties = createAppProperties();
        Map<String, String> fileNameByLocaleTag = properties.getFileNameByLocaleTag();

        for (Map.Entry<String, String> entry : fileNameByLocaleTag.entrySet()) {
            String localeTag = entry.getKey();
            String fileName = entry.getValue();

            properties.setLocale(localeTag);

            CsvQuestionDao dao = new CsvQuestionDao(properties);
            List<Question> questions = dao.findAll();

            assertNotNull(questions, "Вопросы не должны быть null для локали " + localeTag);
            assertFalse(questions.isEmpty(), "Список вопросов не должен быть пустым для локали " + localeTag);

            System.out.printf("Локаль %s: файл %s, вопросов %d%n", localeTag, fileName, questions.size());
        }
    }

    /**
     * Проверяет, что CsvQuestionDao корректно обрабатывает отсутствие файла и выбрасывает QuestionReadException.
     */
    @Test
    @DisplayName("Должен выбрасывать QuestionReadException при отсутствии CSV-файла")
    void findAll_shouldThrowOnMissingFile() {
        AppProperties properties = createAppProperties();
        properties.setFileNameByLocaleTag(
                Map.of("non-existent", "non-existent.csv")
        );
        properties.setLocale("non-existent");

        CsvQuestionDao dao = new CsvQuestionDao(properties);

        QuestionReadException exception = assertThrows(QuestionReadException.class, dao::findAll,
                "Should throw QuestionReadException for missing file");

        assertTrue(exception.getMessage().contains("CSV file not found"),
                "Exception message should contain 'CSV file not found', but in fact: " + exception.getMessage());
    }

    private AppProperties createAppProperties() {
        AppProperties properties = new AppProperties();
        properties.setRightAnswersCountToPass(3);
        properties.setLocale("ru-RU");
        properties.setFileNameByLocaleTag(Map.of(
                "ru-RU", "questions_ru.csv",
                "en-US", "questions.csv"
        ));
        return properties;
    }
}