package org.example.repository;

import org.example.exception.DatabaseException;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class BaseRepository<T, ID> {
    private final Class<T> entityClass;
    protected BaseRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    protected <R> R withSession(Function<Session, R> action) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            return action.apply(session);
        } catch (Exception e) { throw new DatabaseException("Ошибка чтения БД", e); }
    }

    protected void withTransaction(Consumer<Session> action) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                action.accept(session);
                tx.commit();
            } catch (ConstraintViolationException e) {
                rollback(tx);
                throw new DatabaseException("Нарушение уникальности данных", e);
            } catch (Exception e) {
                rollback(tx);
                throw new DatabaseException("Ошибка транзакции БД", e);
            }
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) tx.rollback();
    }

    public T save(T entity) {
        withTransaction(s -> s.persist(entity));
        return entity;
    }
    public T findById(ID id) {
        return withSession(s -> s.find(entityClass, id));
    }

    public List<T> findAll() {
        return withSession(s -> s.createQuery("FROM " + entityClass.getSimpleName(), entityClass).list());
    }

    public T update(T entity) {
        withTransaction(s -> s.merge(entity)); return entity;
    }

    public void delete(ID id) {
        withTransaction(s -> {
            var entity = s.find(entityClass, id);
            if (entity != null) s.remove(entity);
        });
    }
}
