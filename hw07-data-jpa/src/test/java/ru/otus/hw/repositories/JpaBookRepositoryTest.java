package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Репозиторий книг на основе JPA")
@DataJpaTest
@Import(JpaBookRepository.class)
@Transactional
class JpaBookRepositoryTest {

    @Autowired
    private JpaBookRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("должен находить книгу по id")
    void shouldFindBookById() {
        Author author = entityManager.persistFlushFind(new Author(0, "Author_1"));
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Genre_1"));
        Book book = entityManager.persistFlushFind(new Book(0, "Title", author, genre));

        Optional<Book> found = repository.findById(book.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(book.getId());
        assertThat(found.get().getTitle()).isEqualTo("Title");
        assertThat(found.get().getAuthor().getFullName()).isEqualTo("Author_1");
        assertThat(found.get().getGenre().getName()).isEqualTo("Genre_1");
    }

    @Test
    @DisplayName("должен возвращать пустой Optional при несуществующем id")
    void shouldReturnEmptyWhenNotFound() {
        Optional<Book> found = repository.findById(999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("должен находить все книги с загруженными связями")
    void shouldFindAllWithEagerRelationships() {
        Author author = entityManager.persistFlushFind(new Author(0, "Author_1"));
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Genre_1"));
        entityManager.persistFlushFind(new Book(0, "Book_1", author, genre));
        entityManager.persistFlushFind(new Book(0, "Book_2", author, genre));

        List<Book> books = repository.findAll();

        assertThat(books).hasSize(2);
        assertThat(books).extracting(Book::getTitle).containsExactly("Book_1", "Book_2");
        assertThat(books.get(0).getAuthor().getFullName()).isEqualTo("Author_1");
        assertThat(books.get(0).getGenre().getName()).isEqualTo("Genre_1");
    }

    @Test
    @DisplayName("должен сохранять новую книгу")
    void shouldSaveNewBook() {
        Author author = entityManager.persistFlushFind(new Author(0, "Author_1"));
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Genre_1"));
        Book book = new Book(0, "New Book", author, genre);

        Book saved = repository.save(book);

        assertThat(saved.getId()).isGreaterThan(0);
        assertThat(entityManager.find(Book.class, saved.getId())).isNotNull();
    }

    @Test
    @DisplayName("должен обновлять существующую книгу")
    void shouldUpdateBook() {
        Author author = entityManager.persistFlushFind(new Author(0, "Author_1"));
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Genre_1"));
        Book book = entityManager.persistFlushFind(new Book(0, "Old Title", author, genre));
        long bookId = book.getId();

        book.setTitle("New Title");
        repository.save(book);
        entityManager.flush();

        entityManager.clear();
        Book updated = entityManager.find(Book.class, bookId);
        assertThat(updated.getTitle()).isEqualTo("New Title");
    }

    @Test
    @DisplayName("должен удалять книгу по id")
    void shouldDeleteBook() {
        Author author = entityManager.persistFlushFind(new Author(0, "Author_1"));
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Genre_1"));
        Book book = entityManager.persistFlushFind(new Book(0, "Book", author, genre));
        long bookId = book.getId();

        repository.deleteById(bookId);

        assertThat(repository.findById(bookId)).isEmpty();
    }
}
