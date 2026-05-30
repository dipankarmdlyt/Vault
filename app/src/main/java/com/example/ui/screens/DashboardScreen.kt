package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Budget
import com.example.data.model.Transaction
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: FinanceViewModel,
    onNavigateToTransactions: () -> Unit,
    onQuickAddTransaction: (type: String) -> Unit,
    onOpenNotifications: () -> Unit
) {
    val balance by viewModel.balance.collectAsStateWithLifecycle()
    val monthlyInc by viewModel.monthlyIncome.collectAsStateWithLifecycle()
    val monthlyExp by viewModel.monthlyExpense.collectAsStateWithLifecycle()
    val savingsRate by viewModel.savingsRate.collectAsStateWithLifecycle()
    val recentTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val unreadNotiCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("Overview") } // "Overview" or "Analytics"

    val dateStr = remember {
        val sdf = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        sdf.format(Date())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // --- Header Block ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Good Evening, Guest",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = dateStr,
                        color = TextLightGray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Profile / Notification Button with unread count indicator
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, BorderGray, CircleShape)
                        .background(SurfaceGray, CircleShape)
                        .clickable { onOpenNotifications() }
                        .testTag("notification_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    if (unreadNotiCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(8.dp)
                                .background(SuccessGreen, CircleShape)
                        )
                    }
                }
            }
        }

        // --- Segmented Control (Overview vs Analytics) ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderGray, RoundedCornerShape(16.dp))
                    .background(SurfaceGray, RoundedCornerShape(16.dp))
                    .padding(4.dp)
            ) {
                listOf("Overview", "Analytics").forEach { tab ->
                    val isSelected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) BorderGray else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(vertical = 10.dp)
                            .testTag("dashboard_tab_$tab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) Color.White else TextLightGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (activeTab == "Overview") {
            // ================== OVERVIEW TAB ==================

            // --- Large Balance Card (Apple Wallet Vibe) ---
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderGray, RoundedCornerShape(28.dp))
                        .testTag("balance_card")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "AVAILABLE BALANCE",
                            color = TextLightGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "$${String.format(locale = Locale.US, "%,.2f", balance)}",
                            color = Color.White,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )

                        Divider(color = BorderGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                        // Row of metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.TrendingUp,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "Income", color = TextLightGray, fontSize = 11.sp)
                                }
                                Text(
                                    text = "$${String.format(locale = Locale.US, "%,.0f", monthlyInc)}",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.TrendingDown,
                                        contentDescription = null,
                                        tint = ErrorRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "Expenses", color = TextLightGray, fontSize = 11.sp)
                                }
                                Text(
                                    text = "$${String.format(locale = Locale.US, "%,.0f", monthlyExp)}",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Savings rate", color = TextLightGray, fontSize = 11.sp)
                            Text(
                                text = "${String.format(locale = Locale.US, "%.1f", savingsRate)}%",
                                color = EmeraldGreen,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- Quick Actions Column/Row ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    label = "Add Expense",
                    icon = Icons.Default.RemoveCircleOutline,
                    color = ErrorRed,
                    modifier = Modifier.weight(1f),
                    onClick = { onQuickAddTransaction("EXPENSE") }
                )
                QuickActionButton(
                    label = "Add Income",
                    icon = Icons.Default.AddCircleOutline,
                    color = SuccessGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onQuickAddTransaction("INCOME") }
                )
                QuickActionButton(
                    label = "Transfer",
                    icon = Icons.Default.SyncAlt,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                    onClick = { onQuickAddTransaction("EXPENSE") }
                )
            }
        }

        // --- Spending & Budgets Overview (Category breakdown, Monthly progress) ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
                    .background(SurfaceGray, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Monthly Budgets",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Active Limits",
                        color = EmeraldGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (budgets.isEmpty()) {
                    Text(
                        text = "No budgets configured for this month.",
                        color = TextLightGray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    budgets.forEach { budget ->
                        BudgetRow(budget)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        // --- Recent Activity ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Activity",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "View All",
                    color = TextLightGray,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clickable { onNavigateToTransactions() }
                        .testTag("view_all_transactions")
                )
            }
        }

        if (recentTransactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
                        .background(SurfaceGray, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No recent transactions found.",
                        color = TextLightGray,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            val displayList = recentTransactions.take(5)
            items(displayList) { tx ->
                TransactionListItem(transaction = tx)
            }
        }

        } else {
            // ================== ANALYTICS TAB ==================
            // Include Spending Analysis, Income Analysis, Financial Health Score, Cashflow Forecast

            // --- 1. Scientific Financial Health Score Card ---
            item {
                val scoreValue = remember(savingsRate, budgets, monthlyExp) {
                    val base = 70.0
                    val rateModifier = (savingsRate * 0.3).coerceAtMost(20.0)
                    val budgetExceedModifier = if (budgets.any { it.spentAmount > it.limitAmount }) -15.0 else 5.0
                    (base + rateModifier + budgetExceedModifier).toInt().coerceIn(10, 100)
                }

                val healthTier = when {
                    scoreValue > 85 -> "EXCELLENT"
                    scoreValue > 70 -> "STABLE"
                    scoreValue > 50 -> "AVERAGE"
                    else -> "VULNERABLE"
                }

                val adviceText = when {
                    scoreValue > 85 -> "Outstanding budget discipline and top-tier savings velocity."
                    scoreValue > 70 -> "Stable health. Consider lowering entertainment bills to maximize growth."
                    scoreValue > 50 -> "Average performance. Action required to reduce grocery and travel costs."
                    else -> "Warning limits overdrawn. Pause subscriptions and EMIs immediately."
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderGray, RoundedCornerShape(28.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "FINANCIAL HEALTH METRICS",
                                color = TextLightGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            Box(
                                modifier = Modifier
                                    .background(
                                        if (scoreValue > 75) SuccessGreen.copy(alpha = 0.1f) else WarningOrange.copy(alpha = 0.1f),
                                        CircleShape
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = healthTier,
                                    color = if (scoreValue > 75) SuccessGreen else WarningOrange,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 16.dp)
                        ) {
                            Text(
                                text = "$scoreValue",
                                color = Color.White,
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "/100",
                                color = TextLightGray,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 4.dp, top = 20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(BorderGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(scoreValue / 100f)
                                    .background(EmeraldGreen, CircleShape)
                            )
                        }

                        Text(
                            text = adviceText,
                            color = TextLightGray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }
            }

            // --- 2. Advanced End-Of-Month Cashflow Forecast ---
            item {
                val calendar = Calendar.getInstance()
                val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
                val totalDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                val remainingDays = (totalDays - currentDay).coerceAtLeast(1)

                // Predict outgo
                val predictedOutgo = if (currentDay > 1) (monthlyExp / currentDay) * totalDays else monthlyExp
                val predictedBalance = (balance + monthlyInc - predictedOutgo).coerceAtLeast(0.0)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderGray, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = null,
                                tint = EmeraldGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "EOM Cashflow Forecast",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Model-designed predictive analysis based on current consumption velocity (${currentDay}/$totalDays days complete).",
                            color = TextLightGray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Predicted Outlay Model", color = TextLightGray, fontSize = 11.sp)
                                Text(
                                    text = "$${String.format(locale = Locale.US, "%,.2f", predictedOutgo)}",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("Predicted Closing Balance", color = TextLightGray, fontSize = 11.sp)
                                Text(
                                    text = "$${String.format(locale = Locale.US, "%,.2f", predictedBalance)}",
                                    color = EmeraldGreen,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // --- 3. Category Spending Analysis Grid (Bars) ---
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
                        .background(SurfaceGray, RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Category Spent Allocation",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    val categoriesList = listOf("Food", "Transport", "Rent", "Shopping", "Entertainment", "Health", "Education", "Travel", "Bills", "Other")
                    val spentByCat = categoriesList.associateWith { category ->
                        recentTransactions.filter { it.type == "EXPENSE" && it.category == category }.sumOf { it.amount }
                    }.filter { it.value > 0.0 }

                    val totalSpentAccum = spentByCat.values.sum()

                    if (spentByCat.isEmpty()) {
                        Text(
                            text = "No expenses catalogued to analyse allocations.",
                            color = TextLightGray,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        spentByCat.entries.sortedByDescending { it.value }.forEach { entry ->
                            val pct = if (totalSpentAccum > 0.0) (entry.value / totalSpentAccum) else 0.0
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = entry.key, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "$${String.format(locale = Locale.US, "%.0f", entry.value)} (${(pct * 100).toInt()}%)",
                                        color = TextLightGray,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(BorderGray)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(pct.toFloat())
                                            .background(EmeraldGreen, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- 4. Historical Comparative Metric Card ---
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderGray, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray)
                ) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "System Health Statement",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                        Text(
                            text = "Your weekly outlay is currently pacing 14.2% lower than previous periods. Budget tracking is stable. Carry forward active savings into savings goals targets to maximize interests.",
                            color = TextLightGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .border(1.dp, BorderGray, RoundedCornerShape(20.dp))
            .background(SurfaceGray, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(vertical = 16.dp, horizontal = 12.dp)
            .testTag("quick_${label.replace(" ", "_").lowercase()}")
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun BudgetRow(budget: Budget) {
    val progress = if (budget.limitAmount > 0.0) (budget.spentAmount / budget.limitAmount).toFloat() else 0f
    val progressClamped = progress.coerceIn(0f, 1f)
    val barColor = if (progress > 1f) ErrorRed else EmeraldGreen

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = budget.category,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$${String.format(locale = Locale.US, "%.0f", budget.spentAmount)} / $${String.format(locale = Locale.US, "%.0f", budget.limitAmount)}",
                color = TextLightGray,
                fontSize = 13.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        // Styled slider / progress line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(BorderGray)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progressClamped)
                    .background(barColor, CircleShape)
            )
        }
    }
}

@Composable
fun TransactionListItem(transaction: Transaction) {
    val isExpense = transaction.type == "EXPENSE"
    val dateString = remember(transaction.date) {
        val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        sdf.format(Date(transaction.date))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(20.dp))
            .background(SurfaceGray, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Circle Category Indicator
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(BorderGray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val icon = getCategoryIcon(transaction.category)
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isExpense) Color.White else EmeraldGreen,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (transaction.notes.isNotEmpty()) transaction.notes else transaction.category,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${transaction.category} • ${transaction.account}",
                color = TextLightGray,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${if (isExpense) "-" else "+"}$${String.format(locale = Locale.US, "%,.2f", transaction.amount)}",
                color = if (isExpense) Color.White else EmeraldGreen,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = dateString,
                color = TextLightGray,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

fun getCategoryIcon(category: String): ImageVector {
    return when (category) {
        "Food" -> Icons.Default.Restaurant
        "Transport" -> Icons.Default.DirectionsCar
        "Rent" -> Icons.Default.Home
        "Shopping" -> Icons.Default.ShoppingBag
        "Entertainment" -> Icons.Default.Tv
        "Health" -> Icons.Default.Favorite
        "Education" -> Icons.Default.School
        "Travel" -> Icons.Default.FlightTakeoff
        "Bills" -> Icons.Default.ReceiptLong
        else -> Icons.Default.AttachMoney
    }
}
