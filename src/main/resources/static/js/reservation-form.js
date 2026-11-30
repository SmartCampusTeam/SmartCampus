// src/main/resources/static/js/reservation-form.js
document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector("[data-reservation-form]");
    if (!form) return;

    form.addEventListener("submit", (event) => {
        const debut = form.querySelector("#heureDebut").value;
        const fin = form.querySelector("#heureFin").value;

        if (debut && fin && fin <= debut) {
            event.preventDefault();
            alert("L'heure de fin doit être après l'heure de début.");
        }
    });
});