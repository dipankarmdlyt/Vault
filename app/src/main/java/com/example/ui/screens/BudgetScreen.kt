package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Budget
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BudgetScreen(
    viewModel: FinanceViewModel
) {
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    var showAddBudgetDialog by remember { mutableStateOf(false) }

    val monthStr = remember {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        sdf.format(Date())
    }

    // Calculate total limit vs spent
    val totalLimit = budgets.find { it.category == "Total" }?.limitAmount ?: 0.0
    val totalSpent = budgets.find { it.category == "Total" }?.spentAmount ?: 0.0
    val totalRemaining = (totalLimit - totalSpent).coerceAtLeast(0.0)
    val totalProgress = if (totalLimit > 0.0) (totalSpent / totalLimit).toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Budgets",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track limits for $monthStr",
                    color = TextLightGray,
                    fontSize = 13.sp
                )
            }

            // Create Budget FAB alternative
            Button(
                onClick = { showAddBudgetDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = PureBlack),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("add_budget_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Set Limit", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // --- High-level Global Card ---
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderGray, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(BorderGray, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PieChart,
                                        contentDescription = null,
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Global Fuel Budget",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Text(
                                text = "${(totalProgress * 100).toInt()}% USED",
                                color = if (totalProgress > 1f) ErrorRed else EmeraldGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("Total Spending Limit", fontSize = 11.sp, color = TextLightGray)
                                Text(
                                    text = "$${String.format(locale = Locale.US, "%,.2f", totalLimit)}",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("Remaining Safety Info", fontSize = 11.sp, color = TextLightGray)
                                Text(
                                    text = "$${String.format(locale = Locale.US, "%,.2f", totalRemaining)}",
                                    color = if (totalProgress > 1f) ErrorRed else EmeraldGreen,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Large Progress bar
                        val clampedProg = totalProgress.coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(BorderGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(clampedProg)
                                    .background(
                                        if (totalProgress > 1.0f) ErrorRed 
                                        else if (totalProgress > 0.8f) WarningOrange 
                                        else EmeraldGreen,
                                        CircleShape
                                    )
                            )
                        }
                    }
                }
            }

            // --- Categories Header ---
            item {
                Text(
                    text = "Category Limits",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // --- List of individual category budgets ---
            val categoryBudgetsOnly = budgets.filter { it.category != "Total" }
            if (categoryBudgetsOnly.isEmpty()) {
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
                            text = "No category budgets set. Try creating one!",
                            color = TextLightGray,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(categoryBudgetsOnly) { budget ->
                    InteractiveBudgetCard(
                        budget = budget,
                        onDelete = { viewModel.deleteBudget(budget.id) }
                    )
                }
            }
        }
    }

    // --- Create Limit Dialog ---
    if (showAddBudgetDialog) {
        var limitAmount by remember { mutableStateOf("") }
        var selectedCategory by remember { mutableStateOf("Food") }
        var categoryMenuExpanded by remember { mutableStateOf(false) }
        val categoryOptions = listOf("Total", "Food", "Transport", "Rent", "Shopping", "Entertainment", "Health", "Education", "Travel", "Bills", "Other")

        AlertDialog(
            onDismissRequest = { showAddBudgetDialog = false },
            title = {
                Text(
                    text = "Set Monthly Limit",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Category Selector Dropdown
                    Column {
                        Text("Category", color = TextLightGray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
                                .background(SurfaceGray, RoundedCornerShape(12.dp))
                                .clickable { categoryMenuExpanded = true }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = selectedCategory, color = Color.White)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                            }

                            DropdownMenu(
                                expanded = categoryMenuExpanded,
                                onDismissRequest = { categoryMenuExpanded = false },
                                modifier = Modifier.background(SurfaceGray)
                            ) {
                                categoryOptions.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt, color = Color.White) },
                                        onClick = {
                                            selectedCategory = opt
                                            categoryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Limit Input
                    Column {
                        Text("Monthly Limit ($)", color = TextLightGray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(6.dp))
                        TextField(
                            value = limitAmount,
                            onValueChange = { limitAmount = it },
                            placeholder = { Text("e.g. 500", color = TextLightGray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceGray,
                                unfocusedContainerColor = SurfaceGray,
                                focusedIndicatorColor = EmeraldGreen,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("budget_limit_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val limit = limitAmount.toDoubleOrNull() ?: 0.0
                        if (limit > 0.0) {
                            viewModel.addBudget(selectedCategory, limit)
                            showAddBudgetDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = PureBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("budget_save_btn")
                ) {
                    Text("Apply Limit", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddBudgetDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text("Cancel")
                }
            },
            containerColor = SurfaceGray,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun InteractiveBudgetCard(
    budget: Budget,
    onDelete: () -> Unit
) {
    val progress = if (budget.limitAmount > 0.0) (budget.spentAmount / budget.limitAmount).toFloat() else 0f
    val remaining = (budget.limitAmount - budget.spentAmount).coerceAtLeast(0.0)
    val percentage = (progress * 100).toInt()
    val progressClamped = progress.coerceIn(0f, 1f)

    val colorIndicator = if (progress > 1f) ErrorRed 
                        else if (progress > 0.8f) WarningOrange 
                        else EmeraldGreen

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(20.dp))
            .background(SurfaceGray, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(colorIndicator, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = budget.category,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Delete Button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Budget",
                        tint = TextLightGray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("Spent to Date", color = TextLightGray, fontSize = 11.sp)
                    Text(
                        text = "$${String.format(locale = Locale.US, "%,.2f", budget.spentAmount)}",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Consumption", color = TextLightGray, fontSize = 11.sp)
                    Text(
                        text = "$percentage%",
                        color = colorIndicator,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Limit Remaining", color = TextLightGray, fontSize = 11.sp)
                    Text(
                        text = "$${String.format(locale = Locale.US, "%,.2f", remaining)}",
                        color = if (progress > 1f) ErrorRed else TextLightGray,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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
                        .fillMaxWidth(progressClamped)
                        .background(colorIndicator, CircleShape)
                )
            }
        }
    }
}
