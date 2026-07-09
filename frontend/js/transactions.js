requireAuth();

document.getElementById("logoutBtn").addEventListener("click", () => {
  clearSession();
  window.location.href = "index.html";
});

const modalOverlay = document.getElementById("modalOverlay");
const transactionForm = document.getElementById("transactionForm");
const modalError = document.getElementById("modalError");

let categories = [];

async function loadCategories() {
  categories = await apiRequest("/categories");

  const filterSelect = document.getElementById("filterCategory");
  const formSelect = document.getElementById("category");

  filterSelect.innerHTML = '<option value="">All categories</option>';
  formSelect.innerHTML = "";

  categories.forEach((c) => {
    filterSelect.innerHTML += `<option value="${c.id}">${c.name}</option>`;
    formSelect.innerHTML += `<option value="${c.id}">${c.name}</option>`;
  });

  renderCategoryList();
}

function renderCategoryList() {
  const list = document.getElementById("categoryList");
  list.innerHTML = "";

  if (categories.length === 0) {
    list.innerHTML = `<span style="color: var(--muted); font-size: 13px;">No categories yet — add one above.</span>`;
    return;
  }

  categories.forEach((c) => {
    const chip = document.createElement("span");
    chip.className = `badge ${c.type.toLowerCase()}`;
    chip.style.display = "inline-flex";
    chip.style.alignItems = "center";
    chip.style.gap = "6px";
    chip.innerHTML = `${c.name} ${c.shared ? "" : `<button style="border:none;background:none;cursor:pointer;color:inherit;font-weight:bold;" onclick="deleteCategory(${c.id})">×</button>`}`;
    list.appendChild(chip);
  });
}

document.getElementById("addCategoryBtn").addEventListener("click", async () => {
  const errorEl = document.getElementById("categoryError");
  errorEl.textContent = "";

  const name = document.getElementById("newCategoryName").value.trim();
  const type = document.getElementById("newCategoryType").value;

  if (!name) {
    errorEl.textContent = "Please enter a category name.";
    return;
  }

  try {
    await apiRequest("/categories", { method: "POST", body: { name, type } });
    document.getElementById("newCategoryName").value = "";
    await loadCategories();
  } catch (err) {
    errorEl.textContent = err.message;
  }
});

window.deleteCategory = async function (id) {
  if (!confirm("Delete this category?")) return;
  try {
    await apiRequest(`/categories/${id}`, { method: "DELETE" });
    await loadCategories();
  } catch (err) {
    alert(err.message);
  }
};

function buildQuery() {
  const params = new URLSearchParams();
  const type = document.getElementById("filterType").value;
  const category = document.getElementById("filterCategory").value;
  const from = document.getElementById("filterFrom").value;
  const to = document.getElementById("filterTo").value;

  if (type) params.append("type", type);
  if (category) params.append("categoryId", category);
  if (from) params.append("from", from);
  if (to) params.append("to", to);

  return params.toString();
}

async function loadTransactions() {
  const query = buildQuery();
  const transactions = await apiRequest(`/transactions${query ? "?" + query : ""}`);
  renderRows(transactions);
}

function renderRows(transactions) {
  const tbody = document.getElementById("transactionRows");
  tbody.innerHTML = "";

  if (transactions.length === 0) {
    tbody.innerHTML = `<tr><td colspan="7" style="text-align:center; color: var(--muted);">No transactions found.</td></tr>`;
    return;
  }

  transactions.forEach((t) => {
    const row = document.createElement("tr");
    row.innerHTML = `
      <td>${t.date}</td>
      <td>${t.categoryName || "Uncategorized"}</td>
      <td><span class="badge ${t.type.toLowerCase()}">${t.type}</span></td>
      <td>${t.description || ""}</td>
      <td>RM ${Number(t.amount).toFixed(2)}</td>
      <td>${t.receiptImageUrl ? `<a href="http://localhost:8080${t.receiptImageUrl}" target="_blank">View</a>` : "-"}</td>
      <td class="row-actions">
        <button onclick='editTransaction(${JSON.stringify(t)})'>Edit</button>
        <button onclick="deleteTransaction(${t.id})">Delete</button>
      </td>
    `;
    tbody.appendChild(row);
  });
}

function openModal(title = "Add Transaction") {
  document.getElementById("modalTitle").textContent = title;
  modalOverlay.classList.add("open");
}

function closeModal() {
  modalOverlay.classList.remove("open");
  transactionForm.reset();
  document.getElementById("transactionId").value = "";
  modalError.textContent = "";
}

document.getElementById("openAddModal").addEventListener("click", () => {
  closeModal();
  openModal("Add Transaction");
});

document.getElementById("cancelModal").addEventListener("click", closeModal);

document.getElementById("applyFilters").addEventListener("click", loadTransactions);

window.editTransaction = function (t) {
  document.getElementById("transactionId").value = t.id;
  document.getElementById("amount").value = t.amount;
  document.getElementById("type").value = t.type;
  document.getElementById("category").value = t.categoryId || "";
  document.getElementById("description").value = t.description || "";
  document.getElementById("date").value = t.date;
  openModal("Edit Transaction");
};

window.deleteTransaction = async function (id) {
  if (!confirm("Delete this transaction?")) return;
  try {
    await apiRequest(`/transactions/${id}`, { method: "DELETE" });
    loadTransactions();
  } catch (err) {
    alert(err.message);
  }
};

async function uploadReceiptIfNeeded() {
  const fileInput = document.getElementById("receipt");
  if (!fileInput.files || fileInput.files.length === 0) return null;

  const formData = new FormData();
  formData.append("file", fileInput.files[0]);

  const result = await apiRequest("/files/receipts", {
    method: "POST",
    body: formData,
    isFormData: true,
  });

  return result.url;
}

transactionForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  modalError.textContent = "";

  try {
    const receiptUrl = await uploadReceiptIfNeeded();

    const payload = {
      amount: parseFloat(document.getElementById("amount").value),
      type: document.getElementById("type").value,
      categoryId: document.getElementById("category").value || null,
      description: document.getElementById("description").value,
      date: document.getElementById("date").value,
      receiptImageUrl: receiptUrl,
    };

    const id = document.getElementById("transactionId").value;

    if (id) {
      await apiRequest(`/transactions/${id}`, { method: "PUT", body: payload });
    } else {
      await apiRequest("/transactions", { method: "POST", body: payload });
    }

    closeModal();
    loadTransactions();
  } catch (err) {
    modalError.textContent = err.message;
  }
});

(async function init() {
  await loadCategories();
  await loadTransactions();
})();