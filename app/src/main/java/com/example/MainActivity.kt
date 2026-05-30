package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.Transaction
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: FinanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppHost(viewModel)
            }
        }
    }
}

@Composable
fun MainAppHost(viewModel: FinanceViewModel) {
    val loggedInState by viewModel.userLoggedIn.collectAsStateWithLifecycle()
    var appUnlocked by remember { mutableStateOf(false) }

    if (!loggedInState || !appUnlocked) {
        AuthScreen(onUnlock = { appUnlocked = true })
    } else {
        MainScaffold(
            viewModel = viewModel,
            onLockRequest = { appUnlocked = false }
        )
    }
}

@Composable
fun MainScaffold(
    viewModel: FinanceViewModel,
    onLockRequest: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Dashboard, 1 = Transactions, 2 = Budget, 3 = Goals, 4 = Settings
    var showQuickAddDialog by remember { mutableStateOf(false) }
    var preselectedAddType by remember { mutableStateOf("EXPENSE") }
    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }
    var navigateDirectToNotifications by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = PureBlack,
        bottomBar = {
            // High fidelity rounded floating Bottom Nav Bar with M3 Active Pills
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                NavigationBar(
                    containerColor = PureBlack,
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .border(1.dp, BorderGray, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                ) {
                    val navItems = listOf(
                        Triple("Vault", Icons.Default.Dashboard, 0),
                        Triple("Ledger", Icons.Default.ReceiptLong, 1),
                        Triple("Limits", Icons.Default.PieChart, 2),
                        Triple("Savings", Icons.Default.MonetizationOn, 3),
                        Triple("Systems", Icons.Default.Settings, 4)
                    )

                    navItems.forEach { (label, icon, tabIdx) ->
                        val active = selectedTab == tabIdx
                        NavigationBarItem(
                            selected = active,
                            onClick = {
                                if (tabIdx == 4) {
                                    navigateDirectToNotifications = false
                                }
                                selectedTab = tabIdx
                            },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (active) PureBlack else Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    color = if (active) EmeraldGreen else TextLightGray,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = EmeraldGreen,
                                selectedIconColor = PureBlack,
                                unselectedIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("nav_tab_$tabIdx")
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // Quick input floating action button at bottom-right
            FloatingActionButton(
                onClick = {
                    preselectedAddType = "EXPENSE"
                    editingTransaction = null
                    showQuickAddDialog = true
                },
                containerColor = EmeraldGreen,
                contentColor = PureBlack,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 12.dp, end = 4.dp)
                    .size(56.dp)
                    .testTag("main_quick_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Quick Add Entry",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToTransactions = { selectedTab = 1 },
                    onQuickAddTransaction = { type ->
                        preselectedAddType = type
                        editingTransaction = null
                        showQuickAddDialog = true
                    },
                    onOpenNotifications = {
                        navigateDirectToNotifications = true
                        selectedTab = 4 // switch to Settings and trigger sub view directly
                    }
                )
                1 -> TransactionsScreen(
                    viewModel = viewModel,
                    onEditTransaction = { tx ->
                        editingTransaction = tx
                        preselectedAddType = tx.type
                        showQuickAddDialog = true
                    }
                )
                2 -> BudgetScreen(viewModel = viewModel)
                3 -> GoalsScreen(viewModel = viewModel)
                4 -> SettingsScreen(
                    viewModel = viewModel,
                    onLogoutPressed = {
                        viewModel.toggleUserLoginState()
                        onLockRequest()
                    },
                    showNotificationsDirectly = navigateDirectToNotifications
                )
            }
        }
    }

    // --- Unified Add / Edit Transaction Dialog Slider ---
    if (showQuickAddDialog || editingTransaction != null) {
        var txAmount by remember { mutableStateOf(editingTransaction?.amount?.toString() ?: "") }
        var txType by remember { mutableStateOf(editingTransaction?.type ?: preselectedAddType) }
        var txCategory by remember { mutableStateOf(editingTransaction?.category ?: "Food") }
        var txAccount by remember { mutableStateOf(editingTransaction?.account ?: "Apple Wallet") }
        var txPayment by remember { mutableStateOf(editingTransaction?.paymentMethod ?: "Apple Pay") }
        var txNotes by remember { mutableStateOf(editingTransaction?.notes ?: "") }

        var categoryExpanded by remember { mutableStateOf(false) }
        val categoryOptions = listOf("Food", "Transport", "Rent", "Shopping", "Entertainment", "Health", "Education", "Travel", "Bills", "Other")

        AlertDialog(
            onDismissRequest = {
                showQuickAddDialog = false
                editingTransaction = null
            },
            title = {
                Text(
                    text = if (editingTransaction != null) "Adjust Ledger Entry" else "Instant Log Entry",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Type Selector Toggle Block (Income / Expense)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
                            .background(PureBlack, RoundedCornerShape(12.dp))
                            .padding(2.dp)
                    ) {
                        listOf("EXPENSE", "INCOME").forEach { typeOption ->
                            val activeVal = txType == typeOption
                            val selectedColor = if (typeOption == "EXPENSE") ErrorRed else SuccessGreen
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (activeVal) selectedColor.copy(alpha = 0.15f) else Color.Transparent)
                                    .clickable { txType = typeOption }
                                    .padding(vertical = 8.dp)
                                    .testTag("dialog_tx_type_$typeOption"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = typeOption,
                                    color = if (activeVal) selectedColor else TextLightGray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Amount Text input panel
                    Column {
                        Text("Amount Status ($)", color = TextLightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        TextField(
                            value = txAmount,
                            onValueChange = { txAmount = it },
                            placeholder = { Text("e.g. 120.00", color = TextLightGray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = PureBlack,
                                unfocusedContainerColor = PureBlack,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = EmeraldGreen,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
                                .testTag("tx_amount_input")
                        )
                    }

                    // Category Selector
                    Column {
                        Text("Category Target", color = TextLightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
                                .background(PureBlack, RoundedCornerShape(12.dp))
                                .clickable { categoryExpanded = true }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = txCategory, color = Color.White, fontSize = 14.sp)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                            }
                            DropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = { categoryExpanded = false },
                                modifier = Modifier.background(SurfaceGray)
                            ) {
                                categoryOptions.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt, color = Color.White) },
                                        onClick = {
                                            txCategory = opt
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Account & Payment method panel info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Vault Account", color = TextLightGray, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            TextField(
                                value = txAccount,
                                onValueChange = { txAccount = it },
                                placeholder = { Text("Chase, Cash...", color = TextLightGray, fontSize = 12.sp) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = PureBlack,
                                    unfocusedContainerColor = PureBlack,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedIndicatorColor = EmeraldGreen,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
                                    .testTag("tx_account_input")
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Payment Gateway", color = TextLightGray, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            TextField(
                                value = txPayment,
                                onValueChange = { txPayment = it },
                                placeholder = { Text("Apple Pay, Visa...", color = TextLightGray, fontSize = 12.sp) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = PureBlack,
                                    unfocusedContainerColor = PureBlack,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedIndicatorColor = EmeraldGreen,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
                                    .testTag("tx_payment_input")
                            )
                        }
                    }

                    // Optional Memo notes
                    Column {
                        Text("Add Memo / Notes", color = TextLightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        TextField(
                            value = txNotes,
                            onValueChange = { txNotes = it },
                            placeholder = { Text("Whole Foods grocery store...", color = TextLightGray) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = PureBlack,
                                unfocusedContainerColor = PureBlack,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = EmeraldGreen,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
                                .testTag("tx_notes_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = txAmount.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            if (editingTransaction != null) {
                                val original = editingTransaction!!
                                val updated = original.copy(
                                    amount = amt,
                                    type = txType,
                                    category = txCategory,
                                    account = txAccount,
                                    paymentMethod = txPayment,
                                    notes = txNotes
                                )
                                viewModel.updateTransaction(updated, original)
                            } else {
                                viewModel.addTransaction(
                                    amount = amt,
                                    type = txType,
                                    category = txCategory,
                                    account = txAccount,
                                    paymentMethod = txPayment,
                                    notes = txNotes
                                )
                            }
                            showQuickAddDialog = false
                            editingTransaction = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = PureBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("tx_submit_btn")
                ) {
                    Text("Secure Record", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showQuickAddDialog = false
                        editingTransaction = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text("Discard")
                }
            },
            containerColor = SurfaceGray,
            shape = RoundedCornerShape(24.dp)
        )
    }
}
