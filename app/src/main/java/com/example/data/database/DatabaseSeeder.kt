package com.example.data.database

import com.example.data.dao.FinanceDao
import com.example.data.model.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DatabaseSeeder {

    private fun getCurrentMonthString(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        return sdf.format(Date())
    }

    suspend fun seedIfEmpty(dao: FinanceDao) {
        // Check if database is empty by querying transactions list size
        // Flow is asynchronous, so we can't easily fetch it blocking,
        // but we can do a quick check via inserting a transaction if we have none, or we can see if budget exists...
        // Wait, SQLite count queries can tell us if database is empty.
        // Let's check budgets or transactions. We can't do custom raw queries unless defined, but we can query standard budgetByCategoryAndMonth.
        val currentMonth = getCurrentMonthString()
        val existingBudget = dao.getBudgetByCategoryAndMonth("Total", currentMonth)
        if (existingBudget != null) {
            // Already seeded or setup
            return
        }

        // 1. Seed Budgets
        dao.insertBudget(Budget(category = "Total", limitAmount = 4000.0, spentAmount = 2126.5, month = currentMonth))
        dao.insertBudget(Budget(category = "Food", limitAmount = 600.0, spentAmount = 141.7, month = currentMonth))
        dao.insertBudget(Budget(category = "Transport", limitAmount = 300.0, spentAmount = 24.8, month = currentMonth))
        dao.insertBudget(Budget(category = "Rent", limitAmount = 2000.0, spentAmount = 1800.0, month = currentMonth))
        dao.insertBudget(Budget(category = "Shopping", limitAmount = 500.0, spentAmount = 0.0, month = currentMonth))
        dao.insertBudget(Budget(category = "Entertainment", limitAmount = 200.0, spentAmount = 14.99, month = currentMonth))
        dao.insertBudget(Budget(category = "Health", limitAmount = 400.0, spentAmount = 160.0, month = currentMonth))

        // 2. Seed Goals
        dao.insertGoal(Goal(name = "MacBook Pro M4", targetAmount = 2499.0, currentAmount = 1800.0, estimatedCompletionDate = "Jul 2026"))
        dao.insertGoal(Goal(name = "Emergency Fund", targetAmount = 10000.0, currentAmount = 6000.0, estimatedCompletionDate = "Dec 2026"))
        dao.insertGoal(Goal(name = "Leica Q3", targetAmount = 5999.0, currentAmount = 1500.0, estimatedCompletionDate = "Oct 2027"))

        // 3. Seed Recurring Rules
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, 1)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val rentDate = calendar.timeInMillis
        calendar.set(Calendar.DAY_OF_MONTH, 15)
        val gymDate = calendar.timeInMillis

        dao.insertRecurringRule(RecurringRule(name = "Apartment Rent", amount = 1800.0, type = "EXPENSE", category = "Rent", period = "Monthly", nextDueDate = rentDate))
        dao.insertRecurringRule(RecurringRule(name = "Equinox Gym Club", amount = 160.0, type = "EXPENSE", category = "Health", period = "Monthly", nextDueDate = gymDate))

        // 4. Seed Subscriptions
        dao.addSubscription(14.99, "Netflix Premium", "Monthly", calendar, 10)
        dao.addSubscription(10.99, "Spotify Premium", "Monthly", calendar, 14)
        dao.addSubscription(14.99, "Amazon Prime", "Monthly", calendar, 22)

        // 5. Seed Transactions
        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L
        dao.insertTransaction(Transaction(amount = 6500.0, type = "INCOME", category = "Other", date = now - 3 * oneDay, account = "Chase Bank", paymentMethod = "Direct Deposit", notes = "Bi-weekly paycheck"))
        dao.insertTransaction(Transaction(amount = 1800.0, type = "EXPENSE", category = "Rent", date = now - 2 * oneDay, account = "Chase Bank", paymentMethod = "Bank Transfer", notes = "Corporate rent deduction"))
        dao.insertTransaction(Transaction(amount = 134.50, type = "EXPENSE", category = "Food", date = now - oneDay, account = "Apple Wallet", paymentMethod = "Apple Pay", notes = "Whole Foods groceries"))
        dao.insertTransaction(Transaction(amount = 7.20, type = "EXPENSE", category = "Food", date = now - 4 * 60 * 60 * 1000L, account = "Cash", paymentMethod = "Cash", notes = "Blue Bottle Coffee"))
        dao.insertTransaction(Transaction(amount = 24.80, type = "EXPENSE", category = "Transport", date = now - 12 * 60 * 60 * 1000L, account = "Chase Bank", paymentMethod = "Credit Card", notes = "Uber Ride downtown"))
        dao.insertTransaction(Transaction(amount = 160.0, type = "EXPENSE", category = "Health", date = now - 5 * oneDay, account = "Apple Wallet", paymentMethod = "Apple Pay", notes = "Gym membership"))
        dao.insertTransaction(Transaction(amount = 14.99, type = "EXPENSE", category = "Entertainment", date = now, account = "Chase Bank", paymentMethod = "Credit Card", notes = "Netflix Premium Subscription", subscriptionId = 1))

        // 6. Seed Notifications
        dao.insertNotification(FinNotification(
            type = "GOAL_MILESTONE",
            title = "MacBook Pro Milestone",
            message = "Incredible! Your savings goal for MacBook Pro M4 is now 72% complete."
        ))
        dao.insertNotification(FinNotification(
            type = "BILL_DUE",
            title = "Equinox Gym Billing",
            message = "Equinox Gym Club payment of $160.00 is scheduled for processing on ${SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(gymDate))}"
        ))
    }

    private suspend fun FinanceDao.addSubscription(cost: Double, name: String, cycle: String, cal: Calendar, day: Int) {
        cal.set(Calendar.DAY_OF_MONTH, day)
        insertSubscription(SubscriptionItem(name = name, cost = cost, billingCycle = cycle, nextPaymentDate = cal.timeInMillis))
    }
}
