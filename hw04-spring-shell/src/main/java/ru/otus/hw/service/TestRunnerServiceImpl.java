package ru.otus.hw.service;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;
import ru.otus.hw.domain.Student;

@Service
@RequiredArgsConstructor
public class TestRunnerServiceImpl implements TestRunnerService {

    private final TestService testService;

    private final StudentService studentService;

    private final ResultService resultService;

    private Student student;

    public void setStudent(Student student) {
        this.student = student;
    }

    @Override
    public void run() {
        var currentStudent = student != null ? student : studentService.determineCurrentStudent();
        var testResult = testService.executeTestFor(currentStudent);
        resultService.showResult(testResult);
    }
}
