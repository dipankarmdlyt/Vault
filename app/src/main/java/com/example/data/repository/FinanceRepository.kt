package com.example.data.repository

import com.example.data.dao.FinanceDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FinanceRepository(private val financeDao: FinanceDao) {

    val allTransactions: Flow<List<Transaction>> = financeDao.getAllTransactions()
    val allGoals: Flow<List<Goal>> = financeDao.getAllGoals()
    val allRecurringRules: Flow<List<RecurringRule>> = financeDao.getAllRecurringRules()
    val allSubscriptions: Flow<List<SubscriptionItem>> = financeDao.getAllSubscriptions()
    val allNotifications: Flow<List<FinNotification>> = financeDao.getAllNotifications()
    val unreadNotificationsCount: Flow<Int> = financeDao.getUnreadNotificationsCount()

    fun getBudgetsForMonth(month: String): Flow<List<Budget>> = financeDao.getBudgetsForMonth(month)

    // Helper to get current month string, e.g. "2026-05"
    private fun getCurrentMonthString(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    suspend fun insertTransaction(transaction: Transaction) {
        // Insert transaction
        financeDao.insertTransaction(transaction)

        // If it's an expense, update matching budgets
        if (transaction.type == "EXPENSE") {
            val monthStr = getCurrentMonthString(transaction.date)
            
            // 1. Check category-specific budget
            updateBudgetAndNotify(transaction.category, monthStr, transaction.amount)
            
            // 2. Also check "Total" budget
            updateBudgetAndNotify("Total", monthStr, transaction.amount)
        }
    }

    private suspend fun updateBudgetAndNotify(category: String, month: String, amount: Double) {
        val budget = financeDao.getBudgetByCategoryAndMonth(category, month)
        if (budget != null) {
            val newSpent = budget.spentAmount + amount
            val updatedBudget = budget.copy(spentAmount = newSpent)
            financeDao.updateBudget(updatedBudget)

            // Overspending notification check
            if (newSpent > budget.limitAmount && budget.spentAmount <= budget.limitAmount) {
                // Sent alert!
                val notification = FinNotification(
                    type = "BUDGET_EXCEEDED",
                    title = "Budget Overspent",
                    message = "Your budget for $category ($${String.format(locale = Locale.US, "%.2f", budget.limitAmount)}) has been exceeded by $${String.format(locale = Locale.US, "%.2f", newSpent - budget.limitAmount)}!"
                )
                financeDao.insertNotification(notification)
            }
        }
    }

    suspend fun updateTransaction(transaction: Transaction, oldTransaction: Transaction) {
        // Simple logic: delete old, insert new to trigger recalculations
        deleteTransaction(oldTransaction)
        insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        financeDao.deleteTransactionById(transaction.id)

        // Reverse budget spent
        if (transaction.type == "EXPENSE") {
            val monthStr = getCurrentMonthString(transaction.date)
            reverseBudgetSpent(transaction.category, monthStr, transaction.amount)
            reverseBudgetSpent("Total", monthStr, transaction.amount)
        }
    }

    private suspend fun reverseBudgetSpent(category: String, month: String, amount: Double) {
        val budget = financeDao.getBudgetByCategoryAndMonth(category, month)
        if (budget != null) {
            val newSpent = (budget.spentAmount - amount).coerceAtLeast(0.0)
            financeDao.updateBudget(budget.copy(spentAmount = newSpent))
        }
    }

    // --- Budgets ---
    suspend fun insertBudget(budget: Budget) {
        // Recalculate spentAmount based on existing transactions in that month and category
        // For simplicity, we can do a default insert or look up. We will let Dao handle conflict REPLACE.
        financeDao.insertBudget(budget)
    }

    suspend fun updateBudgetLimit(id: Int, limit: Double) {
        // Custom limit updater
    }

    suspend fun deleteBudget(id: Int) {
        financeDao.deleteBudgetById(id)
    }

    // --- Goals ---
    suspend fun insertGoal(goal: Goal) {
        financeDao.insertGoal(goal)
        
        // Check milestone notification helper
        if (goal.currentAmount >= goal.targetAmount && goal.currentAmount - goal.targetAmount < 1.0) {
            val noti = FinNotification(
                type = "GOAL_MILESTONE",
                title = "Goal Reached! 🎉",
                message = "Congratulations! You have fully funded your goal: ${goal.name} ($${String.format(locale = Locale.US, "%.0f", goal.targetAmount)})!"
            )
            financeDao.insertNotification(noti)
        }
    }

    suspend fun updateGoal(goal: Goal) {
        financeDao.updateGoal(goal)
    }

    suspend fun deleteGoal(id: Int) {
        financeDao.deleteGoalById(id)
    }

    // --- Recurring Rules ---
    suspend fun insertRecurringRule(rule: RecurringRule) {
        financeDao.insertRecurringRule(rule)
    }

    suspend fun deleteRecurringRule(id: Int) {
        financeDao.deleteRecurringRuleById(id)
    }

    suspend fun updateRecurringRule(rule: RecurringRule) {
        financeDao.updateRecurringRule(rule)
    }

    // --- Subscriptions ---
    suspend fun insertSubscription(sub: SubscriptionItem) {
        financeDao.insertSubscription(sub)
    }

    suspend fun updateSubscription(sub: SubscriptionItem) {
        financeDao.updateSubscription(sub)
    }

    suspend fun deleteSubscription(id: Int) {
        financeDao.deleteSubscriptionById(id)
    }

    // --- Notifications ---
    suspend fun insertNotification(notification: FinNotification) {
        financeDao.insertNotification(notification)
    }

    suspend fun markNotificationAsRead(notification: FinNotification) {
        financeDao.updateNotification(notification.copy(isRead = true))
    }

    suspend fun deleteNotification(id: Int) {
        financeDao.deleteNotificationById(id)
    }
}
