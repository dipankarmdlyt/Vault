package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Transaction
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionsScreen(
    viewModel: FinanceViewModel,
    onEditTransaction: (Transaction) -> Unit
) {
    val transactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.transactionSearchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()

    val categories = listOf("All", "Food", "Transport", "Rent", "Shopping", "Entertainment", "Health", "Education", "Travel", "Bills", "Other")
    val types = listOf("All", "INCOME", "EXPENSE")

    var expandedTxId by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Transactions",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 24.dp, bottom = 16.dp)
        )

        // --- Search text bar ---
        TextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Search description, category, or account...", color = TextLightGray, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextLightGray) },
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderGray, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .testTag("search_transactions_input"),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SurfaceGray,
                unfocusedContainerColor = SurfaceGray,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Type filters (All, Income, Expense) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            types.forEach { type ->
                val isSelected = selectedType == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            1.dp,
                            if (isSelected) EmeraldGreen else BorderGray,
                            RoundedCornerShape(16.dp)
                        )
                        .background(
                            if (isSelected) EmeraldGreen.copy(alpha = 0.08f) else SurfaceGray,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { viewModel.updateSelectedTypeFilter(type) }
                        .padding(vertical = 10.dp)
                        .testTag("type_filter_$type"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (type == "All") "All Types" else type,
                        color = if (isSelected) EmeraldGreen else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Category horizontal scroll filter ---
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (isSelected) EmeraldGreen else BorderGray,
                            RoundedCornerShape(12.dp)
                        )
                        .background(
                            if (isSelected) EmeraldGreen.copy(alpha = 0.08f) else SurfaceGray,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.updateSelectedCategoryFilter(category) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("category_filter_$category"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category,
                        color = if (isSelected) EmeraldGreen else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- List of results ---
        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Inventory,
                        contentDescription = null,
                        tint = BorderGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No recorded transactions match.",
                        color = TextLightGray,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(transactions) { tx ->
                    InteractiveTransactionItem(
                        tx = tx,
                        isExpanded = expandedTxId == tx.id,
                        onToggleExpand = {
                            expandedTxId = if (expandedTxId == tx.id) null else tx.id
                        },
                        onEdit = {
                            expandedTxId = null
                            onEditTransaction(tx)
                        },
                        onDelete = {
                            expandedTxId = null
                            viewModel.deleteTransaction(tx)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveTransactionItem(
    tx: Transaction,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isExpense = tx.type == "EXPENSE"
    val dateStr = remember(tx.date) {
        val sdf = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault())
        sdf.format(Date(tx.date))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(20.dp))
            .background(SurfaceGray, RoundedCornerShape(20.dp))
            .clickable { onToggleExpand() }
            .padding(16.dp)
            .testTag("tx_${tx.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(BorderGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val icon = getCategoryIcon(tx.category)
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
                    text = if (tx.notes.isNotEmpty()) tx.notes else tx.category,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${tx.category} • ${tx.account}",
                    color = TextLightGray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isExpense) "-" else "+"}$${String.format(locale = Locale.US, "%,.2f", tx.amount)}",
                    color = if (isExpense) Color.White else EmeraldGreen,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tx.paymentMethod,
                    color = TextLightGray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Expanded Options panel
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Divider(color = BorderGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = dateStr,
                        color = TextLightGray,
                        fontSize = 12.sp
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .size(36.dp)
                                .background(BorderGray, CircleShape)
                                .testTag("edit_tx_btn_${tx.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Transaction",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(36.dp)
                                .background(ErrorRed.copy(alpha = 0.1f), CircleShape)
                                .testTag("delete_tx_btn_${tx.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Transaction",
                                tint = ErrorRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
