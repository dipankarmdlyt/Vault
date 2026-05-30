package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FinNotification
import com.example.data.model.RecurringRule
import com.example.data.model.SubscriptionItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    viewModel: FinanceViewModel,
    onLogoutPressed: () -> Unit,
    showNotificationsDirectly: Boolean = false
) {
    val subscriptions by viewModel.subscriptions.collectAsStateWithLifecycle()
    val recurringRules by viewModel.recurringRules.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val bioEnabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()
    val pinEnabled by viewModel.pinLockEnabled.collectAsStateWithLifecycle()

    var activeSubSection by remember { mutableStateOf(showNotificationsDirectly) } // true if viewing Notifications Tray, false if general settings

    // Calculations for Subscriptions summary
    val monthlySubCost = subscriptions.filter { it.isActive }.sumOf { 
        if (it.billingCycle == "Monthly") it.cost else it.cost / 12.0
    }
    val annualSubCost = monthlySubCost * 12.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 20.dp)
    ) {
        // Dynamic Header selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (activeSubSection) "System Alerts" else "Control Center",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (activeSubSection) "System event logs and smart checks" else "Manage subscriptions, bills and security",
                    color = TextLightGray,
                    fontSize = 13.sp
                )
            }

            // Quick toggle to notifications
            Text(
                text = if (activeSubSection) "Done" else "Alerts (${notifications.filter { !it.isRead }.size})",
                color = EmeraldGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { activeSubSection = !activeSubSection }
                    .padding(8.dp)
                    .testTag("toggle_settings_subsection")
            )
        }

        if (activeSubSection) {
            // --- Live Notification Messages Center ---
            NotificationsCenterList(
                notifications = notifications,
                onMarkRead = { viewModel.markNotificationRead(it) },
                onDelete = { viewModel.deleteNotification(it.id) },
                onClose = { activeSubSection = false }
            )
        } else {
            // --- Standard Control center dashboard ---
            LazyColumn(
                modifier = Modifier.fillWeightAndMargin(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // profile
                item {
                    ProfileBlock(
                        username = "Marcus Vance",
                        tier = "VAULT METAL MEMBER",
                        onLogout = onLogoutPressed
                    )
                }

                // Subscription tracker card module
                item {
                    SubscriptionTrackerCard(
                        monthlyCost = monthlySubCost,
                        annualCost = annualSubCost,
                        subscriptionsList = subscriptions,
                        onToggleActive = { viewModel.toggleSubscriptionActive(it) },
                        onDelete = { viewModel.deleteSubscription(it.id) }
                    )
                }

                // Recurring bills module
                item {
                    RecurringBillsCard(
                        rulesList = recurringRules,
                        onTogglePause = { viewModel.togglePauseRecurringRule(it) },
                        onDelete = { viewModel.deleteRecurringRule(it.id) }
                    )
                }

                // Lock security settings
                item {
                    SecuritySettingCard(
                        biometric = bioEnabled,
                        pinLock = pinEnabled,
                        onToggleBiometric = { viewModel.toggleBiometric() },
                        onTogglePin = { viewModel.togglePinLock() }
                    )
                }
            }
        }
    }
}

// Helpers extension
fun Modifier.fillWeightAndMargin(): Modifier = this.fillMaxHeight().fillMaxWidth()

@Composable
fun ProfileBlock(
    username: String,
    tier: String,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(20.dp))
            .background(SurfaceGray, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(EmeraldGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Face,
                contentDescription = null,
                tint = PureBlack,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = username,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = tier,
                color = EmeraldGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = BorderGray, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Lock", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SubscriptionTrackerCard(
    monthlyCost: Double,
    annualCost: Double,
    subscriptionsList: List<SubscriptionItem>,
    onToggleActive: (SubscriptionItem) -> Unit,
    onDelete: (SubscriptionItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
            .background(SurfaceGray, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.CreditCard,
                contentDescription = null,
                tint = EmeraldGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Subscriptions Tracker",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Monthly Outgo", color = TextLightGray, fontSize = 11.sp)
                Text(
                    text = "$${String.format(locale = Locale.US, "%.2f", monthlyCost)}",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("Annualized Outgo", color = TextLightGray, fontSize = 11.sp)
                Text(
                    text = "$${String.format(locale = Locale.US, "%.2f", annualCost)}",
                    color = TextLightGray,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Divider(color = BorderGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 16.dp))

        if (subscriptionsList.isEmpty()) {
            Text(
                text = "No trackable subscription assets found.",
                color = TextLightGray,
                fontSize = 13.sp
            )
        } else {
            subscriptionsList.forEach { sub ->
                SubscriptionRowItem(
                    sub = sub,
                    onToggleActive = { onToggleActive(sub) },
                    onDelete = { onDelete(sub) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun SubscriptionRowItem(
    sub: SubscriptionItem,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(sub.nextPaymentDate) {
        val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
        sdf.format(Date(sub.nextPaymentDate))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(16.dp))
            .background(PureBlack, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = sub.name,
                    color = if (sub.isActive) Color.White else TextLightGray,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (sub.isActive) TextDecoration.None else TextDecoration.LineThrough
                )
                if (!sub.isActive) {
                    Text(
                        text = " paused",
                        color = WarningOrange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
            Text(
                text = "Renewal: $dateStr (${sub.billingCycle})",
                color = TextLightGray,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "$${String.format(locale = Locale.US, "%.2f", sub.cost)}",
                color = if (sub.isActive) Color.White else TextLightGray,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Switch(
                checked = sub.isActive,
                onCheckedChange = { onToggleActive() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureBlack,
                    checkedTrackColor = EmeraldGreen,
                    uncheckedThumbColor = BorderGray,
                    uncheckedTrackColor = SurfaceGray
                ),
                modifier = Modifier.scaleSwitch()
            )

            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun RecurringBillsCard(
    rulesList: List<RecurringRule>,
    onTogglePause: (RecurringRule) -> Unit,
    onDelete: (RecurringRule) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
            .background(SurfaceGray, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.EventRepeat,
                contentDescription = null,
                tint = EmeraldGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Recurring Bills & EMIs",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (rulesList.isEmpty()) {
            Text(
                text = "No recurring billing contracts loaded.",
                color = TextLightGray,
                fontSize = 13.sp
            )
        } else {
            rulesList.forEach { rule ->
                val dateStr = remember(rule.nextDueDate) {
                    val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
                    sdf.format(Date(rule.nextDueDate))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderGray, RoundedCornerShape(16.dp))
                        .background(PureBlack, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = rule.name,
                                color = if (!rule.isPaused) Color.White else TextLightGray,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (!rule.isPaused) TextDecoration.None else TextDecoration.LineThrough
                            )
                            if (rule.isPaused) {
                                Text(
                                    text = " paused",
                                    color = WarningOrange,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }
                        }
                        Text(
                            text = "Next auto-pay: $dateStr (${rule.period})",
                            color = TextLightGray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$${String.format(locale = Locale.US, "%.0f", rule.amount)}",
                            color = if (!rule.isPaused) Color.White else TextLightGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Switch(
                            checked = !rule.isPaused,
                            onCheckedChange = { onTogglePause(rule) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureBlack,
                                checkedTrackColor = EmeraldGreen,
                                uncheckedThumbColor = BorderGray,
                                uncheckedTrackColor = SurfaceGray
                            ),
                            modifier = Modifier.scaleSwitch()
                        )

                        IconButton(onClick = { onDelete(rule) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun SecuritySettingCard(
    biometric: Boolean,
    pinLock: Boolean,
    onToggleBiometric: () -> Unit,
    onTogglePin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
            .background(SurfaceGray, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Security,
                contentDescription = null,
                tint = EmeraldGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Biometrics & Local PIN Lock",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Require Numeric PIN", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("Lock secure storage with 4-digit PIN code", color = TextLightGray, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
            }

            Switch(
                checked = pinLock,
                onCheckedChange = { onTogglePin() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureBlack,
                    checkedTrackColor = EmeraldGreen,
                    uncheckedThumbColor = BorderGray,
                    uncheckedTrackColor = SurfaceGray
                ),
                modifier = Modifier.testTag("pin_lock_switch")
            )
        }

        Divider(color = BorderGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Biometric Authentication", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("Unlock using active device fingerprint scan", color = TextLightGray, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
            }

            Switch(
                checked = biometric,
                onCheckedChange = { onToggleBiometric() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureBlack,
                    checkedTrackColor = EmeraldGreen,
                    uncheckedThumbColor = BorderGray,
                    uncheckedTrackColor = SurfaceGray
                ),
                modifier = Modifier.testTag("biometric_lock_switch")
            )
        }
    }
}

@Composable
fun NotificationsCenterList(
    notifications: List<FinNotification>,
    onMarkRead: (FinNotification) -> Unit,
    onDelete: (FinNotification) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 100.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onClose) {
                Text("Back to Controls", color = EmeraldGreen, fontWeight = FontWeight.SemiBold)
            }
        }

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = BorderGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "System alert buffers are clear.",
                        color = TextLightGray,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(notifications) { noti ->
                    NotificationCardItem(
                        noti = noti,
                        onMarkRead = { onMarkRead(noti) },
                        onDelete = { onDelete(noti) }
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationCardItem(
    noti: FinNotification,
    onMarkRead: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(noti.timestamp) {
        val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        sdf.format(Date(noti.timestamp))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (noti.isRead) BorderGray else EmeraldGreen.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .background(SurfaceGray, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(if (noti.isRead) BorderGray else EmeraldGreen.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val icon = when (noti.type) {
                "BUDGET_EXCEEDED" -> Icons.Default.Warning
                "BILL_DUE" -> Icons.Default.ReceiptLong
                "GOAL_MILESTONE" -> Icons.Default.EmojiEvents
                else -> Icons.Default.Info
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (noti.isRead) TextLightGray else EmeraldGreen,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = noti.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = dateStr,
                    color = TextLightGray,
                    fontSize = 10.sp
                )
            }

            Text(
                text = noti.message,
                color = TextLightGray,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!noti.isRead) {
                    TextButton(
                        onClick = onMarkRead,
                        modifier = Modifier.height(32.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("Dismiss", color = EmeraldGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Alert", tint = ErrorRed, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// Scale utility for switches
fun Modifier.scaleSwitch(scale: Float = 0.8f): Modifier = this
