package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * ============================================================================
 * GLOBAL DESIGN THEME TOKENS - 'CLEAN MINIMALISM'
 * ============================================================================
 * Configures the primary action, layout typography, and semantic status colors
 * to align with professional healthcare dashboard directives.
 */

// Primary Action Color Token
val CorporateBlue = Color(0xFF0284C7)         // Deep Corporate Blue - primary action buttons, tabs, highlights
val CorporateBlueLight = Color(0xFFE0F2FE)    // Interactive hover tints and container backgrounds

// Layout & Structural Color Tokens (Sterile Slate Series)
val SterileSlateDark = Color(0xFF0F172A)      // Dominant layout headings, text, high-contrast states
val SlateGray = Color(0xFF64748B)             // Secondary body copy, auxiliary descriptions, borders
val SurfaceSlateLight = Color(0xFFF8FAFC)     // Main sterile canvas background
val SurfaceSlateBorder = Color(0xFFE2E8F0)    // High contrast container divisions

// Health-Related Semantic Status Color Tokens (Status Signals)
val SuccessEmerald = Color(0xFF10B981)        // Approved, Stock Active, Paid, Valid compliance
val WarningAmber = Color(0xFFF59E0B)          // Near Expiry, Alert notice, Active schemes
val DangerRose = Color(0xFFE11D48)            // Blocked stock, Overdue payment, Expired items, Red alert
