package ru.itmo.bookcreature.web;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import ru.itmo.bookcreature.domain.BookCreature;
import ru.itmo.bookcreature.service.BookCreatureService;

@Named
@ViewScoped
public class CreatureView implements Serializable {
    private static final long serialVersionUID = 1L;
    @Inject
    private BookCreatureService service;
    private Integer id;
    private int page;
    private String field = "name", filter = "";
    private boolean descending;
    private String sort = "id";

    public String getSort() {
        return sort;
    }

    public void setSort(String v) {
        sort = v;
    }
    private String message;

    public java.util.List<BookCreature> getItems() {
        return service.filtered(page, field, filter, sort, descending);
    }

    public long getTotal() {
        return service.filteredCount(field, filter);
    }

    public BookCreature getSelected() {
        return id != null && id > 0 ? service.get(id) : null;
    }

    public String lookup() {
        if (id == null || id <= 0) {
            message = "ID существа: укажите положительное целое число";
            return null;
        }
        if (service.get(id) == null) {
            message = "Объект не найден";
            return null;
        }
        return "details?faces-redirect=true&id=" + id;
    }

    public void delete(int target) {
        try {
            service.delete(target);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Объект удалён"));
        } catch (RuntimeException e) {
            FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
    }

    public int getPage() {
        return page;
    }

    public void next() {
        if ((page + 1) * 10 < getTotal())
            page++;
    }

    public void previous() {
        if (page > 0)
            page--;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer v) {
        id = v;
    }

    public String getMessage() {
        return message;
    }

    public void apply() {
        page = 0;
    }

    public void refresh() {
        long total = getTotal();
        if (page * 10 >= total)
            page = (int) Math.max(0, (total - 1) / 10);
    }

    public String getField() {
        return field;
    }

    public void setField(String v) {
        field = v;
    }

    public String getFilter() {
        return filter;
    }

    public void setFilter(String v) {
        filter = v;
    }

    public boolean isDescending() {
        return descending;
    }

    public void setDescending(boolean v) {
        descending = v;
    }
}
