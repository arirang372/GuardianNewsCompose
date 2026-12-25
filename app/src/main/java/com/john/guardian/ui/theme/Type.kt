package com.john.guardian.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.john.guardian.R

private val GtMedium = FontFamily(Font(R.font.gt_medium))
private val CircularBook = FontFamily(Font(R.font.circular_book))

val Typography = Typography(
    // Toolbar title once the dashboard is scrolled, and article titles
    headlineSmall = TextStyle(fontSize = 24.sp),
    // Expanded title over the article image
    headlineLarge = TextStyle(fontSize = 34.sp),
    // Toolbar title at the top of the dashboard
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.25.sp),
    // Toolbar title of a section
    titleMedium = TextStyle(fontSize = 16.sp),
    // "Most viewed"
    headlineMedium = TextStyle(fontFamily = GtMedium, fontSize = 22.sp),
    // Section names on the dashboard
    titleSmall = TextStyle(fontFamily = GtMedium, fontSize = 18.sp),
    // Article headlines in lists
    bodyLarge = TextStyle(fontFamily = GtMedium, fontSize = 16.sp),
    // Article trail text and menu items
    bodyMedium = TextStyle(fontSize = 16.sp, letterSpacing = 0.5.sp),
    // "Updated" dates
    bodySmall = TextStyle(fontFamily = CircularBook, fontSize = 16.sp),
    // Bottom navigation
    labelMedium = TextStyle(fontSize = 12.sp, letterSpacing = 0.4.sp)
)
