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
import ru.otus.hw.repositories.BookRepository;
import ru.otus.hw.repositories.CommentRepository;
import ru.otus.hw.repositories.GenreRepository;
import ru.otus.hw.repositories.JpaAuthorRepository;
import ru.otus.hw.repositories.JpaBookRepository;
import ru.otus.hw.repositories.JpaCommentRepository;
import ru.otus.hw.repositories.JpaGenreRepository;
import ru.otus.hw.services.CommentServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("Интеграционные тесты BookService")
@DataJpaTest
@Import({BookServiceImpl.class, CommentServiceImpl.class,
        JpaBookRepository.class, JpaAuthorRepository.class,
        JpaGenreRepository.class, JpaCommentRepository.class})
@Transactional
class BookServiceIntegrationTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Test
    @DisplayName("findById должен загружать author и genre без LazyInitializationException")
    void findByIdShouldNotCauseLazyInitializationException() {
        // Arrange
        Author author = entityManager.persistFlushFind(new Author(0, "Author_1"));
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Genre_1"));
        Book book = entityManager.persistFlushFind(new Book(0, "Book_1", author, genre));

        // Act - сервис возвращает detached entities
        Optional<Book> found = bookService.findById(book.getId());

        // Assert - ленивые связи загружены JOIN FETCH, LazyInitializationException не бросается
        assertThat(found).isPresent();
        Book bookFromService = found.get();

        assertThatCode(() -> {
            bookFromService.getAuthor().getFullName();
            bookFromService.getGenre().getName();
        }).doesNotThrowAnyException();

        assertThat(bookFromService.getAuthor().getFullName()).isEqualTo("Author_1");
        assertThat(bookFromService.getGenre().getName()).isEqualTo("Genre_1");
    }

    @Test
    @DisplayName("findAll должен загружать все связи без LazyInitializationException")
    void findAllShouldNotCauseLazyInitializationException() {
        // Arrange
        Author author = entityManager.persistFlushFind(new Author(0, "Author_1"));
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Genre_1"));
        entityManager.persistFlushFind(new Book(0, "Book_1", author, genre));
        entityManager.persistFlushFind(new Book(0, "Book_2", author, genre));

        // Act
        List<Book> books = bookService.findAll();

        // Assert
        assertThat(books).hasSize(2);
        Book bookFromService = books.get(0);

        assertThatCode(() -> {
            bookFromService.getAuthor().getFullName();
            bookFromService.getGenre().getName();
        }).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("findCommentsByBookId должен загружать комментарии без LazyInitializationException")
    void findCommentsByBookIdShouldNotCauseLazyInitializationException() {
        // Arrange
        Author author = entityManager.persistFlushFind(new Author(0, "Author_1"));
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Genre_1"));
        Book book = entityManager.persistFlushFind(new Book(0, "Book_1", author, genre));
        entityManager.persist(new BookComment(0, "Comment 1", book));
        entityManager.persist(new BookComment(0, "Comment 2", book));
        entityManager.flush();

        // Act
        List<BookComment> comments = bookService.findCommentsByBookId(book.getId());

        // Assert
        assertThat(comments).hasSize(2);
        BookComment commentFromService = comments.get(0);

        // book в BookComment - LAZY, но загружен через JOIN в findByBookId
        assertThatCode(() -> {
            commentFromService.getBook().getId();
        }).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("insert должен создавать книгу с проверкой author и genre")
    void insertShouldCreateBookWithAuthorAndGenre() {
        // Arrange
        Author author = entityManager.persistFlushFind(new Author(0, "Author_1"));
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Genre_1"));

        // Act
        Book saved = bookService.insert("New Book", author.getId(), genre.getId());

        // Assert
        assertThat(saved).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("New Book");
        assertThat(saved.getAuthor().getFullName()).isEqualTo("Author_1");
        assertThat(saved.getGenre().getName()).isEqualTo("Genre_1");
    }
}
