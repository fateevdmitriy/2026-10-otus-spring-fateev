package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import ru.otus.hw.models.Genre;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Репозиторий на основе Jdbc для работы с жанрами")
@JdbcTest
@Import(JdbcGenreRepository.class)
class JdbcGenreRepositoryTest {

    @Autowired
    private JdbcGenreRepository repository;

    @Test
    @DisplayName("должен загружать полный список жанров")
    void shouldReturnAllGenres() {
        List<Genre> genres = repository.findAll();

        assertThat(genres).hasSize(3);
        assertThat(genres).extracting(Genre::getName)
                .containsExactly("Genre_1", "Genre_2", "Genre_3");
    }

    @Test
    @DisplayName("должен загружать жанр по существующему идентификатору")
    void shouldReturnGenreById() {
        Optional<Genre> genre1 = repository.findById(1L);
        assertThat(genre1).isPresent();
        assertThat(genre1.get().getId()).isEqualTo(1L);
        assertThat(genre1.get().getName()).isEqualTo("Genre_1");

        Optional<Genre> genre3 = repository.findById(3L);
        assertThat(genre3).isPresent();
        assertThat(genre3.get().getId()).isEqualTo(3L);
        assertThat(genre3.get().getName()).isEqualTo("Genre_3");
    }

    @Test
    @DisplayName("должен возвращать пустой Optional при несуществующем идентификаторе")
    void shouldReturnEmptyWhenGenreNotFound() {
        Optional<Genre> genre = repository.findById(999L);

        assertThat(genre).isEmpty();
    }
}
