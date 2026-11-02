package ru.itmo.bookcreature.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import ru.itmo.bookcreature.domain.BookCreature;

@ApplicationScoped
public class BookCreatureRepository {
    @PersistenceContext(unitName = "bookCreaturePU")
    private EntityManager em;

    public List<BookCreature> findPage(int first, int size) {
        return em.createQuery("select b from BookCreature b order by b.id", BookCreature.class)
            .setFirstResult(first)
            .setMaxResults(size)
            .getResultList();
    }

    public long count() {
        return em.createQuery("select count(b) from BookCreature b", Long.class).getSingleResult();
    }

    public BookCreature find(int id) {
        return em.find(BookCreature.class, id);
    }

    public void create(BookCreature item) {
        item.validate();
        em.persist(item);
    }

    public BookCreature update(BookCreature item) {
        item.validate();
        return em.merge(item);
    }

    public void delete(int id) {
        BookCreature item = find(id);
        if (item == null)
            throw new IllegalArgumentException("Объект не найден: " + id);
        em.remove(item);
    }

    private String column(String name) {
        return switch (name) {
            case "city" -> "c.name";
            case "ring" -> "r.name";
            case "id" -> "b.id";
            case "x" -> "b.coordinates.x";
            case "y" -> "b.coordinates.y";
            case "created" -> "b.creationDate";
            case "age" -> "b.age";
            case "attack" -> "b.attackLevel";
            case "defense" -> "b.defenseLevel";
            case "type" -> "b.creatureType";
            case "weight" -> "CASE WHEN r.id IS NULL THEN 0 ELSE r.weight END";
            default -> "b.name";
        };
    }

    private String filterColumn(String field) {
        return column(field.equals("city") || field.equals("ring") ? field : "name");
    }

    public List<BookCreature> filtered(int page, String field, String value, String sort, boolean desc) {
        String where = value == null || value.isEmpty() ? "" : " where " + filterColumn(field) + " = :value";
        var q =
            em.createQuery("select b from BookCreature b left join b.creatureLocation c left join b.ring r"
                    + where + " order by " + column(sort) + (desc ? " desc" : " asc") + ", b.id",
                BookCreature.class);
        if (!where.isEmpty())
            q.setParameter("value", value);
        return q.setFirstResult(page * 10).setMaxResults(10).getResultList();
    }

    public long filteredCount(String field, String value) {
        String where = value == null || value.isEmpty() ? "" : " where " + filterColumn(field) + " = :value";
        var q = em.createQuery(
            "select count(b) from BookCreature b left join b.creatureLocation c left join b.ring r" + where,
            Long.class);
        if (!where.isEmpty())
            q.setParameter("value", value);
        return q.getSingleResult();
    }
}
