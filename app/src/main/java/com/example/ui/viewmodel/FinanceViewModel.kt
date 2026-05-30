package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.DatabaseSeeder
import com.example.data.model.*
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = FinanceRepository(db.financeDao())

    // --- State Streams ---
    val transactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<List<Goal>> = repository.allGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recurringRules: StateFlow<List<RecurringRule>> = repository.allRecurringRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subscriptions: StateFlow<List<SubscriptionItem>> = repository.allSubscriptions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<FinNotification>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = repository.unreadNotificationsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _currentMonth = MutableStateFlow(getCurrentMonthString())
    val currentMonth: StateFlow<String> = _currentMonth.asStateFlow()

    val budgets: StateFlow<List<Budget>> = _currentMonth
        .flatMapLatest { month -> repository.getBudgetsForMonth(month) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- UI Filters and Search States ---
    private val _transactionSearchQuery = MutableStateFlow("")
    val transactionSearchQuery: StateFlow<String> = _transactionSearchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow("All") // "All", "INCOME", "EXPENSE"
    val selectedTypeFilter: StateFlow<String> = _selectedTypeFilter.asStateFlow()

    // --- Authentication States (PIN, Biometric, Login Mocking) ---
    private val _userLoggedIn = MutableStateFlow(true)
    val userLoggedIn: StateFlow<Boolean> = _userLoggedIn.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(false)
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    private val _pinLockEnabled = MutableStateFlow(false)
    val pinLockEnabled: StateFlow<Boolean> = _pinLockEnabled.asStateFlow()

    // Filtered transaction list
    val filteredTransactions: StateFlow<List<Transaction>> = combine(
        transactions,
        transactionSearchQuery,
        selectedCategoryFilter,
        selectedTypeFilter
    ) { txs, search, category, type ->
        txs.filter { tx ->
            val matchesSearch = search.isEmpty() || 
                    tx.notes.contains(search, ignoreCase = true) || 
                    tx.category.contains(search, ignoreCase = true) ||
                    tx.account.contains(search, ignoreCase = true)
            val matchesCategory = category == "All" || tx.category == category
            val matchesType = type == "All" || tx.type == type
            matchesSearch && matchesCategory && matchesType
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Dynamic Metrics ---
    val balance: StateFlow<Double> = transactions.map { txs ->
        val incomes = txs.filter { it.type == "INCOME" }.sumOf { it.amount }
        val expenses = txs.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        incomes - expenses
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val monthlyIncome: StateFlow<Double> = transactions.map { txs ->
        val thisMonthPrefix = getCurrentMonthString()
        txs.filter { it.type == "INCOME" && getMonthStringForTimestamp(it.date) == thisMonthPrefix }
            .sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val monthlyExpense: StateFlow<Double> = transactions.map { txs ->
        val thisMonthPrefix = getCurrentMonthString()
        txs.filter { it.type == "EXPENSE" && getMonthStringForTimestamp(it.date) == thisMonthPrefix }
            .sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val savingsRate: StateFlow<Double> = combine(monthlyIncome, monthlyExpense) { inc, exp ->
        if (inc <= 0.0) 0.0 
        else {
            val savedValue = (inc - exp).coerceAtLeast(0.0)
            (savedValue / inc) * 100.0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        // Run database seeding if database is empty
        viewModelScope.launch {
            DatabaseSeeder.seedIfEmpty(db.financeDao())
        }
    }

    // --- Search & Filters Update ---
    fun updateSearchQuery(query: String) {
        _transactionSearchQuery.value = query
    }

    fun updateSelectedCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun updateSelectedTypeFilter(type: String) {
        _selectedTypeFilter.value = type
    }

    // --- Transaction Actions ---
    fun addTransaction(
        amount: Double,
        type: String,
        category: String,
        account: String,
        paymentMethod: String,
        notes: String,
        date: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val tx = Transaction(
                amount = amount,
                type = type,
                category = category,
                date = date,
                account = account,
                paymentMethod = paymentMethod,
                notes = notes
            )
            repository.insertTransaction(tx)
        }
    }

    fun updateTransaction(transaction: Transaction, oldTransaction: Transaction) {
        viewModelScope.launch {
            repository.updateTransaction(transaction, oldTransaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    // --- Budget Actions ---
    fun addBudget(category: String, limit: Double) {
        viewModelScope.launch {
            val budget = Budget(
                category = category,
                limitAmount = limit,
                spentAmount = calculateCurrentMonthSpendingForCategory(category),
                month = getCurrentMonthString()
            )
            repository.insertBudget(budget)
        }
    }

    private fun calculateCurrentMonthSpendingForCategory(category: String): Double {
        val currMonth = getCurrentMonthString()
        return transactions.value.filter {
            it.type == "EXPENSE" &&
            (category == "Total" || it.category == category) &&
            getMonthStringForTimestamp(it.date) == currMonth
        }.sumOf { it.amount }
    }

    fun deleteBudget(id: Int) {
        viewModelScope.launch {
            repository.deleteBudget(id)
        }
    }

    // --- Goal Actions ---
    fun addGoal(name: String, targetAmount: Double, currentAmount: Double, estimatedDate: String) {
        viewModelScope.launch {
            val goal = Goal(
                name = name,
                targetAmount = targetAmount,
                currentAmount = currentAmount,
                estimatedCompletionDate = estimatedDate
            )
            repository.insertGoal(goal)
        }
    }

    fun contributeToGoal(goal: Goal, amount: Double) {
        viewModelScope.launch {
            val updated = goal.copy(currentAmount = goal.currentAmount + amount)
            repository.insertGoal(updated) // updates or inserts of same ID.

            // Record transaction for goal contribution
            val tx = Transaction(
                amount = amount,
                type = "EXPENSE",
                category = "Other",
                date = System.currentTimeMillis(),
                account = "Vault Cash",
                paymentMethod = "Goal Transfer",
                notes = "Saved towards: ${goal.name}"
            )
            repository.insertTransaction(tx)
        }
    }

    fun deleteGoal(id: Int) {
        viewModelScope.launch {
            repository.deleteGoal(id)
        }
    }

    // --- Recurring Rule Actions ---
    fun addRecurringRule(name: String, amount: Double, type: String, category: String, period: String) {
        viewModelScope.launch {
            val cal = Calendar.getInstance()
            if (period == "Weekly") cal.add(Calendar.WEEK_OF_YEAR, 1)
            else cal.add(Calendar.MONTH, 1)

            val rule = RecurringRule(
                name = name,
                amount = amount,
                type = type,
                category = category,
                period = period,
                nextDueDate = cal.timeInMillis
            )
            repository.insertRecurringRule(rule)
        }
    }

    fun deleteRecurringRule(id: Int) {
        viewModelScope.launch {
            repository.deleteRecurringRule(id)
        }
    }

    fun togglePauseRecurringRule(rule: RecurringRule) {
        viewModelScope.launch {
            repository.insertRecurringRule(rule.copy(isPaused = !rule.isPaused))
        }
    }

    // --- Subscription Actions ---
    fun addSubscription(name: String, cost: Double, cycle: String, renewsDaysFromNow: Int) {
        viewModelScope.launch {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, renewsDaysFromNow)
            val sub = SubscriptionItem(
                name = name,
                cost = cost,
                billingCycle = cycle,
                nextPaymentDate = cal.timeInMillis,
                isActive = true
            )
            repository.insertSubscription(sub)
        }
    }

    fun toggleSubscriptionActive(sub: SubscriptionItem) {
        viewModelScope.launch {
            repository.updateSubscription(sub.copy(isActive = !sub.isActive))
        }
    }

    fun deleteSubscription(id: Int) {
        viewModelScope.launch {
            repository.deleteSubscription(id)
        }
    }

    // --- Notification Actions ---
    fun markNotificationRead(notification: FinNotification) {
        viewModelScope.launch {
            repository.markNotificationAsRead(notification)
        }
    }

    fun deleteNotification(id: Int) {
        viewModelScope.launch {
            repository.deleteNotification(id)
        }
    }

    // --- Mock Auth Updates ---
    fun toggleUserLoginState() {
        _userLoggedIn.value = !_userLoggedIn.value
    }

    fun toggleBiometric() {
        _biometricEnabled.value = !_biometricEnabled.value
    }

    fun togglePinLock() {
        _pinLockEnabled.value = !_pinLockEnabled.value
    }

    // --- Helpers ---
    private fun getCurrentMonthString(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getMonthStringForTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
