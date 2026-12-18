package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.MusicMood
import com.example.service.MusicRgbStateHolder
import java.io.File
import java.io.FileOutputStream

/**
 * Curated Luxury Brand Vectors (BMW, Mercedes, Audi ONLY) + Transparent Custom Car Logos.
 */
enum class CarEdition(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeLabel: String,
    @DrawableRes val customDrawableRes: Int? = null,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val edgeColors: List<Color>,
    val cornerTopLeft: List<Color>,
    val cornerTopRight: List<Color>,
    val cornerBottomLeft: List<Color>,
    val cornerBottomRight: List<Color>
) {
    // --- 3 Kept Luxury Brand Vector Emblems ---
    BMW_M(
        id = "bmw_m",
        title = "BMW ///M",
        subtitle = "Motorsport Edition",
        badgeLabel = "BMW ///M MOTORSPORT",
        customDrawableRes = null,
        primaryColor = Color(0xFF00F7FF),
        secondaryColor = Color(0xFF1C69D4),
        accentColor = Color(0xFFFF003C),
        edgeColors = listOf(Color(0xFF00F7FF), Color(0xFF1C69D4), Color(0xFF9333EA), Color(0xFFFF003C), Color(0xFF00F7FF)),
        cornerTopLeft = listOf(Color(0xFF00F7FF), Color(0xFF1C69D4), Color(0xFF9333EA)),
        cornerTopRight = listOf(Color(0xFFFF003C), Color(0xFFFF1493), Color(0xFFFFD700)),
        cornerBottomLeft = listOf(Color(0xFF00E5FF), Color(0xFF1C69D4), Color(0xFF00F5A0)),
        cornerBottomRight = listOf(Color(0xFFFF003C), Color(0xFF9333EA), Color(0xFF00F7FF))
    ),
    MERCEDES_AMG(
        id = "mercedes_amg",
        title = "Mercedes-AMG",
        subtitle = "Affalterbach Performance",
        badgeLabel = "MERCEDES-AMG AFFALTERBACH",
        customDrawableRes = null,
        primaryColor = Color(0xFF00FFE0),
        secondaryColor = Color(0xFFF8FAFC),
        accentColor = Color(0xFFFF0040),
        edgeColors = listOf(Color(0xFF00FFE0), Color(0xFFFFFFFF), Color(0xFFFF0040), Color(0xFF00B4D8), Color(0xFF00FFE0)),
        cornerTopLeft = listOf(Color(0xFF00FFE0), Color(0xFFFFFFFF), Color(0xFF00B4D8)),
        cornerTopRight = listOf(Color(0xFFFF0040), Color(0xFFFF5252), Color(0xFFFFD700)),
        cornerBottomLeft = listOf(Color(0xFF00FFE0), Color(0xFF00E676), Color(0xFFFFFFFF)),
        cornerBottomRight = listOf(Color(0xFFFF0040), Color(0xFF7C3AED), Color(0xFF00FFE0))
    ),
    AUDI_RS(
        id = "audi_rs",
        title = "Audi Sport RS",
        subtitle = "Ingolstadt Performance",
        badgeLabel = "AUDI SPORT RS PERFORMANCE",
        customDrawableRes = null,
        primaryColor = Color(0xFFFF0044),
        secondaryColor = Color(0xFFFFFFFF),
        accentColor = Color(0xFF00F5FF),
        edgeColors = listOf(Color(0xFFFF0044), Color(0xFFFFFFFF), Color(0xFF00F5FF), Color(0xFF7C3AED), Color(0xFFFF0044)),
        cornerTopLeft = listOf(Color(0xFFFF0044), Color(0xFFFFFFFF), Color(0xFF00F5FF)),
        cornerTopRight = listOf(Color(0xFF00F5FF), Color(0xFF7C3AED), Color(0xFFFF0044)),
        cornerBottomLeft = listOf(Color(0xFFFFFFFF), Color(0xFF38BDF8), Color(0xFFFF0044)),
        cornerBottomRight = listOf(Color(0xFFFF007F), Color(0xFFFF0044), Color(0xFF00F5FF))
    ),

    // --- 21 Transparent Custom Car Logos ---
    CUSTOM_PURPLE_WIREFRAME(
        id = "custom_purple_wireframe",
        title = "Purple Wireframe",
        subtitle = "3D Neon Muscle",
        badgeLabel = "NEON WIREFRAME GT",
        customDrawableRes = R.drawable.car_logo_purple_wireframe,
        primaryColor = Color(0xFFE040FB),
        secondaryColor = Color(0xFF9333EA),
        accentColor = Color(0xFF00F5FF),
        edgeColors = listOf(Color(0xFFE040FB), Color(0xFF9333EA), Color(0xFF00F5FF), Color(0xFFFF007F), Color(0xFFE040FB)),
        cornerTopLeft = listOf(Color(0xFFE040FB), Color(0xFF9333EA), Color(0xFF00F5FF)),
        cornerTopRight = listOf(Color(0xFFFF007F), Color(0xFFE040FB), Color(0xFF7C3AED)),
        cornerBottomLeft = listOf(Color(0xFF00F5FF), Color(0xFF9333EA), Color(0xFFE040FB)),
        cornerBottomRight = listOf(Color(0xFFE040FB), Color(0xFFFF007F), Color(0xFF00F5FF))
    ),
    CUSTOM_SILVER_SUV_RING(
        id = "custom_silver_suv_ring",
        title = "Silver Ring SUV",
        subtitle = "Chrome Turbo Halo",
        badgeLabel = "SILVER RING TURBO",
        customDrawableRes = R.drawable.car_logo_silver_suv_ring,
        primaryColor = Color(0xFFFF6D00),
        secondaryColor = Color(0xFFF8FAFC),
        accentColor = Color(0xFF00E5FF),
        edgeColors = listOf(Color(0xFFFF6D00), Color(0xFFFFFFFF), Color(0xFF00E5FF), Color(0xFFFF3D00), Color(0xFFFF6D00)),
        cornerTopLeft = listOf(Color(0xFFFF6D00), Color(0xFFFFFFFF), Color(0xFF00E5FF)),
        cornerTopRight = listOf(Color(0xFFFF3D00), Color(0xFFFFAB00), Color(0xFFFFFFFF)),
        cornerBottomLeft = listOf(Color(0xFFFFFFFF), Color(0xFFFF6D00), Color(0xFF00E5FF)),
        cornerBottomRight = listOf(Color(0xFFFF6D00), Color(0xFFFF3D00), Color(0xFFFFFFFF))
    ),
    CUSTOM_RETRO_GOLD(
        id = "custom_retro_gold",
        title = "Gold Retro GT",
        subtitle = "Classic Gold Halo",
        badgeLabel = "GOLD RETRO CLASSIC",
        customDrawableRes = R.drawable.car_logo_retro_gold_coupe,
        primaryColor = Color(0xFFFFD700),
        secondaryColor = Color(0xFFFFF8E1),
        accentColor = Color(0xFFFF6D00),
        edgeColors = listOf(Color(0xFFFFD700), Color(0xFFFFFFFF), Color(0xFFFF6D00), Color(0xFFFFEA00), Color(0xFFFFD700)),
        cornerTopLeft = listOf(Color(0xFFFFD700), Color(0xFFFFFFFF), Color(0xFFFF6D00)),
        cornerTopRight = listOf(Color(0xFFFFEA00), Color(0xFFFF6D00), Color(0xFFFFD700)),
        cornerBottomLeft = listOf(Color(0xFFFFF8E1), Color(0xFFFFD700), Color(0xFFFF9100)),
        cornerBottomRight = listOf(Color(0xFFFF6D00), Color(0xFFFFD700), Color(0xFFFFFFFF))
    ),
    CUSTOM_CHEVY_HEX(
        id = "custom_chevy_hex",
        title = "Chevy Hex",
        subtitle = "Classic Chrome Shield",
        badgeLabel = "VINTAGE CHROME HEX",
        customDrawableRes = R.drawable.car_logo_chevy_hex,
        primaryColor = Color(0xFFFF3D00),
        secondaryColor = Color(0xFFFFFFFF),
        accentColor = Color(0xFF00E5FF),
        edgeColors = listOf(Color(0xFFFF3D00), Color(0xFFFFFFFF), Color(0xFF00E5FF), Color(0xFFFF9100), Color(0xFFFF3D00)),
        cornerTopLeft = listOf(Color(0xFFFF3D00), Color(0xFFFFFFFF), Color(0xFFFF9100)),
        cornerTopRight = listOf(Color(0xFF00E5FF), Color(0xFFFFFFFF), Color(0xFFFF3D00)),
        cornerBottomLeft = listOf(Color(0xFFFFFFFF), Color(0xFFFF3D00), Color(0xFFFF9100)),
        cornerBottomRight = listOf(Color(0xFFFF3D00), Color(0xFF00E5FF), Color(0xFFFFFFFF))
    ),
    CUSTOM_EMERALD_STEALTH(
        id = "custom_emerald_stealth",
        title = "Emerald Stealth",
        subtitle = "Venom Gold Edition",
        badgeLabel = "EMERALD STEALTH GT",
        customDrawableRes = R.drawable.car_logo_emerald_stealth,
        primaryColor = Color(0xFF00E676),
        secondaryColor = Color(0xFFFFD700),
        accentColor = Color(0xFF00F5FF),
        edgeColors = listOf(Color(0xFF00E676), Color(0xFFFFD700), Color(0xFF00F5FF), Color(0xFF10B981), Color(0xFF00E676)),
        cornerTopLeft = listOf(Color(0xFF00E676), Color(0xFFFFD700), Color(0xFF00F5FF)),
        cornerTopRight = listOf(Color(0xFFFFD700), Color(0xFF00E676), Color(0xFF10B981)),
        cornerBottomLeft = listOf(Color(0xFF00F5FF), Color(0xFF00E676), Color(0xFFFFD700)),
        cornerBottomRight = listOf(Color(0xFF00E676), Color(0xFFFFD700), Color(0xFF00F5FF))
    ),
    CUSTOM_MAGENTA_COUPE(
        id = "custom_magenta_coupe",
        title = "Magenta Coupe",
        subtitle = "Midnight Violet Profile",
        badgeLabel = "MAGENTA COUPE PRO",
        customDrawableRes = R.drawable.car_logo_magenta_coupe,
        primaryColor = Color(0xFFFF0080),
        secondaryColor = Color(0xFFC084FC),
        accentColor = Color(0xFF00F5FF),
        edgeColors = listOf(Color(0xFFFF0080), Color(0xFFC084FC), Color(0xFF00F5FF), Color(0xFFE040FB), Color(0xFFFF0080)),
        cornerTopLeft = listOf(Color(0xFFFF0080), Color(0xFFC084FC), Color(0xFF00F5FF)),
        cornerTopRight = listOf(Color(0xFF00F5FF), Color(0xFFFF0080), Color(0xFFE040FB)),
        cornerBottomLeft = listOf(Color(0xFFC084FC), Color(0xFFFF0080), Color(0xFF00F5FF)),
        cornerBottomRight = listOf(Color(0xFFFF0080), Color(0xFFE040FB), Color(0xFF00F5FF))
    ),
    CUSTOM_CHROME_OVAL(
        id = "custom_chrome_oval",
        title = "Chrome Hyper",
        subtitle = "Metallic Oval Crest",
        badgeLabel = "CHROME HYPER CREST",
        customDrawableRes = R.drawable.car_logo_chrome_oval,
        primaryColor = Color(0xFFE2E8F0),
        secondaryColor = Color(0xFF00F5FF),
        accentColor = Color(0xFFFF0040),
        edgeColors = listOf(Color(0xFFE2E8F0), Color(0xFF00F5FF), Color(0xFFFF0040), Color(0xFF94A3B8), Color(0xFFE2E8F0)),
        cornerTopLeft = listOf(Color(0xFFFFFFFF), Color(0xFF00F5FF), Color(0xFF94A3B8)),
        cornerTopRight = listOf(Color(0xFFFF0040), Color(0xFFFFFFFF), Color(0xFF00F5FF)),
        cornerBottomLeft = listOf(Color(0xFF00F5FF), Color(0xFFFFFFFF), Color(0xFFFF0040)),
        cornerBottomRight = listOf(Color(0xFFFFFFFF), Color(0xFFFF0040), Color(0xFF00F5FF))
    ),
    CUSTOM_MINT_SUPERCAR(
        id = "custom_mint_supercar",
        title = "Mint Concept",
        subtitle = "Aqua Gloss Aero",
        badgeLabel = "MINT CONCEPT AERO",
        customDrawableRes = R.drawable.car_logo_mint_supercar,
        primaryColor = Color(0xFF2DD4BF),
        secondaryColor = Color(0xFFE0F2FE),
        accentColor = Color(0xFF00F5FF),
        edgeColors = listOf(Color(0xFF2DD4BF), Color(0xFFE0F2FE), Color(0xFF00F5FF), Color(0xFF06B6D4), Color(0xFF2DD4BF)),
        cornerTopLeft = listOf(Color(0xFF2DD4BF), Color(0xFFFFFFFF), Color(0xFF00F5FF)),
        cornerTopRight = listOf(Color(0xFF00F5FF), Color(0xFF2DD4BF), Color(0xFFA855F7)),
        cornerBottomLeft = listOf(Color(0xFFFFFFFF), Color(0xFF2DD4BF), Color(0xFF00F5FF)),
        cornerBottomRight = listOf(Color(0xFF2DD4BF), Color(0xFF00F5FF), Color(0xFFFFFFFF))
    ),
    CUSTOM_SUNSET_SUPERCAR(
        id = "custom_sunset_supercar",
        title = "Sunset Cyber",
        subtitle = "Synthwave Horizon",
        badgeLabel = "SYNTHWAVE SUPERCAR",
        customDrawableRes = R.drawable.car_logo_sunset_supercar,
        primaryColor = Color(0xFF00F5FF),
        secondaryColor = Color(0xFFFF6D00),
        accentColor = Color(0xFFFF007F),
        edgeColors = listOf(Color(0xFF00F5FF), Color(0xFFFF6D00), Color(0xFFFF007F), Color(0xFFFFD600), Color(0xFF00F5FF)),
        cornerTopLeft = listOf(Color(0xFFFFD600), Color(0xFFFF6D00), Color(0xFFFF007F)),
        cornerTopRight = listOf(Color(0xFF00F5FF), Color(0xFFFF007F), Color(0xFFFFD600)),
        cornerBottomLeft = listOf(Color(0xFF00F5FF), Color(0xFFFF007F), Color(0xFFFF6D00)),
        cornerBottomRight = listOf(Color(0xFFFF007F), Color(0xFFFF6D00), Color(0xFF00F5FF))
    ),
    CUSTOM_RED_WING(
        id = "custom_red_wing",
        title = "Red Wing GT",
        subtitle = "Racing Wings Emblem",
        badgeLabel = "RED WING MOTORSPORT",
        customDrawableRes = R.drawable.car_logo_red_wing,
        primaryColor = Color(0xFFFF1744),
        secondaryColor = Color(0xFFFFFFFF),
        accentColor = Color(0xFF00E5FF),
        edgeColors = listOf(Color(0xFFFF1744), Color(0xFFFFFFFF), Color(0xFF00E5FF), Color(0xFFFF5252), Color(0xFFFF1744)),
        cornerTopLeft = listOf(Color(0xFFFF1744), Color(0xFFFFFFFF), Color(0xFF00E5FF)),
        cornerTopRight = listOf(Color(0xFFFFFFFF), Color(0xFFFF1744), Color(0xFFFF9100)),
        cornerBottomLeft = listOf(Color(0xFFFF1744), Color(0xFF00E5FF), Color(0xFFFFFFFF)),
        cornerBottomRight = listOf(Color(0xFFFFFFFF), Color(0xFFFF1744), Color(0xFF00E5FF))
    ),
    CUSTOM_BLACK_GT(
        id = "custom_black_gt",
        title = "Black Ghost GT",
        subtitle = "Stealth Coupe Vector",
        badgeLabel = "STEALTH COUPE GT",
        customDrawableRes = R.drawable.car_logo_black_gt,
        primaryColor = Color(0xFFF8FAFC),
        secondaryColor = Color(0xFF38BDF8),
        accentColor = Color(0xFFFF0040),
        edgeColors = listOf(Color(0xFFF8FAFC), Color(0xFF38BDF8), Color(0xFFFF0040), Color(0xFF94A3B8), Color(0xFFF8FAFC)),
        cornerTopLeft = listOf(Color(0xFFFFFFFF), Color(0xFF38BDF8), Color(0xFFFF0040)),
        cornerTopRight = listOf(Color(0xFFFF0040), Color(0xFFFFFFFF), Color(0xFF38BDF8)),
        cornerBottomLeft = listOf(Color(0xFF38BDF8), Color(0xFFFFFFFF), Color(0xFFFF0040)),
        cornerBottomRight = listOf(Color(0xFFFFFFFF), Color(0xFF38BDF8), Color(0xFFFF0040))
    ),
    CUSTOM_FLAME_RACER(
        id = "custom_flame_racer",
        title = "Flame Racer",
        subtitle = "Nitro Boost Waves",
        badgeLabel = "NITRO FLAME RACER",
        customDrawableRes = R.drawable.car_logo_flame_racer,
        primaryColor = Color(0xFFFF6D00),
        secondaryColor = Color(0xFF00B4D8),
        accentColor = Color(0xFFFFD600),
        edgeColors = listOf(Color(0xFFFF6D00), Color(0xFFFFD600), Color(0xFF00B4D8), Color(0xFFFF1744), Color(0xFFFF6D00)),
        cornerTopLeft = listOf(Color(0xFFFFD600), Color(0xFFFF6D00), Color(0xFFFF1744)),
        cornerTopRight = listOf(Color(0xFF00B4D8), Color(0xFFFF6D00), Color(0xFFFFD600)),
        cornerBottomLeft = listOf(Color(0xFFFF6D00), Color(0xFF00B4D8), Color(0xFFFFD600)),
        cornerBottomRight = listOf(Color(0xFF00B4D8), Color(0xFFFF1744), Color(0xFFFFD600))
    ),
    CUSTOM_MUSCLE_CIRCLE(
        id = "custom_muscle_circle",
        title = "Muscle Ring",
        subtitle = "Amber V8 Crest",
        badgeLabel = "MUSCLE V8 CREST",
        customDrawableRes = R.drawable.car_logo_muscle_circle,
        primaryColor = Color(0xFFFFAB00),
        secondaryColor = Color(0xFFFFFFFF),
        accentColor = Color(0xFFFF3D00),
        edgeColors = listOf(Color(0xFFFFAB00), Color(0xFFFFFFFF), Color(0xFFFF3D00), Color(0xFFFFD600), Color(0xFFFFAB00)),
        cornerTopLeft = listOf(Color(0xFFFFAB00), Color(0xFFFFFFFF), Color(0xFFFF3D00)),
        cornerTopRight = listOf(Color(0xFFFF3D00), Color(0xFFFFAB00), Color(0xFFFFFFFF)),
        cornerBottomLeft = listOf(Color(0xFFFFFFFF), Color(0xFFFFAB00), Color(0xFFFF3D00)),
        cornerBottomRight = listOf(Color(0xFFFFAB00), Color(0xFFFF3D00), Color(0xFFFFFFFF))
    ),
    CUSTOM_GOLD_SPEEDSTER(
        id = "custom_gold_speedster",
        title = "Gold Speedster",
        subtitle = "24K Hyper Profile",
        badgeLabel = "24K GOLD SPEEDSTER",
        customDrawableRes = R.drawable.car_logo_gold_speedster,
        primaryColor = Color(0xFFFFD700),
        secondaryColor = Color(0xFFFFAB00),
        accentColor = Color(0xFF00F5FF),
        edgeColors = listOf(Color(0xFFFFD700), Color(0xFFFFAB00), Color(0xFF00F5FF), Color(0xFFFF6D00), Color(0xFFFFD700)),
        cornerTopLeft = listOf(Color(0xFFFFD700), Color(0xFFFFAB00), Color(0xFF00F5FF)),
        cornerTopRight = listOf(Color(0xFF00F5FF), Color(0xFFFFD700), Color(0xFFFF6D00)),
        cornerBottomLeft = listOf(Color(0xFFFFAB00), Color(0xFFFFD700), Color(0xFF00F5FF)),
        cornerBottomRight = listOf(Color(0xFFFFD700), Color(0xFFFF6D00), Color(0xFF00F5FF))
    ),
    CUSTOM_LIME_WIREFRAME(
        id = "custom_lime_wireframe",
        title = "Lime Wireframe",
        subtitle = "3D Laser Matrix",
        badgeLabel = "LIME MATRIX HYPER",
        customDrawableRes = R.drawable.car_logo_lime_wireframe,
        primaryColor = Color(0xFF76FF03),
        secondaryColor = Color(0xFF00E676),
        accentColor = Color(0xFF00F5FF),
        edgeColors = listOf(Color(0xFF76FF03), Color(0xFF00E676), Color(0xFF00F5FF), Color(0xFFB4FF00), Color(0xFF76FF03)),
        cornerTopLeft = listOf(Color(0xFF76FF03), Color(0xFF00E676), Color(0xFF00F5FF)),
        cornerTopRight = listOf(Color(0xFF00F5FF), Color(0xFF76FF03), Color(0xFFB4FF00)),
        cornerBottomLeft = listOf(Color(0xFF00E676), Color(0xFF76FF03), Color(0xFF00F5FF)),
        cornerBottomRight = listOf(Color(0xFF76FF03), Color(0xFF00F5FF), Color(0xFF00E676))
    ),
    CUSTOM_AMBER_GT(
        id = "custom_amber_gt",
        title = "Amber Viper",
        subtitle = "Racing Stripe Track",
        badgeLabel = "AMBER TRACK VIPER",
        customDrawableRes = R.drawable.car_logo_amber_gt,
        primaryColor = Color(0xFFFF9100),
        secondaryColor = Color(0xFFFFD600),
        accentColor = Color(0xFFFF1744),
        edgeColors = listOf(Color(0xFFFF9100), Color(0xFFFFD600), Color(0xFFFF1744), Color(0xFF00E5FF), Color(0xFFFF9100)),
        cornerTopLeft = listOf(Color(0xFFFF9100), Color(0xFFFFD600), Color(0xFFFF1744)),
        cornerTopRight = listOf(Color(0xFFFF1744), Color(0xFFFF9100), Color(0xFFFFD600)),
        cornerBottomLeft = listOf(Color(0xFFFFD600), Color(0xFFFF9100), Color(0xFF00E5FF)),
        cornerBottomRight = listOf(Color(0xFFFF9100), Color(0xFFFF1744), Color(0xFFFFD600))
    ),
    CUSTOM_TACH_SPEED(
        id = "custom_tach_speed",
        title = "Overload Tach",
        subtitle = "Redline RPM Crest",
        badgeLabel = "OVERLOAD RPM CREST",
        customDrawableRes = R.drawable.car_logo_tach_speed,
        primaryColor = Color(0xFFFFD740),
        secondaryColor = Color(0xFFFFFFFF),
        accentColor = Color(0xFF00E5FF),
        edgeColors = listOf(Color(0xFFFFD740), Color(0xFFFFFFFF), Color(0xFF00E5FF), Color(0xFFFF6D00), Color(0xFFFFD740)),
        cornerTopLeft = listOf(Color(0xFFFFFFFF), Color(0xFFFFD740), Color(0xFF00E5FF)),
        cornerTopRight = listOf(Color(0xFFFFD740), Color(0xFFFF6D00), Color(0xFFFFFFFF)),
        cornerBottomLeft = listOf(Color(0xFF00E5FF), Color(0xFFFFFFFF), Color(0xFFFFD740)),
        cornerBottomRight = listOf(Color(0xFFFFD740), Color(0xFF00E5FF), Color(0xFFFFFFFF))
    ),
    CUSTOM_PINK_HYPERCAR(
        id = "custom_pink_hypercar",
        title = "Cyber Pink Ring",
        subtitle = "Chrome Halo Hypercar",
        badgeLabel = "CYBER PINK HYPERCAR",
        customDrawableRes = R.drawable.car_logo_pink_hypercar,
        primaryColor = Color(0xFFFF2A85),
        secondaryColor = Color(0xFFF8FAFC),
        accentColor = Color(0xFF00F5FF),
        edgeColors = listOf(Color(0xFFFF2A85), Color(0xFFFFFFFF), Color(0xFF00F5FF), Color(0xFFE040FB), Color(0xFFFF2A85)),
        cornerTopLeft = listOf(Color(0xFFFF2A85), Color(0xFFFFFFFF), Color(0xFF00F5FF)),
        cornerTopRight = listOf(Color(0xFF00F5FF), Color(0xFFFF2A85), Color(0xFFE040FB)),
        cornerBottomLeft = listOf(Color(0xFFFFFFFF), Color(0xFFFF2A85), Color(0xFF00F5FF)),
        cornerBottomRight = listOf(Color(0xFFFF2A85), Color(0xFFE040FB), Color(0xFF00F5FF))
    ),
    CUSTOM_CARBON_APEX(
        id = "custom_carbon_apex",
        title = "Apex Red Carbon",
        subtitle = "Matte Stealth Badge",
        badgeLabel = "APEX RED CARBON",
        customDrawableRes = R.drawable.car_logo_carbon_apex,
        primaryColor = Color(0xFFFF1744),
        secondaryColor = Color(0xFF94A3B8),
        accentColor = Color(0xFFFF6D00),
        edgeColors = listOf(Color(0xFFFF1744), Color(0xFF94A3B8), Color(0xFFFF6D00), Color(0xFFFFFFFF), Color(0xFFFF1744)),
        cornerTopLeft = listOf(Color(0xFFFF1744), Color(0xFFFF6D00), Color(0xFFFFFFFF)),
        cornerTopRight = listOf(Color(0xFFFFFFFF), Color(0xFFFF1744), Color(0xFFFF6D00)),
        cornerBottomLeft = listOf(Color(0xFFFF6D00), Color(0xFFFF1744), Color(0xFF94A3B8)),
        cornerBottomRight = listOf(Color(0xFFFF1744), Color(0xFFFFFFFF), Color(0xFFFF6D00))
    ),
    CUSTOM_WHITE_OUTLINE(
        id = "custom_white_outline",
        title = "Ghost Line GT",
        subtitle = "Minimal OLED Vector",
        badgeLabel = "GHOST LINE OLED",
        customDrawableRes = R.drawable.car_logo_white_outline,
        primaryColor = Color(0xFFFFFFFF),
        secondaryColor = Color(0xFF00F5FF),
        accentColor = Color(0xFFFF007F),
        edgeColors = listOf(Color(0xFFFFFFFF), Color(0xFF00F5FF), Color(0xFFFF007F), Color(0xFF9333EA), Color(0xFFFFFFFF)),
        cornerTopLeft = listOf(Color(0xFFFFFFFF), Color(0xFF00F5FF), Color(0xFF9333EA)),
        cornerTopRight = listOf(Color(0xFF00F5FF), Color(0xFFFF007F), Color(0xFFFFFFFF)),
        cornerBottomLeft = listOf(Color(0xFFFFFFFF), Color(0xFFFF007F), Color(0xFF00F5FF)),
        cornerBottomRight = listOf(Color(0xFFFF007F), Color(0xFF00F5FF), Color(0xFFFFFFFF))
    ),
    CUSTOM_VINTAGE_GRILLE(
        id = "custom_vintage_grille",
        title = "Vintage Grille",
        subtitle = "Retro Chrome Front",
        badgeLabel = "VINTAGE CHROME GT",
        customDrawableRes = R.drawable.car_logo_vintage_grille,
        primaryColor = Color(0xFFFF3D00),
        secondaryColor = Color(0xFFE2E8F0),
        accentColor = Color(0xFFFFAB00),
        edgeColors = listOf(Color(0xFFFF3D00), Color(0xFFE2E8F0), Color(0xFFFFAB00), Color(0xFF00E5FF), Color(0xFFFF3D00)),
        cornerTopLeft = listOf(Color(0xFFE2E8F0), Color(0xFFFF3D00), Color(0xFFFFAB00)),
        cornerTopRight = listOf(Color(0xFFFF3D00), Color(0xFFFFAB00), Color(0xFFE2E8F0)),
        cornerBottomLeft = listOf(Color(0xFFFFAB00), Color(0xFFFF3D00), Color(0xFFE2E8F0)),
        cornerBottomRight = listOf(Color(0xFFFF3D00), Color(0xFFE2E8F0), Color(0xFFFFAB00))
    );

    val label: String get() = title
    val isBrandVector: Boolean get() = customDrawableRes == null

    companion object {
        val brandEditions: List<CarEdition>
            get() = entries.filter { it.isBrandVector }

        val customLogoEditions: List<CarEdition>
            get() = entries.filter { !it.isBrandVector }

        fun fromId(id: String?): CarEdition {
            return entries.firstOrNull {
                it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true)
            } ?: BMW_M
        }
    }
}

typealias BmwRgbEditionStyle = CarEdition

/**
 * Supercar Dashboard & Cockpit Skin Themes rendered over pure OLED black (#000000).
 */
enum class CarSkinTheme(
    val id: String,
    val title: String,
    val subtitle: String
) {
    HYPER_TACH(id = "hyper_tach", title = "Hyper Tach", subtitle = "Live RPM & Redline Telemetry"),
    GT_CARBON(id = "gt_carbon", title = "Carbon GT", subtitle = "Motorsport Weave Wings"),
    STEALTH_HEX(id = "stealth_hex", title = "Stealth Hex", subtitle = "Fighter Honeycomb HUD"),
    CYBER_GRID(id = "cyber_grid", title = "Cyber Horizon", subtitle = "Le Mans Laser Grid"),
    PURE_OLED(id = "pure_oled", title = "Pure OLED", subtitle = "Minimal Stealth Lasers");

    companion object {
        fun fromId(id: String?): CarSkinTheme {
            return entries.firstOrNull {
                it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true)
            } ?: HYPER_TACH
        }
    }
}

/**
 * User-customizable RGB Lighting Presets so every user can override or blend colors freely.
 */
enum class RgbColorPreset(
    val id: String,
    val title: String,
    val primary: Color?,
    val secondary: Color?,
    val accent: Color?
) {
    AUTO_MOOD("auto_mood", "Auto Song Mood", null, null, null),
    NEON_CYBER("neon_cyber", "Cyber Cyan-Pink", Color(0xFF00F5FF), Color(0xFF9333EA), Color(0xFFFF007F)),
    BMW_M_TRI("bmw_m_tri", "///M Motorsport", Color(0xFF00F7FF), Color(0xFF1C69D4), Color(0xFFFF003C)),
    TOXIC_LIME("toxic_lime", "Toxic Lime-Gold", Color(0xFF76FF03), Color(0xFF00E676), Color(0xFFFFD600)),
    INFERNO_RED("inferno_red", "Inferno Redline", Color(0xFFFF1744), Color(0xFFFF9100), Color(0xFFFFEA00)),
    ROYAL_VIOLET("royal_violet", "Royal Amethyst", Color(0xFFA855F7), Color(0xFF38BDF8), Color(0xFFF472B6)),
    CUSTOM_PICK("custom_pick", "Custom Mix", null, null, null);

    companion object {
        fun fromId(id: String?): RgbColorPreset {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AUTO_MOOD
        }
    }
}

enum class LogoMotionMode(
    val id: String,
    val title: String
) {
    BEAT_PULSE("beat_pulse", "Beat Pulse"),
    SMOOTH_FLOAT("smooth_float", "Smooth Float"),
    STEADY("steady", "Locked Steady");

    companion object {
        fun fromId(id: String?): LogoMotionMode {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: BEAT_PULSE
        }
    }
}

/**
 * Battery & Thermal Optimization Mode for Notification / Full-Screen Car RGB.
 */
enum class RgbPowerMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    SMART_AUTO("smart_auto", "Smart Auto", "30fps • Adaptive OLED"),
    ECO_SAVER("eco_saver", "Eco Saver", "20fps • Max Battery"),
    MAX_GLOW("max_glow", "Max Glow", "60fps • Showroom");

    fun next(): RgbPowerMode = when (this) {
        SMART_AUTO -> ECO_SAVER
        ECO_SAVER -> MAX_GLOW
        MAX_GLOW -> SMART_AUTO
    }

    companion object {
        fun fromId(id: String?): RgbPowerMode {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SMART_AUTO
        }
    }
}

data class RgbEffectivePowerProfile(
    val frameIntervalMs: Long,
    val brightness: Float,
    val enableAmbientWash: Boolean,
    val enableCometTrails: Boolean,
    val enableAnimating: Boolean,
    val keepScreenOn: Boolean,
    val statusBadge: String
)

/**
 * Pure JVM-testable power policy governing RGB frame pacing, OLED screen brightness,
 * overdraw layers, pause freeze, and keep-screen-on release.
 */
object RgbPowerPolicy {
    const val PAUSED_KEEP_SCREEN_ON_MS = 90_000L

    fun resolveEffectiveProfile(
        mode: RgbPowerMode,
        isPlaying: Boolean,
        ultraDimMode: Boolean,
        batteryPercent: Int,
        isCharging: Boolean,
        isSystemPowerSave: Boolean,
        pausedDurationMs: Long
    ): RgbEffectivePowerProfile {
        val safeBattery = batteryPercent.coerceIn(0, 100)
        val lowBatteryThrottle = mode == RgbPowerMode.SMART_AUTO &&
            !isCharging &&
            (isSystemPowerSave || (safeBattery in 1..20))

        val isEcoEffective = mode == RgbPowerMode.ECO_SAVER || lowBatteryThrottle
        val keepScreenOn = isPlaying || isCharging || pausedDurationMs < PAUSED_KEEP_SCREEN_ON_MS

        if (!isPlaying) {
            val pausedBrightness = when {
                ultraDimMode -> 0.06f
                isEcoEffective -> 0.16f
                else -> 0.22f
            }
            return RgbEffectivePowerProfile(
                frameIntervalMs = 250L,
                brightness = pausedBrightness,
                enableAmbientWash = false,
                enableCometTrails = false,
                enableAnimating = false,
                keepScreenOn = keepScreenOn,
                statusBadge = if (keepScreenOn) "PAUSED • IDLE" else "PAUSED • SLEEP"
            )
        }

        val frameMs: Long
        val baseBrightness: Float
        val wash: Boolean
        val comets: Boolean
        val badge: String

        when {
            isEcoEffective -> {
                frameMs = 50L // ~20fps crisp OLED laser
                baseBrightness = 0.22f
                wash = false
                comets = false
                badge = if (lowBatteryThrottle) "LOW BATT ECO" else "ECO 20fps"
            }
            mode == RgbPowerMode.SMART_AUTO -> {
                if (isCharging) {
                    frameMs = 22L // ~45fps smooth while charging
                    baseBrightness = 0.44f
                    badge = "AUTO • CHARGING"
                } else {
                    frameMs = 33L // ~30fps saves ~50-75% GPU frames vs 60/120Hz
                    baseBrightness = 0.30f
                    badge = if (safeBattery > 0) "AUTO ${safeBattery}%" else "AUTO 30fps"
                }
                wash = true
                comets = true
            }
            else -> { // MAX_GLOW
                frameMs = 16L // 60fps
                baseBrightness = if (isCharging) 0.56f else 0.46f
                wash = true
                comets = true
                badge = "MAX 60fps"
            }
        }

        val finalBrightness = if (ultraDimMode) 0.06f else baseBrightness
        return RgbEffectivePowerProfile(
            frameIntervalMs = frameMs,
            brightness = finalBrightness,
            enableAmbientWash = wash,
            enableCometTrails = comets,
            enableAnimating = true,
            keepScreenOn = keepScreenOn,
            statusBadge = badge
        )
    }
}

data class CarRgbCustomization(
    val edition: CarEdition = CarEdition.BMW_M,
    val skin: CarSkinTheme = CarSkinTheme.HYPER_TACH,
    val colorPreset: RgbColorPreset = RgbColorPreset.AUTO_MOOD,
    val customPrimaryHex: Long = 0xFF00F5FF,
    val customAccentHex: Long = 0xFFFF007F,
    val logoScale: Float = 1.05f,
    val glowIntensity: Float = 1.0f,
    val motionMode: LogoMotionMode = LogoMotionMode.BEAT_PULSE,
    val customBadgeText: String = "",
    val customGalleryLogoPath: String? = null,
    val useGalleryLogo: Boolean = false,
    val powerMode: RgbPowerMode = RgbPowerMode.SMART_AUTO
)

val carRgbNeonSwatches: List<Pair<String, Long>> = listOf(
    "Cyan" to 0xFF00F5FF,
    "Crimson" to 0xFFFF0044,
    "Neon Pink" to 0xFFFF007F,
    "Gold" to 0xFFFFD700,
    "Lime" to 0xFF76FF03,
    "Emerald" to 0xFF00E676,
    "Violet" to 0xFFA855F7,
    "Orange" to 0xFFFF6D00,
    "Royal Blue" to 0xFF2563EB,
    "Pure Ice" to 0xFFF8FAFC
)

fun resolveCarRgbBasePalette(config: CarRgbCustomization): Triple<Color, Color, Color> {
    val primary = when (config.colorPreset) {
        RgbColorPreset.AUTO_MOOD -> config.edition.primaryColor
        RgbColorPreset.CUSTOM_PICK -> Color(config.customPrimaryHex)
        else -> config.colorPreset.primary ?: config.edition.primaryColor
    }
    val accent = when (config.colorPreset) {
        RgbColorPreset.AUTO_MOOD -> config.edition.accentColor
        RgbColorPreset.CUSTOM_PICK -> Color(config.customAccentHex)
        else -> config.colorPreset.accent ?: config.edition.accentColor
    }
    val secondary = when (config.colorPreset) {
        RgbColorPreset.AUTO_MOOD -> config.edition.secondaryColor
        RgbColorPreset.CUSTOM_PICK -> Color(
            red = (primary.red + accent.red) * 0.5f,
            green = (primary.green + accent.green) * 0.5f,
            blue = (primary.blue + accent.blue) * 0.5f,
            alpha = 1f
        )
        else -> config.colorPreset.secondary ?: config.edition.secondaryColor
    }
    return Triple(primary, secondary, accent)
}

fun resolveCarRgbEdgeColors(
    config: CarRgbCustomization,
    livePrimary: Color,
    liveSecondary: Color,
    liveAccent: Color
): List<Color> {
    return if (config.colorPreset == RgbColorPreset.AUTO_MOOD) {
        config.edition.edgeColors
    } else {
        listOf(livePrimary, liveSecondary, liveAccent, livePrimary.copy(alpha = 0.92f), livePrimary)
    }
}

object CarRgbPrefsStore {
    private const val PREFS_NAME = "webnexus_music_prefs"
    private const val KEY_EDITION = "car_edge_edition"
    private const val KEY_LEGACY_STYLE = "bmw_edge_style"
    private const val KEY_SKIN = "car_rgb_skin"
    private const val KEY_COLOR_PRESET = "car_rgb_color_preset"
    private const val KEY_CUSTOM_PRIMARY = "car_rgb_custom_primary"
    private const val KEY_CUSTOM_ACCENT = "car_rgb_custom_accent"
    private const val KEY_LOGO_SCALE = "car_rgb_logo_scale"
    private const val KEY_GLOW_INTENSITY = "car_rgb_glow_intensity"
    private const val KEY_MOTION_MODE = "car_rgb_motion_mode"
    private const val KEY_CUSTOM_BADGE = "car_rgb_custom_badge"
    private const val KEY_GALLERY_PATH = "car_rgb_gallery_path"
    private const val KEY_USE_GALLERY = "car_rgb_use_gallery"
    private const val KEY_POWER_MODE = "car_rgb_power_mode"

    fun load(context: Context): CarRgbCustomization {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedEdition = prefs.getString(KEY_EDITION, prefs.getString(KEY_LEGACY_STYLE, null))
        val galleryPath = prefs.getString(KEY_GALLERY_PATH, null)?.takeIf { File(it).exists() }
        val useGallery = prefs.getBoolean(KEY_USE_GALLERY, false) && galleryPath != null
        return CarRgbCustomization(
            edition = CarEdition.fromId(savedEdition),
            skin = CarSkinTheme.fromId(prefs.getString(KEY_SKIN, null)),
            colorPreset = RgbColorPreset.fromId(prefs.getString(KEY_COLOR_PRESET, null)),
            customPrimaryHex = prefs.getLong(KEY_CUSTOM_PRIMARY, 0xFF00F5FF),
            customAccentHex = prefs.getLong(KEY_CUSTOM_ACCENT, 0xFFFF007F),
            logoScale = prefs.getFloat(KEY_LOGO_SCALE, 1.05f).coerceIn(0.75f, 1.45f),
            glowIntensity = prefs.getFloat(KEY_GLOW_INTENSITY, 1.0f).coerceIn(0.4f, 1.5f),
            motionMode = LogoMotionMode.fromId(prefs.getString(KEY_MOTION_MODE, null)),
            customBadgeText = prefs.getString(KEY_CUSTOM_BADGE, "") ?: "",
            customGalleryLogoPath = galleryPath,
            useGalleryLogo = useGallery,
            powerMode = RgbPowerMode.fromId(prefs.getString(KEY_POWER_MODE, null))
        )
    }

    fun save(context: Context, config: CarRgbCustomization) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_EDITION, config.edition.id)
            .putString(KEY_LEGACY_STYLE, config.edition.name)
            .putString(KEY_SKIN, config.skin.id)
            .putString(KEY_COLOR_PRESET, config.colorPreset.id)
            .putLong(KEY_CUSTOM_PRIMARY, config.customPrimaryHex)
            .putLong(KEY_CUSTOM_ACCENT, config.customAccentHex)
            .putFloat(KEY_LOGO_SCALE, config.logoScale.coerceIn(0.75f, 1.45f))
            .putFloat(KEY_GLOW_INTENSITY, config.glowIntensity.coerceIn(0.4f, 1.5f))
            .putString(KEY_MOTION_MODE, config.motionMode.id)
            .putString(KEY_CUSTOM_BADGE, config.customBadgeText.take(28))
            .putString(KEY_GALLERY_PATH, config.customGalleryLogoPath)
            .putBoolean(KEY_USE_GALLERY, config.useGalleryLogo && config.customGalleryLogoPath != null)
            .putString(KEY_POWER_MODE, config.powerMode.id)
            .apply()
        MusicRgbStateHolder.notifyConfigChanged()
    }

    /**
     * Copies a user-selected image (supports transparent PNGs!) into app-private storage,
     * downscaling to max 640px while preserving alpha transparency.
     */
    fun importCustomLogoFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            val outFile = File(context.filesDir, "user_custom_car_logo.png")
            context.contentResolver.openInputStream(uri)?.use { input ->
                val decoded = BitmapFactory.decodeStream(input) ?: return null
                val maxDim = maxOf(decoded.width, decoded.height)
                val finalBmp = if (maxDim > 640 && maxDim > 0) {
                    val ratio = 640f / maxDim.toFloat()
                    val w = (decoded.width * ratio).toInt().coerceAtLeast(1)
                    val h = (decoded.height * ratio).toInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(decoded, w, h, true).also {
                        if (it !== decoded) decoded.recycle()
                    }
                } else {
                    decoded
                }
                FileOutputStream(outFile).use { fos ->
                    finalBmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                }
                finalBmp.recycle()
            }
            outFile.takeIf { it.exists() && it.length() > 0L }?.absolutePath
        }.getOrNull()
    }
}

/**
 * Mood-Adaptive RGB Light & Screen Theme Profile.
 */
data class MoodRgbProfile(
    val mood: MusicMood,
    val tagLabel: String,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val accentGlow: Color,
    val shimmerDurationMs: Int,
    val intensityBoost: Float,
    val moodBlendWeight: Float
)

fun resolveMoodRgbProfile(mood: MusicMood): MoodRgbProfile = when (mood) {
    MusicMood.PARTY_DJ -> MoodRgbProfile(mood, "PARTY DJ • STROBE LASER", Color(0xFFFF007F), Color(0xFF00F5FF), Color(0xFFB4FF00), 1_850, 1.15f, 0.72f)
    MusicMood.WORKOUT_PHONK -> MoodRgbProfile(mood, "PHONK • REDLINE NITRO", Color(0xFFFF1744), Color(0xFFAA00FF), Color(0xFFFF9100), 1_650, 1.18f, 0.76f)
    MusicMood.ROMANTIC_LOVE -> MoodRgbProfile(mood, "ROMANTIC • VELVET AURORA", Color(0xFFFF3D8B), Color(0xFFC084FC), Color(0xFFFF9EBB), 3_900, 0.94f, 0.72f)
    MusicMood.SAD_HEARTBREAK -> MoodRgbProfile(mood, "SAD SOUL • DEEP INDIGO RAIN", Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFF1D4ED8), 4_400, 0.86f, 0.74f)
    MusicMood.LOFI_CHILL -> MoodRgbProfile(mood, "LO-FI • MIDNIGHT HAZE", Color(0xFFA855F7), Color(0xFF2DD4BF), Color(0xFFF472B6), 4_200, 0.88f, 0.70f)
    MusicMood.BHOJPURI -> MoodRgbProfile(mood, "BHOJPURI • NEON DHAMAKA", Color(0xFFFFEA00), Color(0xFFFF3D00), Color(0xFF00E676), 2_050, 1.14f, 0.72f)
    MusicMood.WEDDING_SHAADI -> MoodRgbProfile(mood, "SHAADI • ROYAL GOLD LASER", Color(0xFFFFD700), Color(0xFFFF1744), Color(0xFFFFAB00), 2_250, 1.10f, 0.70f)
    MusicMood.PUNJABI -> MoodRgbProfile(mood, "PUNJABI • TURBO BASS", Color(0xFFFF6D00), Color(0xFFFFD600), Color(0xFF00E5FF), 2_100, 1.12f, 0.68f)
    MusicMood.SOUTH -> MoodRgbProfile(mood, "SOUTH MASS • THUNDER STRIKE", Color(0xFFFF5722), Color(0xFFFFC107), Color(0xFF00E5FF), 2_150, 1.12f, 0.68f)
    MusicMood.RETRO_90S -> MoodRgbProfile(mood, "90S RETRO • SYNTHWAVE", Color(0xFF00E5FF), Color(0xFFFF2A85), Color(0xFFFFC400), 3_200, 0.98f, 0.68f)
    MusicMood.SUFI_BHAKTI -> MoodRgbProfile(mood, "SUFI • SACRED AMBER GLOW", Color(0xFFFFB300), Color(0xFF26A69A), Color(0xFFFFF59D), 4_000, 0.90f, 0.68f)
    MusicMood.META_REELS -> MoodRgbProfile(mood, "VIRAL REELS • HYPER PRISM", Color(0xFFE040FB), Color(0xFF00E5FF), Color(0xFFFF4081), 2_200, 1.10f, 0.68f)
    MusicMood.BOLLYWOOD -> MoodRgbProfile(mood, "BOLLYWOOD • CINEMA NEON", Color(0xFF00E5FF), Color(0xFFFF4081), Color(0xFFFFD740), 2_800, 1.00f, 0.58f)
    MusicMood.ENGLISH_POP -> MoodRgbProfile(mood, "GLOBAL POP • CHROMA PULSE", Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFF34D399), 2_600, 1.02f, 0.60f)
    MusicMood.ALL -> MoodRgbProfile(mood, "CAR COCKPIT • PURE RGB", Color(0xFF00F7FF), Color(0xFF1C69D4), Color(0xFFFF003C), 3_200, 1.00f, 0f)
}
