package ru.itmo.bookcreature.security;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter("/*")
public class LoginFilter implements Filter {
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
        throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) request;
        HttpServletResponse out = (HttpServletResponse) response;
        String path = r.getRequestURI().substring(r.getContextPath().length());
        if (path.equals("/login.xhtml") || path.startsWith("/jakarta.faces.resource/")
            || path.startsWith("/javax.faces.resource/")
            || (r.getSession(false) != null && r.getSession(false).getAttribute("bookUser") != null)) {
            chain.doFilter(request, response);
            return;
        }
        String url = r.getContextPath() + "/login.xhtml";
        if ("partial/ajax".equals(r.getHeader("Faces-Request"))) {
            out.setContentType("text/xml;charset=UTF-8");
            out.setHeader("Cache-Control", "no-store");
            out.getWriter().write(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?><partial-response><redirect url=\"" + url
                + "\"/></partial-response>");
        } else
            out.sendRedirect(url);
    }
}
