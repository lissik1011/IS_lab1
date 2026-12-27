let refreshPending = false;

function refreshCreatures() {
    document.getElementById("updates:refresh").click();
}

function refreshEvent(event) {
    if (event.status === "begin") {
        refreshPending = true;
    } else if (event.status === "success") {
        refreshPending = false;
        document.getElementById("updateStatus").textContent = "";
    }
}

function refreshError() {
    refreshPending = false;
    updatesClosed();
}

function updatesClosed() {
    document.getElementById("updateStatus").textContent =
        "Автообновление недоступно. Данные можно обновить кнопкой.";
}
