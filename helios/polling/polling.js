window.setInterval(() => {
    if (!document.hidden && !refreshPending) {
        refreshPending = true;
        refreshCreatures();
    }
}, 1500);
