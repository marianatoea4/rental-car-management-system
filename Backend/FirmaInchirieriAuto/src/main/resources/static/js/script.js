document.addEventListener("DOMContentLoaded", function () {
    const form = document.querySelector("form");
    form.addEventListener("submit", function (e) {
        const email = form.querySelector("[name='email']").value;
        const parola = form.querySelector("[name='parola']").value;

        if (!email.includes("@")) {
            alert("Te rugăm să introduci o adresă de email validă.");
            e.preventDefault();
        } else if (parola.length < 3) {
            alert("Parola trebuie să aibă minim 3 caractere.");
            e.preventDefault();
        }
    });
});
