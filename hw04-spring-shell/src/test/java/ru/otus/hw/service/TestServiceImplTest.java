package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.otus.hw.dao.QuestionDao;
import ru.otus.hw.domain.Answer;
import ru.otus.hw.domain.Question;
import ru.otus.hw.domain.Student;
import ru.otus.hw.domain.TestResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class TestServiceImplTest {

    @Configuration
    static class TestConfiguration {
        @Bean
        TestServiceImpl testService(LocalizedIOService localizedIOService, QuestionDao questionDao) {
            return new TestServiceImpl(localizedIOService, questionDao);
        }
    }

    @MockitoBean
    private LocalizedIOService localizedIOService;

    @MockitoBean
    private QuestionDao questionDao;

    @Autowired
    private TestServiceImpl testService;

    @Test
    @DisplayName("Должен отображать вопросы пользователю через LocalizedIOService")
    void executeTest_shouldPrintQuestions() {
        Student student = new Student("Ivan", "Petrov");

        when(localizedIOService.readStringWithPromptLocalized(anyString())).thenReturn("Test");
        lenient().doReturn(2).when(localizedIOService).readIntForRangeWithPrompt(anyInt(), anyInt(), any(), any());

        when(questionDao.findAll()).thenReturn(List.of(
                new Question("What is 2 + 2?",
                        List.of(
                                new Answer("3", false),
                                new Answer("4", true),
                                new Answer("5", false)
                        )
                )
        ));

        TestResult testResult =  testService.executeTestFor(student);

        verify(localizedIOService).printFormattedLineLocalized("TestService.question.prefix", "What is 2 + 2?");
        verify(localizedIOService).printFormattedLine("%d. %s", 1, "3");
        verify(localizedIOService).printFormattedLine("%d. %s", 2, "4");
        verify(localizedIOService).printFormattedLine("%d. %s", 3, "5");

        // проверяет, что в результате тот же студент
        assertThat(testResult.getStudent()).isEqualTo(student);
        // проверяет количество отвеченных вопросов
        assertThat(testResult.getAnsweredQuestions()).hasSize(1);
        // проверяет подсчёт правильных ответов
        assertThat(testResult.getRightAnswersCount()).isEqualTo(1);
    }
}