package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.otus.hw.dao.QuestionDao;
import ru.otus.hw.domain.Answer;
import ru.otus.hw.domain.Question;
import ru.otus.hw.domain.Student;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class TestServiceImplTest {

    /**
     * Проверяет, что TestServiceImpl корректно передаёт вопросы из QuestionDao в LocalizedIOService для отображения пользователю.
     */
    @Test
    @DisplayName("Должен отображать вопросы пользователю через LocalizedIOService")
    void executeTest_shouldPrintQuestions() {
        LocalizedIOService localizedIOService = mock(LocalizedIOService.class);
        QuestionDao questionDao = mock(QuestionDao.class);
        Student student = new Student("Ivan", "Petrov");

        when(localizedIOService.readStringWithPromptLocalized(anyString())).thenReturn("Test");
        when(localizedIOService.readIntForRangeWithPrompt(anyInt(), anyInt(), any(), any())).thenReturn(2);

        when(questionDao.findAll()).thenReturn(List.of(
                new Question("What is 2 + 2?",
                        List.of(
                                new Answer("3", false),
                                new Answer("4", true),
                                new Answer("5", false)
                        )
                )
        ));

        TestServiceImpl service = new TestServiceImpl(localizedIOService, questionDao);
        service.executeTestFor(student);

        verify(localizedIOService).printFormattedLineLocalized("TestService.question.prefix", "What is 2 + 2?");
        verify(localizedIOService).printFormattedLine("%d. %s", 1, "3");
        verify(localizedIOService).printFormattedLine("%d. %s", 2, "4");
        verify(localizedIOService).printFormattedLine("%d. %s", 3, "5");
    }
}
