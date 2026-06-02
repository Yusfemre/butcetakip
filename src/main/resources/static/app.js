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
const adminTableBody = document.getElementById('adminTableBody');

const addIncomeForm = document.getElementById('addIncomeForm');
const addExpenseForm = document.getElementById('addExpenseForm');

const totalIncomeEl = document.getElementById('totalIncome');
const totalExpenseEl = document.getElementById('totalExpense');
const netBalanceEl = document.getElementById('netBalance');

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
        source: document.getElementById('incSource').value,
        description: document.getElementById('incDesc').value,
        date: document.getElementById('incDate').value
    };
    
    await fetch('/api/incomes', {
        method: 'POST',
        headers: getHeaders(),
        body: JSON.stringify(data)
    });
    
    addIncomeForm.reset();
    fetchData();
    if(isAdmin) fetchAdminData();
});

// Add Expense
addExpenseForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const data = {
        amount: parseFloat(document.getElementById('expAmount').value),
        category: document.getElementById('expCategory').value,
        description: document.getElementById('expDesc').value,
        date: document.getElementById('expDate').value
    };
    
    await fetch('/api/expenses', {
        method: 'POST',
        headers: getHeaders(),
        body: JSON.stringify(data)
    });
    
    addExpenseForm.reset();
    fetchData();
    if(isAdmin) fetchAdminData();
});

// Fetch Personal Data
async function fetchData() {
    const [incomeRes, expenseRes] = await Promise.all([
        fetch('/api/incomes', { headers: getHeaders() }),
        fetch('/api/expenses', { headers: getHeaders() })
    ]);
    
    const incomes = await incomeRes.json();
    const expenses = await expenseRes.json();
    
    updateSummary(incomes, expenses);
}

function updateSummary(incomes, expenses) {
    const totalIncome = incomes.reduce((sum, inc) => sum + inc.amount, 0);
    const totalExpense = expenses.reduce((sum, exp) => sum + exp.amount, 0);
    const net = totalIncome - totalExpense;
    
    totalIncomeEl.textContent = totalIncome.toFixed(2) + ' TL';
    totalExpenseEl.textContent = totalExpense.toFixed(2) + ' TL';
    netBalanceEl.textContent = net.toFixed(2) + ' TL';
    
    if (net < 0) {
        netBalanceEl.className = 'text-danger';
    } else {
        netBalanceEl.className = 'text-success';
    }
}

// Fetch All Family Data (Admin Only)
async function fetchAdminData() {
    try {
        const [incomeRes, expenseRes] = await Promise.all([
            fetch('/api/admin/incomes', { headers: getHeaders() }),
            fetch('/api/admin/expenses', { headers: getHeaders() })
        ]);
        
        const allIncomes = await incomeRes.json();
        const allExpenses = await expenseRes.json();
        
        let allTransactions = [];
        
        allIncomes.forEach(inc => {
            allTransactions.push({
                username: inc.username,
                type: 'Gelir',
                catOrSource: inc.source,
                desc: inc.description,
                amount: inc.amount,
                date: inc.date,
                colorClass: 'text-success'
            });
        });
        
        allExpenses.forEach(exp => {
            allTransactions.push({
                username: exp.username,
                type: 'Gider',
                catOrSource: exp.category,
                desc: exp.description,
                amount: exp.amount,
                date: exp.date,
                colorClass: 'text-danger'
            });
        });
        
        // Sort by date descending
        allTransactions.sort((a, b) => new Date(b.date) - new Date(a.date));
        
        adminTableBody.innerHTML = '';
        allTransactions.forEach(t => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><strong>${t.username}</strong></td>
                <td class="${t.colorClass}">${t.type}</td>
                <td>${t.catOrSource}</td>
                <td>${t.desc}</td>
                <td class="${t.colorClass}">${t.amount.toFixed(2)} TL</td>
                <td>${t.date}</td>
            `;
            adminTableBody.appendChild(tr);
        });
        
    } catch(err) {
        console.error("Admin verileri alınamadı", err);
    }
}
