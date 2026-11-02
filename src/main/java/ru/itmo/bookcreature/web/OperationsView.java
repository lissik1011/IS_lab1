package ru.itmo.bookcreature.web;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.*;
import java.io.Serializable;
import java.util.*;
import ru.itmo.bookcreature.domain.BookCreature;
import ru.itmo.bookcreature.service.BookCreatureService;

@Named
@ViewScoped
public class OperationsView implements Serializable {
    @Inject
    private BookCreatureService service;
    private int threshold;
    private boolean deleted;
    private String result = "";

    public boolean isDeleted() {
        return deleted;
    }
    private List<BookCreature> items = List.of();

    public void minimum() {
        deleted = false;
        perform(() -> {
            BookCreature b = service.minimumType();
            items = b == null ? List.of() : List.of(b);
            result = b == null ? "Список пуст" : "Найден объект";
        });
    }

    public void count() {
        deleted = false;
        perform(() -> {
            items = service.attackGreater(threshold);
            result = "Количество: " + service.countAttackGreater(threshold);
        });
    }

    public void lighter() {
        deleted = false;
        perform(() -> {
            items = service.lighterRings(threshold);
            result = "Найдено: " + items.size();
        });
    }

    public void takeRings() {
        deleted = true;
        perform(() -> {
            items = service.takeHobbitRings();
            result = "Удалено хоббитов: " + items.size();
        });
    }

    public void destroy() {
        deleted = true;
        perform(() -> {
            items = service.destroyElfCities();
            result =
                "Города с правителями-эльфами удалены вместе с жителями. Удалено существ: " + items.size();
        });
    }

    private void perform(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            java.util.logging.Logger.getLogger(OperationsView.class.getName())
                .log(java.util.logging.Level.WARNING, "Ошибка специальной операции", e);
            result = "Операция не выполнена. Проверьте наличие SQL-функций и доступ к БД.";
            items = List.of();
        }
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int v) {
        threshold = v;
    }

    public String getResult() {
        return result;
    }

    public List<BookCreature> getItems() {
        return items;
    }
}
