/**
 * Buscador de Avistamientos con Llamadas Asincronas (Fetch API)
 * CC5002 - Tarea 4
 * Benjamin Kameid
 */

document.addEventListener("DOMContentLoaded", () => {
    // Referencias al DOM
    const searchInput = document.getElementById("search-input");
    const clearBtn = document.getElementById("clear-btn");
    const statusMsgContainer = document.getElementById("status-msg-container");
    const resultsGrid = document.getElementById("results-grid");

    // Referencias del Modal de Evaluacion
    const modal = document.getElementById("evaluar-modal");
    const modalCloseBtn = document.getElementById("modal-close-btn");
    const modalCancelBtn = document.getElementById("modal-cancel-btn");
    const modalSubmitBtn = document.getElementById("modal-submit-btn");
    const modalForm = document.getElementById("evaluar-form");
    const modalAveNombre = document.getElementById("modal-ave-nombre");
    const modalVoluntario = document.getElementById("modal-voluntario");
    const modalAvistamientoId = document.getElementById("modal-avistamiento-id");
    const modalNotaSelect = document.getElementById("modal-nota-select");
    const modalFeedback = document.getElementById("modal-feedback");
    const ratingButtons = document.querySelectorAll(".rating-btn");

    // Estado interno
    let debounceTimer = null;
    let currentQuery = "";
    let lastSearchResults = [];

    // -------------------------------------------------------------------------
    // Funciones de Utilidad
    // -------------------------------------------------------------------------

    /**
     * Escapa caracteres especiales de HTML para prevenir inyecciones XSS.
     */
    function escapeHtml(str) {
        if (!str) return "";
        return String(str)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#039;");
    }

    /**
     * Normaliza un texto removiendo diacriticos (tildes, acentos) para comparacion.
     */
    function normalizeDiacritics(str) {
        return (str || "")
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .toLowerCase();
    }

    /**
     * Destaca en el texto original todas las ocurrencias del patron buscado usando <mark>,
     * siendo insensible a mayusculas/minusculas y a tildes/acentos.
     */
    function highlightMatch(text, pattern) {
        if (!text) return "";
        if (!pattern || pattern.trim() === "") {
            return escapeHtml(text);
        }

        const normText = normalizeDiacritics(text);
        const normPattern = normalizeDiacritics(pattern.trim());

        if (normPattern.length === 0) {
            return escapeHtml(text);
        }

        let result = "";
        let lastIndex = 0;
        let matchIndex = normText.indexOf(normPattern, lastIndex);

        while (matchIndex !== -1) {
            // Segmento antes de la coincidencia
            result += escapeHtml(text.substring(lastIndex, matchIndex));
            // Segmento coincidente envuelto en <mark>
            const matchedSegment = text.substring(matchIndex, matchIndex + normPattern.length);
            result += `<mark>${escapeHtml(matchedSegment)}</mark>`;

            lastIndex = matchIndex + normPattern.length;
            matchIndex = normText.indexOf(normPattern, lastIndex);
        }

        // Resto del texto
        result += escapeHtml(text.substring(lastIndex));
        return result;
    }

    /**
     * Muestra un mensaje flotante (toast) informativo.
     */
    function showToast(message, type = "success") {
        let container = document.getElementById("toast-container");
        if (!container) {
            container = document.createElement("div");
            container.id = "toast-container";
            container.className = "toast-container";
            document.body.appendChild(container);
        }

        const toast = document.createElement("div");
        toast.className = `toast toast-${type}`;
        toast.setAttribute("role", "status");
        toast.textContent = message;

        container.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = "0";
            toast.style.transform = "translateY(10px)";
            toast.style.transition = "all 0.3s ease-out";
            setTimeout(() => {
                if (toast.parentNode) {
                    toast.parentNode.removeChild(toast);
                }
            }, 300);
        }, 3500);
    }

    // -------------------------------------------------------------------------
    // Logica de Busqueda Asincrona
    // -------------------------------------------------------------------------

    /**
     * Realiza la llamada asincrona GET via Fetch API al backend de Spring Boot.
     */
    async function performSearch(term) {
        const cleanTerm = (term || "").trim();

        if (cleanTerm === "") {
            // Input vacio: limpiamos resultados
            clearBtn.hidden = true;
            resultsGrid.innerHTML = "";
            statusMsgContainer.innerHTML = '<p class="status-initial">Escriba en el buscador para encontrar avistamientos.</p>';
            lastSearchResults = [];
            return;
        }

        clearBtn.hidden = false;
        statusMsgContainer.innerHTML = '<p class="status-loading">Buscando avistamientos...</p>';

        try {
            const url = `/api/avistamientos/buscar?q=${encodeURIComponent(cleanTerm)}`;
            const response = await fetch(url, {
                method: "GET",
                headers: {
                    "Accept": "application/json"
                }
            });

            if (!response.ok) {
                throw new Error(`Error en el servidor: HTTP ${response.status}`);
            }

            const data = await response.json();
            const list = data.data || [];
            lastSearchResults = list;

            renderResults(list, cleanTerm);
        } catch (error) {
            console.error("Error al buscar avistamientos:", error);
            statusMsgContainer.innerHTML = '<p class="status-no-results">Ocurrió un error al realizar la búsqueda. Por favor intente nuevamente.</p>';
            resultsGrid.innerHTML = "";
        }
    }

    /**
     * Renderiza las tarjetas de avistamientos encontrados con el texto resaltado.
     */
    function renderResults(list, pattern) {
        resultsGrid.innerHTML = "";

        if (list.length === 0) {
            // [0.2 punto] Mensaje apropiado cuando no hay resultados
            statusMsgContainer.innerHTML = `<div class="status-no-results">No se encontraron avistamientos que coincidan con la búsqueda "${escapeHtml(pattern)}".</div>`;
            return;
        }

        const countText = list.length === 1 ? "1 avistamiento encontrado" : `${list.length} avistamientos encontrados`;
        statusMsgContainer.innerHTML = `<p class="status-loading" style="color: #26751a;">${countText}</p>`;

        list.forEach((item) => {
            const card = document.createElement("article");
            card.className = "sighting-card";
            card.id = `card-sighting-${item.id}`;

            // Resaltar coincidencias en ave, voluntario y comuna
            const highlightedAve = highlightMatch(item.ave, pattern);
            const highlightedVoluntario = highlightMatch(item.voluntario, pattern);
            const highlightedComuna = highlightMatch(item.comuna, pattern);
            const formattedDate = escapeHtml(item.fecha);

            // Imagen
            let imageHtml = "";
            if (item.rutaArchivo) {
                imageHtml = `<img src="/${escapeHtml(item.rutaArchivo)}" alt="${escapeHtml(item.ave)}" loading="lazy">`;
            } else {
                imageHtml = `<span class="card-placeholder" aria-hidden="true">&#128038;</span>`;
            }

            // Nota
            const tieneNota = item.promedioTexto && item.promedioTexto !== "-";
            const pillClass = tieneNota ? "nota-pill" : "nota-pill no-eval";
            const notaTexto = escapeHtml(item.promedioTexto || "-");

            card.innerHTML = `
                <div class="card-image-box">
                    ${imageHtml}
                </div>
                <div class="card-body">
                    <h2 class="card-title">${highlightedAve}</h2>
                    <ul class="card-info-list">
                        <li class="card-info-item">
                            <span class="info-label">Voluntario:</span>
                            <span class="info-val">${highlightedVoluntario}</span>
                        </li>
                        <li class="card-info-item">
                            <span class="info-label">Día:</span>
                            <span class="info-val">${formattedDate}</span>
                        </li>
                        <li class="card-info-item">
                            <span class="info-label">Comuna:</span>
                            <span class="info-val">${highlightedComuna}</span>
                        </li>
                    </ul>
                </div>
                <div class="card-rating-section">
                    <div class="rating-display">
                        <span>Nota:</span>
                        <span class="${pillClass}" id="nota-val-${item.id}">${notaTexto}</span>
                    </div>
                    <button type="button" class="btn-evaluar" 
                            data-id="${item.id}" 
                            data-ave="${escapeHtml(item.ave)}" 
                            data-voluntario="${escapeHtml(item.voluntario)}"
                            aria-label="Evaluar avistamiento de ${escapeHtml(item.ave)}">
                        Evaluar
                    </button>
                </div>
            `;

            resultsGrid.appendChild(card);
        });

        // Asignar eventos de clic a todos los botones "Evaluar"
        document.querySelectorAll(".btn-evaluar").forEach((btn) => {
            btn.addEventListener("click", () => {
                const id = btn.getAttribute("data-id");
                const ave = btn.getAttribute("data-ave");
                const vol = btn.getAttribute("data-voluntario");
                openEvaluarModal(id, ave, vol);
            });
        });
    }

    // -------------------------------------------------------------------------
    // Eventos del Input de Busqueda (Automatico con Debounce)
    // -------------------------------------------------------------------------

    searchInput.addEventListener("input", (e) => {
        const val = e.target.value;
        currentQuery = val;

        if (debounceTimer) {
            clearTimeout(debounceTimer);
        }

        // Espera 250ms tras dejar de teclear para realizar la busqueda asincrona
        debounceTimer = setTimeout(() => {
            performSearch(val);
        }, 250);
    });

    clearBtn.addEventListener("click", () => {
        searchInput.value = "";
        currentQuery = "";
        searchInput.focus();
        performSearch("");
    });

    // -------------------------------------------------------------------------
    // Modal de Evaluacion y Calificacion (Notas 1 a 7)
    // -------------------------------------------------------------------------

    function openEvaluarModal(avistamientoId, aveNombre, voluntarioNombre) {
        modalAvistamientoId.value = avistamientoId;
        modalAveNombre.textContent = aveNombre;
        modalVoluntario.textContent = voluntarioNombre;

        // Resetear selecciones
        modalNotaSelect.value = "7";
        ratingButtons.forEach((b) => b.classList.remove("selected"));
        // Seleccionar por defecto boton 7
        const defaultBtn = document.querySelector('.rating-btn[data-value="7"]');
        if (defaultBtn) defaultBtn.classList.add("selected");

        modalFeedback.style.display = "none";
        modalFeedback.textContent = "";
        modalFeedback.className = "modal-feedback";
        modalSubmitBtn.disabled = false;
        modalSubmitBtn.textContent = "Guardar Nota";

        modal.hidden = false;
        modalNotaSelect.focus();
    }

    function closeEvaluarModal() {
        modal.hidden = true;
    }

    modalCloseBtn.addEventListener("click", closeEvaluarModal);
    modalCancelBtn.addEventListener("click", closeEvaluarModal);

    // Cerrar con clic en el fondo oscuro
    modal.addEventListener("click", (e) => {
        if (e.target === modal) {
            closeEvaluarModal();
        }
    });

    // Cerrar con tecla Escape
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape" && !modal.hidden) {
            closeEvaluarModal();
        }
    });

    // Manejar seleccion mediante botones numericos (1 a 7)
    ratingButtons.forEach((btn) => {
        btn.addEventListener("click", () => {
            ratingButtons.forEach((b) => b.classList.remove("selected"));
            btn.classList.add("selected");
            const val = btn.getAttribute("data-value");
            modalNotaSelect.value = val;
        });
    });

    // Sincronizar select con los botones
    modalNotaSelect.addEventListener("change", () => {
        const selectedVal = modalNotaSelect.value;
        ratingButtons.forEach((btn) => {
            if (btn.getAttribute("data-value") === selectedVal) {
                btn.classList.add("selected");
            } else {
                btn.classList.remove("selected");
            }
        });
    });

    // Envio asincrono de la nueva nota (POST via Fetch API)
    modalForm.addEventListener("submit", async (e) => {
        e.preventDefault();

        const avistamientoId = modalAvistamientoId.value;
        const rawNota = modalNotaSelect.value;
        const notaEntera = parseInt(rawNota, 10);

        // [1 punto] Validar en cliente que sea numero entero entre 1 y 7
        if (isNaN(notaEntera) || !Number.isInteger(notaEntera) || notaEntera < 1 || notaEntera > 7) {
            modalFeedback.textContent = "Por favor seleccione una nota válida entre 1 y 7.";
            modalFeedback.className = "modal-feedback error";
            modalFeedback.style.display = "block";
            return;
        }

        modalSubmitBtn.disabled = true;
        modalSubmitBtn.textContent = "Guardando...";
        modalFeedback.style.display = "none";

        try {
            const url = `/api/avistamientos/${avistamientoId}/evaluar`;
            const response = await fetch(url, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({ nota: notaEntera })
            });

            const data = await response.json();

            if (!response.ok || !data.success) {
                throw new Error(data.message || `Error del servidor (código ${response.status})`);
            }

            // [0.5 punto] Recalcular y actualizar la nota promedio en la interfaz del usuario
            const notaPill = document.getElementById(`nota-val-${avistamientoId}`);
            if (notaPill) {
                notaPill.textContent = data.promedioTexto;
                notaPill.className = "nota-pill"; // remueve 'no-eval' si la tenia
            }

            closeEvaluarModal();
            showToast(`¡Nota ${notaEntera} registrada con éxito! Nuevo promedio: ${data.promedioTexto}`, "success");
        } catch (error) {
            console.error("Error al registrar nota:", error);
            modalFeedback.textContent = error.message || "Error al registrar la nota.";
            modalFeedback.className = "modal-feedback error";
            modalFeedback.style.display = "block";
            modalSubmitBtn.disabled = false;
            modalSubmitBtn.textContent = "Guardar Nota";
        }
    });
});
