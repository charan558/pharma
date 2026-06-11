package com.example

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PharmaDashboardScreen(viewModel: PharmaViewModel) {
    val loggedInUser = viewModel.loggedInUser
    
    if (loggedInUser == null) {
        AuthLayoutScreen(viewModel = viewModel)
        return
    }

    val activeIdx = viewModel.selectedModuleIndex
    
    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(CorporateBlue)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    // Header title & info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ENTERPRISE ERP",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.75f),
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "MJ Happy Healthcare",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f))
                                    .clickable { /* No-op search */ },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            // Clean minimalistic Sign out button representing exit from AuthLayout
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f))
                                    .clickable { viewModel.logout() }
                                    .testTag("header_logout_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ExitToApp,
                                    contentDescription = "Log Out",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(WarningAmber),
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = loggedInUser.name.split(" ")
                                    .mapNotNull { it.firstOrNull() }
                                    .joinToString("")
                                    .uppercase()
                                    .take(2)
                                Text(
                                    text = initials,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SterileSlateDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3-Column Metrics Grid mimicking tailwind "grid grid-cols-3 gap-2"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // PTR Flow Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "PTR FLOW",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "₹4.2M",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // PTS Rate Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "PTS RATE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "14.2%",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // PTD Stock Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "PTD STOCK",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "892u",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Enterprise Bottom Navigation with Pills & Action Menus
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(BorderStroke(1.dp, SurfaceSlateBorder))
            ) {
                NavigationBarItem(
                    selected = activeIdx == 0,
                    onClick = { viewModel.selectedModuleIndex = 0 },
                    icon = { Icon(Icons.Default.Analytics, contentDescription = "Dashboard") },
                    label = { Text("Admin", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CorporateBlue,
                        indicatorColor = CorporateBlueLight,
                        unselectedIconColor = SlateGray
                    ),
                    modifier = Modifier.testTag("nav_admin")
                )
                NavigationBarItem(
                    selected = activeIdx == 1,
                    onClick = { viewModel.selectedModuleIndex = 1 },
                    icon = { Icon(Icons.Default.CorporateFare, contentDescription = "Hierarchy") },
                    label = { Text("Hierarchy", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CorporateBlue,
                        indicatorColor = CorporateBlueLight,
                        unselectedIconColor = SlateGray
                    ),
                    modifier = Modifier.testTag("nav_hierarchy")
                )
                NavigationBarItem(
                    selected = activeIdx == 2,
                    onClick = { viewModel.selectedModuleIndex = 2 },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Ordering") },
                    label = { Text("Portals", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CorporateBlue,
                        indicatorColor = CorporateBlueLight,
                        unselectedIconColor = SlateGray
                    ),
                    modifier = Modifier.testTag("nav_portals")
                )
                NavigationBarItem(
                    selected = activeIdx == 3,
                    onClick = { viewModel.selectedModuleIndex = 3 },
                    icon = { Icon(Icons.Default.Group, contentDescription = "CRM") },
                    label = { Text("CRM", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CorporateBlue,
                        indicatorColor = CorporateBlueLight,
                        unselectedIconColor = SlateGray
                    ),
                    modifier = Modifier.testTag("nav_crm")
                )
                NavigationBarItem(
                    selected = activeIdx == 4,
                    onClick = { viewModel.selectedModuleIndex = 4 },
                    icon = { Icon(Icons.Default.Receipt, contentDescription = "Billing") },
                    label = { Text("Billing", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CorporateBlue,
                        indicatorColor = CorporateBlueLight,
                        unselectedIconColor = SlateGray
                    ),
                    modifier = Modifier.testTag("nav_billing")
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main animation slide layout for different panels with active Route Guards
            Box(modifier = Modifier.weight(1f)) {
                val reqRole = getRequiredRoleForModule(activeIdx)
                ProtectedRoute(viewModel = viewModel, requiredRole = reqRole) {
                    when (activeIdx) {
                        0 -> MasterAdminPanel(viewModel)
                        1 -> DistributionHierarchyPanel(viewModel)
                        2 -> PortalsAndOrderingPanel(viewModel)
                        3 -> CRMAndLiveTrackingPanel(viewModel)
                        4 -> WholesaleBillingConsolePanel(viewModel)
                        else -> MasterAdminPanel(viewModel)
                    }
                }
            }
            
            // Shared Real-Time Audit Log Console at screen bottom for enterprise visibility
            Divider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
            AuditLogConsole(viewModel)
        }
    }
}

// =========================================================================
// MODULE 1: MASTER ADMIN PANEL WORKSPACE (Dashboard + Aging Payments Ledger)
// =========================================================================
@Composable
fun MasterAdminPanel(viewModel: PharmaViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = viewModel.adminActiveTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = viewModel.adminActiveTab == 0,
                onClick = { viewModel.adminActiveTab = 0 },
                text = { Text("All India Sales", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_sales_dashboard")
            )
            Tab(
                selected = viewModel.adminActiveTab == 1,
                onClick = { viewModel.adminActiveTab = 1 },
                text = { Text("Pending Payments Matrix", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_pending_payments")
            )
        }

        when (viewModel.adminActiveTab) {
            0 -> AllIndiaSalesDashboard(viewModel)
            1 -> OpenInvoicesMatrix(viewModel)
        }
    }
}

@Composable
fun AllIndiaSalesDashboard(viewModel: PharmaViewModel) {
    val scrollState = rememberScrollState()
    val productsList by viewModel.products.collectAsState()
    val leads by viewModel.crmLeads.collectAsState()
    
    // Calculate network figures
    val selectedState = viewModel.selectedStateFilter
    val recordsFiltered = if (selectedState == "ALL") viewModel.salesReports else viewModel.salesReports.filter { it.stateCode == selectedState }
    val totalRevenueAchieved = recordsFiltered.sumOf { it.currentAchievementLakhs }
    val totalRevenueTarget = recordsFiltered.sumOf { it.revenueTargetLakhs }
    val activeAccounts = recordsFiltered.sumOf { it.activeAccountsCount }

    // CRM statistics for funnel
    val totalLeads = leads.size
    val countsByStage = CRMStage.values().associateWith { s -> leads.count { it.stage == s } }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sales_dashboard_container")
    ) {
        val isWide = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Regional filter title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = SlateGray, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Regional Filter", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateGray)
            }
            
            // Filter list chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val states = listOf("ALL", "MH", "KA", "DL", "TN", "WB", "GJ")
                states.forEach { state ->
                    val isSelected = viewModel.selectedStateFilter == state
                    Surface(
                        onClick = { viewModel.selectedStateFilter = state },
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                        contentColor = if (isSelected) Color.White else SterileSlateDark,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.padding(vertical = 4.dp).testTag("filter_state_$state")
                    ) {
                        Text(
                            text = state,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // High-level KPI Summary Cards (Grid Row)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Net Achieved lakhs Card
                Card(
                    modifier = Modifier.weight(1.5f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("NET REVENUE", fontSize = 10.sp, color = SlateGray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("₹ ${"%.2f".format(totalRevenueAchieved)} L", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Target: ₹${"%.1f".format(totalRevenueTarget)} L", fontSize = 10.sp, color = SlateGray)
                    }
                }
                // Active accounts Card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("ACTIVE TERMINALS", fontSize = 10.sp, color = SlateGray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$activeAccounts", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SterileSlateDark)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("C&F + Stations", fontSize = 10.sp, color = SlateGray)
                    }
                }
            }

            // Responsive adaptive split layout based on screen width
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left Column: Sales Metrics & Low Stock Alarms
                    Column(
                        modifier = Modifier.weight(1.2f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        StateWiseMetricsCard(selectedState = selectedState, viewModel = viewModel, totalRevenueAchieved = totalRevenueAchieved, totalRevenueTarget = totalRevenueTarget)
                        LowStockAlarmsSection(productsList = productsList)
                    }

                    // Right Column: CRM Progress Funnel Chart
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CrmFunnelProgressCard(totalLeads = totalLeads, countsByStage = countsByStage)
                    }
                }
            } else {
                // Stack vertically for compact devices
                StateWiseMetricsCard(selectedState = selectedState, viewModel = viewModel, totalRevenueAchieved = totalRevenueAchieved, totalRevenueTarget = totalRevenueTarget)
                CrmFunnelProgressCard(totalLeads = totalLeads, countsByStage = countsByStage)
                LowStockAlarmsSection(productsList = productsList)
            }
        }
    }
}

@Composable
fun StateWiseMetricsCard(
    selectedState: String,
    viewModel: PharmaViewModel,
    totalRevenueAchieved: Double,
    totalRevenueTarget: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("state_wise_metrics_card"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SurfaceSlateBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "All India Sales Analytics",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SterileSlateDark
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SuccessEmerald.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "LIVE",
                        color = SuccessEmerald,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // Achievement linear ratio bar
            val proportion = if (totalRevenueTarget > 0) (totalRevenueAchieved / totalRevenueTarget).toFloat() else 0f
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Target Completion Rate", fontSize = 11.sp, color = SlateGray, fontWeight = FontWeight.Medium)
                    Text("${"%.1f".format(proportion * 100)}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SuccessEmerald)
                }
                LinearProgressIndicator(
                    progress = { proportion },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = SuccessEmerald,
                    trackColor = Color(0xFFF1F5F9)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Custom charts showing the individual state achievement bars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                val reportsToShow = if (selectedState == "ALL") viewModel.salesReports else viewModel.salesReports.filter { r -> r.stateCode == selectedState }
                reportsToShow.forEach { r ->
                    val percent = Math.min(1.0, r.currentAchievementLakhs / r.revenueTargetLakhs).toFloat()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "₹${"%.1f".format(r.currentAchievementLakhs)}L",
                            fontSize = 9.sp,
                            color = SterileSlateDark,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        // Solid bar metrics
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .fillMaxHeight(Math.max(0.05f, percent))
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    when {
                                        selectedState != "ALL" && r.stateCode == selectedState -> CorporateBlue
                                        percent >= 0.9f -> SuccessEmerald
                                        else -> Color(0xFFE2E8F0)
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(r.stateCode, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateGray)
                    }
                }
            }
        }
    }
}

@Composable
fun CrmFunnelProgressCard(
    totalLeads: Int,
    countsByStage: Map<CRMStage, Int>
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("crm_funnel_progress_card"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SurfaceSlateBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CRM Conversion Funnel",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = SterileSlateDark
                    )
                    Text(
                        text = "Pre-sales CRM Funnel Progression",
                        fontSize = 10.sp,
                        color = SlateGray
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CorporateBlue.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Total Leads: $totalLeads",
                        color = CorporateBlue,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Render funnel elements centered in modern capsule style
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val stages = CRMStage.values()
                // Width ratios designed for funnel shape representation
                val standardRatios = listOf(1.0f, 0.85f, 0.70f, 0.55f, 0.40f)
                
                stages.forEachIndexed { index, stage ->
                    val count = countsByStage[stage] ?: 0
                    val ratio = standardRatios.getOrElse(index) { 0.5f }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Stage Name/Badge
                        Box(
                            modifier = Modifier
                                .width(90.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = stage.label,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = SterileSlateDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        // Centered narrowing visual funnel segment
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                colors = when (stage) {
                                                    CRMStage.NEW_LEAD -> listOf(Color(0xFF94A3B8), Color(0xFF64748B))
                                                    CRMStage.CONTACTED -> listOf(Color(0xFF60A5FA), Color(0xFF3B82F6))
                                                    CRMStage.SCHEDULED -> listOf(Color(0xFFFB923C), Color(0xFFEA580C))
                                                    CRMStage.PROPOSAL -> listOf(Color(0xFFF43F5E), Color(0xFFE11D48))
                                                    CRMStage.CONVERTED -> listOf(SuccessEmerald.copy(red = 0.2f), SuccessEmerald)
                                                }
                                            )
                                        )
                                        .padding(horizontal = 12.dp)
                                        .testTag("funnel_bar_${stage.name}"),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Text(
                                        text = "$count",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                
                                // Rest of space displays percentage labels
                                val pct = if (totalLeads > 0) (count.toFloat() / totalLeads * 100).toInt() else 0
                                Text(
                                    text = "$pct%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateGray,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.width(36.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LowStockAlarmsSection(productsList: List<Product>) {
    val lowStockProducts = productsList.filter { it.currentStock < 100 }
    
    Column(
        modifier = Modifier.fillMaxWidth().testTag("low_stock_alerts_container"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Warning, contentDescription = "Alerts", tint = DangerRose, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("RESTOCK ALARMS (STOCKS < 100 UNITS)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DangerRose)
        }

        if (lowStockProducts.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SuccessEmerald.copy(alpha = 0.08f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "OK", tint = SuccessEmerald, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("All pharmaceutical SKUs maintain safe stocking quotients.", fontSize = 11.sp, color = SuccessEmerald, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            lowStockProducts.forEach { prod ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, DangerRose.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SterileSlateDark)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(prod.batchNumber, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = SlateGray)
                            }
                            Text("Composition: ${prod.composition}", fontSize = 10.sp, color = SlateGray)
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(DangerRose.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ALERT: ${prod.currentStock} Units",
                                color = DangerRose,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OpenInvoicesMatrix(viewModel: PharmaViewModel) {
    val invoices by viewModel.invoices.collectAsState()
    
    // Grouping invoices by outstanding windows (0-30, 31-60, 61+ days overdue)
    val group30 = invoices.filter { it.overdueDays in 0..30 }
    val group60 = invoices.filter { it.overdueDays in 31..60 }
    val groupMore = invoices.filter { it.overdueDays >= 61 }

    val selectedCount = invoices.count { it.isSelectedForNotification }
    val selectedTotal = invoices.filter { it.isSelectedForNotification }.sumOf { it.amountOutstanding }

    Column(modifier = Modifier.fillMaxSize()) {
        
        // Sticky Selection Control Action Bar
        Surface(
            color = CorporateBlueLight,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("$selectedCount INVOICES SELECTED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CorporateBlue)
                    Text("Aggregate Value: ₹ ${"%,.2f".format(selectedTotal)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SterileSlateDark)
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { viewModel.selectAllInvoices(true) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Select All", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.triggerAgingBatchNotifications() },
                        enabled = selectedCount > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("action_batch_notify")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Notify", modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Signal Batch Alert", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            
            // Overdue 61+ Days (Rose Segment - HIGHEST SEVERITY CODES)
            if (groupMore.isNotEmpty()) {
                item {
                    Text("CRITICAL AGING OUTSTANDING (> 60 DAYS OVERDUE)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DangerRose)
                }
                items(groupMore) { invoice ->
                    InvoiceRowItem(invoice, DangerRose, viewModel)
                }
            }

            // Overdue 31-60 Days (Amber Segment - WARNING STATUS)
            if (group60.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("MODERATE AGING BULK (31 - 60 DAYS OVERDUE)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = WarningAmber)
                }
                items(group60) { invoice ->
                    InvoiceRowItem(invoice, WarningAmber, viewModel)
                }
            }

            // Overdue 0-30 Days (Standard Slate Segment)
            if (group30.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("NEW OUTSTANDING CYCLE (0 - 30 DAYS OVERDUE)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = SlateGray)
                }
                items(group30) { invoice ->
                    InvoiceRowItem(invoice, SlateGray, viewModel)
                }
            }
        }
    }
}

@Composable
fun InvoiceRowItem(invoice: OverdueInvoice, markerColor: Color, viewModel: PharmaViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.toggleInvoiceSelection(invoice.id) },
        colors = CardDefaults.cardColors(
            containerColor = if (invoice.isSelectedForNotification) CorporateBlueLight else Color(0xFFF8FAFC)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (invoice.isSelectedForNotification) CorporateBlue else Color(0xFFF1F5F9)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = invoice.isSelectedForNotification,
                onCheckedChange = { viewModel.toggleInvoiceSelection(invoice.id) },
                colors = CheckboxDefaults.colors(checkedColor = CorporateBlue),
                modifier = Modifier
                    .size(24.dp)
                    .testTag("select_invoice_${invoice.id}")
            )
            
            Spacer(modifier = Modifier.width(10.dp))

            // Color tag representing severity aging
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(markerColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = invoice.clientName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = SterileSlateDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFE2E8F0))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = invoice.clientType.uppercase(),
                            fontSize = 8.sp,
                            color = SlateGray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${invoice.overdueDays} Days Overdue",
                        fontSize = 10.sp,
                        color = markerColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ref: ${invoice.invoiceNo}",
                        fontSize = 10.sp,
                        color = SlateGray,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹ ${"%,.2f".format(invoice.amountOutstanding)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = SterileSlateDark
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(markerColor.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (invoice.overdueDays >= 61) "Immediate" else "Pending",
                        color = markerColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


// =========================================================================
// MODULE 2: DISTRIBUTION HIERARCHY ENGINE UI (Tree Mapper + Lifecycle Creator)
// =========================================================================
@Composable
fun DistributionHierarchyPanel(viewModel: PharmaViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = viewModel.distributionActiveTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = viewModel.distributionActiveTab == 0,
                onClick = { viewModel.distributionActiveTab = 0 },
                text = { Text("Hierarchy Explorer", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_hierarchy_explorer")
            )
            Tab(
                selected = viewModel.distributionActiveTab == 1,
                onClick = { viewModel.distributionActiveTab = 1 },
                text = { Text("Product Creator Core", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_product_creator")
            )
        }

        when (viewModel.distributionActiveTab) {
            0 -> HierarchyVisualMapper(viewModel.distributionTreeRoot)
            1 -> ProductLifecycleCreator(viewModel)
        }
    }
}

@Composable
fun HierarchyVisualMapper(rootNode: DistributionNode) {
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Share, contentDescription = "Mapper", tint = CorporateBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text("PARENT-CHILD LOGISTICS MATRIX", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SterileSlateDark)
        }

        Text(
            text = "Trace medicine supply distribution lines from Head Offices through regional warehouse networks down to localized retailers.",
            fontSize = 11.sp,
            color = SlateGray
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Recursive tree rendering start
        HierarchyTreeNodeWidget(node = rootNode, currentDepth = 0)
    }
}

@Composable
fun HierarchyTreeNodeWidget(node: DistributionNode, currentDepth: Int) {
    var isExpanded by remember { mutableStateOf(currentDepth < 3) } // auto-expand initial levels
    
    val leftIndent = (currentDepth * 16).dp
    val colorAccent = when (node.role) {
        "Central HQ" -> CorporateBlue
        "Carrying & Forwarding" -> WarningAmber
        "Super Stockist" -> SuccessEmerald
        "Distributor / Stockist", "Distributor" -> Color(0xFF8B5CF6) // Violet
        else -> SlateGray
    }

    Column(
        modifier = Modifier
            .padding(start = leftIndent)
            .fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Connector layout visual helper
            if (currentDepth > 0) {
                Box(
                    modifier = Modifier
                        .size(12.dp, 2.dp)
                        .background(SurfaceSlateBorder)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { isExpanded = !isExpanded },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (isExpanded) colorAccent else MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colorAccent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val icon = when (node.role) {
                            "Central HQ" -> Icons.Default.HomeWork
                            "Carrying & Forwarding" -> Icons.Default.LocalShipping
                            "Super Stockist" -> Icons.Default.Warehouse
                            "Distributor / Stockist", "Distributor" -> Icons.Default.Badge
                            else -> Icons.Default.Person
                        }
                        Icon(icon, contentDescription = node.role, tint = colorAccent, modifier = Modifier.size(16.dp))
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = node.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = SterileSlateDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${node.role} • ${node.locality}",
                            fontSize = 10.sp,
                            color = SlateGray,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (node.children.isNotEmpty()) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand",
                            tint = SlateGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (isExpanded && node.children.isNotEmpty()) {
            // vertical connecting guideline
            Box(
                modifier = Modifier
                    .padding(start = (16 + 5).dp) // indent line correctly
                    .width(1.dp)
                    .height(10.dp)
                    .background(SurfaceSlateBorder)
            )
            node.children.forEach { child ->
                HierarchyTreeNodeWidget(child, currentDepth + 1)
            }
        }
    }
}

@Composable
fun ProductLifecycleCreator(viewModel: PharmaViewModel) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    
    // Dynamic form values supporting wizard lifecycle creator
    var prodName by remember { mutableStateOf("") }
    var prodChemComposition by remember { mutableStateOf("") }
    var prodPackingGroup by remember { mutableStateOf("10x10 Tablets") }
    var prodBatchNum by remember { mutableStateOf("B-MT204") }
    var prodGstRatePercent by remember { mutableStateOf(12.0) }
    var prodBarcodeMap by remember { mutableStateOf("8901234509") }
    var initialStockInt by remember { mutableStateOf("500") }

    // Multi-rate margins
    var tierMrp by remember { mutableStateOf("135.0" ) }
    var tierPtr by remember { mutableStateOf("95.5" ) }
    var tierPts by remember { mutableStateOf("88.0" ) }
    var tierPtd by remember { mutableStateOf("81.0" ) }

    // Schemes state variables
    var schemeBuyQtyInt by remember { mutableStateOf("10") }
    var schemeFreeQtyInt by remember { mutableStateOf("1") }
    var schemeDescriptionString by remember { mutableStateOf("Buy 10 Get 1 Free Standard scheme") }

    var saveStatusMsg by remember { mutableStateOf<String?>(null) }
    var isErrorOccured by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PlaylistAdd, contentDescription = "Wizard", tint = CorporateBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text("PRODUCT LIFECYCLE CREATOR WIZARD", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SterileSlateDark)
        }

        Text(
            text = "Generate newly synthesized or procurement-approved batches. This inputs multi-rate margins GSTR-1 parameters for immediate catalog generation.",
            fontSize = 11.sp,
            color = SlateGray
        )

        // General Info Section CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SECTION A: DRUG CATALOG METRICS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = CorporateBlue)
                
                OutlinedTextField(
                    value = prodName,
                    onValueChange = { prodName = it },
                    label = { Text("Brand / Trade Name", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_brand_name")
                )

                OutlinedTextField(
                    value = prodChemComposition,
                    onValueChange = { prodChemComposition = it },
                    label = { Text("Chemical / Material Composition", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_composition")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = prodPackingGroup,
                        onValueChange = { prodPackingGroup = it },
                        label = { Text("Packing Spec", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = prodBatchNum,
                        onValueChange = { prodBatchNum = it },
                        label = { Text("Assigned Batch #", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = prodBarcodeMap,
                        onValueChange = { prodBarcodeMap = it },
                        label = { Text("EAN Barcode / ID", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f).testTag("input_barcode")
                    )
                    OutlinedTextField(
                        value = initialStockInt,
                        onValueChange = { initialStockInt = it },
                        label = { Text("Procured Qty", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f).testTag("input_procured_qty")
                    )
                }
            }
        }

        // TAX & GSTR Section CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SECTION B: COMPLIANCE TAX RATE & PRICING TIER (INR)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = CorporateBlue)
                
                // GST Rates Multi-choice row
                Text("Unified Pharmaceutical GST Scale", fontSize = 11.sp, color = SlateGray, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val rates = listOf(5.0, 12.0, 18.0, 28.0)
                    rates.forEach { rate ->
                        val isSelected = prodGstRatePercent == rate
                        FilterChip(
                            selected = isSelected,
                            onClick = { prodGstRatePercent = rate },
                            label = { Text("$rate%", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Pricing tiers (MRP, PTR, PTS, PTD)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tierMrp,
                        onValueChange = { tierMrp = it },
                        label = { Text("MRP (Max)", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_mrp")
                    )
                    OutlinedTextField(
                        value = tierPtr,
                        onValueChange = { tierPtr = it },
                        label = { Text("PTR (Retail)", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tierPts,
                        onValueChange = { tierPts = it },
                        label = { Text("PTS (Stockist)", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tierPtd,
                        onValueChange = { tierPtd = it },
                        label = { Text("PTD (Distr)", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // SCHEME PROMOTION ENGINE CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SECTION C: AUTOMATED INVOICE PROMOTIONS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = CorporateBlue)
                
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = schemeBuyQtyInt,
                        onValueChange = { schemeBuyQtyInt = it },
                        label = { Text("Buy Threshold", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = schemeFreeQtyInt,
                        onValueChange = { schemeFreeQtyInt = it },
                        label = { Text("Free Giveaways", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = schemeDescriptionString,
                    onValueChange = { schemeDescriptionString = it },
                    label = { Text("Short Scheme Label", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // State feedback messaging
        saveStatusMsg?.let { text ->
            Surface(
                color = if (isErrorOccured) DangerRose.copy(alpha = 0.1f) else SuccessEmerald.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (isErrorOccured) DangerRose else SuccessEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = text,
                    color = if (isErrorOccured) DangerRose else SuccessEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        Button(
            onClick = {
                val stockAmountVal = initialStockInt.toIntOrNull() ?: 0
                val mrpVal = tierMrp.toDoubleOrNull() ?: 0.0
                val ptrVal = tierPtr.toDoubleOrNull() ?: 0.0
                val ptsVal = tierPts.toDoubleOrNull() ?: 0.0
                val ptdVal = tierPtd.toDoubleOrNull() ?: 0.0
                val sBuy = schemeBuyQtyInt.toIntOrNull() ?: 10
                val sFree = schemeFreeQtyInt.toIntOrNull() ?: 0

                val success = viewModel.saveNewProduct(
                    name = prodName,
                    composition = prodChemComposition,
                    unitPack = prodPackingGroup,
                    batchNumber = prodBatchNum,
                    expiryDate = "2027-10-12",
                    barcode = prodBarcodeMap,
                    gstRatePercent = prodGstRatePercent,
                    stockAmount = stockAmountVal,
                    mrp = mrpVal,
                    ptr = ptrVal,
                    pts = ptsVal,
                    ptd = ptdVal,
                    schemeBuy = sBuy,
                    schemeFree = sFree,
                    schemeDesc = schemeDescriptionString
                )

                if (success) {
                    saveStatusMsg = "SUCCESS: API entry compiled. SKU [${prodName.uppercase()}] broadcast to active retail catalogs!"
                    isErrorOccured = false
                    // Reset variables
                    prodName = ""
                    prodChemComposition = ""
                    prodBarcodeMap = (8901234500L + (10..99).random()).toString()
                    viewModel.alertNotificationHistory.add(0, "🧪 DATA INTEGRATION: Created product ${prodName.uppercase()} in system database.")
                } else {
                    saveStatusMsg = "ERROR: Failed validation validation. Verify mandatory properties."
                    isErrorOccured = true
                }
                focusManager.clearFocus()
            },
            colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
            modifier = Modifier.fillMaxWidth().testTag("btn_submit_product"),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = "Save", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("COMMIT DRUG INTO CENTRAL DATABASE", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}


// =========================================================================
// MODULE 3: PORTALS & ORDERING SYSTEMS (Distributors + Retailers Matrix)
// =========================================================================
@Composable
fun PortalsAndOrderingPanel(viewModel: PharmaViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = viewModel.portalActiveTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = viewModel.portalActiveTab == 0,
                onClick = { viewModel.portalActiveTab = 0 },
                text = { Text("Distributor Hub", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_distributor_portal")
            )
            Tab(
                selected = viewModel.portalActiveTab == 1,
                onClick = { viewModel.portalActiveTab = 1 },
                text = { Text("Retailer Quick shop", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_retailer_portal")
            )
            Tab(
                selected = viewModel.portalActiveTab == 2,
                onClick = { viewModel.portalActiveTab = 2 },
                text = {
                    val cartItems by viewModel.cart.collectAsState()
                    BadgedBox(badge = {
                        if (cartItems.isNotEmpty()) {
                            Badge { Text("${cartItems.size}") }
                        }
                    }) {
                        Text("Cart Summary", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                },
                modifier = Modifier.testTag("tab_commerce_cart")
            )
        }

        when (viewModel.portalActiveTab) {
            0 -> ChannelShoppingCatalog(viewModel, clientRole = "Distributor")
            1 -> ChannelShoppingCatalog(viewModel, clientRole = "Retailer")
            2 -> UnifiedCommerceCheckoutPanel(viewModel)
        }
    }
}

@Composable
fun ChannelShoppingCatalog(viewModel: PharmaViewModel, clientRole: String) {
    val productsList by viewModel.products.collectAsState()
    
    val searchQuery = if (clientRole == "Distributor") viewModel.catalogSearchQuery else viewModel.retailQuickSearchQuery
    val filteredProducts = productsList.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.composition.contains(searchQuery, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                if (clientRole == "Distributor") {
                    viewModel.catalogSearchQuery = it
                } else {
                    viewModel.retailQuickSearchQuery = it
                }
            },
            placeholder = { Text("Search catalog by generic composition, drug name, barcode...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = SlateGray) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(1),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filteredProducts) { product ->
                val matchingRate = when (clientRole) {
                    "Distributor" -> product.ptd
                    "Retailer" -> product.ptr
                    else -> product.mrp
                }
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SterileSlateDark)
                                Text("Formula: ${product.composition}", fontSize = 11.sp, color = SlateGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CorporateBlueLight)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(product.unitPack, fontSize = 9.sp, color = CorporateBlue, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Scheme detail if any
                        if (product.schemeFreeQty > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(WarningAmber.copy(alpha = 0.1f))
                                    .border(1.dp, WarningAmber.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, contentDescription = "Scheme", tint = WarningAmber, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("PROMO SCHEME: ${product.schemeDescription}", fontSize = 10.sp, color = WarningAmber, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                val tierLabel = if (clientRole == "Distributor") "PTD (Distr rate)" else "PTR (Retail rate)"
                                Text(tierLabel, fontSize = 10.sp, color = SlateGray, fontWeight = FontWeight.Medium)
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text("₹ ${"%.2f".format(matchingRate)}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SterileSlateDark)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("(MRP: ₹${product.mrp})", fontSize = 10.sp, color = SlateGray, textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                }
                            }

                            Button(
                                onClick = { 
                                    viewModel.addProductToCart(product, quantityRequested = product.schemeBuyQty)
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                                modifier = Modifier.testTag("add_cart_item_${product.id}")
                            ) {
                                Icon(Icons.Default.AddShoppingCart, contentDescription = "Add", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Quick Add (${product.schemeBuyQty})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UnifiedCommerceCheckoutPanel(viewModel: PharmaViewModel) {
    val cartItems by viewModel.cart.collectAsState()
    
    // Choose which rate context to use: Distributor
    val pricingContext = "Distributor" 
    val totalBillSum = viewModel.getCartTotal(pricingContext)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ShoppingBag, contentDescription = "Cart", tint = CorporateBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text("B2B INVENTORY CART LOG", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SterileSlateDark)
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = "No items", tint = SurfaceSlateBorder, modifier = Modifier.size(80.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Your ERP procurement cart is empty", fontSize = 12.sp, color = SlateGray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(cartItems) { item ->
                    val appliedPrice = item.product.ptd
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SterileSlateDark)
                                Text("Unit PTD: ₹${appliedPrice} • Free Gained: +${item.appliedFreeQty}", fontSize = 11.sp, color = SlateGray)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.updateCartQty(item.product.id, item.quantity - 1) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("-", fontSize = 14.sp, color = SterileSlateDark)
                                }
                                
                                Text("${item.quantity}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SterileSlateDark)

                                Button(
                                    onClick = { viewModel.updateCartQty(item.product.id, item.quantity + 1) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("+", fontSize = 14.sp, color = SterileSlateDark)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Total calculations summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Active Procurement Gateway:", fontSize = 11.sp, color = SlateGray)
                        Text("MUMBAI WAREHOUSE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SterileSlateDark)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Aggregate Total Payable:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SterileSlateDark)
                        Text("₹ ${"%,.2f".format(totalBillSum)}", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    
                    var orderMsg by remember { mutableStateOf<String?>(null) }
                    
                    orderMsg?.let {
                        Text(it, fontSize = 11.sp, color = SuccessEmerald, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    Button(
                        onClick = {
                            val res = viewModel.checkoutB2BOrder(pricingContext)
                            orderMsg = res
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                        modifier = Modifier.fillMaxWidth().testTag("btn_cart_checkout")
                    ) {
                        Text("SUBMIT LIVE CHANNEL REQUISITION", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// =========================================================================
// MODULE 4: PRE-SALES CRM & FIELD FORCE TRACKING (Kanban + Live MR Tracks)
// =========================================================================
@Composable
fun CRMAndLiveTrackingPanel(viewModel: PharmaViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = viewModel.crmActiveTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = viewModel.crmActiveTab == 0,
                onClick = { viewModel.crmActiveTab = 0 },
                text = { Text("CRM Leads Pipeline", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_crm_leads")
            )
            Tab(
                selected = viewModel.crmActiveTab == 1,
                onClick = { viewModel.crmActiveTab = 1 },
                text = { Text("MR Live tracking", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_mr_tracker")
            )
        }

        when (viewModel.crmActiveTab) {
            0 -> CRMLeadsKanbanPanel(viewModel)
            1 -> FieldForceActivityPanel(viewModel)
        }
    }
}

@Composable
fun CRMLeadsKanbanPanel(viewModel: PharmaViewModel) {
    val leads by viewModel.crmLeads.collectAsState()
    var isShowingAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccountTree, contentDescription = "Kanban", tint = CorporateBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("FIELD LEAD PIPELINE MATRICES", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SterileSlateDark)
            }

            Button(
                onClick = { isShowingAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.testTag("btn_add_crm_lead")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Lead", modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Lead", fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Simple Pipeline progress analytics row
        val countsByStage = CRMStage.values().associateWith { s -> leads.count { it.stage == s } }
        Row(
            modifier = Modifier.fillMaxWidth().height(4.dp).background(SurfaceSlateBorder).clip(RoundedCornerShape(2.dp))
        ) {
            val total = leads.size.toFloat()
            if (total > 0) {
                CRMStage.values().forEach { stage ->
                    val proportion = (countsByStage[stage] ?: 0) / total
                    Box(
                        modifier = Modifier
                            .weight(Math.max(0.01f, proportion))
                            .fillMaxHeight()
                            .background(
                                when (stage) {
                                    CRMStage.NEW_LEAD -> Color(0xFF94A3B8)
                                    CRMStage.CONTACTED -> Color(0xFF60A5FA)
                                    CRMStage.SCHEDULED -> Color(0xFFFB923C)
                                    CRMStage.PROPOSAL -> Color(0xFFF43F5E)
                                    CRMStage.CONVERTED -> SuccessEmerald
                                }
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Draggable-simulated Kanban stage lists
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(leads) { lead ->
                val stageColor = when (lead.stage) {
                    CRMStage.NEW_LEAD -> Color(0xFF94A3B8)
                    CRMStage.CONTACTED -> Color(0xFF3B82F6)
                    CRMStage.SCHEDULED -> Color(0xFFF59E0B)
                    CRMStage.PROPOSAL -> Color(0xFFEC4899)
                    CRMStage.CONVERTED -> SuccessEmerald
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, stageColor.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(lead.doctorOrClinic, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SterileSlateDark)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color(0xFFF1F5F9))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(lead.leadType, fontSize = 8.sp, color = SlateGray, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text("Location: ${lead.locationTag} • Monthly potential: ${lead.potentialMonthlyQty} units", fontSize = 10.sp, color = SlateGray)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(stageColor.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = lead.stage.label.uppercase(),
                                    color = stageColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Representative Log: ${lead.feedbackNotes}", fontSize = 11.sp, color = SterileSlateDark, style = MaterialTheme.typography.bodyMedium)

                        Spacer(modifier = Modifier.height(10.dp))

                        // Stage movement triggers
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (lead.stage != CRMStage.NEW_LEAD) {
                                TextButton(
                                    onClick = { viewModel.retreatLeadStage(lead.id) },
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Prev", modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Regress Stage", fontSize = 10.sp)
                                }
                            }
                            if (lead.stage != CRMStage.CONVERTED) {
                                Button(
                                    onClick = { viewModel.advanceLeadStage(lead.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = stageColor),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Advance Stage", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.ArrowForward, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // New lead inline builder dialog dialog
    if (isShowingAddDialog) {
        var doctorName by remember { mutableStateOf("") }
        var selectedLeadType by remember { mutableStateOf("Doctor") }
        var phoneNo by remember { mutableStateOf("") }
        var notesText by remember { mutableStateOf("") }
        var sampleArea by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { isShowingAddDialog = false },
            title = { Text("PROSPECT CRM LEAD INGESTION", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = doctorName,
                        onValueChange = { doctorName = it },
                        label = { Text("Client Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_lead_name")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedLeadType == "Doctor",
                            onClick = { selectedLeadType = "Doctor" },
                            label = { Text("Doctor IP") }
                        )
                        FilterChip(
                            selected = selectedLeadType == "Chemist Retailer",
                            onClick = { selectedLeadType = "Chemist Retailer" },
                            label = { Text("Chemist Outlet") }
                        )
                    }

                    OutlinedTextField(
                        value = phoneNo,
                        onValueChange = { phoneNo = it },
                        label = { Text("Contact Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sampleArea,
                        onValueChange = { sampleArea = it },
                        label = { Text("Territory / Market Area") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Field Representative Feedback") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addNewLead(doctorName, selectedLeadType, phoneNo, monthlyQty = 1000, notesText, sampleArea)
                        isShowingAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                    modifier = Modifier.testTag("btn_confirm_lead")
                ) {
                    Text("Save Lead")
                }
            },
            dismissButton = {
                TextButton(onClick = { isShowingAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun FieldForceActivityPanel(viewModel: PharmaViewModel) {
    val logs by viewModel.mrTrackLogs.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MyLocation, contentDescription = "GPS", tint = CorporateBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("MR LIVE ROUTE FIELD FORCE LOGS", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SterileSlateDark)
            }

            Button(
                onClick = { viewModel.triggerMRGPSCheckIn() },
                colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                modifier = Modifier.testTag("btn_simulate_gps")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Simulate", modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Simulate GPS", fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(logs) { record ->
                val stateColor = if (record.status == "Synced") SuccessEmerald else WarningAmber
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(stateColor.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PersonPin, contentDescription = "Check", tint = stateColor, modifier = Modifier.size(20.dp))
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(record.mrName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SterileSlateDark)
                            Text("Visited: ${record.targetClientName} (${record.routeArea})", fontSize = 11.sp, color = SlateGray)
                            Text("Coords: ${record.coordinates} • Timestamp: ${record.checkInTimestamp}", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = SlateGray)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(stateColor.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(record.status.uppercase(), fontSize = 8.sp, color = stateColor, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


// =========================================================================
// MODULE 5: COMPLIANT WHOLESALE BILLING CONSOLE (Zero-latency scanned items)
// =========================================================================
@Composable
fun WholesaleBillingConsolePanel(viewModel: PharmaViewModel) {
    val activeBillItems by viewModel.activeBillingItems.collectAsState()
    val productsList by viewModel.products.collectAsState()
    val focusManager = LocalFocusManager.current

    val subtotalSum = activeBillItems.sumOf { it.subtotalBeforeTax }
    val aggregatedTaxSum = activeBillItems.sumOf { it.gstTaxValue }
    val aggregateNetPayable = activeBillItems.sumOf { it.aggregateTotal }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ReceiptLong, contentDescription = "GSTR", tint = CorporateBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text("ZERO-LATENCY TAX COMPLIANT BILLING TERMINAL", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SterileSlateDark)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Simulated quick scan product barcode chips
        Text("FAST BARCODE EMULATORS (CLICK TO SCAN):", fontSize = 10.sp, color = SlateGray, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            productsList.take(4).forEach { p ->
                Surface(
                    onClick = {
                        viewModel.billingBarcodeFieldInput = p.barcode
                        viewModel.performBarcodeScan()
                    },
                    color = CorporateBlueLight,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("emulator_scan_${p.id}")
                ) {
                    Text(
                        text = "Scan [${p.name}]",
                        fontSize = 10.sp,
                        color = CorporateBlue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Barcode scanning manual fields input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = viewModel.billingBarcodeFieldInput,
                onValueChange = { viewModel.billingBarcodeFieldInput = it },
                placeholder = { Text("Scan Barcode or Type Medicine Name...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_barcode_billing"),
                colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
            )

            Button(
                onClick = {
                    viewModel.performBarcodeScan()
                    focusManager.clearFocus()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                modifier = Modifier.testTag("btn_barcode_enter_trigger"),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("SCAN", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Price Tier Selector row and general scheme override
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tiers = listOf("PTR", "PTS", "PTD", "MRP")
            tiers.forEach { tier ->
                val isSelected = viewModel.billingSelectedPricingTier == tier
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.billingSelectedPricingTier = tier },
                    label = { Text(tier, fontSize = 10.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Invoiced items table
        if (activeBillItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Terminal Idle", tint = SurfaceSlateBorder, modifier = Modifier.size(72.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("No medications scanned on current transaction docket.", fontSize = 11.sp, color = SlateGray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(activeBillItems) { billRow ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(billRow.product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SterileSlateDark)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(billRow.product.batchNumber, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = SlateGray)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Rate Base (${billRow.selectedPricingTier}): ₹${"%.2f".format(billRow.unitRate)}", fontSize = 10.sp, color = SlateGray)
                                    Text("GST: ${billRow.product.gstRatePercent}%", fontSize = 10.sp, color = SlateGray)
                                    if (billRow.discountPercent > 0) {
                                        Text("Disc: ${billRow.discountPercent}%", fontSize = 10.sp, color = WarningAmber, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (billRow.freeQuantity > 0) {
                                    Text("🎁 Scheme triggers automatic +${billRow.freeQuantity} Free strips compiled!", fontSize = 9.sp, color = SuccessEmerald, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.updateBillingRowQuantity(billRow.id, billRow.quantity - 1) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("-", fontSize = 12.sp, color = SterileSlateDark)
                                }
                                
                                Text("${billRow.quantity}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SterileSlateDark)

                                Button(
                                    onClick = { viewModel.updateBillingRowQuantity(billRow.id, billRow.quantity + 1) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("+", fontSize = 12.sp, color = SterileSlateDark)
                                }

                                IconButton(
                                    onClick = { viewModel.removeBillingRow(billRow.id) },
                                    modifier = Modifier.size(28.dp).testTag("delete_billing_row_${billRow.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRose, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Compliant Invoice computations panel
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF5FF)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // CGST/SGST splitting representation
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Taxable Subtotal (Before GST):", fontSize = 10.sp, color = SlateGray)
                        Text("₹ ${"%.2f".format(subtotalSum)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SterileSlateDark)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("CGST (Intrastate Central Split):", fontSize = 10.sp, color = SlateGray)
                        Text("₹ ${"%.2f".format(aggregatedTaxSum / 2.0)}", fontSize = 10.sp, color = SterileSlateDark)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("SGST (Intrastate State Split):", fontSize = 10.sp, color = SlateGray)
                        Text("₹ ${"%.2f".format(aggregatedTaxSum / 2.0)}", fontSize = 10.sp, color = SterileSlateDark)
                    }
                    Divider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("NET SYSTEM PAYABLE IN FULL:", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SterileSlateDark)
                        Text("₹ ${"%,.2f".format(aggregateNetPayable)}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = CorporateBlue)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.commitInvoiceBilling() },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                        modifier = Modifier.fillMaxWidth().testTag("btn_commit_billing"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Commit", modifier = Modifier.size(14.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("COMMIT & TRANSMIT GSTR-1 GATEWAY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Compliant Toast output dialog dialog
        viewModel.billSuccessToast?.let { msg ->
            AlertDialog(
                onDismissRequest = { viewModel.billSuccessToast = null },
                title = { Text("INVOICE FILING CONFIRMED", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                text = { Text(msg, fontSize = 12.sp, color = SterileSlateDark) },
                confirmButton = {
                    Button(
                        onClick = { viewModel.billSuccessToast = null },
                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue)
                    ) {
                        Text("Acknowledge")
                    }
                }
            )
        }
    }
}


// =========================================================================
// LOWER AUDIT LOG FEED COMPONENT
// =========================================================================
@Composable
fun AuditLogConsole(viewModel: PharmaViewModel) {
    var isExpanded by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0: GSTR, 1: OKHTTP INTERCEPTORS

    val logs = viewModel.alertNotificationHistory
    val netLogs = viewModel.networkLogs

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0F172A))
            .padding(10.dp)
            .testTag("audit_log_console_container")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Pulse Green indicator for simulated terminal state
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (viewModel.isNetworkLoading) WarningAmber else SuccessEmerald)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "B2B ERP ENTERPRISE GATEWAY",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = if (isExpanded) "COLLAPSE [-]" else "EXPAND TERMINAL CONSOLE [+] (GSTR: ${logs.size} | OkHttp: ${netLogs.size})",
                color = SlateGray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (isExpanded) {
            Spacer(modifier = Modifier.height(10.dp))
            
            // Minimalist terminal-style tabs
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "[ 1. GSTR TELEMETRY ]",
                    color = if (selectedTab == 0) SuccessEmerald else SlateGray,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { selectedTab = 0 }
                        .padding(end = 12.dp)
                )
                Text(
                    text = "[ 2. OKHTTP/RETROFIT CLIENT DIAGNOSTICS (AXIOS EQUIV) ]",
                    color = if (selectedTab == 1) SuccessEmerald else SlateGray,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { selectedTab = 1 }
                )
            }

            if (selectedTab == 0) {
                // Main telemetry feed
                if (logs.isEmpty()) {
                    Text(
                        text = "System active. No GSTR events recorded in immediate window session.",
                        color = SlateGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                } else {
                    Box(modifier = Modifier.height(140.dp)) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(logs) { log ->
                                Text(
                                    text = ">> $log",
                                    color = if (log.contains("✅") || log.contains("SUCCESS") || log.contains("Fil")) SuccessEmerald else if (log.contains("Invoice") || log.contains("GSTR")) Color(0xFF38BDF8) else Color(0xFFF1F5F9),
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // OKHTTP/RETROFIT DIAGNOSTICS TAB
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Control Action Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Action Buttons
                        DiagnosticsActionButton(text = "Sync B2B", tag = "diag_btn_sync") { viewModel.executeErpSync() }
                        DiagnosticsActionButton(text = "Check Health", tag = "diag_btn_health") { viewModel.executeHealthCheck() }
                        DiagnosticsActionButton(text = "Force 401 (Auth Intercept)", tag = "diag_btn_401") { viewModel.triggerSimulated401() }
                        DiagnosticsActionButton(text = "Force 403 (Clearance Intercept)", tag = "diag_btn_403") { viewModel.triggerSimulated403() }
                        DiagnosticsActionButton(text = "Force 400 (Query Intercept)", tag = "diag_btn_400") { viewModel.triggerSimulated400() }
                        DiagnosticsActionButton(text = "Force 500 (Gateway Intercept)", tag = "diag_btn_500") { viewModel.triggerSimulated500() }
                        DiagnosticsActionButton(text = "Clear Terminal", tag = "diag_btn_clear") { viewModel.clearNetworkLogs() }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Status and Authentication Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "CLIENT: okhttp3 / retrofit2 (Standard Moshi Converter)",
                            color = Color(0xFF38BDF8),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "ACTIVE SECURE TOKEN: ${viewModel.loggedInUser?.token?.take(18) ?: "NONE"}...",
                            color = WarningAmber,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Display latest outcomes if available
                    viewModel.networkSyncResponse?.let { success ->
                        Text(
                            text = "✔ NETWORK RESOLUTION: $success",
                            color = SuccessEmerald,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    viewModel.networkErrorCaptured?.let { errorMsg ->
                        Text(
                            text = "✘ NETWORK SERVICE EXCEPTION (Global Error Mapping): $errorMsg",
                            color = Color(0xFFEF4444),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Running Log Board
                    if (netLogs.isEmpty()) {
                        Text(
                            text = "Gateway Interceptors Idle. Trigger an enterprise network command above to observe Axios-style OkHttp logic.",
                            color = SlateGray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(Color(0xFF020617))
                                .border(BorderStroke(1.dp, Color(0xFF1E293B)))
                                .padding(6.dp)
                        ) {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(netLogs) { logLine ->
                                    Text(
                                        text = logLine,
                                        color = when {
                                            logLine.contains("REQUEST INTERCEPTOR") -> Color(0xFF38BDF8)
                                            logLine.contains("RESPONSE INTERCEPTOR") -> Color(0xFF818CF8)
                                            logLine.contains("🚨") || logLine.contains("⚠") || logLine.contains("Exception") || logLine.contains("Error") -> Color(0xFFF87171)
                                            logLine.contains("success") || logLine.contains("Bearer") -> SuccessEmerald
                                            else -> Color(0xFFE2E8F0)
                                        },
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticsActionButton(text: String, tag: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1E293B))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(tag)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

fun getRequiredRoleForModule(index: Int): String {
    return when (index) {
        0 -> "Admin"
        1 -> "Admin or Distributor"
        3 -> "Admin or Medical Rep"
        4 -> "Admin or Distributor"
        else -> "All Roles"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthLayoutScreen(viewModel: PharmaViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val errorMsg = viewModel.authErrorMessage

    AuthLayout(viewModel = viewModel) {
        // Main Auth Form Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, SurfaceSlateBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Authorized Sign-In",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SterileSlateDark
                )

                if (errorMsg != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = errorMsg,
                            color = Color(0xFF991B1B),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "EMAIL ADDRESS",
                        color = SlateGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("e.g., admin@mjhappy.com", color = SlateGray.copy(alpha = 0.5f)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CorporateBlue,
                            unfocusedBorderColor = SurfaceSlateBorder,
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PASSWORD",
                        color = SlateGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("••••••••", color = SlateGray.copy(alpha = 0.5f)) },
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CorporateBlue,
                            unfocusedBorderColor = SurfaceSlateBorder,
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                    )
                }

                Button(
                    onClick = { viewModel.login(email, password) },
                    colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auth_submit_button")
                ) {
                    Text(
                        text = "Authenticate Workspace",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Quick Access Profiles Block (Clean Minimalist Design style)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "OR CHOOSE QUICK-ACCESS SECURE ACCOUNT PROFILE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SlateGray,
                modifier = Modifier.padding(start = 4.dp),
                textAlign = TextAlign.Center
            )

            val profiles = listOf(
                Triple("Dr. Jyoti Dhamu", "admin@mjhappy.com", "admin123"),
                Triple("Balaji Distributors", "distributor@mjhappy.com", "dist123"),
                Triple("Apollo Pharmacy", "retailer@mjhappy.com", "ret123"),
                Triple("MR Vikram Singh", "rep@mjhappy.com", "rep123")
            )

            profiles.forEach { (name, emailStr, passStr) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            email = emailStr
                            password = passStr
                            viewModel.login(emailStr, passStr)
                        },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SurfaceSlateBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .testTag("quick_profile_${name.replace(" ", "_").lowercase()}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SterileSlateDark
                            )
                            Text(
                                text = when (name) {
                                    "Dr. Jyoti Dhamu" -> "Admin (Access All Panels)"
                                    "Balaji Distributors" -> "Distributor (Hierarchy, Portals, Billing)"
                                    "Apollo Pharmacy" -> "Retailer (Portals Catalog Only)"
                                    else -> "Medical Representative (CRM & Live Track)"
                                },
                                fontSize = 10.sp,
                                color = SlateGray
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Quick sign in",
                            tint = CorporateBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProtectedRouteGuardScreen(viewModel: PharmaViewModel, requiredRole: String) {
    val currentUser = viewModel.loggedInUser
    val userRoleName = currentUser?.role?.label ?: "Unknown"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Restricted Lock Icon with warning style
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFEF3C7)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked Route Guard",
                    tint = WarningAmber,
                    modifier = Modifier.size(32.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Access Restricted",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SterileSlateDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Role-Based Route Guard Active",
                    fontSize = 11.sp,
                    color = SlateGray,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SurfaceSlateBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Current Account Identity:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateGray
                    )
                    Text(
                        text = "${currentUser?.name ?: "No user metadata synced"} ($userRoleName)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SterileSlateDark
                    )
                    
                    HorizontalDivider(
                        color = SurfaceSlateBorder,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Text(
                        text = "Required Permissions Area:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateGray
                    )
                    Text(
                        text = "Requires $requiredRole privileges.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = WarningAmber
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "To access this workspace section, please authenticate with an account holding corporate clearance for $requiredRole modules.",
                        fontSize = 11.sp,
                        color = SlateGray
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Return to first allowed module
                Button(
                    onClick = {
                        if (currentUser != null) {
                            viewModel.selectedModuleIndex = viewModel.getFirstAllowedModuleIndex(currentUser.role)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("route_guard_return_btn")
                ) {
                    Text(
                        text = "Return to Authorized Workspace",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Switch / Log out account
                OutlinedButton(
                    onClick = { viewModel.logout() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CorporateBlue),
                    border = BorderStroke(1.dp, CorporateBlue.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("route_guard_switch_btn")
                ) {
                    Text(
                        text = "Disconnect & Change Profile",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * AuthLayout - Modular structural layout component representing the AuthLayout boundary.
 * Provides custom enterprise brand styling, background overlays and dynamic form centering.
 */
@Composable
fun AuthLayout(
    viewModel: PharmaViewModel,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Minimalist Brand Lockup (conforming to Clean Minimalism)
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CorporateBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MedicalServices,
                    contentDescription = "ERP Logo",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "MJ Happy Healthcare",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SterileSlateDark
                )
                Text(
                    text = "B2B Compliance & ERP Terminal",
                    fontSize = 12.sp,
                    color = SlateGray,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            content()
        }
    }
}

/**
 * ProtectedRoute - Modular Jetpack Compose guard matching the React Router ProtectedRoute paradigm.
 * Intercepts rendering requests dynamically depending on active user credentials, role and clearances.
 */
@Composable
fun ProtectedRoute(
    viewModel: PharmaViewModel,
    requiredRole: String,
    content: @Composable () -> Unit
) {
    val currentUser = viewModel.loggedInUser
    val isAllowed = if (currentUser != null) {
        viewModel.isModuleAllowed(currentUser.role, viewModel.selectedModuleIndex)
    } else {
        false
    }

    if (!isAllowed) {
        ProtectedRouteGuardScreen(viewModel = viewModel, requiredRole = requiredRole)
    } else {
        content()
    }
}

