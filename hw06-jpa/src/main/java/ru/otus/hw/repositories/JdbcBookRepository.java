package ru.otus.hw.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JdbcBookRepository implements BookRepository {

    private final NamedParameterJdbcOperations namedParameterJdbcOperations;

    @Override
    public Optional<Book> findById(long id) {
        try {
            Map<String, Object> params = Collections.singletonMap("id", id);
            String sql = "select b.id, b.title, b.author_id, a.full_name, b.genre_id, g.name from books b " +
                    "left join authors a on b.author_id = a.id " +
                    "left join genres g on b.genre_id = g.id " +
                    "where b.id = :id";
            Book book = namedParameterJdbcOperations.queryForObject(sql, params,
                    new BookRowMapper()
            );
            return Optional.ofNullable(book);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = "select b.id, b.title, b.author_id, a.full_name, b.genre_id, g.name from books b " +
                "left join authors a on b.author_id = a.id " +
                "left join genres g on b.genre_id = g.id " +
                "order by b.id";
        return namedParameterJdbcOperations.query(sql, new BookRowMapper()
        );
    }

    @Override
    public Book save(Book book) {
        if (book.getId() == 0) {
            return insert(book);
        }
        return update(book);
    }

    @Override
    public void deleteById(long id) {
        Map<String, Object> params = Collections.singletonMap("id", id);
        String sql = "delete from books where id = :id";
        namedParameterJdbcOperations.update(sql, params);
    }

    private Book insert(Book book) {
        var keyHolder = new GeneratedKeyHolder();
        SqlParameterSource params = getSqlParameterSource(book);
        String sql = "insert into books (title, author_id, genre_id) values (:title, :author_id, :genre_id)";
        namedParameterJdbcOperations.update(sql, params, keyHolder, new String[]{"id"});
        //noinspection DataFlowIssue
        book.setId(keyHolder.getKeyAs(Long.class));
        return book;
    }

    private Book update(Book book) {
        String sql = "update books set title = :title, author_id = :author_id, genre_id = :genre_id where id = :id";
        SqlParameterSource params = getSqlParameterSource(book);
        int updated = namedParameterJdbcOperations.update(sql, params);
        if (updated == 0) {
            throw new EntityNotFoundException("Book with id " + book.getId() + " not found");
        }
        return book;
    }

    private SqlParameterSource getSqlParameterSource(Book book) {
        Map<String, Object> params = new HashMap<>();
        params.put("title", book.getTitle());
        if (book.getAuthor() != null) {
            params.put("author_id", book.getAuthor().getId());
        }
        if (book.getGenre() != null) {
            params.put("genre_id", book.getGenre().getId());
        }
        if (book.getId() != 0) {
            params.put("id", book.getId());
        }
        return new MapSqlParameterSource(params);
    }

    private static class BookRowMapper implements RowMapper<Book> {

        @Override
        public Book mapRow(ResultSet rs, int rowNum) throws SQLException {
            long id = rs.getLong("id");
            String title = rs.getString("title");
            long authorId = rs.getLong("author_id");
            String authorName = rs.getString("full_name");
            long genreId = rs.getLong("genre_id");
            String genreName = rs.getString("name");

            Author author = new Author(authorId, authorName);
            Genre genre = new Genre(genreId, genreName);

            return new Book(id, title, author, genre);
        }
    }
}