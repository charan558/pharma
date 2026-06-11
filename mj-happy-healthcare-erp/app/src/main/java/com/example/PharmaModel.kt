package com.example

// Enum representing the core regulatory and pipeline stages of enterprise pre-sales leads
enum class CRMStage(val label: String) {
    NEW_LEAD("New Lead"),
    CONTACTED("Contacted"),
    SCHEDULED("Scheduled"),
    PROPOSAL("Proposal"),
    CONVERTED("Converted")
}

// Highly structured product model mapping drug packaging, GST rates, regulatory barcodes, etc.
data class Product(
    val id: String,
    val name: String,
    val composition: String,
    val unitPack: String, // e.g. "10x10 Strips"
    val batchNumber: String,
    val expiryDate: String,
    val barcode: String,
    val gstRatePercent: Double, // e.g. 12.0, 18.0
    val currentStock: Int,
    
    // Core pharmaceutical multi-tier pricing structure
    val mrp: Double,  // Maximum Retail Price
    val ptr: Double,  // Price to Retailer
    val pts: Double,  // Price to Stockist
    val ptd: Double,  // Price to Distributor
    
    // Auto-scheme properties (e.g. "Buy BuyQty Get FreeQty free")
    val schemeBuyQty: Int = 10,
    val schemeFreeQty: Int = 0,
    val schemeDescription: String = "No Active Scheme"
)

// Accounts Receivable invoice model tracking aging ledger balances
data class OverdueInvoice(
    val id: String,
    val invoiceNo: String,
    val clientName: String,
    val clientType: String, // e.g., "Distributor", "Retailer"
    val overdueDays: Int, // used to index into: 0-30 days, 31-60 days, 61+ days
    val amountOutstanding: Double,
    val invoiceDate: String,
    val isSelectedForNotification: Boolean = false
)

// Represent node relationships for parent-child distribution networks: HO -> C&F -> SS -> Distributor -> Retailer
data class DistributionNode(
    val id: String,
    val name: String,
    val role: String, // HO, C&F, Super Stockist, Distributor, Retailer
    val locality: String,
    val phone: String,
    val children: List<DistributionNode> = emptyList()
)

// B2B Online catalog product item for distributors and retailers to place live orders
data class OrderItem(
    val product: Product,
    val quantity: Int,
    val appliedFreeQty: Int = 0
)

// CRM tracking for field representatives
data class CRMLead(
    val id: String,
    val doctorOrClinic: String,
    val leadType: String, // Doctor or Chemist Retailer
    val mobile: String,
    val stage: CRMStage,
    val potentialMonthlyQty: Int,
    val feedbackNotes: String,
    val locationTag: String
)

// Live field activities logged by Medical Representatives (MR)
data class MRTrackRecord(
    val id: String,
    val mrName: String,
    val targetClientName: String,
    val routeArea: String,
    val checkInTimestamp: String,
    val status: String, // "Synced", "Offline Cached"
    val coordinates: String
)

// Pending bill calculation row for simulated Zero-Latency wholesale barcode reader terminal
data class ActiveBillItem(
    val id: String,
    val product: Product,
    val selectedPricingTier: String, // "MRP", "PTR", "PTS", "PTD"
    val quantity: Int,
    val freeQuantity: Int = 0,
    val discountPercent: Double = 0.0
) {
    // Computes unit price depending on the pricing tier
    val unitRate: Double
        get() = when (selectedPricingTier) {
            "MRP" -> product.mrp
            "PTR" -> product.ptr
            "PTS" -> product.pts
            "PTD" -> product.ptd
            else -> product.mrp
        }

    val subtotalBeforeTax: Double
        get() = (unitRate * quantity) * (1.0 - (discountPercent / 100.0))

    val gstTaxValue: Double
        get() = subtotalBeforeTax * (product.gstRatePercent / 100.0)

    val aggregateTotal: Double
        get() = subtotalBeforeTax + gstTaxValue
}

// High performance reporting metrics
data class StateSalesReport(
    val stateCode: String,
    val stateName: String,
    val activeAccountsCount: Int,
    val revenueTargetLakhs: Double, // Lakhs of Rupees
    val currentAchievementLakhs: Double,
    val fillRatePercent: Double
)

enum class UserRole(val label: String) {
    ADMIN("Admin"),
    DISTRIBUTOR("Distributor"),
    RETAILER("Retailer"),
    MEDICAL_REP("Medical Rep")
}

data class User(
    val email: String,
    val name: String,
    val role: UserRole,
    val token: String
)
