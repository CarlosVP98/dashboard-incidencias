const initialData = [
  { id: 1, title: "Impresora no responde en recepción", cat: "Hardware", prio: "Alta", status: "Abierta", date: "14/12/2026", desc: "Al enviar documentos desde el puesto 2 la cola se queda bloqueada." },
  { id: 2, title: "Error al iniciar sesión en ERP", cat: "Software", prio: "Alta", status: "En proceso", date: "15/12/2026", desc: "El usuario recibe error de credenciales tras actualizar la contraseña." },
  { id: 3, title: "WiFi lento en la sala de reuniones", cat: "Red", prio: "Media", status: "Abierta", date: "16/12/2026", desc: "La conexión cae de forma intermitente durante las videollamadas." },
  { id: 4, title: "Pantalla parpadea en puesto 4", cat: "Hardware", prio: "Baja", status: "Resuelta", date: "12/12/2026", desc: "Se sustituyó el cable DisplayPort defectuoso y se comprobó la señal." },
  { id: 5, title: "Actualizar paquete de ofimática", cat: "Software", prio: "Media", status: "En proceso", date: "17/12/2026", desc: "Instalando la última versión en los equipos del departamento técnico." }
];

let incidents = [...initialData];
let selectedId = null;
let mode = "new"; // "new" (2.0) o "old" (Original)

// Referencias del DOM
const tbody = document.getElementById("inc-table-body");
const emptyTableMsg = document.getElementById("empty-table-msg");
const searchInput = document.getElementById("search-input");
const filterStatus = document.getElementById("filter-status");
const activeFiltersBar = document.getElementById("active-filters-bar");

const detailEmpty = document.getElementById("detail-empty");
const detailContent = document.getElementById("detail-content");
const statusSelect = document.getElementById("status-select");
const actionHelpMsg = document.getElementById("action-help-msg");

const toast = document.getElementById("toast");
const versionBadge = document.getElementById("version-badge");
const btnModeNew = document.getElementById("btn-mode-new");
const btnModeOld = document.getElementById("btn-mode-old");

// Modal
const modalOverlay = document.getElementById("modal-overlay");
const newIncForm = document.getElementById("new-inc-form");
const formErrorSummary = document.getElementById("form-error-summary");

function showToast(message) {
  toast.textContent = message;
  toast.classList.remove("hidden");
  setTimeout(() => toast.classList.add("hidden"), 3000);
}

function renderStats() {
  document.getElementById("stat-total").textContent = incidents.length;
  document.getElementById("stat-open").textContent = incidents.filter(i => i.status === "Abierta").length;
  document.getElementById("stat-progress").textContent = incidents.filter(i => i.status === "En proceso").length;
  document.getElementById("stat-resolved").textContent = incidents.filter(i => i.status === "Resuelta").length;
}

function renderActiveFilters() {
  activeFiltersBar.innerHTML = "";
  if (mode === "old") return; // En la versión original no había indicador visible

  const query = searchInput.value.trim();
  const status = filterStatus.value;

  if (!query && status === "Todas") return;

  const label = document.createElement("span");
  label.className = "text-xs font-semibold text-slate-500 mr-1";
  label.textContent = "Filtros activos:";
  activeFiltersBar.appendChild(label);

  if (query) {
    const chip = createChip(`Texto: "${query}"`, () => {
      searchInput.value = "";
      render();
    });
    activeFiltersBar.appendChild(chip);
  }

  if (status !== "Todas") {
    const chip = createChip(`Estado: ${status}`, () => {
      filterStatus.value = "Todas";
      render();
    });
    activeFiltersBar.appendChild(chip);
  }
}

function createChip(text, onRemove) {
  const chip = document.createElement("span");
  chip.className = "inline-flex items-center gap-1.5 bg-indigo-50 text-indigo-700 border border-indigo-200 text-xs font-semibold px-2.5 py-1 rounded-full";
  chip.textContent = text;

  const btn = document.createElement("button");
  btn.type = "button";
  btn.className = "hover:text-indigo-950 font-bold leading-none";
  btn.setAttribute("aria-label", `Quitar filtro ${text}`);
  btn.innerHTML = "&times;";
  btn.addEventListener("click", onRemove);

  chip.appendChild(btn);
  return chip;
}

function renderStatusCell(status) {
  if (mode === "old") {
    // Símbolos originales que podían fallar en Windows
    if (status === "Abierta") return `<span class="old-symbol-abierta">●</span>`;
    if (status === "En proceso") return `<span class="old-symbol-proceso">◐</span>`;
    return `<span class="old-symbol-resuelta">✔</span>`;
  }

  // Rediseño 2.0: Badge accesible con icono + texto completo + color
  if (status === "Abierta") {
    return `<span class="status-badge status-abierta"><span aria-hidden="true">!</span> Abierta</span>`;
  }
  if (status === "En proceso") {
    return `<span class="status-badge status-en-proceso"><span aria-hidden="true">↻</span> En proceso</span>`;
  }
  return `<span class="status-badge status-resuelta"><span aria-hidden="true">✓</span> Resuelta</span>`;
}

function renderTable() {
  const query = searchInput.value.trim().toLowerCase();
  const statusFilter = filterStatus.value;

  const filtered = incidents.filter(inc => {
    const matchesText = !query || inc.title.toLowerCase().includes(query) || inc.cat.toLowerCase().includes(query);
    const matchesStatus = statusFilter === "Todas" || inc.status === statusFilter;
    return matchesText && matchesStatus;
  });

  tbody.innerHTML = "";
  emptyTableMsg.classList.toggle("hidden", filtered.length > 0);

  filtered.forEach(inc => {
    const tr = document.createElement("tr");
    tr.className = `cursor-pointer hover:bg-slate-50 transition ${inc.id === selectedId ? "row-selected" : ""}`;
    tr.setAttribute("tabindex", "0");
    tr.innerHTML = `
      <td class="px-4 py-3 font-mono text-xs text-slate-500">#${inc.id}</td>
      <td class="px-4 py-3 font-medium text-slate-900">${inc.title}</td>
      <td class="px-4 py-3 text-slate-600">${inc.cat}</td>
      <td class="px-4 py-3 text-slate-600">${inc.prio}</td>
      <td class="px-4 py-3">${renderStatusCell(inc.status)}</td>
    `;
    const selectRow = () => {
      selectedId = inc.id;
      actionHelpMsg.classList.add("hidden");
      render();
    };
    tr.addEventListener("click", selectRow);
    tr.addEventListener("keydown", e => {
      if (e.key === "Enter" || e.key === " ") {
        e.preventDefault();
        selectRow();
      }
    });
    tbody.appendChild(tr);
  });
}

function renderDetail() {
  const selected = incidents.find(i => i.id === selectedId);

  if (!selected) {
    detailContent.classList.add("hidden");
    detailEmpty.classList.remove("hidden");
    if (mode === "old") {
      detailEmpty.innerHTML = `
        <p><strong>Título:</strong> —</p>
        <p><strong>Categoría:</strong> —</p>
        <p><strong>Prioridad:</strong> —</p>
        <p><strong>Descripción:</strong> —</p>
      `;
    } else {
      detailEmpty.innerHTML = `
        <div class="bg-slate-50 border border-dashed border-slate-300 rounded-lg p-4 text-center">
          <p class="font-semibold text-slate-700">Ninguna incidencia seleccionada</p>
          <p class="text-xs text-slate-500 mt-1">Selecciona una incidencia de la tabla para ver sus datos y actualizar su estado.</p>
        </div>
      `;
    }
    return;
  }

  detailEmpty.classList.add("hidden");
  detailContent.classList.remove("hidden");
  document.getElementById("det-title").textContent = selected.title;
  document.getElementById("det-cat").textContent = selected.cat;
  document.getElementById("det-prio").textContent = selected.prio;
  document.getElementById("det-date").textContent = selected.date;
  document.getElementById("det-desc").textContent = selected.desc;
  statusSelect.value = selected.status;
}

function render() {
  renderStats();
  renderActiveFilters();
  renderTable();
  renderDetail();
}

// Cambio de modo (Antes / Después)
btnModeNew.addEventListener("click", () => {
  mode = "new";
  btnModeNew.className = "px-3 py-1.5 text-xs font-semibold rounded-md bg-white text-indigo-700 shadow-sm transition";
  btnModeOld.className = "px-3 py-1.5 text-xs font-semibold rounded-md text-slate-600 hover:text-slate-900 transition";
  versionBadge.textContent = "2.0 Rediseño";
  versionBadge.className = "ml-2 text-xs font-semibold px-2 py-0.5 rounded-full bg-indigo-100 text-indigo-700";
  actionHelpMsg.classList.add("hidden");
  render();
});

btnModeOld.addEventListener("click", () => {
  mode = "old";
  btnModeOld.className = "px-3 py-1.5 text-xs font-semibold rounded-md bg-white text-slate-900 shadow-sm transition";
  btnModeNew.className = "px-3 py-1.5 text-xs font-semibold rounded-md text-slate-600 hover:text-slate-900 transition";
  versionBadge.textContent = "Original (Antes)";
  versionBadge.className = "ml-2 text-xs font-semibold px-2 py-0.5 rounded-full bg-slate-200 text-slate-700";
  actionHelpMsg.classList.add("hidden");
  render();
});

// Eventos de filtros
searchInput.addEventListener("input", render);
filterStatus.addEventListener("change", render);
document.getElementById("btn-clear-filters").addEventListener("click", () => {
  searchInput.value = "";
  filterStatus.value = "Todas";
  render();
});

// Aplicar cambio de estado
document.getElementById("btn-apply-status").addEventListener("click", () => {
  if (selectedId === null) {
    if (mode === "new") {
      actionHelpMsg.classList.remove("hidden");
    }
    return;
  }
  const inc = incidents.find(i => i.id === selectedId);
  if (inc) {
    inc.status = statusSelect.value;
    actionHelpMsg.classList.add("hidden");
    render();
    showToast(`Estado de la incidencia #${inc.id} actualizado a "${inc.status}".`);
  }
});

// Modal Nueva Incidencia
const openModal = () => {
  formErrorSummary.classList.add("hidden");
  formErrorSummary.innerHTML = "";
  newIncForm.reset();
  ["inp-title", "inp-cat", "inp-prio", "inp-desc"].forEach(id => {
    document.getElementById(id).classList.remove("input-error");
  });
  modalOverlay.classList.remove("hidden");
  document.getElementById("inp-title").focus();
};
const closeModal = () => modalOverlay.classList.add("hidden");

document.getElementById("btn-new-inc").addEventListener("click", openModal);
document.getElementById("btn-close-modal").addEventListener("click", closeModal);
document.getElementById("btn-cancel-modal").addEventListener("click", closeModal);

newIncForm.addEventListener("submit", e => {
  e.preventDefault();
  const titleEl = document.getElementById("inp-title");
  const catEl = document.getElementById("inp-cat");
  const prioEl = document.getElementById("inp-prio");
  const descEl = document.getElementById("inp-desc");

  const errors = [];
  if (!titleEl.value.trim()) { errors.push("El título es obligatorio."); titleEl.classList.add("input-error"); } else { titleEl.classList.remove("input-error"); }
  if (!catEl.value) { errors.push("Selecciona una categoría."); catEl.classList.add("input-error"); } else { catEl.classList.remove("input-error"); }
  if (!prioEl.value) { errors.push("Selecciona una prioridad."); prioEl.classList.add("input-error"); } else { prioEl.classList.remove("input-error"); }
  if (!descEl.value.trim()) { errors.push("La descripción es obligatoria."); descEl.classList.add("input-error"); } else { descEl.classList.remove("input-error"); }

  if (errors.length > 0) {
    formErrorSummary.classList.remove("hidden");
    formErrorSummary.innerHTML = `<strong>Corrige los siguientes campos:</strong><ul class="list-disc pl-5 mt-1">${errors.map(err => `<li>${err}</li>`).join("")}</ul>`;
    return;
  }

  const newId = incidents.length > 0 ? Math.max(...incidents.map(i => i.id)) + 1 : 1;
  const today = new Date().toLocaleDateString("es-ES");
  incidents.unshift({
    id: newId,
    title: titleEl.value.trim(),
    cat: catEl.value,
    prio: prioEl.value,
    status: "Abierta",
    date: today,
    desc: descEl.value.trim()
  });

  selectedId = newId;
  closeModal();
  render();
  showToast(`Incidencia #${newId} creada correctamente.`);
});

// Inicializar
render();
