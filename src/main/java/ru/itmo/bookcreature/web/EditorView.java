package ru.itmo.bookcreature.web;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.*;
import java.io.Serializable;
import ru.itmo.bookcreature.domain.*;
import ru.itmo.bookcreature.service.BookCreatureService;

@Named
@ViewScoped
public class EditorView implements Serializable {
    @Inject
    private BookCreatureService service;
    private Integer id;
    private Long cityId, ringId, coordinateId;
    private BookCreature item = new BookCreature();
    private MagicCity city = new MagicCity();
    private Ring ring = new Ring();
    private String establishmentDate = "";
    private Integer y, attack, area;
    private Long population;

    public void load() {
        if (id != null) {
            item = service.get(id);
            if (item == null) {
                item = new BookCreature();
                error("Объект не найден");
            } else {
                y = item.getY();
                attack = item.getAttackLevel();
                cityId = item.getCreatureLocation() == null ? null : item.getCreatureLocation().getId();
                ringId = item.getRing() == null ? null : item.getRing().getId();
            }
        }
    }

    public String save() {
        try {
            if (coordinateId == null && y == null)
                throw new IllegalArgumentException("Y: заполните поле");
            if (attack == null)
                throw new IllegalArgumentException("Атака: заполните поле");
            if (y != null)
                item.setY(y);
            item.setAttackLevel(attack);
            service.save(item, cityId, ringId, coordinateId);
            return "index?faces-redirect=true";
        } catch (RuntimeException e) {
            error(readable(e));
            return null;
        }
    }

    public String remove() {
        try {
            service.delete(id);
            return "index?faces-redirect=true";
        } catch (RuntimeException e) {
            error("Удаление не выполнено: объект или его связи изменились. " + e.getMessage());
            return null;
        }
    }

    public void addCity() {
        try {
            if (area == null || population == null)
                throw new IllegalArgumentException("Площадь и население: заполните поля");
            city.setArea(area);
            city.setPopulation(population);
            city.setEstablishmentDate(
                establishmentDate.isBlank() ? null : java.time.ZonedDateTime.parse(establishmentDate));
            service.addCity(city);
            city = new MagicCity();
            area = null;
            population = null;
            establishmentDate = "";
        } catch (RuntimeException e) {
            error(readable(e));
        }
    }

    public void addRing() {
        try {
            service.addRing(ring);
            ring = new Ring();
        } catch (RuntimeException e) {
            error(readable(e));
        }
    }

    private void error(String s) {
        FacesContext.getCurrentInstance().addMessage(
            null, new FacesMessage(FacesMessage.SEVERITY_ERROR, s, null));
    }

    public BookCreature getItem() {
        return item;
    }

    public MagicCity getCity() {
        return city;
    }

    public Ring getRing() {
        return ring;
    }

    public java.util.List<MagicCity> getCities() {
        return service.cities();
    }

    public java.util.List<Ring> getRings() {
        return service.rings();
    }

    public BookCreatureType[] getTypes() {
        return BookCreatureType.values();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer v) {
        id = v;
    }

    public Long getCityId() {
        return cityId;
    }

    public void setCityId(Long v) {
        cityId = v;
    }

    public Long getRingId() {
        return ringId;
    }

    public void setRingId(Long v) {
        ringId = v;
    }

    public String getEstablishmentDate() {
        return establishmentDate;
    }

    public void setEstablishmentDate(String v) {
        establishmentDate = v;
    }

    private String readable(RuntimeException error) {
        java.util.logging.Logger.getLogger(EditorView.class.getName())
            .log(java.util.logging.Level.WARNING, "Ошибка ввода или сохранения", error);
        for (Throwable e = error; e != null; e = e.getCause()) {
            if (e instanceof java.time.format.DateTimeParseException)
                return "Дата основания: используйте формат 2026-11-02T12:00+03:00[Europe/Moscow]";
            if (e instanceof IllegalArgumentException)
                return e.getMessage();
        }
        return "Сохранение не выполнено. Данные могли измениться в другом окне; обновите страницу и "
               + "повторите ввод.";
    }

    public Integer getY() {
        return y;
    }

    public void setY(Integer v) {
        y = v;
    }

    public Integer getAttack() {
        return attack;
    }

    public void setAttack(Integer v) {
        attack = v;
    }

    public Integer getArea() {
        return area;
    }

    public void setArea(Integer v) {
        area = v;
    }

    public Long getPopulation() {
        return population;
    }

    public void setPopulation(Long v) {
        population = v;
    }

    public Long getCoordinateId() {
        return coordinateId;
    }

    public void setCoordinateId(Long v) {
        coordinateId = v;
    }

    public java.util.List<Coordinates> getExistingCoordinates() {
        return service.existingCoordinates();
    }
}
