console.log("app.js loaded");

const BASE_URL = "http://localhost:8080/api/expenses";

let allExpenses = [];
let selectedCategories = new Set();
let editingExpenseId = null;
let categoryChart, monthlyChart;

const expenseTableBody = document.querySelector("#expenseTable tbody");
const categoryInput = document.getElementById("category");
const customCategoryInput = document.getElementById("customCategory");
const amountInput = document.getElementById("amount");
const dateInput = document.getElementById("date");
const addBtn = document.getElementById("addBtn");

// Show/hide custom category input
categoryInput.addEventListener("change", () => {
    if (categoryInput.value === "other") {
        customCategoryInput.style.display = "inline-block";
    } else {
        customCategoryInput.style.display = "none";
        customCategoryInput.value = "";
    }
});

/* ---------------- INIT ---------------- */
window.addEventListener("DOMContentLoaded", () => {
    loadExpenses();
    loadCategories();
    loadTotalExpenses();
    loadCategoryTotals();
    loadMonthlyTotals();
});

/* ---------------- LOAD EXPENSES ---------------- */
async function loadExpenses() {
    const res = await fetch(BASE_URL);
    allExpenses = await res.json();
    applyFilters();
    renderCharts(allExpenses);
}

/* ---------------- RENDER TABLE ---------------- */
function renderExpenses(expenses) {
    expenseTableBody.innerHTML = "";
    expenses.forEach(e => {
        expenseTableBody.innerHTML += `
            <tr>
                <td>${e.category}</td>
                <td>${e.amount}</td>
                <td>${e.date}</td>
                <td>
                    <button onclick="editExpense(${e.id}, '${e.category}', ${e.amount}, '${e.date}')">Edit</button>
                    <button onclick="deleteExpense(${e.id})">Delete</button>
                </td>
            </tr>
        `;
    });
}

/* ---------------- FILTER + SORT ---------------- */
document.getElementById("sortSelect").addEventListener("change", applyFilters);

function applyFilters() {
    let data = [...allExpenses];

    if (selectedCategories.size > 0) {
        data = data.filter(e => selectedCategories.has(e.category));
    }

    applySort(data);
}

function applySort(data) {
    const v = document.getElementById("sortSelect").value;

    if (v === "amountAsc") data.sort((a, b) => a.amount - b.amount);
    if (v === "amountDesc") data.sort((a, b) => b.amount - a.amount);
    if (v === "dateAsc") data.sort((a, b) => new Date(a.date) - new Date(b.date));
    if (v === "dateDesc") data.sort((a, b) => new Date(b.date) - new Date(a.date));

    renderExpenses(data);
}

/* ---------------- ADD / UPDATE ---------------- */
addBtn.onclick = () => editingExpenseId ? updateExpense() : addExpense();

async function addExpense() {
    const category = categoryInput.value === "other" ? customCategoryInput.value : categoryInput.value;
    
    await fetch(BASE_URL, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            category: category,
            amount: Number(amountInput.value),
            date: dateInput.value
        })
    });
    resetForm();
    reloadAll();
}

function editExpense(id, category, amount, date) {
    editingExpenseId = id;
    categoryInput.value = category;
    amountInput.value = amount;
    dateInput.value = date;
    addBtn.textContent = "Update Expense";
}

async function updateExpense() {
    const category = categoryInput.value === "other" ? customCategoryInput.value : categoryInput.value;
    
    await fetch(`${BASE_URL}/${editingExpenseId}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            category: category,
            amount: Number(amountInput.value),
            date: dateInput.value
        })
    });
    resetForm();
    reloadAll();
}

function resetForm() {
    editingExpenseId = null;
    categoryInput.value = "";
    customCategoryInput.value = "";
    customCategoryInput.style.display = "none";
    amountInput.value = "";
    dateInput.value = "";
    addBtn.textContent = "Add Expense";
}

async function deleteExpense(id) {
    await fetch(`${BASE_URL}/${id}`, { method: "DELETE" });
    reloadAll();
}

function reloadAll() {
    loadExpenses();
    loadCategories();
    loadTotalExpenses();
    loadCategoryTotals();
    loadMonthlyTotals();
}

/* ---------------- TOTAL ---------------- */
async function loadTotalExpenses() {
    const res = await fetch(`${BASE_URL}/total`);
    document.getElementById("totalAmount").textContent = await res.json();
}

/* ---------------- CATEGORIES ---------------- */
async function loadCategories() {
    const res = await fetch(`${BASE_URL}/categories`);
    const categories = await res.json();
    const container = document.getElementById("categoryFilters");

    container.innerHTML = "";
    categories.forEach(cat => {
        const label = document.createElement("label");
        const cb = document.createElement("input");
        cb.type = "checkbox";
        cb.value = cat;

        cb.onchange = () => {
            cb.checked ? selectedCategories.add(cat) : selectedCategories.delete(cat);
            applyFilters();
        };

        label.append(cb, document.createTextNode(" " + cat));
        container.appendChild(label);
    });

    // Populate dropdown
    const dropdown = document.getElementById("category");
    dropdown.innerHTML = '<option value="" disabled selected>Select Category</option>';
    
    categories.forEach(cat => {
        const option = document.createElement("option");
        option.value = cat;
        option.textContent = cat;
        dropdown.appendChild(option);
    });
    
    const otherOption = document.createElement("option");
    otherOption.value = "other";
    otherOption.textContent = "Other";
    dropdown.appendChild(otherOption);
}

/* ------------------ BUDGET ------------------ */ 
async function loadBudgetStatus() { 
    const now = new Date(); const res = await fetch(`${BASE_URL}/budget/status?year=${now.getFullYear()}&month=${now.getMonth() + 1}`); 
    const data = await res.json(); const info = document.getElementById("budgetInfo"); 
    const list = document.getElementById("budgetCategories"); list.innerHTML = ""; 
    if (data.exceeded) { info.textContent = `⚠ Budget exceeded by ${data.overBy}`; 
    info.style.color = "red"; data.topCategories.forEach(c => { 
        const li = document.createElement("li"); 
        li.textContent = `${c.category} : ${c.amount}`; 
        list.appendChild(li); }); } else { info.textContent = `✅ Within budget. Spent ${data.totalExpense}`; info.style.color = "green"; } }

/* ---------------- CATEGORY TOTALS ---------------- */
async function loadCategoryTotals() {
    const res = await fetch(`${BASE_URL}/category/total`);
    const data = await res.json();
    const body = document.querySelector("#categoryTable tbody");
    body.innerHTML = "";
    data.forEach(d => body.innerHTML += `<tr><td>${d.category}</td><td>${d.total}</td></tr>`);
}

/* ---------------- MONTHLY TOTALS ---------------- */
async function loadMonthlyTotals() {
    const res = await fetch(`${BASE_URL}/monthly`);
    const data = await res.json();
    const body = document.querySelector("#monthlyTable tbody");
    body.innerHTML = "";
    
    const monthNames = ["January", "February", "March", "April", "May", "June", 
                       "July", "August", "September", "October", "November", "December"];
    
    data.forEach(d => {
        const monthNum = d.month;
        const year = d.year;
        const monthName = monthNames[monthNum - 1];
        const monthDisplay = `${monthName} ${year}`;
        body.innerHTML += `<tr><td>${monthDisplay}</td><td>${d.total}</td></tr>`;
    });
}

/* ---------------- CHARTS ---------------- */
function renderCharts(expenses) {
    const catMap = {};
    const monthMap = {};

    expenses.forEach(e => {
        catMap[e.category] = (catMap[e.category] || 0) + e.amount;
        const m = e.date.substring(0, 7);
        monthMap[m] = (monthMap[m] || 0) + e.amount;
    });

    if (categoryChart) categoryChart.destroy();
    if (monthlyChart) monthlyChart.destroy();

    categoryChart = new Chart(document.getElementById("categoryChart"), {
        type: "pie",
        data: { 
            labels: Object.keys(catMap), 
            datasets: [{ 
                label: "Expenses by Category",
                data: Object.values(catMap),
                backgroundColor: [
                    '#FF6384', '#36A2EB', '#FFCE56', '#4BC0C0', '#9966FF',
                    '#FF9F40', '#FF6384', '#C9CBCF', '#4BC0C0', '#FF6384'
                ]
            }] 
        }
    });

    // Convert month format to month names
    const monthNames = [];
    const monthValues = [];
    Object.keys(monthMap).forEach(month => {
        const [year, m] = month.split('-');
        const date = new Date(year, parseInt(m) - 1);
        monthNames.push(date.toLocaleString('default', { month: 'short', year: 'numeric' }));
        monthValues.push(monthMap[month]);
    });

    monthlyChart = new Chart(document.getElementById("monthlyChart"), {
        type: "bar",
        data: { 
            labels: monthNames, 
            datasets: [{ 
                label: "Monthly Expenses",
                data: monthValues,
                backgroundColor: '#36A2EB',
                borderColor: '#1976d2',
                borderWidth: 1
            }] 
        },
        options: {
            responsive: true,
            scales: {
                y: {
                    beginAtZero: true
                }
            }
        }
    });
}

/* ---------------- DATE RANGE SEARCH ---------------- */
document.getElementById("rangeBtn").onclick = async () => {
    const start = document.getElementById("startDate").value;
    const end = document.getElementById("endDate").value;

    const res = await fetch(`${BASE_URL}/search?start=${start}&end=${end}`);
    const data = await res.json();

    const body = document.querySelector("#rangeTable tbody");
    body.innerHTML = "";
    data.forEach(e => {
        body.innerHTML += `<tr><td>${e.category}</td><td>${e.amount}</td><td>${e.date}</td></tr>`;
    });
};
