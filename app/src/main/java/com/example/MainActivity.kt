package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.data.entity.PersonEntity
import com.example.ui.AppLaunchState
import com.example.ui.BillBuxViewModel
import com.example.ui.NavigationTab
import com.example.ui.screens.attendance.AttendanceScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.more.MoreScreen
import com.example.ui.screens.onboarding.SplashScreen
import com.example.ui.screens.onboarding.WelcomeOnboardingScreen
import com.example.ui.screens.payments.AddPaymentDialog
import com.example.ui.screens.people.AddPersonDialog
import com.example.ui.screens.people.PeopleScreen
import com.example.ui.screens.people.PersonProfileScreen
import com.example.ui.screens.quantity.DailyQuantityDialog
import com.example.ui.screens.reports.ReportsScreen
import com.example.ui.screens.settlement.SettlementDialog
import com.example.ui.theme.BillBuxGreenPrimary
import com.example.ui.theme.BillBuxTheme

class MainActivity : ComponentActivity() {
    private val viewModel: BillBuxViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BillBuxTheme {
                val launchState by viewModel.launchState.collectAsState()

                when (val state = launchState) {
                    is AppLaunchState.Loading -> {
                        SplashScreen()
                    }
                    is AppLaunchState.NeedsOnboarding -> {
                        WelcomeOnboardingScreen(viewModel = viewModel)
                    }
                    is AppLaunchState.Ready -> {
                        MainAppContent(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: BillBuxViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val selectedPersonId by viewModel.selectedPersonId.collectAsState()

    var showAddPersonDialog by remember { mutableStateOf(false) }
    var editingPerson by remember { mutableStateOf<PersonEntity?>(null) }
    var showDailyQuantityDialog by remember { mutableStateOf(false) }
    var showPaymentDialogForPerson by remember { mutableStateOf<Long?>(null) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var showSettlementDialogForPerson by remember { mutableStateOf<Long?>(null) }
    var showSettlementDialog by remember { mutableStateOf(false) }

    // Android System Back Handling
    BackHandler(enabled = selectedPersonId != null || currentTab != NavigationTab.HOME) {
        if (selectedPersonId != null) {
            viewModel.selectPerson(null)
        } else if (currentTab != NavigationTab.HOME) {
            viewModel.selectTab(NavigationTab.HOME)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        bottomBar = {
            if (selectedPersonId == null) {
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                    containerColor = Color.White,
                    contentColor = BillBuxGreenPrimary
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        selected = currentTab == NavigationTab.HOME,
                        onClick = { viewModel.selectTab(NavigationTab.HOME) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BillBuxGreenPrimary,
                            indicatorColor = Color(0xFFD1FAE5)
                        ),
                        modifier = Modifier.testTag("nav_home")
                    )

                    NavigationBarItem(
                        icon = { Icon(Icons.Default.People, contentDescription = "People") },
                        label = { Text("People", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        selected = currentTab == NavigationTab.PEOPLE,
                        onClick = { viewModel.selectTab(NavigationTab.PEOPLE) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BillBuxGreenPrimary,
                            indicatorColor = Color(0xFFD1FAE5)
                        ),
                        modifier = Modifier.testTag("nav_people")
                    )

                    NavigationBarItem(
                        icon = { Icon(Icons.Default.DateRange, contentDescription = "Attendance") },
                        label = { Text("Attendance", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        selected = currentTab == NavigationTab.ATTENDANCE,
                        onClick = { viewModel.selectTab(NavigationTab.ATTENDANCE) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BillBuxGreenPrimary,
                            indicatorColor = Color(0xFFD1FAE5)
                        ),
                        modifier = Modifier.testTag("nav_attendance")
                    )

                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Assessment, contentDescription = "Reports") },
                        label = { Text("Reports", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        selected = currentTab == NavigationTab.REPORTS,
                        onClick = { viewModel.selectTab(NavigationTab.REPORTS) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BillBuxGreenPrimary,
                            indicatorColor = Color(0xFFD1FAE5)
                        ),
                        modifier = Modifier.testTag("nav_reports")
                    )

                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Menu, contentDescription = "More") },
                        label = { Text("More", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        selected = currentTab == NavigationTab.MORE,
                        onClick = { viewModel.selectTab(NavigationTab.MORE) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BillBuxGreenPrimary,
                            indicatorColor = Color(0xFFD1FAE5)
                        ),
                        modifier = Modifier.testTag("nav_more")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedPersonId != null) {
                PersonProfileScreen(
                    personId = selectedPersonId!!,
                    viewModel = viewModel,
                    onBack = { viewModel.selectPerson(null) },
                    onAddPaymentClick = { pid ->
                        showPaymentDialogForPerson = pid
                        showPaymentDialog = true
                    },
                    onSettlementClick = { pid ->
                        showSettlementDialogForPerson = pid
                        showSettlementDialog = true
                    },
                    onEditClick = { personToEdit ->
                        editingPerson = personToEdit
                        showAddPersonDialog = true
                    }
                )
            } else {
                when (currentTab) {
                    NavigationTab.HOME -> {
                        HomeScreen(
                            viewModel = viewModel,
                            onNavigateToAddPerson = {
                                editingPerson = null
                                showAddPersonDialog = true
                            },
                            onNavigateToAttendance = {
                                viewModel.selectTab(NavigationTab.ATTENDANCE)
                            },
                            onNavigateToAddPayment = { pid ->
                                showPaymentDialogForPerson = pid
                                showPaymentDialog = true
                            },
                            onNavigateToDailyBill = {
                                showDailyQuantityDialog = true
                            },
                            onNavigateToSettlement = { pid ->
                                showSettlementDialogForPerson = pid
                                showSettlementDialog = true
                            },
                            onNavigateToReports = {
                                viewModel.selectTab(NavigationTab.REPORTS)
                            },
                            onNavigateToPersonProfile = { pid ->
                                viewModel.selectPerson(pid)
                            }
                        )
                    }

                    NavigationTab.PEOPLE -> {
                        PeopleScreen(
                            viewModel = viewModel,
                            onNavigateToAddPerson = {
                                editingPerson = null
                                showAddPersonDialog = true
                            },
                            onNavigateToPersonProfile = { pid ->
                                viewModel.selectPerson(pid)
                            }
                        )
                    }

                    NavigationTab.ATTENDANCE -> {
                        AttendanceScreen(viewModel = viewModel)
                    }

                    NavigationTab.REPORTS -> {
                        ReportsScreen(viewModel = viewModel)
                    }

                    NavigationTab.MORE -> {
                        MoreScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }

    // Add / Edit Person Dialog
    if (showAddPersonDialog) {
        AddPersonDialog(
            initialPerson = editingPerson,
            onDismiss = {
                showAddPersonDialog = false
                editingPerson = null
            },
            onSave = { name, phone, serviceType, billingType, baseRatePaise, unit, leaves, isDailyPaid ->
                if (editingPerson != null) {
                    val updated = editingPerson!!.copy(
                        name = name,
                        phone = phone,
                        serviceType = serviceType,
                        billingType = billingType,
                        baseRatePaise = baseRatePaise,
                        unit = unit,
                        paidLeavesAllowedPerMonth = leaves,
                        isDailyPaidLeaveEligible = isDailyPaid
                    )
                    viewModel.updatePerson(
                        person = updated,
                        onSuccess = {
                            showAddPersonDialog = false
                            editingPerson = null
                        },
                        onError = {}
                    )
                } else {
                    viewModel.addPerson(
                        name = name,
                        phone = phone,
                        serviceType = serviceType,
                        billingType = billingType,
                        baseRatePaise = baseRatePaise,
                        unit = unit,
                        paidLeavesAllowed = leaves,
                        isDailyPaidLeaveEligible = isDailyPaid,
                        onSuccess = {
                            showAddPersonDialog = false
                        },
                        onError = {}
                    )
                }
            }
        )
    }

    // Daily Quantity Dialog
    if (showDailyQuantityDialog) {
        DailyQuantityDialog(
            viewModel = viewModel,
            onDismiss = { showDailyQuantityDialog = false }
        )
    }

    // Add Payment Dialog
    if (showPaymentDialog) {
        AddPaymentDialog(
            initialPersonId = showPaymentDialogForPerson,
            viewModel = viewModel,
            onDismiss = {
                showPaymentDialog = false
                showPaymentDialogForPerson = null
            }
        )
    }

    // Settlement Dialog
    if (showSettlementDialog) {
        SettlementDialog(
            initialPersonId = showSettlementDialogForPerson,
            viewModel = viewModel,
            onDismiss = {
                showSettlementDialog = false
                showSettlementDialogForPerson = null
            }
        )
    }
}
