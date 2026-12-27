package ru.itmo.bookcreature.web;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import ru.itmo.bookcreature.domain.*;
import ru.itmo.bookcreature.service.BookCreatureService;

@Named
@ViewScoped
public class EditorView implements Serializable {
    @Inject
    private BookCreatureService service;
    private Integer id, loadedId;
    private Long cityId, ringId, coordinateId;
    private BookCreature item = new BookCreature();
    private MagicCity city = new MagicCity();
    private Ring ring = new Ring();
    private String establishmentDate = "";
    private Integer y, attack, area;
    private Long population;

    public void load() {
        loadedId = id;
        refresh();
        if (item.getId() != null) {
            y = item.getY();
            attack = item.getAttackLevel();
            cityId = item.getCreatureLocation().getId();
            ringId = item.getRing().getId();
        }
    }

    public void refresh() {
        if (loadedId == null)
            return;
        BookCreature current = service.get(loadedId);
        item = current == null ? new BookCreature() : current;
        if (current == null)
            error("Объект не найден");
    }

    public String loadForEdit() {
        if (id == null)
            return "create?faces-redirect=true";
        load();
        return null;
    }

    public boolean isEditable() {
        return item.getId() != null || "/create.xhtml".equals(
            FacesContext.getCurrentInstance().getViewRoot().getViewId());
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
            BookCreature saved = service.save(item, cityId, ringId, coordinateId);
            if (item.getId() != null && !item.getId().equals(saved.getId())) {
                FacesContext context = FacesContext.getCurrentInstance();
                context.addMessage(null, new FacesMessage(
                    "Исходное существо удалено. Создано новое, ID " + saved.getId()));
                context.getExternalContext().getFlash().setKeepMessages(true);
            }
            return "index?faces-redirect=true";
        } catch (RuntimeException e) {
            error(readable(e));
            return null;
        }
    }

    public String remove() {
        try {
            service.delete(item.getId());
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
                establishmentDate == null || establishmentDate.isBlank()
                    ? null
                    : LocalDate.parse(establishmentDate.trim()).atStartOfDay(ZoneId.of("Europe/Moscow")));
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
                return "Дата основания: введите существующую дату в формате ГГГГ-ММ-ДД, "
                    + "например 2026-12-31";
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
