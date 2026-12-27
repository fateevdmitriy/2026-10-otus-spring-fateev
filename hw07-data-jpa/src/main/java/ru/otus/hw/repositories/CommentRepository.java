package ru.otus.hw.repositories;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.otus.hw.models.BookComment;

import java.util.List;

public interface CommentRepository extends JpaRepository<BookComment, Long> {

    @EntityGraph(attributePaths = {"book"})
    List<BookComment> findByBookId(Long bookId);
}
