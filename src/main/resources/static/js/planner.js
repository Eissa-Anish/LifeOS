document.addEventListener("DOMContentLoaded", function () {
    const modal = document.getElementById("editTaskModal");
    const editForm = document.getElementById("editTaskForm");
    const titleInput = document.getElementById("edit-title");
    const descInput = document.getElementById("edit-description");
    const dueDateInput = document.getElementById("edit-due-date");
    const prioritySelect = document.getElementById("edit-priority");
    const closeBtn = document.getElementById("closeEditModal");
    const cancelBtn = document.getElementById("cancelEditModal");

    function openEditModal(button) {
        const id = button.getAttribute("data-id");
        const title = button.getAttribute("data-title") || "";
        const description = button.getAttribute("data-description") || "";
        const dueDate = button.getAttribute("data-duedate") || "";
        const priority = button.getAttribute("data-priority") || "MEDIUM";

        editForm.setAttribute("action", "/planner/tasks/" + id + "/update");
        titleInput.value = title;
        descInput.value = description;
        dueDateInput.value = dueDate;
        prioritySelect.value = priority;

        modal.classList.add("open");
        modal.setAttribute("aria-hidden", "false");
        titleInput.focus();
    }

    function closeEditModal() {
        modal.classList.remove("open");
        modal.setAttribute("aria-hidden", "true");
    }

    document.querySelectorAll(".btn-edit-task").forEach(function (btn) {
        btn.addEventListener("click", function () {
            openEditModal(btn);
        });
    });

    if (closeBtn) {
        closeBtn.addEventListener("click", closeEditModal);
    }
    if (cancelBtn) {
        cancelBtn.addEventListener("click", closeEditModal);
    }
    if (modal) {
        modal.addEventListener("click", function (event) {
            if (event.target === modal) {
                closeEditModal();
            }
        });
    }

    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape" && modal && modal.classList.contains("open")) {
            closeEditModal();
        }
    });

    document.querySelectorAll(".task-delete-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!window.confirm("Are you sure you want to delete this task?")) {
                event.preventDefault();
            }
        });
    });
});
