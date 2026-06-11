package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class PharmaViewModel : ViewModel() {

    // Active high-level workspace module. 
    // 0: Master Admin Panel Workspace, 1: Distribution Hierarchy, 2: Portals & Ordering, 3: CRM & MR Track, 4: Billing Console
    var selectedModuleIndex by mutableStateOf(0)

    // Authentication State & Quick Profile Actions representing AuthLayout
    var loggedInUser by mutableStateOf<User?>(null)
    var authEmailInput by mutableStateOf("")
    var authPasswordInput by mutableStateOf("")
    var authErrorMessage by mutableStateOf<String?>(null)

    // --- Enterprise OkHttp/Retrofit Client State (Axios Interceptors equivalent) ---
    val networkLogs = androidx.compose.runtime.mutableStateListOf<String>()
    var networkSyncResponse by mutableStateOf<String?>(null)
    var networkErrorCaptured by mutableStateOf<String?>(null)
    var isNetworkLoading by mutableStateOf(false)

    val apiService: PharmaApiService by lazy {
        PharmaNetworkClient.onLogGenerated = { logLine ->
            // Running on Main Thread via lazy/Compose sync
            if (networkLogs.size > 80) networkLogs.removeAt(0)
            networkLogs.add(logLine)
        }
        PharmaNetworkClient.create(
            tokenProvider = { loggedInUser?.token },
            onUnauthorizedSession = {
                // Kick standard user to Auth layout on 401 response capture
                logout()
                authErrorMessage = "Session Expired (Response Interceptor caught 401 Unauthorized!)"
            },
            errorMappingTrigger = { exception ->
                networkErrorCaptured = exception.message
            }
        )
    }

    fun clearNetworkLogs() {
        networkLogs.clear()
        networkErrorCaptured = null
        networkSyncResponse = null
    }

    fun executeErpSync() {
        networkErrorCaptured = null
        networkSyncResponse = null
        isNetworkLoading = true
        viewModelScope.launch {
            try {
                val response = apiService.getLiveSyncData()
                networkSyncResponse = "[Sync success]: ${response.message} (Total Records Sync: ${response.recordsCount})"
            } catch (e: Exception) {
                networkErrorCaptured = e.message ?: "Failed sync"
            } finally {
                isNetworkLoading = false
            }
        }
    }

    fun executeHealthCheck() {
        networkErrorCaptured = null
        networkSyncResponse = null
        isNetworkLoading = true
        viewModelScope.launch {
            try {
                val response = apiService.checkApiHealth()
                networkSyncResponse = "[Health Check success]: DB Operational: ${response.databaseConnected}"
            } catch (e: Exception) {
                networkErrorCaptured = e.message ?: "Failed health check"
            } finally {
                isNetworkLoading = false
            }
        }
    }

    fun triggerSimulated401() {
        networkErrorCaptured = null
        networkSyncResponse = null
        isNetworkLoading = true
        viewModelScope.launch {
            try {
                apiService.simulate401Error()
            } catch (e: Exception) {
                networkErrorCaptured = e.message
            } finally {
                isNetworkLoading = false
            }
        }
    }

    fun triggerSimulated403() {
        networkErrorCaptured = null
        networkSyncResponse = null
        isNetworkLoading = true
        viewModelScope.launch {
            try {
                apiService.simulate403Error()
            } catch (e: Exception) {
                networkErrorCaptured = e.message
            } finally {
                isNetworkLoading = false
            }
        }
    }

    fun triggerSimulated400() {
        networkErrorCaptured = null
        networkSyncResponse = null
        isNetworkLoading = true
        viewModelScope.launch {
            try {
                apiService.simulate400Error()
            } catch (e: Exception) {
                networkErrorCaptured = e.message
            } finally {
                isNetworkLoading = false
            }
        }
    }

    fun triggerSimulated500() {
        networkErrorCaptured = null
        networkSyncResponse = null
        isNetworkLoading = true
        viewModelScope.launch {
            try {
                apiService.simulate500Error()
            } catch (e: Exception) {
                networkErrorCaptured = e.message
            } finally {
                isNetworkLoading = false
            }
        }
    }

    fun login(email: String, password: String): Boolean {
        authErrorMessage = null
        val matchedUser = when {
            email.equals("admin@mjhappy.com", ignoreCase = true) && password == "admin123" -> {
                User(email, "Dr. Jyoti Dhamu", UserRole.ADMIN, "jwt-token-admin-99")
            }
            email.equals("distributor@mjhappy.com", ignoreCase = true) && password == "dist123" -> {
                User(email, "Balaji Distributors", UserRole.DISTRIBUTOR, "jwt-token-dist-88")
            }
            email.equals("retailer@mjhappy.com", ignoreCase = true) && password == "ret123" -> {
                User(email, "Apollo Pharmacy JP Nagar", UserRole.RETAILER, "jwt-token-ret-77")
            }
            email.equals("rep@mjhappy.com", ignoreCase = true) && password == "rep123" -> {
                User(email, "MR Vikram Singh", UserRole.MEDICAL_REP, "jwt-token-rep-66")
            }
            else -> null
        }

        return if (matchedUser != null) {
            loggedInUser = matchedUser
            authEmailInput = ""
            authPasswordInput = ""
            authErrorMessage = null
            // Reset to their first authorized module to prevent access violations instantly:
            selectedModuleIndex = getFirstAllowedModuleIndex(matchedUser.role)
            true
        } else {
            authErrorMessage = "Invalid email or password. Please use quick-access profiles or correct password."
            false
        }
    }

    fun logout() {
        loggedInUser = null
        selectedModuleIndex = 0
    }

    fun isModuleAllowed(role: UserRole, index: Int): Boolean {
        return when (role) {
            UserRole.ADMIN -> true
            UserRole.DISTRIBUTOR -> index in listOf(1, 2, 4)
            UserRole.RETAILER -> index == 2
            UserRole.MEDICAL_REP -> index == 3
        }
    }

    fun getFirstAllowedModuleIndex(role: UserRole): Int {
        return when (role) {
            UserRole.ADMIN -> 0
            UserRole.DISTRIBUTOR -> 1
            UserRole.RETAILER -> 2
            UserRole.MEDICAL_REP -> 3
        }
    }

    // Sub-screens within modules for fluid UX
    var adminActiveTab by mutableStateOf(0) // 0: All India Sales, 1: Pending Payments Matrix
    var distributionActiveTab by mutableStateOf(0) // 0: Tree Mapper, 1: Product Creator Wizard
    var portalActiveTab by mutableStateOf(0) // 0: Distributor Catalog, 1: Retailer Quick-Order, 2: Cart & History
    var crmActiveTab by mutableStateOf(0) // 0: Lead Kanban, 1: MR Live tracker

    // -------------------------------------------------------------
    // Global Product Inventory (Populated with enterprise datasets)
    // -------------------------------------------------------------
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    // -------------------------------------------------------------
    // All India Sales Dashboard Filters & Reporting Stats
    // -------------------------------------------------------------
    var selectedStateFilter by mutableStateOf("ALL")
    val salesReports = listOf(
        StateSalesReport("MH", "Maharashtra", 412, 120.0, 114.5, 95.4),
        StateSalesReport("KA", "Karnataka", 345, 95.0, 89.2, 98.1),
        StateSalesReport("DL", "Delhi NCR", 188, 75.0, 68.3, 91.0),
        StateSalesReport("TN", "Tamil Nadu", 298, 85.0, 81.6, 96.0),
        StateSalesReport("WB", "West Bengal", 210, 60.0, 42.1, 70.2),
        StateSalesReport("GJ", "Gujarat", 360, 110.0, 107.0, 97.3)
    )

    // -------------------------------------------------------------
    // Pending Payment Matrix Invoices Data
    // -------------------------------------------------------------
    private val _invoices = MutableStateFlow<List<OverdueInvoice>>(emptyList())
    val invoices: StateFlow<List<OverdueInvoice>> = _invoices.asStateFlow()
    
    var alertNotificationHistory = mutableListOf<String>()

    // -------------------------------------------------------------
    // Distribution Tree Nodes Hierarchy Data (Deep visual model)
    // -------------------------------------------------------------
    var distributionTreeRoot by mutableStateOf(getInitialDistributionHierarchy())

    // -------------------------------------------------------------
    // B2B Shopping Cart & Catalog State
    // -------------------------------------------------------------
    private val _cart = MutableStateFlow<List<OrderItem>>(emptyList())
    val cart: StateFlow<List<OrderItem>> = _cart.asStateFlow()
    
    var catalogSearchQuery by mutableStateOf("")
    var retailQuickSearchQuery by mutableStateOf("")

    // -------------------------------------------------------------
    // Pre-Sales CRM Leads Kanban Board
    // -------------------------------------------------------------
    private val _crmLeads = MutableStateFlow<List<CRMLead>>(emptyList())
    val crmLeads: StateFlow<List<CRMLead>> = _crmLeads.asStateFlow()

    // -------------------------------------------------------------
    // MR Live tracker
    // -------------------------------------------------------------
    private val _mrTrackLogs = MutableStateFlow<List<MRTrackRecord>>(emptyList())
    val mrTrackLogs: StateFlow<List<MRTrackRecord>> = _mrTrackLogs.asStateFlow()
    
    var isSimulatingMRGPS by mutableStateOf(false)

    // -------------------------------------------------------------
    // Zero-Latency Wholesale Billing Console Terminal State
    // -------------------------------------------------------------
    private val _activeBillingItems = MutableStateFlow<List<ActiveBillItem>>(emptyList())
    val activeBillingItems: StateFlow<List<ActiveBillItem>> = _activeBillingItems.asStateFlow()
    
    var billingBarcodeFieldInput by mutableStateOf("")
    var billingSelectedPricingTier by mutableStateOf("PTR") // Default Price to Retailer
    var billingGeneralDiscountInput by mutableStateOf("5.0") // Default 5.0% discount
    var billSuccessToast by mutableStateOf<String?>(null)

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        // Initial core pharmaceutical catalog
        val initProducts = listOf(
            Product("P001", "MET-HAPPY 500", "Metformin Hydrochloride IP 500mg", "15x10 Tablets", "B-MTH501", "2027-11-30", "8901234501", 12.0, 850, 15.0, 9.20, 8.10, 7.50, 10, 1, "Buy 10 Get 1 Strip Free"),
            Product("P002", "HAPPY-CILLIN 500", "Amoxicillin Trihydrate IP 500mg", "10x10 Capsules", "B-HPC202", "2026-10-15", "8901234502", 12.0, 50, 120.0, 85.00, 78.50, 72.00, 15, 2, "Buy 15 Get 2 Boxes Free (Near Expiry)"),
            Product("P003", "HAPPY-STATIN 20", "Atorvastatin Calcium IP 20mg", "10x15 Tablets", "B-HST303", "2028-01-20", "8901234503", 18.0, 1200, 185.0, 124.00, 115.00, 108.00),
            Product("P004", "HAPPY-PARA 650", "Paracetamol IP 650mg", "20x15 Tablets", "B-HPP404", "2027-08-10", "8901234504", 12.0, 18, 32.0, 21.30, 19.50, 18.00, 20, 3, "Bulk Scheme: 20 + 3 Strips Extra"),
            Product("P005", "HAPPY-THRIN 500", "Azithromycin IP 500mg", "3 Tablets Strip", "B-HAZ505", "2026-09-05", "8901234505", 12.0, 420, 75.0, 52.00, 47.90, 44.00, 10, 1, "Immediate: 10 + 1 Free Promotion")
        )
        _products.value = initProducts

        // Initial receivables records
        _invoices.value = listOf(
            OverdueInvoice("INV-001", "MJ/INV/26/9012", "Apollo Pharmacy Head Office", "RetailerChain", 18, 48500.00, "2026-05-24"),
            OverdueInvoice("INV-002", "MJ/INV/26/8943", "Balaji Med Distributors", "Distributor", 45, 124500.00, "2026-04-27"),
            OverdueInvoice("INV-003", "MJ/INV/26/8421", "Reddy Pharma Agencies", "SuperStockist", 72, 382000.00, "2026-03-31"),
            OverdueInvoice("INV-004", "MJ/INV/26/9110", "MedPlus Bangalore Depot", "Distributor", 5, 29800.00, "2026-06-06"),
            OverdueInvoice("INV-005", "MJ/INV/26/8109", "Shree Ganesh Chemist", "Retailer", 95, 125000.00, "2026-03-08")
        )

        // CRM Initial Leads
        _crmLeads.value = listOf(
            CRMLead("CRM-001", "Dr. Rajesh K. Sharma, MD", "Doctor", "+919876543210", CRMStage.NEW_LEAD, 500, "High potential diabetic prescriber. Scheduled to demo MET-HAPPY.", "Worli, Mumbai"),
            CRMLead("CRM-002", "LifeCare Chemist Junction", "Chemist Retailer", "+919830012345", CRMStage.CONTACTED, 1200, "Inquired about trade dynamic schemes (Buy 10 Get 1). Interested in Happy-Para.", "Salt Lake, Kolkata"),
            CRMLead("CRM-003", "Dr. Shalini Deshmukh, F.R.C.P", "Doctor", "+919123456789", CRMStage.SCHEDULED, 800, "Interested in Atorvastatin comparative chemical profile study.", "Jayanagar, Bangalore"),
            CRMLead("CRM-004", "Simran Pharma Distributors", "Chemist Retailer", "+919444011223", CRMStage.PROPOSAL, 2500, "Looking for 15% custom invoice discount margin tier structure.", "T-Nagar, Chennai"),
            CRMLead("CRM-005", "MaxiPlus Clinic Pharmacy", "Chemist Retailer", "+919999123456", CRMStage.CONVERTED, 3500, "KYC verified. Assigned to Bangalore Local Stockist. First bill of INR 85k paid.", "HSR Layout, Bangalore")
        )

        // MR Live check-in log
        _mrTrackLogs.value = listOf(
            MRTrackRecord("TRACK-101", "Medical Rep Vikram Singh", "Apollo Clinic Sector 12", "Noida Area A", "09:45 AM", "Synced", "28.5355° N, 77.3910° E"),
            MRTrackRecord("TRACK-102", "Medical Rep Aishwarya Nair", "HealAll Medicals", "Koramangala", "10:15 AM", "Synced", "12.9352° N, 77.6244° E"),
            MRTrackRecord("TRACK-103", "Medical Rep Rohan Deshmukh", "Dr. Patil Diagnostic Clinic", "Pune East", "11:30 AM", "Offline Cached", "18.5204° N, 73.8567° E")
        )

        // Prepopulate Billing terminal with one item
        _activeBillingItems.value = listOf(
            ActiveBillItem("B-001", initProducts[0], "PTR", 30, 3, 5.0)
        )
    }

    // -------------------------------------------------------------
    // Core Functions - Master Admin & Invoices
    // -------------------------------------------------------------
    fun toggleInvoiceSelection(id: String) {
        _invoices.value = _invoices.value.map {
            if (it.id == id) it.copy(isSelectedForNotification = !it.isSelectedForNotification) else it
        }
    }

    fun selectAllInvoices(select: Boolean) {
        _invoices.value = _invoices.value.map {
            it.copy(isSelectedForNotification = select)
        }
    }

    fun triggerAgingBatchNotifications() {
        val selectedInvoices = _invoices.value.filter { it.isSelectedForNotification }
        if (selectedInvoices.isEmpty()) return

        val count = selectedInvoices.size
        val totalUnpaid = selectedInvoices.sumOf { it.amountOutstanding }
        
        selectedInvoices.forEach { invoice ->
            alertNotificationHistory.add(
                0, // Prepend latest
                "🚀 NOTIFICATION PAYLOAD SENT to [${invoice.clientName}] for Invoice ${invoice.invoiceNo} (INR ${invoice.amountOutstanding} overdue by ${invoice.overdueDays} days)"
            )
        }
        
        // Output successful trigger status notification
        alertNotificationHistory.add(0, "✅ BATCH TRIGGER COMPLETED: Sent reminders to $count accounts totaling INR $totalUnpaid.")
        
        // Deselect all
        _invoices.value = _invoices.value.map { it.copy(isSelectedForNotification = false) }
    }

    // -------------------------------------------------------------
    // Core Functions - Product Lifecycle Creator Form
    // -------------------------------------------------------------
    fun saveNewProduct(
        name: String,
        composition: String,
        unitPack: String,
        batchNumber: String,
        expiryDate: String,
        barcode: String,
        gstRatePercent: Double,
        stockAmount: Int,
        mrp: Double,
        ptr: Double,
        pts: Double,
        ptd: Double,
        schemeBuy: Int,
        schemeFree: Int,
        schemeDesc: String
    ): Boolean {
        if (name.isBlank() || composition.isBlank() || barcode.isBlank() || mrp <= 0.0) return false

        val newProd = Product(
            id = "P" + (products.value.size + 1).toString().padStart(3, '0'),
            name = name.uppercase(),
            composition = composition,
            unitPack = unitPack.ifBlank { "10x10 Tablets" },
            batchNumber = batchNumber.ifBlank { "B-" + UUID.randomUUID().toString().substring(0, 6).uppercase() },
            expiryDate = expiryDate.ifBlank { "2027-12-31" },
            barcode = barcode,
            gstRatePercent = gstRatePercent,
            currentStock = stockAmount,
            mrp = mrp,
            ptr = ptr,
            pts = pts,
            ptd = ptd,
            schemeBuyQty = schemeBuy,
            schemeFreeQty = schemeFree,
            schemeDescription = schemeDesc.ifBlank { "No Active Scheme" }
        )

        _products.value = _products.value + newProd
        return true
    }

    // -------------------------------------------------------------
    // Core Functions - Distributor Cart & Ordering System
    // -------------------------------------------------------------
    fun addProductToCart(product: Product, quantityRequested: Int) {
        if (quantityRequested <= 0) return
        val currentCart = _cart.value.toMutableList()

        // Check if product has an active scheme
        var freeQuantity = 0
        if (product.schemeBuyQty > 0 && product.schemeFreeQty > 0) {
            val schemeCycles = quantityRequested / product.schemeBuyQty
            freeQuantity = schemeCycles * product.schemeFreeQty
        }

        val existingIndex = currentCart.indexOfFirst { it.product.id == product.id }
        if (existingIndex >= 0) {
            val updatedQty = currentCart[existingIndex].quantity + quantityRequested
            var updatedFree = 0
            if (product.schemeBuyQty > 0 && product.schemeFreeQty > 0) {
                updatedFree = (updatedQty / product.schemeBuyQty) * product.schemeFreeQty
            }
            currentCart[existingIndex] = OrderItem(product, updatedQty, updatedFree)
        } else {
            currentCart.add(OrderItem(product, quantityRequested, freeQuantity))
        }

        _cart.value = currentCart
    }

    fun updateCartQty(productId: String, newQty: Int) {
        if (newQty <= 0) {
            _cart.value = _cart.value.filter { it.product.id != productId }
            return
        }
        _cart.value = _cart.value.map {
            if (it.product.id == productId) {
                val freeQty = if (it.product.schemeBuyQty > 0) {
                    (newQty / it.product.schemeBuyQty) * it.product.schemeFreeQty
                } else 0
                it.copy(quantity = newQty, appliedFreeQty = freeQty)
            } else it
        }
    }

    fun checkoutB2BOrder(clientRole: String): String {
        if (_cart.value.isEmpty()) return "Cart is Empty"
        val totalCost = getCartTotal(clientRole)
        val itemCount = _cart.value.size
        
        // Log to notifications for auditability
        alertNotificationHistory.add(0, "🛒 NEW B2B ORDER PLACED: Recieved order of $itemCount SKUs totaling INR $totalCost via $clientRole portal.")
        
        _cart.value = emptyList()
        return "Order submitted successfully! Total checkout bill mapping: INR $totalCost"
    }

    fun getCartTotal(clientRole: String): Double {
        return _cart.value.sumOf { item ->
            val rate = when (clientRole) {
                "Distributor" -> item.product.ptd
                "Stockist" -> item.product.pts
                "Retailer" -> item.product.ptr
                else -> item.product.mrp
            }
            rate * item.quantity
        }
    }

    // -------------------------------------------------------------
    // Core Functions - CRM Kanban Leads Mechanics
    // -------------------------------------------------------------
    fun advanceLeadStage(leadId: String) {
        _crmLeads.value = _crmLeads.value.map { lead ->
            if (lead.id == leadId) {
                val nextStage = when (lead.stage) {
                    CRMStage.NEW_LEAD -> CRMStage.CONTACTED
                    CRMStage.CONTACTED -> CRMStage.SCHEDULED
                    CRMStage.SCHEDULED -> CRMStage.PROPOSAL
                    CRMStage.PROPOSAL -> CRMStage.CONVERTED
                    CRMStage.CONVERTED -> CRMStage.CONVERTED // Stay at final converted
                }
                if (nextStage == CRMStage.CONVERTED && lead.stage != CRMStage.CONVERTED) {
                    alertNotificationHistory.add(0, "🏆 SALES CONVERSION: Lead [${lead.doctorOrClinic}] converted to fully-active accounts repository!")
                }
                lead.copy(stage = nextStage)
            } else lead
        }
    }

    fun retreatLeadStage(leadId: String) {
        _crmLeads.value = _crmLeads.value.map { lead ->
            if (lead.id == leadId) {
                val prevStage = when (lead.stage) {
                    CRMStage.NEW_LEAD -> CRMStage.NEW_LEAD
                    CRMStage.CONTACTED -> CRMStage.NEW_LEAD
                    CRMStage.SCHEDULED -> CRMStage.CONTACTED
                    CRMStage.PROPOSAL -> CRMStage.SCHEDULED
                    CRMStage.CONVERTED -> CRMStage.PROPOSAL
                }
                lead.copy(stage = prevStage)
            } else lead
        }
    }

    fun addNewLead(doctorName: String, leadType: String, phone: String, monthlyQty: Int, notes: String, area: String) {
        if (doctorName.isBlank()) return
        val newLead = CRMLead(
            id = "CRM-" + (crmLeads.value.size + 1).toString().padStart(3, '0'),
            doctorOrClinic = doctorName,
            leadType = leadType,
            mobile = phone.ifBlank { "+919999000000" },
            stage = CRMStage.NEW_LEAD,
            potentialMonthlyQty = monthlyQty,
            feedbackNotes = notes,
            locationTag = area.ifBlank { "Unassigned" }
        )
        _crmLeads.value = _crmLeads.value + newLead
    }

    // MR Tracking simulation
    fun triggerMRGPSCheckIn() {
        val repNames = listOf("Rep Vikram Singh", "Rep Aishwarya Nair", "Rep Rohan Deshmukh", "Rep Devendra Prasad")
        val clinicNames = listOf("Fortis Pharmacy", "MedLife Clinic Sector 5", "Dr. Batra Homeo", "CarePlus Pharmacy Shop 4")
        val areaNames = listOf("Noida Sector 62", "Sarjapur Road", "Whitefield", "Dadar West")
        val randomCoords = "${(12..28).random()}.${(1000..9999).random()}° N, ${(72..85).random()}.${(1000..9999).random()}° E"
        
        val newRecord = MRTrackRecord(
            id = "TRACK-" + (mrTrackLogs.value.size + 101).toString(),
            mrName = repNames.random(),
            targetClientName = clinicNames.random(),
            routeArea = areaNames.random(),
            checkInTimestamp = "12:05 PM",
            status = if (Math.random() > 0.3) "Synced" else "Offline Cached",
            coordinates = randomCoords
        )
        _mrTrackLogs.value = listOf(newRecord) + _mrTrackLogs.value // prepend
    }

    // -------------------------------------------------------------
    // Core Functions - Zero-Latency Wholesale Billing Console
    // -------------------------------------------------------------
    fun performBarcodeScan() {
        val codeToFind = billingBarcodeFieldInput.trim()
        if (codeToFind.isEmpty()) return
        
        // Find product matching barcode
        val foundProduct = _products.value.find { it.barcode == codeToFind }
        if (foundProduct != null) {
            billingAddProductRow(foundProduct)
            billingBarcodeFieldInput = "" // Clear field for immediate next scan
        } else {
            // Check if user manually entered normal text name
            val matchingByName = _products.value.find { it.name.contains(codeToFind, ignoreCase = true) }
            if (matchingByName != null) {
                billingAddProductRow(matchingByName)
                billingBarcodeFieldInput = ""
            }
        }
    }

    fun billingAddProductRow(product: Product) {
        val currentRows = _activeBillingItems.value.toMutableList()
        val existingIndex = currentRows.indexOfFirst { it.product.id == product.id && it.selectedPricingTier == billingSelectedPricingTier }
        
        val discountVal = billingGeneralDiscountInput.toDoubleOrNull() ?: 5.0
        
        if (existingIndex >= 0) {
            val item = currentRows[existingIndex]
            val newQty = item.quantity + 1
            val newFree = if (product.schemeBuyQty > 0) (newQty / product.schemeBuyQty) * product.schemeFreeQty else 0
            currentRows[existingIndex] = item.copy(quantity = newQty, freeQuantity = newFree)
        } else {
            val initFree = if (product.schemeBuyQty > 0) (1 / product.schemeBuyQty) * product.schemeFreeQty else 0
            currentRows.add(
                ActiveBillItem(
                    id = "B-" + UUID.randomUUID().toString().substring(0, 8),
                    product = product,
                    selectedPricingTier = billingSelectedPricingTier,
                    quantity = 1,
                    freeQuantity = initFree,
                    discountPercent = discountVal
                )
            )
        }
        _activeBillingItems.value = currentRows
    }

    fun removeBillingRow(id: String) {
        _activeBillingItems.value = _activeBillingItems.value.filter { it.id != id }
    }

    fun updateBillingRowQuantity(id: String, newQty: Int) {
        if (newQty <= 0) {
            removeBillingRow(id)
            return
        }
        _activeBillingItems.value = _activeBillingItems.value.map {
            if (it.id == id) {
                val freeQty = if (it.product.schemeBuyQty > 0) {
                    (newQty / it.product.schemeBuyQty) * it.product.schemeFreeQty
                } else 0
                it.copy(quantity = newQty, freeQuantity = freeQty)
            } else it
        }
    }

    fun commitInvoiceBilling(): Double {
        val rows = _activeBillingItems.value
        if (rows.isEmpty()) return 0.0
        
        val invoiceNo = "Invoice MJ/T-" + (1000..9999).random()
        val invoiceTotal = rows.sumOf { it.aggregateTotal }
        
        // Dynamic stock reduction representing local transaction logic
        _products.value = _products.value.map { p ->
            val rowForProd = rows.find { it.product.id == p.id }
            if (rowForProd != null) {
                val stockDeduction = rowForProd.quantity + rowForProd.freeQuantity
                val newStock = Math.max(0, p.currentStock - stockDeduction)
                p.copy(currentStock = newStock)
            } else p
        }

        // Add transaction entry into report logs
        alertNotificationHistory.add(0, "🧾 GSTR-COMPLIANT INVOICE COMMITTED: $invoiceNo created. Net Payable INR $invoiceTotal (Tax Injected). Stock decremented.")
        
        billSuccessToast = "Standard GSTR Bill successfully locked! $invoiceNo committed for INR ${"%.2f".format(invoiceTotal)}"
        _activeBillingItems.value = emptyList()
        return invoiceTotal
    }

    // Utility: Default distribution nodes hierarchical setup
    private fun getInitialDistributionHierarchy(): DistributionNode {
        return DistributionNode(
            id = "NODE-HO",
            name = "MJ HAPPY HEALTHCARE PVT LTD (HO)",
            role = "Central HQ",
            locality = "Worli Finance Center, Mumbai",
            phone = "1800-412-2255",
            children = listOf(
                DistributionNode(
                    id = "NODE-CF-SOUTH",
                    name = "South Region C&F Agent (Vishwa Logistics)",
                    role = "Carrying & Forwarding",
                    locality = "Industrial Zone, Chennai",
                    phone = "+91442109843",
                    children = listOf(
                        DistributionNode(
                            id = "NODE-SS-KA",
                            name = "Karnataka Super Stockist (Pai Pharma Agency)",
                            role = "Super Stockist",
                            locality = "Basavanagudi, Bangalore",
                            phone = "+91802213456",
                            children = listOf(
                                DistributionNode(
                                    id = "NODE-D-BLR",
                                    name = "South Bangalore Distributor (Sagar Medicos)",
                                    role = "Distributor / Stockist",
                                    locality = "Jayanagar, Bangalore",
                                    phone = "+91944802134",
                                    children = listOf(
                                        DistributionNode("NODE-R-1", "Apollo Pharmacy, Phase 2", "Retailer Depot", "JP Nagar, Bangalore", "080-264421"),
                                        DistributionNode("NODE-R-2", "Dhamu Chemist shop", "Independent Retailer", "BTM Layout, Bangalore", "+9194210543")
                                    )
                                )
                            )
                        )
                    )
                ),
                DistributionNode(
                    id = "NODE-CF-WEST",
                    name = "West Region C&F Agent (Gati Pharma Hub)",
                    role = "Carrying & Forwarding",
                    locality = "Bhiwandi Warehouses, Thane",
                    phone = "+91222955110",
                    children = listOf(
                        DistributionNode(
                            id = "NODE-SS-MH",
                            name = "Maharashtra Super Stockist (Navnath Enterprises)",
                            role = "Super Stockist",
                            locality = "Sadashiv Peth, Pune",
                            phone = "+91202566110",
                            children = listOf(
                                DistributionNode(
                                    id = "NODE-D-PUN",
                                    name = "Pune Central Agency",
                                    role = "Distributor",
                                    locality = "Kothrud, Pune",
                                    phone = "+91992209432",
                                    children = listOf(
                                        DistributionNode("NODE-R-3", "Wellness Forever, Karve Rd", "Retailer Pharmacy", "Erandwane, Pune", "020-254421")
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    }
}
