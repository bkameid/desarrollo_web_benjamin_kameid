/**
 * Buscador de Avistamientos y Evaluación con Fetch API
 * CC5002 - Tarea 4
 */

document.addEventListener("DOMContentLoaded", () => {
    const searchInput = document.getElementById("search-input");
    const searchForm = document.getElementById("search-form");
    const clearBtn = document.getElementById("clear-btn");
    const statusMsg = document.getElementById("status-msg");
    const resultsContainer = document.getElementById("results-container");

    // Modal elements
    const modal = document.getElementById("evaluar-modal");
    const modalClose = document.getElementById("modal-close");
    const modalCancelBtn = document.getElementById("modal-cancel-btn");
    const modalSubmitBtn = document.getElementById("modal-submit-btn");
    const modalAve = document.getElementById("modal-ave");
    const modalVoluntario = document.getElementById("modal-voluntario");
    const modalAvistamientoId = document.getElementById("modal-avistamiento-id");
    const modalNota = document.getElementById("modal-nota");
    const modalError = document.getElementById("modal-error");
    const ratingOpts = document.querySelectorAll(".rating-opt");

    let debounceTimer = null;
    let currentQuery = "";

    // Evita que Enter recargue la página: la búsqueda se realiza por fetch.
    searchForm.addEventListener("submit", (event) => {
        event.preventDefault();
    });

    let inputSearch = document.getElementById("search-input");
    let iconSearch = document.getElementById("search-icon");
    let matchSearch = document.getElementById("search-list");

    let populateMatchList = (matchList) => {
        if (!matchSearch) {
            console.error("No se encontró el elemento search-list");
            return;
        }

        if (!Array.isArray(matchList)) {
            console.error("La respuesta de búsqueda no es una lista:", matchList);
            matchSearch.hidden = true;
            return;
        }

        // delete previous childs
        while (matchSearch.firstChild) {
            matchSearch.removeChild(matchSearch.firstChild);
        }

        // if there are no matches, hide the search list
        if (matchList.length === 0) {
            matchSearch.hidden = true;
            statusMsg.innerHTML = "<p>No se encontraron avistamientos.</p>";
            document.getElementById("results-container").innerHTML = "";
            return;
        }

        for (const avistamiento of matchList) {
            const card = document.createElement("article");
            card.className = "avistamiento-card";

            const header = document.createElement("div");
            header.className = "card-header";

            const ave = document.createElement("h2");
            ave.textContent = avistamiento.ave || "Ave sin especificar";
            header.appendChild(ave);

            const nota = document.createElement("div");
            nota.className = "card-nota";
            nota.textContent = `Nota: ${avistamiento.nota || "-"}`;
            header.appendChild(nota);
            card.appendChild(header);

            const body = document.createElement("div");
            body.className = "card-body";

            const voluntario = document.createElement("p");
            voluntario.textContent = `Voluntario: ${avistamiento.voluntario || "Sin especificar"}`;
            body.appendChild(voluntario);

            const comuna = document.createElement("p");
            comuna.textContent = `Comuna: ${avistamiento.comuna || "Sin especificar"}`;
            body.appendChild(comuna);

            const lugar = document.createElement("p");
            lugar.textContent = `Lugar: ${avistamiento.lugar || "Sin especificar"}`;
            body.appendChild(lugar);

            const descripcion = document.createElement("p");
            descripcion.textContent = avistamiento.descripcion || "";
            body.appendChild(descripcion);
            card.appendChild(body);

            const footer = document.createElement("div");
            footer.className = "card-footer";
            const evaluarButton = document.createElement("button");
            evaluarButton.type = "button";
            evaluarButton.className = "btn-evaluar";
            evaluarButton.textContent = "Evaluar";
            evaluarButton.addEventListener("click", () => {
                abrirModal(
                    avistamiento.id,
                    avistamiento.ave,
                    avistamiento.voluntario
                );
            });
            footer.appendChild(evaluarButton);
            card.appendChild(footer);

            matchSearch.append(card);
        }

        statusMsg.innerHTML =
            `<p>Se encontraron <strong>${matchList.length}</strong> avistamiento(s).</p>`;
        document.getElementById("results-container").innerHTML = "";
        matchSearch.hidden = false;
    };

    let jqueryAJAX = (url) => {
    /*
        Advantages:
        1. Easy to use: jQuery simplifies a lot of the complexities of AJAX, making it easier to use, especially for beginners.
        2. Cross-browser compatibility: jQuery handles a lot of the cross-browser inconsistencies automatically, which can make your code simpler and more reliable.
        3. Strong community and resources: jQuery has been around for a long time and has a large community, which means there are many resources, tutorials, and third-party plugins available.

        Disadvantages:
        1. Additional dependency: jQuery is an additional library that you have to load into your project, which can increase the load time and complexity of your website.
        2. Overkill for simple projects: If all you're doing is AJAX, jQuery might be overkill. Modern browsers provide similar functionality natively through the Fetch API.
        3. Declining popularity: The need for jQuery is lessening as modern browsers continue to evolve and standardize, meaning fewer developers are learning or using jQuery.
        */
    $.ajax({
        url: url,
        type: "GET",
        success: (ajaxResponse) => {
        populateMatchList(ajaxResponse);
        },
        error: (error) => {
        console.error("Error:", error);
        },
    });
    };

    let xhrAJAX = (url) => {
    /*
        Advantages:
        1. Wide browser compatibility: XHR has been around for a long time and is supported in virtually all browsers, including older ones.
        2. Fine-grained control: XHR provides a lot of control over the AJAX request, allowing you to handle different events and stages of the request. 

        Disadvantages:
        1. Complex and verbose: Making an AJAX request with XHR requires more code and is more complex than using jQuery or the Fetch API.
        2. Manual JSON parsing: Unlike Fetch and jQuery, XHR doesn't automatically parse JSON responses to JavaScript objects. You have to do this manually.
    */

    let xhr = new XMLHttpRequest();

    xhr.open("GET", url, true);

    xhr.onreadystatechange = () => {
        if (xhr.readyState == 4 && xhr.status == 200) {
        let ajaxResponse = JSON.parse(xhr.responseText);
        populateMatchList(ajaxResponse);
        } else if (xhr.status != 200) {
        console.error("Error:", xhr.status, xhr.statusText);
        }
    };

    xhr.send();
    };

    let fetchAJAX = (url) => {
    /*
        Advantages:
        1. Simple and modern: The Fetch API provides a simpler, more powerful, and more flexible alternative to XHR.
        2. Promise-based: Fetch uses Promises, which can make your code cleaner and easier to understand, especially for complex, asynchronous operations.
        3. Automatic JSON parsing: Fetch can automatically parse JSON responses to JavaScript objects.

        Disadvantages:
        1. Browser compatibility: While most modern browsers support Fetch, it's not available in Internet Explorer and older versions of other browsers.
        2. No automatic request cancelation: Unlike XHR, Fetch doesn't provide a built-in way to cancel a request.
        3. Poor error handling: By default, Fetch only rejects a Promise on network failure, not on HTTP error status (like 404 or 500). 
        */
    fetch(url, {
        mode: "cors",
        credentials: "include",
    }) // 1 acceder al url
        .then((response) => {
        if (!response.ok) {
            throw new Error("Network response was not ok");
        }
        return response.json(); // 2 parseamos el response a un json
        })
        .then((ajaxResponse) => {
        populateMatchList(ajaxResponse); // 3 le pasamos la lista a populate...()
        })
        .catch((error) => {
        console.error(
            "There has been a problem with your fetch operation:",
            error
        );
        });
    };

    let ajaxMethod = "fetch";

    let ajaxHandlerMapper = {
    jquery: jqueryAJAX,
    xhr: xhrAJAX,
    fetch: fetchAJAX,
    };

    let handleAJAX = (event) => {
        let ajaxHandler = ajaxHandlerMapper[ajaxMethod];
        const query = encodeURIComponent(event.target.value);
        clearBtn.style.display = event.target.value.trim() ? "block" : "none";
        ajaxHandler(`${window.origin}/api/avistamientos/buscar?q=${query}`);
    };

    searchInput.addEventListener("input", handleAJAX);

    clearBtn.addEventListener("click", () => {
        searchInput.value = "";
        matchSearch.innerHTML = "";
        matchSearch.hidden = true;
        statusMsg.innerHTML =
            "<p>Comience a escribir para buscar avistamientos...</p>";
        clearBtn.style.display = "none";
        searchInput.focus();
        window.location.href = window.origin;
    });

    // -------------------------------------------------------------------------
    // Modal de Evaluación
    // -------------------------------------------------------------------------
    function abrirModal(id, ave, voluntario) {
        modalAvistamientoId.value = id;
        modalAve.textContent = ave || "No especificado";
        modalVoluntario.textContent = voluntario || "No especificado";
        modalNota.value = "";
        modalError.style.display = "none";
        modalSubmitBtn.disabled = true;

        ratingOpts.forEach(btn => btn.classList.remove("selected"));
        modal.style.display = "flex";
    }

    function cerrarModal() {
        modal.style.display = "none";
    }

    modalClose.addEventListener("click", cerrarModal);
    modalCancelBtn.addEventListener("click", cerrarModal);

    window.addEventListener("click", (e) => {
        if (e.target === modal) cerrarModal();
    });

    // Selección de nota (1 a 7)
    ratingOpts.forEach(btn => {
        btn.addEventListener("click", () => {
            ratingOpts.forEach(b => b.classList.remove("selected"));
            btn.classList.add("selected");
            const val = btn.getAttribute("data-val");
            modalNota.value = val;
            modalSubmitBtn.disabled = false;
            modalError.style.display = "none";
        });
    });

    // Envío asíncrono de la evaluación (POST)
    modalSubmitBtn.addEventListener("click", async () => {
        const id = modalAvistamientoId.value;
        const nota = parseInt(modalNota.value, 10);

        if (isNaN(nota) || nota < 1 || nota > 7) {
            modalError.textContent = "Por favor seleccione una nota válida entre 1 y 7.";
            modalError.style.display = "block";
            return;
        }

        modalSubmitBtn.disabled = true;
        modalSubmitBtn.textContent = "Guardando...";

        try {
            const response = await fetch(`/api/avistamientos/${id}/evaluar`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({ nota: nota })
            });

            const resData = await response.json();

            if (!response.ok || !resData.success) {
                throw new Error(resData.error || "Error al registrar la evaluación");
            }

            // Actualizar el promedio en tiempo real en la tarjeta correspondiente
            const notaElement = document.getElementById(`nota-val-${id}`);
            if (notaElement) {
                notaElement.textContent = resData.nuevoPromedio;
                // Efecto visual de actualización
                notaElement.style.color = "#26751a";
                setTimeout(() => { notaElement.style.color = ""; }, 1500);
            }

            cerrarModal();

        } catch (error) {
            console.error("Error al evaluar:", error);
            modalError.textContent = error.message || "Error al conectar con el servidor.";
            modalError.style.display = "block";
        } finally {
            modalSubmitBtn.disabled = false;
            modalSubmitBtn.textContent = "Guardar Evaluación";
        }
    });
});
