package ru.otus.hw.services;

import ru.otus.hw.models.BookComment;

import java.util.List;
import java.util.Optional;

public interface CommentService {
    Optional<BookComment> findById(long id);

    List<BookComment> findByBookId(long bookId);

    void deleteById(long id);
}
