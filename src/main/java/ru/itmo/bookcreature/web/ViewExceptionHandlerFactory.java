package ru.itmo.bookcreature.web;

import jakarta.faces.FacesException;
import jakarta.faces.application.ViewExpiredException;
import jakarta.faces.context.ExceptionHandler;
import jakarta.faces.context.ExceptionHandlerFactory;
import jakarta.faces.context.ExceptionHandlerWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ExceptionQueuedEvent;
import java.io.IOException;
import java.util.Iterator;

/** A stale form must get a new view, without resubmitting its old operation. */
public class ViewExceptionHandlerFactory extends ExceptionHandlerFactory {
    public ViewExceptionHandlerFactory(ExceptionHandlerFactory wrapped) {
        super(wrapped);
    }

    @Override
    public ExceptionHandler getExceptionHandler() {
        return new ExceptionHandlerWrapper(getWrapped().getExceptionHandler()) {
            @Override
            public void handle() throws FacesException {
                Iterator<ExceptionQueuedEvent> events = getUnhandledExceptionQueuedEvents().iterator();
                while (events.hasNext()) {
                    Throwable error = events.next().getContext().getException();
                    while (error != null && !(error instanceof ViewExpiredException)) {
                        Throwable cause = error.getCause();
                        error = cause == error ? null : cause;
                    }
                    if (error instanceof ViewExpiredException) {
                        FacesContext context = FacesContext.getCurrentInstance();
                        if (context != null && !context.getExternalContext().isResponseCommitted()) {
                            try {
                                // Faces also generates a partial-response redirect for Ajax requests.
                                context.getExternalContext().redirect(
                                    context.getExternalContext().getRequestContextPath()
                                    + "/index.xhtml?expired=1");
                                events.remove();
                                return;
                            } catch (IOException e) {
                                throw new FacesException("Не удалось открыть новую страницу", e);
                            }
                        }
                    }
                }
                getWrapped().handle();
            }
        };
    }
}
