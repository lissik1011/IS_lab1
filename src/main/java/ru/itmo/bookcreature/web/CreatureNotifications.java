package ru.itmo.bookcreature.web;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.faces.push.Push;
import jakarta.faces.push.PushContext;
import jakarta.inject.Inject;
import ru.itmo.bookcreature.service.CreatureChange;

@ApplicationScoped
public class CreatureNotifications {
    @Inject
    @Push(channel = "creatures")
    private PushContext channel;

    public void notifyClients(@Observes(during = TransactionPhase.AFTER_SUCCESS) CreatureChange change) {
        channel.send("changed");
    }
}
