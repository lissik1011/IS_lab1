package ru.itmo.bookcreature.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import ru.itmo.bookcreature.domain.*;
import ru.itmo.bookcreature.repository.BookCreatureRepository;

@ApplicationScoped
public class BookCreatureService {
    @Inject
    private BookCreatureRepository repository;
    @Inject
    private Event<CreatureChange> changes;
    @PersistenceContext(unitName = "bookCreaturePU")
    private EntityManager em;

    public List<BookCreature> page(int first, int size) {
        return repository.findPage(first, size);
    }

    public long count() {
        return repository.count();
    }

    public BookCreature get(int id) {
        return repository.find(id);
    }

    @Transactional
    public void create(BookCreature item) {
        update(item);
    }

    @Transactional
    public BookCreature update(BookCreature item) {
        return save(item, item.getCreatureLocation() == null ? null : item.getCreatureLocation().getId(),
            item.getRing() == null ? null : item.getRing().getId(),
            item.getCoordinates() == null ? null : item.getCoordinates().getId());
    }

    @Transactional
    public void delete(int id) {
        lockResidents();
        repository.delete(id);
        changes.fire(CreatureChange.CHANGED);
    }

    @Transactional
    public BookCreature minimumType() {
        var rows =
            em.createNativeQuery("select * from minimum_creature_type()", BookCreature.class).getResultList();
        return rows.isEmpty() ? null : (BookCreature) rows.get(0);
    }

    @Transactional
    public long countAttackGreater(int value) {
        return ((Number) em.createNativeQuery("select count_attack_level_greater(?1)")
                    .setParameter(1, value)
                    .getSingleResult())
            .longValue();
    }

    @SuppressWarnings("unchecked")
    @Transactional
    public List<BookCreature> lighterRings(int value) {
        return em.createNativeQuery("select * from creatures_with_ring_weight_less(?1)", BookCreature.class)
            .setParameter(1, value)
            .getResultList();
    }

    private void lockResidents() {
        em.createNativeQuery(
              "LOCK TABLE magic_city, ring, coordinates, book_creature IN SHARE ROW EXCLUSIVE MODE")
            .executeUpdate();
    }

    @SuppressWarnings("unchecked")
    @Transactional
    public List<BookCreature> attackGreater(int value) {
        return em.createNativeQuery("select * from creatures_with_attack_greater(?1)", BookCreature.class)
            .setParameter(1, value)
            .getResultList();
    }

    @Transactional
    public List<BookCreature> takeHobbitRings() {
        lockResidents();
        var affected = em.createQuery("select b from BookCreature b where b.creatureType=:type order by b.id",
                             BookCreature.class)
                           .setParameter("type", BookCreatureType.HOBBIT)
                           .getResultList();
        em.createNativeQuery("select remove_hobbit_rings()").getSingleResult();
        em.clear();
        changes.fire(CreatureChange.CHANGED);
        return affected;
    }

    @Transactional
    public List<BookCreature> destroyElfCities() {
        lockResidents();
        var affected =
            em.createQuery(
                  "select b from BookCreature b where b.creatureLocation.governor=:type order by b.id",
                  BookCreature.class)
                .setParameter("type", BookCreatureType.ELF)
                .getResultList();
        em.createNativeQuery("select destroy_elf_cities()").getSingleResult();
        em.clear();
        changes.fire(CreatureChange.CHANGED);
        return affected;
    }

    public List<MagicCity> cities() {
        return em.createQuery("select c from MagicCity c order by c.id", MagicCity.class).getResultList();
    }

    public List<Ring> rings() {
        return em.createQuery("select r from Ring r order by r.id", Ring.class).getResultList();
    }

    @Transactional
    public void addCity(MagicCity city) {
        if (city.getName() == null || city.getName().isBlank())
            throw new IllegalArgumentException("Название города: заполните поле");
        if (city.getArea() <= 0)
            throw new IllegalArgumentException("Площадь: укажите число больше нуля");
        if (city.getPopulation() <= 0)
            throw new IllegalArgumentException("Население (вместимость): укажите число больше нуля");
        if (city.getPopulationDensity() == null || !Double.isFinite(city.getPopulationDensity())
            || city.getPopulationDensity() <= 0)
            throw new IllegalArgumentException("Плотность: укажите положительное конечное число");
        lockResidents();
        em.persist(city);
    }

    @Transactional
    public void addRing(Ring ring) {
        if (ring.getName() == null || ring.getName().isBlank())
            throw new IllegalArgumentException("Название кольца: заполните поле");
        if (ring.getWeight() != null && ring.getWeight() <= 0)
            throw new IllegalArgumentException(
                "Вес кольца: укажите целое число больше нуля или оставьте поле пустым");
        em.persist(ring);
    }

    @Transactional
    public BookCreature save(BookCreature item, Long cityId, Long ringId, Long coordinateId) {
        lockResidents();
        BookCreature stored = item.getId() == null ? null : em.find(BookCreature.class, item.getId());
        if (stored != null && stored.getRevision() != item.getRevision())
            throw new IllegalArgumentException("Существо изменилось в другом окне. Откройте свежую карточку.");
        if (cityId == null)
            throw new IllegalArgumentException("Город: выберите город");
        if (ringId == null)
            throw new IllegalArgumentException("Кольцо: выберите кольцо");
        MagicCity city = em.find(MagicCity.class, cityId);
        Ring ring = em.find(Ring.class, ringId);
        if (city == null)
            throw new IllegalArgumentException("Город: выбранный город больше не существует");
        if (ring == null)
            throw new IllegalArgumentException("Кольцо: выбранное кольцо больше не существует");
        long occupied =
            em.createQuery(
                  "select count(b) from BookCreature b where b.creatureLocation.id=:city and b.id<>:id",
                  Long.class)
                .setParameter("city", cityId)
                .setParameter("id", item.getId() == null ? -1 : item.getId())
                .getSingleResult();
        if (occupied >= city.getPopulation())
            throw new IllegalArgumentException("Город: свободных мест нет, выберите другой город");
        Coordinates coordinates;
        if (coordinateId != null) {
            coordinates = em.find(Coordinates.class, coordinateId);
            if (coordinates == null)
                throw new IllegalArgumentException("Координаты: выбранная запись больше не существует");
        } else {
            Integer x = item.getX();
            if (x == null)
                throw new IllegalArgumentException("Координата X обязательна");
            int y = item.getY();
            var matches =
                em.createQuery("select c from Coordinates c where c.x=:x and c.y=:y", Coordinates.class)
                    .setParameter("x", x)
                    .setParameter("y", y)
                    .getResultList();
            if (matches.isEmpty()) {
                coordinates = new Coordinates(x, y);
                em.persist(coordinates);
            } else
                coordinates = matches.get(0);
        }
        BookCreature target = stored == null ? new BookCreature() : stored;
        target.setName(item.getName());
        target.setAge(item.getAge());
        target.setAttackLevel(item.getAttackLevel());
        target.setDefenseLevel(item.getDefenseLevel());
        target.setCreatureType(item.getCreatureType());
        target.setCoordinates(coordinates);
        target.setCreatureLocation(city);
        target.setRing(ring);
        target.validate();
        if (stored == null)
            em.persist(target);
        changes.fire(CreatureChange.CHANGED);
        return target;
    }

    public List<BookCreature> filtered(int page, String field, String value, String sort, boolean desc) {
        return repository.filtered(page, field, value, sort, desc);
    }

    public long filteredCount(String field, String value) {
        return repository.filteredCount(field, value);
    }

    public List<Coordinates> existingCoordinates() {
        return em.createQuery("select c from Coordinates c order by c.x, c.y", Coordinates.class)
            .getResultList();
    }
}
