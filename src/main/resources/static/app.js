let currentCredentials = null;
let isAdmin = false;

// DOM Elements
const loginView = document.getElementById('loginView');
const appView = document.getElementById('appView');
const loginForm = document.getElementById('loginForm');
const loginError = document.getElementById('loginError');
const displayUsername = document.getElementById('displayUsername');
const displayRole = document.getElementById('displayRole');
const logoutBtn = document.getElementById('logoutBtn');

const adminAddUserCard = document.getElementById('adminAddUserCard');
const addUserForm = document.getElementById('addUserForm');
const addUserMsg = document.getElementById('addUserMsg');
const adminDataTableContainer = document.getElementById('adminDataTableContainer');
const adminTableBody = document.getElementById('adminTableBody');

const analysisBanner = document.getElementById('analysisBanner');

const addIncomeForm = document.getElementById('addIncomeForm');
const addExpenseForm = document.getElementById('addExpenseForm');

const totalIncomeEl = document.getElementById('totalIncome');
const totalExpenseEl = document.getElementById('totalExpense');
const netBalanceEl = document.getElementById('netBalance');

const addGoalForm = document.getElementById('addGoalForm');
const goalsContainer = document.getElementById('goalsContainer');

// Helper: Basic Auth Headers
function getHeaders() {
    return {
        'Content-Type': 'application/json',
        'Authorization': 'Basic ' + btoa(currentCredentials.username + ':' + currentCredentials.password)
    };
}

// Login
loginForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    
    try {
        const response = await fetch('/api/auth/me', {
            headers: {
                'Authorization': 'Basic ' + btoa(username + ':' + password)
            }
        });
        
        if (response.ok) {
            const data = await response.json();
            currentCredentials = { username, password };
            loginError.textContent = '';
            showAppView(data);
            fetchData();
            fetchAnalysis();
            fetchGoals();
            if(isAdmin) {
                fetchAdminData();
            }
        } else {
            loginError.textContent = 'Giriş başarısız. Bilgileri kontrol edin.';
        }
    } catch (error) {
        loginError.textContent = 'Sunucuya bağlanılamadı.';
    }
});

function showAppView(user) {
    loginView.classList.add('hidden');
    appView.classList.remove('hidden');
    displayUsername.textContent = user.username;
    
    isAdmin = user.roles.includes('ROLE_ADMIN');
    const role = isAdmin ? 'AİLE YÖNETİCİSİ' : 'AİLE BİREYİ';
    displayRole.textContent = role;
    
    if (isAdmin) {
        adminAddUserCard.classList.remove('hidden');
        adminDataTableContainer.classList.remove('hidden');
    } else {
        adminAddUserCard.classList.add('hidden');
        adminDataTableContainer.classList.add('hidden');
    }
}

// Logout
logoutBtn.addEventListener('click', () => {
    currentCredentials = null;
    isAdmin = false;
    appView.classList.add('hidden');
    loginView.classList.remove('hidden');
    loginForm.reset();
    adminTableBody.innerHTML = '';
});

// Admin Add User
addUserForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const newUsername = document.getElementById('newUsername').value;
    const newPassword = document.getElementById('newPassword').value;
    const newRole = document.getElementById('newRole').value;
    
    try {
        const response = await fetch('/api/admin/users?role=' + newRole, {
            method: 'POST',
            headers: getHeaders(),
            body: JSON.stringify({ username: newUsername, password: newPassword })
        });
        
        if (response.ok) {
            addUserMsg.textContent = 'Aile bireyi başarıyla eklendi!';
            addUserMsg.style.color = '#34d399';
            addUserForm.reset();
        } else {
            const errorData = await response.json();
            addUserMsg.textContent = 'Hata: ' + JSON.stringify(errorData);
            addUserMsg.style.color = '#f87171';
        }
    } catch (error) {
        addUserMsg.textContent = 'Sunucu hatası.';
    }
    
    setTimeout(() => addUserMsg.textContent = '', 3000);
});

// Add Income
addIncomeForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const data = {
        amount: parseFloat(document.getElementById('incAmount').value),
        type: 'GELİR',
        category: document.getElementById('incSource').value,
        description: document.getElementById('incDesc').value,
        date: document.getElementById('incDate').value,
        recurring: document.getElementById('incRecurring').checked
    };
    
    await fetch('/api/transactions', {
        method: 'POST',
        headers: getHeaders(),
        body: JSON.stringify(data)
    });
    
    addIncomeForm.reset();
    fetchData();
    fetchAnalysis();
    if(isAdmin) fetchAdminData();
});

// Add Expense
addExpenseForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const data = {
        amount: parseFloat(document.getElementById('expAmount').value),
        type: 'GİDER',
        category: document.getElementById('expCategory').value,
        description: document.getElementById('expDesc').value,
        date: document.getElementById('expDate').value,
        recurring: document.getElementById('expRecurring').checked
    };
    
    await fetch('/api/transactions', {
        method: 'POST',
        headers: getHeaders(),
        body: JSON.stringify(data)
    });
    
    addExpenseForm.reset();
    fetchData();
    fetchAnalysis();
    if(isAdmin) fetchAdminData();
});

// Fetch Personal Data
async function fetchData() {
    const res = await fetch('/api/transactions', { headers: getHeaders() });
    const transactions = await res.json();
    
    // Sort descending by date
    transactions.sort((a, b) => new Date(b.date) - new Date(a.date));

    const incomes = transactions.filter(t => t.type === 'GELİR');
    const expenses = transactions.filter(t => t.type === 'GİDER');
    
    updateSummary(incomes, expenses);

    // Populate User Table
    const userTableBody = document.getElementById('userTableBody');
    if (userTableBody) {
        userTableBody.innerHTML = '';
        transactions.forEach(t => {
            const isIncome = t.type === 'GELİR';
            const colorClass = isIncome ? 'text-success' : 'text-danger';
            const recurringIcon = t.recurring ? ' <span style="font-size:0.8rem" title="Tekrarlayan">🔄</span>' : '';
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td class="${colorClass}"><strong>${t.type}</strong></td>
                <td>${t.category}</td>
                <td>${t.description}${recurringIcon}</td>
                <td class="${colorClass}">${t.amount.toFixed(2)} TL</td>
                <td>${t.date}</td>
                <td><button onclick="deleteTransaction(${t.id})" style="background:transparent; border:none; color:#f87171; cursor:pointer;">Sil</button></td>
            `;
            userTableBody.appendChild(tr);
        });
    }
}

async function deleteTransaction(id) {
    if(!confirm("Bu işlemi silmek istediğinize emin misiniz?")) return;
    await fetch('/api/transactions/' + id, {
        method: 'DELETE',
        headers: getHeaders()
    });
    fetchData();
    fetchAnalysis();
    if(isAdmin) fetchAdminData();
}

async function deleteTransactionAsAdmin(id) {
    if(!confirm("Yönetici yetkisiyle bu işlemi silmek istediğinize emin misiniz?")) return;
    await fetch('/api/admin/transactions/' + id, {
        method: 'DELETE',
        headers: getHeaders()
    });
    fetchData();
    fetchAnalysis();
    fetchAdminData();
}

function updateSummary(incomes, expenses) {
    const totalIncome = incomes.reduce((sum, inc) => sum + inc.amount, 0);
    const totalExpense = expenses.reduce((sum, exp) => sum + exp.amount, 0);
    const net = totalIncome - totalExpense;
    
    totalIncomeEl.textContent = totalIncome.toFixed(2) + ' TL';
    totalExpenseEl.textContent = totalExpense.toFixed(2) + ' TL';
    netBalanceEl.textContent = net.toFixed(2) + ' TL';
    
    if (net < 0) {
        netBalanceEl.className = 'amount text-danger';
    } else {
        netBalanceEl.className = 'amount text-success';
    }
}

// Fetch Analysis
async function fetchAnalysis() {
    const res = await fetch('/api/transactions/analysis', { headers: getHeaders() });
    if(res.ok) {
        const data = await res.json();
        analysisBanner.textContent = '💡 Akıllı Analiz: ' + data.message;
    }
}

// Fetch All Family Data (Admin Only)
async function fetchAdminData() {
    try {
        const res = await fetch('/api/admin/transactions', { headers: getHeaders() });
        let allTransactions = await res.json();
        
        // Sort by date descending
        allTransactions.sort((a, b) => new Date(b.date) - new Date(a.date));
        
        adminTableBody.innerHTML = '';
        allTransactions.forEach(t => {
            const isIncome = t.type === 'GELİR';
            const colorClass = isIncome ? 'text-success' : 'text-danger';
            const recurringIcon = t.recurring ? ' <span style="font-size:0.8rem">🔄</span>' : '';
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><strong>${t.username}</strong></td>
                <td class="${colorClass}">${t.type}</td>
                <td>${t.category}</td>
                <td>${t.description}${recurringIcon}</td>
                <td class="${colorClass}">${t.amount.toFixed(2)} TL</td>
                <td>${t.date}</td>
                <td><button onclick="deleteTransactionAsAdmin(${t.id})" style="background:transparent; border:none; color:#f87171; cursor:pointer;">Sil</button></td>
            `;
            adminTableBody.appendChild(tr);
        });
        
    } catch(err) {
        console.error("Admin verileri alınamadı", err);
    }
}

// SAVINGS GOALS LOGIC

addGoalForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const data = {
        goalName: document.getElementById('goalName').value,
        targetAmount: parseFloat(document.getElementById('goalAmount').value)
    };
    await fetch('/api/goals', {
        method: 'POST',
        headers: getHeaders(),
        body: JSON.stringify(data)
    });
    addGoalForm.reset();
    fetchGoals();
});

async function fetchGoals() {
    const res = await fetch('/api/goals', { headers: getHeaders() });
    const goals = await res.json();
    
    goalsContainer.innerHTML = '';
    goals.forEach(goal => {
        const isComplete = goal.progressPercentage >= 100;
        
        const div = document.createElement('div');
        div.className = 'glass-card';
        div.style.padding = '10px 15px'; // made more compact
        div.style.border = '1px solid rgba(139, 92, 246, 0.3)';
        div.innerHTML = `
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:5px;">
                <h4 style="margin:0; font-size:1rem;">${goal.goalName} ${isComplete ? '🎉' : ''}</h4>
                <span style="font-size:0.9rem; color:#94a3b8;">${goal.currentAmount.toFixed(2)} / ${goal.targetAmount.toFixed(2)} TL</span>
            </div>
            <div style="width:100%; background:rgba(255,255,255,0.05); border-radius:5px; height:8px; overflow:hidden; margin-bottom:10px;">
                <div style="width:${goal.progressPercentage}%; background:linear-gradient(90deg, #8b5cf6, #3b82f6); height:100%; transition:width 0.5s ease;"></div>
            </div>
            ${!isComplete ? `
                <div style="display:flex; gap:5px; align-items:center;">
                    <input type="number" id="addFund-${goal.id}" placeholder="Tutar (TL)" style="flex:1; min-width:80px; padding:6px; font-size:0.9rem; border-radius:6px; background:rgba(0,0,0,0.2);">
                    <button class="btn btn-success" style="padding:6px 12px; font-size:0.9rem; width:auto;" onclick="addFunds(${goal.id})">Ekle</button>
                    <button class="btn btn-danger" style="padding:6px 12px; font-size:0.9rem; width:auto; background:transparent; border:1px solid #ef4444;" onclick="deleteGoal(${goal.id})">Sil</button>
                </div>
            ` : `
                <button class="btn btn-outline" style="width:100%; font-size:0.9rem; padding:6px;" onclick="deleteGoal(${goal.id})">Hedefi Temizle</button>
            `}
        `;
        goalsContainer.appendChild(div);
    });
}

window.addFunds = async function(id) {
    const amountInput = document.getElementById('addFund-' + id);
    const amount = parseFloat(amountInput.value);
    if(isNaN(amount) || amount <= 0) return;
    
    await fetch('/api/goals/' + id + '/add', {
        method: 'POST',
        headers: getHeaders(),
        body: JSON.stringify({ amount: amount })
    });
    fetchGoals();
}

window.deleteGoal = async function(id) {
    await fetch('/api/goals/' + id, {
        method: 'DELETE',
        headers: getHeaders()
    });
    fetchGoals();
}
