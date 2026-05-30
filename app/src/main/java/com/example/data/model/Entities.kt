package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val type: String, // "INCOME" or "EXPENSE"
    val category: String,
    val date: Long, // timestamp
    val account: String,
    val paymentMethod: String,
    val notes: String = "",
    val isRecurring: Boolean = false,
    val recurringRuleId: Int? = null,
    val subscriptionId: Int? = null
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "Total" or category name
    val limitAmount: Double,
    val spentAmount: Double = 0.0,
    val month: String // "YYYY-MM"
)

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val estimatedCompletionDate: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recurring_rules")
data class RecurringRule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val amount: Double,
    val type: String, // "INCOME" or "EXPENSE"
    val category: String,
    val period: String, // "Weekly", "Monthly", "Yearly"
    val nextDueDate: Long,
    val isPaused: Boolean = false
)

@Entity(tableName = "subscriptions")
data class SubscriptionItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val cost: Double,
    val billingCycle: String, // "Monthly", "Annually"
    val nextPaymentDate: Long,
    val isActive: Boolean = true
)

@Entity(tableName = "notifications")
data class FinNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "BUDGET_EXCEEDED", "BILL_DUE", "GOAL_MILESTONE", "UNUSUAL_SPENDING"
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
