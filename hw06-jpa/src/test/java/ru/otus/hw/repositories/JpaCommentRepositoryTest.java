package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.BookComment;
import ru.otus.hw.models.Genre;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Репозиторий комментариев на основе JPA")
@DataJpaTest(includeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = JpaCommentRepository.class)
})
@Transactional
class JpaCommentRepositoryTest {

    @Autowired
    private JpaCommentRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("должен находить комментарий по id")
    void shouldFindCommentById() {
        Book book = createBook();
        BookComment comment = entityManager.persistFlushFind(
                new BookComment(0, "Nice book!", book));

        Optional<BookComment> found = repository.findById(comment.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getText()).isEqualTo("Nice book!");
    }

    @Test
    @DisplayName("должен возвращать пустой Optional при несуществующем id")
    void shouldReturnEmptyWhenNotFound() {
        Optional<BookComment> found = repository.findById(999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("должен находить комментарии по id книги")
    void shouldFindCommentsByBookId() {
        Book book = createBook();
        entityManager.persist(new BookComment(0, "Comment 1", book));
        entityManager.persist(new BookComment(0, "Comment 2", book));
        Book otherBook = entityManager.persistFlushFind(new Book(0, "Other",
                entityManager.find(Author.class, 1), entityManager.find(Genre.class, 1)));
        entityManager.persist(new BookComment(0, "Other comment", otherBook));
        entityManager.flush();

        List<BookComment> comments = repository.findByBookId(book.getId());

        assertThat(comments).hasSize(2);
        assertThat(comments).extracting(BookComment::getText)
                .containsExactly("Comment 1", "Comment 2");
    }

    @Test
    @DisplayName("должен возвращать пустой список, если у книги нет комментариев")
    void shouldReturnEmptyListWhenNoComments() {
        Book book = entityManager.persistFlushFind(new Book(0, "No comments",
                entityManager.find(Author.class, 1), entityManager.find(Genre.class, 1)));

        List<BookComment> comments = repository.findByBookId(book.getId());

        assertThat(comments).isEmpty();
    }

    @Test
    @DisplayName("должен сохранять новый комментарий")
    void shouldSaveNewComment() {
        Book book = entityManager.persistFlushFind(new Book(0, "Book",
                entityManager.find(Author.class, 1), entityManager.find(Genre.class, 1)));
        BookComment comment = new BookComment(0, "New comment", book);

        BookComment saved = repository.save(comment);

        assertThat(saved.getId()).isGreaterThan(0);
        assertThat(entityManager.find(BookComment.class, saved.getId())).isNotNull();
    }

    @Test
    @DisplayName("должен удалять комментарий по id")
    void shouldDeleteComment() {
        Book book = entityManager.persistFlushFind(new Book(0, "Book",
                entityManager.find(Author.class, 1), entityManager.find(Genre.class, 1)));
        BookComment comment = entityManager.persistFlushFind(
                new BookComment(0, "Delete me", book));
        long commentId = comment.getId();

        repository.deleteById(commentId);

        assertThat(repository.findById(commentId)).isEmpty();
    }

    private Book createBook() {
        return entityManager.persistFlushFind(new Book(0, "Test Book",
                entityManager.find(Author.class, 1), entityManager.find(Genre.class, 1)));
    }
}
