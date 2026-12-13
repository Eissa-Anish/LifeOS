document.addEventListener("DOMContentLoaded", function () {
    function setupModal(modalId, openBtnId, closeBtnId, cancelBtnId, focusId) {
        const modal = document.getElementById(modalId);
        if (!modal) return null;

        const openBtn = openBtnId ? document.getElementById(openBtnId) : null;
        const closeBtn = closeBtnId ? document.getElementById(closeBtnId) : null;
        const cancelBtn = cancelBtnId ? document.getElementById(cancelBtnId) : null;

        function open() {
            modal.classList.add("open");
            modal.setAttribute("aria-hidden", "false");
            if (focusId) {
                const el = document.getElementById(focusId);
                if (el) el.focus();
            }
        }

        function close() {
            modal.classList.remove("open");
            modal.setAttribute("aria-hidden", "true");
        }

        if (openBtn) openBtn.addEventListener("click", open);
        if (closeBtn) closeBtn.addEventListener("click", close);
        if (cancelBtn) cancelBtn.addEventListener("click", close);

        modal.addEventListener("click", function (event) {
            if (event.target === modal) close();
        });

        return { open, close, modal };
    }

    const addSpace = setupModal("addSpaceModal", "openAddSpaceBtn", "closeAddSpaceModal", "cancelAddSpaceModal", "new-space-name");
    const editSpace = setupModal("editSpaceModal", "openEditSpaceBtn", "closeEditSpaceModal", "cancelEditSpaceModal", "edit-space-name");
    const editItem = setupModal("editSpaceItemModal", null, "closeEditSpaceItemModal", "cancelEditSpaceItemModal", "edit-item-title");

    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape") {
            [addSpace, editSpace, editItem].forEach(function (m) {
                if (m && m.modal.classList.contains("open")) m.close();
            });
        }
    });

    const editItemForm = document.getElementById("editSpaceItemForm");
    const editItemTitle = document.getElementById("edit-item-title");
    const editItemContent = document.getElementById("edit-item-content");

    document.querySelectorAll(".btn-edit-space-item").forEach(function (btn) {
        btn.addEventListener("click", function () {
            if (!editItem || !editItemForm) return;
            const spaceId = btn.getAttribute("data-space-id");
            const itemId = btn.getAttribute("data-item-id");
            editItemForm.setAttribute("action", "/spaces/" + spaceId + "/items/" + itemId + "/update");
            editItemTitle.value = btn.getAttribute("data-title") || "";
            editItemContent.value = btn.getAttribute("data-content") || "";
            editItem.open();
        });
    });

    document.querySelectorAll(".delete-space-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!window.confirm("Delete this space? All items inside this space will also be permanently deleted.")) {
                event.preventDefault();
            }
        });
    });

    document.querySelectorAll(".delete-space-item-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!window.confirm("Delete this item?")) {
                event.preventDefault();
            }
        });
    });
});
