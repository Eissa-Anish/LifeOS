document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".delete-medicine-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!window.confirm("Delete this medicine AND all of its dose history? (Tip: Use Pause to keep history.)")) {
                event.preventDefault();
            }
        });
    });

    document.querySelectorAll(".delete-appt-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!window.confirm("Delete this doctor appointment?")) {
                event.preventDefault();
            }
        });
    });

    const alertBtn = document.getElementById("enableHealthAlertsBtn");
    if (alertBtn) {
        alertBtn.addEventListener("click", function () {
            const dueItems = Array.from(document.querySelectorAll("[data-due-now='true']")).map(function (el) {
                return el.getAttribute("data-time") + " — " + el.getAttribute("data-med-name");
            });

            if (!("Notification" in window)) {
                window.alert(dueItems.length > 0
                    ? "Due now:\n" + dueItems.join("\n")
                    : "No doses are currently due.");
                return;
            }

            Notification.requestPermission().then(function (permission) {
                if (permission === "granted") {
                    if (dueItems.length > 0) {
                        new Notification("LifeOS Health Reminder", {
                            body: "Due now: " + dueItems.join(", ")
                        });
                    } else {
                        new Notification("LifeOS Health", {
                            body: "Browser reminders enabled. No doses due right now."
                        });
                    }
                } else {
                    window.alert(dueItems.length > 0
                        ? "Due now:\n" + dueItems.join("\n")
                        : "No doses are currently due.");
                }
            });
        });
    }
});
