requireAuth();

document.getElementById("welcomeText").textContent =
  `Welcome back, ${localStorage.getItem("name") || "there"}.`;

document.getElementById("logoutBtn").addEventListener("click", () => {
  clearSession();
  window.location.href = "index.html";
});

function formatMoney(value) {
  return `$${Number(value).toFixed(2)}`;
}

async function loadDashboard() {
  try {
    const summary = await apiRequest("/dashboard");

    document.getElementById("totalIncome").textContent = formatMoney(summary.totalIncome);
    document.getElementById("totalExpense").textContent = formatMoney(summary.totalExpense);
    document.getElementById("balance").textContent = formatMoney(summary.balance);

    renderMonthlyChart(summary.monthlyTotals);
    renderCategoryChart(summary.expenseByCategory);
  } catch (err) {
    console.error(err);
  }
}

function renderMonthlyChart(monthlyTotals) {
  const ctx = document.getElementById("monthlyChart");
  const labels = monthlyTotals.map((m) => m.month);
  const income = monthlyTotals.map((m) => m.income);
  const expense = monthlyTotals.map((m) => m.expense);

  new Chart(ctx, {
    type: "bar",
    data: {
      labels,
      datasets: [
        { label: "Income", data: income, backgroundColor: "#16a34a" },
        { label: "Expense", data: expense, backgroundColor: "#dc2626" },
      ],
    },
    options: { responsive: true, plugins: { legend: { position: "bottom" } } },
  });
}

function renderCategoryChart(expenseByCategory) {
  const ctx = document.getElementById("categoryChart");
  const labels = Object.keys(expenseByCategory);
  const values = Object.values(expenseByCategory);

  new Chart(ctx, {
    type: "doughnut",
    data: {
      labels,
      datasets: [
        {
          data: values,
          backgroundColor: ["#4f46e5", "#f97316", "#16a34a", "#dc2626", "#0ea5e9", "#a855f7", "#eab308"],
        },
      ],
    },
    options: { responsive: true, plugins: { legend: { position: "bottom" } } },
  });
}

loadDashboard();