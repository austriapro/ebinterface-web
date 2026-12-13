// Show the name of the selected file next to each file input.
// The handlers are attached here and not via inline "onchange" attributes, because the Content
// Security Policy of Wicket blocks inline event handlers.
(function () {
    function init() {
        var fileInputs = document.querySelectorAll(".inputFile");
        for (var i = 0; i < fileInputs.length; i++) {
            fileInputs[i].addEventListener("change", function (event) {
                var target = event.target;
                var label = target.parentElement.querySelector(".upload-label");
                if (label) {
                    label.textContent = target.files.length === 0 ? "Keine Datei ausgewählt" : target.files[0].name;
                }
            });
        }
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", init);
    } else {
        init();
    }
})();
