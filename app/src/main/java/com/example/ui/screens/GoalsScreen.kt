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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MonetizationOn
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
import com.example.data.model.Goal
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import java.util.Locale

@Composable
fun GoalsScreen(
    viewModel: FinanceViewModel
) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var selectedGoalForDeposit by remember { mutableStateOf<Goal?>(null) }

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
                    text = "Savings Goals",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track your long term wealth",
                    color = TextLightGray,
                    fontSize = 13.sp
                )
            }

            // Create Goal Button
            Button(
                onClick = { showAddGoalDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = PureBlack),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("create_goal_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Goal", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (goals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = BorderGray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No savings goals. Target a camera, car or emergency fund!",
                        color = TextLightGray,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(goals) { goal ->
                    InteractiveGoalCard(
                        goal = goal,
                        onDeposit = { selectedGoalForDeposit = goal },
                        onDelete = { viewModel.deleteGoal(goal.id) }
                    )
                }
            }
        }
    }

    // --- Create Goal Dialog ---
    if (showAddGoalDialog) {
        var goalName by remember { mutableStateOf("") }
        var targetAmount by remember { mutableStateOf("") }
        var initialAmount by remember { mutableStateOf("") }
        var estDate by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddGoalDialog = false },
            title = {
                Text(text = "New Savings Target", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text("Goal Name", color = TextLightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        TextField(
                            value = goalName,
                            onValueChange = { goalName = it },
                            placeholder = { Text("e.g. MacBook Pro, Emergency Fund", color = TextLightGray) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceGray,
                                unfocusedContainerColor = SurfaceGray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = EmeraldGreen,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("goal_name_input")
                        )
                    }

                    Column {
                        Text("Target Amount ($)", color = TextLightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        TextField(
                            value = targetAmount,
                            onValueChange = { targetAmount = it },
                            placeholder = { Text("e.g. 2500", color = TextLightGray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceGray,
                                unfocusedContainerColor = SurfaceGray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = EmeraldGreen,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("goal_target_input")
                        )
                    }

                    Column {
                        Text("Current Savings ($)", color = TextLightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        TextField(
                            value = initialAmount,
                            onValueChange = { initialAmount = it },
                            placeholder = { Text("e.g. 500", color = TextLightGray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceGray,
                                unfocusedContainerColor = SurfaceGray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = EmeraldGreen,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("goal_initial_input")
                        )
                    }

                    Column {
                        Text("Estimated Completion Date", color = TextLightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        TextField(
                            value = estDate,
                            onValueChange = { estDate = it },
                            placeholder = { Text("e.g. Dec 2026", color = TextLightGray) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceGray,
                                unfocusedContainerColor = SurfaceGray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = EmeraldGreen,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("goal_date_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val limit = targetAmount.toDoubleOrNull() ?: 0.0
                        val current = initialAmount.toDoubleOrNull() ?: 0.0
                        if (goalName.isNotEmpty() && limit > 0.0) {
                            viewModel.addGoal(goalName, limit, current, estDate)
                            showAddGoalDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = PureBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("goal_submit_btn")
                ) {
                    Text("Create Goal", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddGoalDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text("Cancel")
                }
            },
            containerColor = SurfaceGray,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // --- Deposit/Contribution Dialog ---
    if (selectedGoalForDeposit != null) {
        val activeGoal = selectedGoalForDeposit!!
        var depositAmount by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { selectedGoalForDeposit = null },
            title = {
                Text(text = "Contribute: ${activeGoal.name}", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Target Amount: $${String.format(locale = Locale.US, "%,.2f", activeGoal.targetAmount)} (Currently saved: $${String.format(locale = Locale.US, "%,.2f", activeGoal.currentAmount)})",
                        color = TextLightGray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text("Desposit Amount ($)", color = TextLightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    TextField(
                        value = depositAmount,
                        onValueChange = { depositAmount = it },
                        placeholder = { Text("e.g. 200", color = TextLightGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = SurfaceGray,
                            unfocusedContainerColor = SurfaceGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = EmeraldGreen,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("goal_deposit_amount_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val contribution = depositAmount.toDoubleOrNull() ?: 0.0
                        if (contribution > 0.0) {
                            viewModel.contributeToGoal(activeGoal, contribution)
                            selectedGoalForDeposit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = PureBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("goal_deposit_confirm_btn")
                ) {
                    Text("Save Funds", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedGoalForDeposit = null },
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
fun InteractiveGoalCard(
    goal: Goal,
    onDeposit: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (goal.targetAmount > 0.0) (goal.currentAmount / goal.targetAmount).toFloat() else 0f
    val percentage = (progress * 100).toInt()
    val progressClamped = progress.coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
            .background(SurfaceGray, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = goal.name,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Target due: ${goal.estimatedCompletionDate}",
                        color = TextLightGray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Goal",
                        tint = TextLightGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("COMPLETED STATUS", color = TextLightGray, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text(
                        text = "$percentage%",
                        color = EmeraldGreen,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("CURRENT PROGRESS", color = TextLightGray, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text(
                        text = "$${String.format(locale = Locale.US, "%,.0f", goal.currentAmount)} / $${String.format(locale = Locale.US, "%,.0f", goal.targetAmount)}",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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
                        .fillMaxWidth(progressClamped)
                        .background(EmeraldGreen, CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action contribution button
            Button(
                onClick = onDeposit,
                colors = ButtonDefaults.buttonColors(containerColor = BorderGray, contentColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("deposit_goal_${goal.id}")
            ) {
                Text("Contribute Funds", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}
