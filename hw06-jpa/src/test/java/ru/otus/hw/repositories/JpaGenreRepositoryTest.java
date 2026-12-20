package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.hw.models.Genre;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Репозиторий жанров на основе JPA")
@DataJpaTest
@Import(JpaGenreRepository.class)
@Transactional
class JpaGenreRepositoryTest {

    @Autowired
    private JpaGenreRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("должен находить жанр по id")
    void shouldFindGenreById() {
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Fantasy"));

        Optional<Genre> found = repository.findById(genre.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Fantasy");
    }

    @Test
    @DisplayName("должен возвращать пустой Optional при несуществующем id")
    void shouldReturnEmptyWhenNotFound() {
        Optional<Genre> found = repository.findById(999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("должен находить все жанры")
    void shouldFindAllGenres() {
        entityManager.persist(new Genre(0, "Genre_1"));
        entityManager.persist(new Genre(0, "Genre_2"));
        entityManager.flush();

        List<Genre> genres = repository.findAll();

        assertThat(genres).hasSize(2);
        assertThat(genres).extracting(Genre::getName)
                .containsExactly("Genre_1", "Genre_2");
    }

    @Test
    @DisplayName("должен сохранять новый жанр")
    void shouldSaveNewGenre() {
        Genre genre = new Genre(0, "New Genre");

        Genre saved = repository.save(genre);

        assertThat(saved.getId()).isGreaterThan(0);
        assertThat(entityManager.find(Genre.class, saved.getId())).isNotNull();
    }

    @Test
    @DisplayName("должен обновлять существующий жанр")
    void shouldUpdateGenre() {
        Genre genre = entityManager.persistFlushFind(new Genre(0, "Old Name"));
        long genreId = genre.getId();

        genre.setName("New Name");
        repository.save(genre);
        entityManager.flush();

        entityManager.clear();
        Genre updated = entityManager.find(Genre.class, genreId);
        assertThat(updated.getName()).isEqualTo("New Name");
    }
}
