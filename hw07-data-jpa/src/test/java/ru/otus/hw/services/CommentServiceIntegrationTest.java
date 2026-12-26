package ru.otus.hw.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.BookComment;
import ru.otus.hw.models.Genre;
import ru.otus.hw.repositories.AuthorRepository;
import ru.otus.hw.repositories.CommentRepository;
import ru.otus.hw.repositories.GenreRepository;
import ru.otus.hw.repositories.JpaAuthorRepository;
import ru.otus.hw.repositories.JpaBookRepository;
import ru.otus.hw.repositories.JpaCommentRepository;
import ru.otus.hw.repositories.JpaGenreRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("Интеграционные тесты CommentService")
@DataJpaTest
@Transactional
@Import({CommentServiceImpl.class,
        JpaBookRepository.class, JpaAuthorRepository.class,
        JpaGenreRepository.class, JpaCommentRepository.class})
class CommentServiceIntegrationTest {

    @Autowired
    private CommentService commentService;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Test
    @DisplayName("findById должен загружать comment с book без LazyInitializationException")
    void findByIdShouldNotCauseLazyInitializationException() {
        // Arrange
        Book book = createBook();
        BookComment comment = entityManager.persistFlushFind(
                new BookComment(0, "Nice book!", book));

        // Act
        var found = commentService.findById(comment.getId());

        // Assert
        assertThat(found).isPresent();
        BookComment commentFromService = found.get();

        // book в BookComment - LAZY, проверяем что LazyInitializationException не бросается
        assertThatCode(() -> {
            commentFromService.getBook().getId();
            commentFromService.getBook().getTitle();
        }).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("findByBookId должен загружать комментарии с book без LazyInitializationException")
    void findByBookIdShouldNotCauseLazyInitializationException() {
        // Arrange
        Book book = createBook();
        entityManager.persist(new BookComment(0, "Comment 1", book));
        entityManager.persist(new BookComment(0, "Comment 2", book));
        entityManager.flush();

        // Act
        List<BookComment> comments = commentService.findByBookId(book.getId());

        // Assert
        assertThat(comments).hasSize(2);

        // Проверяем что LAZY book загружен корректно
        for (BookComment comment : comments) {
            assertThatCode(() -> {
                comment.getBook().getId();
                comment.getBook().getTitle();
            }).doesNotThrowAnyException();
        }
    }

    @Test
    @DisplayName("findById должен возвращать пустой Optional при несуществующем id")
    void findByIdShouldReturnEmptyWhenNotFound() {
        var found = commentService.findById(999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findByBookId должен возвращать пустой список при отсутствии комментариев")
    void findByBookIdShouldReturnEmptyWhenNoComments() {
        Book book = entityManager.persistFlushFind(new Book(0, "No comments",
                entityManager.find(Author.class, 1), entityManager.find(Genre.class, 1)));

        List<BookComment> comments = commentService.findByBookId(book.getId());

        assertThat(comments).isEmpty();
    }

    private Book createBook() {
        return entityManager.persistFlushFind(new Book(0, "Test Book",
                entityManager.find(Author.class, 1), entityManager.find(Genre.class, 1)));
    }
}
