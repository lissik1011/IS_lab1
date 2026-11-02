package ru.itmo.bookcreature.security;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.*;
import jakarta.servlet.http.HttpServletRequest;

@Named
@RequestScoped
public class LoginView {
    @Inject
    private Accounts accounts;
    private String username, password;

    public String login() {
        try {
            if (!accounts.authenticate(username, password)) {
                message("Неверный логин или пароль");
                return null;
            }
            HttpServletRequest r =
                (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
            r.getSession(true);
            r.changeSessionId();
            r.getSession().setAttribute("bookUser", username);
            return "index?faces-redirect=true";
        } finally {
            password = null;
        }
    }

    public String register() {
        try {
            if (!accounts.register(username, password)) {
                message("Этот логин уже занят");
                return null;
            }
            message("Регистрация завершена. Войдите в систему.");
            return null;
        } catch (IllegalArgumentException e) {
            message(e.getMessage());
            return null;
        } finally {
            password = null;
        }
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "login?faces-redirect=true";
    }

    private void message(String m) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(m));
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String v) {
        username = v;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String v) {
        password = v;
    }
}
