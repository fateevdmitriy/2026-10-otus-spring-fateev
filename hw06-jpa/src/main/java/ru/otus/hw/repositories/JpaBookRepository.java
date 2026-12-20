package ru.otus.hw.repositories;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Book;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaBookRepository implements BookRepository {

    private final EntityManager entityManager;

    public JpaBookRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Book> findById(long id) {
        return entityManager.createQuery(
                        "select distinct b from Book b " +
                        "left join fetch b.author " +
                        "left join fetch b.genre " +
                        "where b.id = :id", Book.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<Book> findAll() {
        return entityManager.createQuery(
                        "select distinct b from Book b " +
                        "left join fetch b.author " +
                        "left join fetch b.genre " +
                        "order by b.id", Book.class)
                .getResultList();
    }

    @Override
    public Book save(Book book) {
        if (book.getId() == 0) {
            entityManager.persist(book);
            return book;
        }
        return update(book);
    }

    @Override
    public void deleteById(long id) {
        Book book = entityManager.find(Book.class, id);
        if (book != null) {
            entityManager.remove(book);
        }
    }

    private Book update(Book book) {
        Book existing = entityManager.find(Book.class, book.getId());
        if (existing == null) {
            throw new EntityNotFoundException("Book with id " + book.getId() + " not found");
        }
        return entityManager.merge(book);
    }
}
