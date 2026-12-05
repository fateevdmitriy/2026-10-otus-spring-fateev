package ru.otus.hw.shell;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.otus.hw.domain.Student;
import ru.otus.hw.service.LocalizedIOService;
import ru.otus.hw.service.TestRunnerService;

@ShellComponent
public class AppShell {

    private final TestRunnerService testRunnerService;

    private final LocalizedIOService ioService;

    public AppShell(TestRunnerService testRunnerService,
                    LocalizedIOService ioService) {
        this.testRunnerService = testRunnerService;
        this.ioService = ioService;
    }

    @ShellMethod(value = "Start the test", key = {"start","s"})
    public void start() {
        testRunnerService.run();
    }

    @ShellMethod(value = "Login the student: firstName LastName", key = {"login","l"})
    public String login(
            @ShellOption(defaultValue = ShellOption.NULL) String firstName,
            @ShellOption(defaultValue = ShellOption.NULL) String lastName
    ) {
        while (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            firstName = ioService.readStringWithPromptLocalized("StudentService.input.first.name");
            lastName = ioService.readStringWithPromptLocalized("StudentService.input.last.name");
        }
        Student currentStudent = new Student(firstName, lastName);
        testRunnerService.setStudent(currentStudent);
        return ioService.getMessage("AppShell.login.success", currentStudent.getFullName());
    }
}