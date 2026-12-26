package ru.otus.hw.repositories;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.BookComment;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaCommentRepository implements CommentRepository {

    private final EntityManager entityManager;

    public JpaCommentRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<BookComment> findById(long id) {
        return entityManager.createQuery(
                        "select distinct c from BookComment c " +
                        "left join fetch c.book " +
                        "where c.id = :id", BookComment.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<BookComment> findByBookId(long bookId) {
        return entityManager.createQuery(
                        "select distinct c from BookComment c " +
                        "left join fetch c.book " +
                        "where c.book.id = :bookId order by c.id",
                        BookComment.class)
                .setParameter("bookId", bookId)
                .getResultList();
    }

    @Override
    public BookComment save(BookComment bookComment) {
        if (bookComment.getId() == 0) {
            entityManager.persist(bookComment);
            return bookComment;
        } else {
            BookComment existing = entityManager.find(BookComment.class, bookComment.getId());
            if (existing == null) {
                throw new EntityNotFoundException("BookComment with id " + bookComment.getId() + " not found");
            }
            return entityManager.merge(bookComment);
        }
    }

    @Override
    public void deleteById(long id) {
        BookComment comment = entityManager.find(BookComment.class, id);
        if (comment != null) {
            entityManager.remove(comment);
        }
    }
}
