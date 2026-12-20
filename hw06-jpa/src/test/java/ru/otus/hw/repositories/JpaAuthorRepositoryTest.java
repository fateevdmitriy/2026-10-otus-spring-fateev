package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.hw.models.Author;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Репозиторий авторов на основе JPA")
@DataJpaTest
@Import(JpaAuthorRepository.class)
@Transactional
class JpaAuthorRepositoryTest {

    @Autowired
    private JpaAuthorRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("должен находить автора по id")
    void shouldFindAuthorById() {
        Author author = entityManager.persistFlushFind(new Author(0, "John Doe"));

        Optional<Author> found = repository.findById(author.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getFullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("должен возвращать пустой Optional при несуществующем id")
    void shouldReturnEmptyWhenNotFound() {
        Optional<Author> found = repository.findById(999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("должен находить всех авторов")
    void shouldFindAllAuthors() {
        entityManager.persist(new Author(0, "Author_1"));
        entityManager.persist(new Author(0, "Author_2"));
        entityManager.flush();

        List<Author> authors = repository.findAll();

        assertThat(authors).hasSize(2);
        assertThat(authors).extracting(Author::getFullName)
                .containsExactly("Author_1", "Author_2");
    }

    @Test
    @DisplayName("должен сохранять нового автора")
    void shouldSaveNewAuthor() {
        Author author = new Author(0, "New Author");

        Author saved = repository.save(author);

        assertThat(saved.getId()).isGreaterThan(0);
        assertThat(entityManager.find(Author.class, saved.getId())).isNotNull();
    }

    @Test
    @DisplayName("должен обновлять существующего автора")
    void shouldUpdateAuthor() {
        Author author = entityManager.persistFlushFind(new Author(0, "Old Name"));
        long authorId = author.getId();

        author.setFullName("New Name");
        repository.save(author);
        entityManager.flush();

        entityManager.clear();
        Author updated = entityManager.find(Author.class, authorId);
        assertThat(updated.getFullName()).isEqualTo("New Name");
    }
}
