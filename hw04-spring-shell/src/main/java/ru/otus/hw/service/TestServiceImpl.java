package ru.otus.hw.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.otus.hw.dao.QuestionDao;
import ru.otus.hw.domain.Answer;
import ru.otus.hw.domain.Question;
import ru.otus.hw.domain.Student;
import ru.otus.hw.domain.TestResult;
import ru.otus.hw.exceptions.QuestionReadException;

@Service
@RequiredArgsConstructor
public class TestServiceImpl implements TestService {

    private final LocalizedIOService ioService;

    private final QuestionDao questionDao;

    @Override
    public TestResult executeTestFor(Student student) {
        ioService.printLine("");
        ioService.printFormattedLineLocalized("TestService.answer.the.questions", student.getFullName());
        ioService.printLine("");

        var questions = questionDao.findAll();
        var testResult = new TestResult(student);

        for (var question: questions) {
            var isAnswerValid = getUsersAnswer(question).isCorrect();
            testResult.applyAnswer(question, isAnswerValid);
        }
        return testResult;
    }

    private Answer getUsersAnswer(Question q) {
        if (q.text() == null || q.text().isEmpty()) {
            throw new QuestionReadException(ioService.getMessage("TestService.question.text.empty"));
        }
        if (q.answers() == null || q.answers().isEmpty()) {
            throw new QuestionReadException(ioService.getMessage("TestService.answer.options.empty"));
        }

        int answerMaxNumber = q.answers().size();
        // Вывод текста вопроса
        ioService.printFormattedLineLocalized("TestService.question.prefix", q.text());

        // Вывод возможных ответов на вопрос
        for (int i = 0; i < answerMaxNumber; i++) {
            ioService.printFormattedLine("%d. %s", i + 1, q.answers().get(i).text());
        }

        // Получение ввода с ответом пользователя
        String answerPrompt = ioService.getMessage("TestService.answer.prefix", answerMaxNumber);
        String answerErrorMsg = ioService.getMessage("TestService.answer.invalid.input.message", answerMaxNumber);
        int answeredNumber =  ioService.readIntForRangeWithPrompt(1, answerMaxNumber, answerPrompt, answerErrorMsg);
        return q.answers().get(answeredNumber - 1);
    }
}
