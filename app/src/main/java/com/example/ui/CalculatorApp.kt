package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.lazy.LazyRow
import android.view.SoundEffectConstants
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AiStudyNote
import com.example.util.MathEvaluator
import kotlin.math.abs

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CalculatorApp(viewModel: CalculatorViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
    val selectedFont by viewModel.selectedFont.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
    val isDark = isSystemInDarkTheme()

    // Vibrant Palette - Dynamic Theme Base Colors based on selectedTheme
    val primaryColor = when (selectedTheme) {
        "Cosmic Indigo" -> if (isDark) Color(0xFF00D8F6) else Color(0xFF0284C7)
        "Aether Mint" -> if (isDark) Color(0xFF34D399) else Color(0xFF059669)
        "Warm Sunset" -> if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
        "Slate Mono" -> if (isDark) Color(0xFFF3F4F6) else Color(0xFF111827)
        else -> if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5) // Default Purple
    }

    val accentColor = when (selectedTheme) {
        "Cosmic Indigo" -> if (isDark) Color(0xFF3B82F6) else Color(0xFF0369A1)
        "Aether Mint" -> if (isDark) Color(0xFF10B981) else Color(0xFF047857)
        "Warm Sunset" -> if (isDark) Color(0xFFEA580C) else Color(0xFFB45309)
        "Slate Mono" -> if (isDark) Color(0xFFEF4444) else Color(0xFFDC2626)
        else -> if (isDark) Color(0xFFA5B4FC) else Color(0xFF6366F1)
    }

    val cardColor = when (selectedTheme) {
        "Cosmic Indigo" -> if (isDark) Color(0xFF111A2E) else Color(0xFFFFFFFF)
        "Aether Mint" -> if (isDark) Color(0xFF1A262B) else Color(0xFFFFFFFF)
        "Warm Sunset" -> if (isDark) Color(0xFF2C1E12) else Color(0xFFFFFFFF)
        "Slate Mono" -> if (isDark) Color(0xFF1F1F1F) else Color(0xFFFFFFFF)
        else -> if (isDark) Color(0xFF1C1834) else Color(0xFFFFFFFF)
    }

    val gradientBrush = remember(selectedTheme, isDark) {
        val startColor = when (selectedTheme) {
            "Cosmic Indigo" -> if (isDark) Color(0xFF0A0F1D) else Color(0xFFF0F6FC)
            "Aether Mint" -> if (isDark) Color(0xFF0F171A) else Color(0xFFF2F8F6)
            "Warm Sunset" -> if (isDark) Color(0xFF1A120B) else Color(0xFFFAF6F0)
            "Slate Mono" -> if (isDark) Color(0xFF121212) else Color(0xFFFAFAFA)
            else -> if (isDark) Color(0xFF16122C) else Color(0xFFF7F2FA)
        }
        val endColor = when (selectedTheme) {
            "Cosmic Indigo" -> if (isDark) Color(0xFF05070E) else Color(0xFFE2ECF8)
            "Aether Mint" -> if (isDark) Color(0xFF080B0D) else Color(0xFFE3EFEB)
            "Warm Sunset" -> if (isDark) Color(0xFF0F0A06) else Color(0xFFF0E6D8)
            "Slate Mono" -> if (isDark) Color(0xFF0A0A0A) else Color(0xFFEDEDED)
            else -> if (isDark) Color(0xFF0F0C20) else Color(0xFFEEE8F4)
        }
        Brush.verticalGradient(listOf(startColor, endColor))
    }

    val textPrimaryColor = when (selectedTheme) {
        "Slate Mono" -> if (isDark) Color(0xFFF9FAFB) else Color(0xFF111827)
        else -> if (isDark) Color(0xFFE2E0EC) else Color(0xFF1D1B20)
    }

    // Dynamic Font Typography
    val dynamicTypography = remember(selectedFont) { getTypography(selectedFont) }

    // Dynamic ColorScheme
    val dynamicColorScheme = MaterialTheme.colorScheme.copy(
        primary = primaryColor,
        secondary = accentColor,
        surface = cardColor,
        background = if (isDark) Color(0xFF0F0C20) else Color(0xFFF7F2FA)
    )

    MaterialTheme(
        colorScheme = dynamicColorScheme,
        typography = dynamicTypography
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                CustomBottomBar(
                    currentTab = currentTab,
                    onTabSelected = { viewModel.selectTab(it) },
                    isDark = isDark,
                    selectedLanguage = selectedLanguage
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradientBrush)
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) togetherWith
                                fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow))
                    },
                    label = "MainTabTransition"
                ) { targetTab ->
                    when (targetTab) {
                        "calculator" -> CalculatorScreen(viewModel = viewModel, isDark = isDark, cardColor = cardColor, textPrimary = textPrimaryColor)
                        "advanced" -> AdvancedScreen(viewModel = viewModel, isDark = isDark, cardColor = cardColor, textPrimary = textPrimaryColor)
                        "ai_assistant" -> AiAssistantScreen(viewModel = viewModel, isDark = isDark, cardColor = cardColor, textPrimary = textPrimaryColor)
                        "history" -> HistoryScreen(viewModel = viewModel, isDark = isDark, cardColor = cardColor, textPrimary = textPrimaryColor)
                    }
                }
            }

            // --- SETTINGS OVERLAY DIALOG ---
            if (isSettingsOpen) {
                SettingsDialog(viewModel = viewModel, isDark = isDark, selectedLanguage = selectedLanguage)
            }
        }
    }
}

@Composable
fun AppHeader(
    title: String,
    isDark: Boolean,
    textPrimary: Color,
    onSettingsClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val iconBg = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Logo",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                letterSpacing = (-0.5).sp
            )
        }

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF2B224C) else Color(0xFFEDE8F5))
                .testTag("settings_button")
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun CustomBottomBar(
    currentTab: String,
    onTabSelected: (String) -> Unit,
    isDark: Boolean,
    selectedLanguage: String
) {
    // Vibrant Palette Navigation Style
    val barBackground = if (isDark) Color(0xFF16122C) else Color(0xFFFFFFFF)
    val activeColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val inactiveColor = if (isDark) Color(0xFF8880A4) else Color(0xFF94A3B8)

    Surface(
        tonalElevation = 8.dp,
        color = barBackground,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomBarItem(
                label = getTranslation("nav_calculator", selectedLanguage),
                icon = Icons.Default.Calculate,
                isSelected = currentTab == "calculator",
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                isDark = isDark,
                onClick = { onTabSelected("calculator") },
                modifier = Modifier.testTag("nav_calculator")
            )
            BottomBarItem(
                label = getTranslation("nav_advanced", selectedLanguage),
                icon = Icons.Default.Functions,
                isSelected = currentTab == "advanced",
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                isDark = isDark,
                onClick = { onTabSelected("advanced") },
                modifier = Modifier.testTag("nav_advanced")
            )
            BottomBarItem(
                label = getTranslation("nav_ai_tutor", selectedLanguage),
                icon = Icons.Default.SmartToy,
                isSelected = currentTab == "ai_assistant",
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                isDark = isDark,
                onClick = { onTabSelected("ai_assistant") },
                modifier = Modifier.testTag("nav_ai")
            )
            BottomBarItem(
                label = getTranslation("nav_saved", selectedLanguage),
                icon = Icons.AutoMirrored.Filled.List,
                isSelected = currentTab == "history",
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                isDark = isDark,
                onClick = { onTabSelected("history") },
                modifier = Modifier.testTag("nav_history")
            )
        }
    }
}

@Composable
fun BottomBarItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(if (isSelected) 1.1f else 1.0f, label = "BottomIconScale")
    val pillBg = if (isSelected) {
        if (isDark) Color(0xFF282250) else Color(0xFFE0E7FF)
    } else {
        Color.Transparent
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(pillBg)
                .padding(horizontal = 20.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) activeColor else inactiveColor,
                modifier = Modifier
                    .graphicsLayer(scaleX = scale, scaleY = scale)
                    .size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (isSelected) activeColor else inactiveColor,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            letterSpacing = 0.5.sp
        )
    }
}

// --- APP GLOBAL TRANSLATIONS HELPER ---
fun getTranslation(key: String, lang: String): String {
    return when (lang) {
        "Hindi (हिन्दी)" -> when (key) {
            "app_title" -> "एआई छात्र कैलकुलेटर"
            "advanced_solvers" -> "उन्नत सॉल्वर"
            "ai_tutor" -> "एआई छात्र ट्यूटर"
            "saved_studies" -> "सहेजे गए अध्ययन"
            "basic" -> "बुनियादी"
            "scientific" -> "वैज्ञानिक"
            "equations" -> "समीकरण"
            "matrix" -> "मैट्रिक्स"
            "graphing" -> "ग्राफिंग"
            "tutor" -> "ट्यूटर"
            "solver" -> "सॉल्वर"
            "history" -> "इतिहास"
            "settings" -> "सेटिंग्स"
            "appearance" -> "दिखावट"
            "theme" -> "विषय (थीम)"
            "font" -> "फ़ॉन्ट"
            "language" -> "भाषा"
            "engine_config" -> "इंजन विन्यास"
            "decimal_precision" -> "दशमलव परिशुद्धता"
            "haptic_feedback" -> "हैप्टिक फीडबैक"
            "auto_save_history" -> "इतिहास ऑटो-सेव करें"
            "sound_effects" -> "ध्वनि प्रभाव"
            "difficulty_level" -> "कठिनाई स्तर"
            "clear_all" -> "सभी साफ़ करें"
            "confirm_clear_history" -> "क्या आप निश्चित रूप से सारा इतिहास हटाना चाहते हैं?"
            "confirm_clear_notes" -> "क्या आप निश्चित रूप से सभी सहेजे गए अध्ययन नोट हटाना चाहते हैं?"
            "yes" -> "हाँ"
            "no" -> "नहीं"
            "about" -> "के बारे में"
            "app_version" -> "संस्करण"
            "developed_by" -> "द्वारा विकसित"
            "contact_email" -> "संपर्क ईमेल"
            "feedback_prompt" -> "फ़ीडबैक भेजें"
            "save" -> "सहेजें"
            "close" -> "बंद करें"
            "enter_expression" -> "व्यंजक दर्ज करें"
            "result" -> "परिणाम"
            "calculate" -> "गणना करें"
            "error" -> "त्रुटि"
            "nav_calculator" -> "कैलकुलेटर"
            "nav_advanced" -> "उन्नत"
            "nav_ai_tutor" -> "एआई गुरु"
            "nav_saved" -> "सहेजा गया"
            else -> key
        }
        "Spanish" -> when (key) {
            "app_title" -> "Calculadora Científica Al"
            "advanced_solvers" -> "Solucionadores"
            "ai_tutor" -> "Tutor IA Estudiante"
            "saved_studies" -> "Notas Guardadas"
            "basic" -> "Básico"
            "scientific" -> "Científico"
            "equations" -> "Ecuaciones"
            "matrix" -> "Matrices"
            "graphing" -> "Gráficos"
            "tutor" -> "Tutor"
            "solver" -> "Solucionador"
            "history" -> "Historial"
            "settings" -> "Configuración"
            "appearance" -> "Apariencia"
            "theme" -> "Tema"
            "font" -> "Fuente"
            "language" -> "Idioma"
            "engine_config" -> "Motor de Cálculo"
            "decimal_precision" -> "Precisión decimal"
            "haptic_feedback" -> "Vibración háptica"
            "auto_save_history" -> "Guardar historial autom."
            "sound_effects" -> "Efectos de sonido"
            "difficulty_level" -> "Nivel educativo"
            "clear_all" -> "Borrar todo"
            "confirm_clear_history" -> "¿Seguro que quieres borrar todo el historial?"
            "confirm_clear_notes" -> "¿Seguro que quieres borrar todas las notas?"
            "yes" -> "Sí"
            "no" -> "No"
            "about" -> "Acerca de"
            "app_version" -> "Versión"
            "developed_by" -> "Desarrollado por"
            "contact_email" -> "Email de contacto"
            "feedback_prompt" -> "Enviar sugerencia"
            "save" -> "Guardar"
            "close" -> "Cerrar"
            "enter_expression" -> "Ingresa expresión"
            "result" -> "Resultado"
            "calculate" -> "Calcular"
            "error" -> "Error"
            "nav_calculator" -> "Calc"
            "nav_advanced" -> "Avanzado"
            "nav_ai_tutor" -> "Tutor IA"
            "nav_saved" -> "Guardado"
            else -> key
        }
        "German" -> when (key) {
            "app_title" -> "KI-Rechner"
            "advanced_solvers" -> "Erweiterte Rechner"
            "ai_tutor" -> "KI-Tutor"
            "saved_studies" -> "Lernnotizen"
            "basic" -> "Standard"
            "scientific" -> "Wissenschaftlich"
            "equations" -> "Gleichungen"
            "matrix" -> "Matrix"
            "graphing" -> "Grafik"
            "tutor" -> "Tutor"
            "solver" -> "Löser"
            "history" -> "Verlauf"
            "settings" -> "Einstellungen"
            "appearance" -> "Erscheinungsbild"
            "theme" -> "Farbschema"
            "font" -> "Schriftart"
            "language" -> "Sprache"
            "engine_config" -> "Berechnungs-Engine"
            "decimal_precision" -> "Dezimalstellen"
            "haptic_feedback" -> "Haptisches Feedback"
            "auto_save_history" -> "Verlauf autom. speichern"
            "sound_effects" -> "Soundeffekte"
            "difficulty_level" -> "Schwierigkeitsgrad"
            "clear_all" -> "Alles löschen"
            "confirm_clear_history" -> "Möchten Sie wirklich den gesamten Verlauf löschen?"
            "confirm_clear_notes" -> "Möchten Sie wirklich alle Lernnotizen löschen?"
            "yes" -> "Ja"
            "no" -> "Nein"
            "about" -> "Über"
            "app_version" -> "Version"
            "developed_by" -> "Entwickelt von"
            "contact_email" -> "Kontakt-E-Mail"
            "feedback_prompt" -> "Feedback senden"
            "save" -> "Speichern"
            "close" -> "Schließen"
            "enter_expression" -> "Ausdruck eingeben"
            "result" -> "Ergebnis"
            "calculate" -> "Berechnen"
            "error" -> "Fehler"
            "nav_calculator" -> "Rechner"
            "nav_advanced" -> "Spezial"
            "nav_ai_tutor" -> "KI-Tutor"
            "nav_saved" -> "Lernen"
            else -> key
        }
        "French" -> when (key) {
            "app_title" -> "Calculatrice IA"
            "advanced_solvers" -> "Résolveurs"
            "ai_tutor" -> "Tuteur IA"
            "saved_studies" -> "Études Sauvées"
            "basic" -> "Basique"
            "scientific" -> "Scientifique"
            "equations" -> "Équations"
            "matrix" -> "Matrice"
            "graphing" -> "Graphique"
            "tutor" -> "Tuteur"
            "solver" -> "Résolveur"
            "history" -> "Historique"
            "settings" -> "Paramètres"
            "appearance" -> "Apparence"
            "theme" -> "Thème"
            "font" -> "Police"
            "language" -> "Langue"
            "engine_config" -> "Moteur d'analyse"
            "decimal_precision" -> "Décimales"
            "haptic_feedback" -> "Retour haptique"
            "auto_save_history" -> "Sauvegarde auto"
            "sound_effects" -> "Effets sonores"
            "difficulty_level" -> "Niveau d'études"
            "clear_all" -> "Tout effacer"
            "confirm_clear_history" -> "Voulez-vous vraiment effacer l'historique?"
            "confirm_clear_notes" -> "Voulez-vous vraiment effacer vos notes?"
            "yes" -> "Oui"
            "no" -> "Non"
            "about" -> "À propos"
            "app_version" -> "Version"
            "developed_by" -> "Développé par"
            "contact_email" -> "E-mail de contact"
            "feedback_prompt" -> "Envoyer avis"
            "save" -> "Sauver"
            "close" -> "Fermer"
            "enter_expression" -> "Saisir expression"
            "result" -> "Résultat"
            "calculate" -> "Calculer"
            "error" -> "Erreur"
            "nav_calculator" -> "Calcul"
            "nav_advanced" -> "Avancé"
            "nav_ai_tutor" -> "Tuteur IA"
            "nav_saved" -> "Sauvé"
            else -> key
        }
        else -> when (key) {
            "app_title" -> "AI Student Calculator"
            "advanced_solvers" -> "Advanced Solvers"
            "ai_tutor" -> "AI Student Tutor"
            "saved_studies" -> "Saved Studies"
            "basic" -> "Basic"
            "scientific" -> "Scientific"
            "equations" -> "Equations"
            "matrix" -> "Matrix"
            "graphing" -> "Graphing"
            "tutor" -> "Tutor"
            "solver" -> "Solver"
            "history" -> "History"
            "settings" -> "Settings"
            "appearance" -> "Appearance"
            "theme" -> "Theme Style"
            "font" -> "Font Style"
            "language" -> "App Language"
            "engine_config" -> "Engine Configuration"
            "decimal_precision" -> "Decimal Precision"
            "haptic_feedback" -> "Haptic Vibrations"
            "auto_save_history" -> "Auto-save Calculation History"
            "sound_effects" -> "Play Clicks Sound Effect"
            "difficulty_level" -> "Math Learning Grade"
            "clear_all" -> "Clear Database"
            "confirm_clear_history" -> "Are you sure you want to permanently clear all history logs?"
            "confirm_clear_notes" -> "Are you sure you want to permanently clear all saved study notes?"
            "yes" -> "Yes"
            "no" -> "No"
            "about" -> "About App"
            "app_version" -> "App Version"
            "developed_by" -> "Developed by"
            "contact_email" -> "Contact support"
            "feedback_prompt" -> "Submit feedback"
            "save" -> "Save"
            "close" -> "Close"
            "enter_expression" -> "Enter expression"
            "result" -> "Result"
            "calculate" -> "Calculate"
            "error" -> "Error"
            "nav_calculator" -> "Calculator"
            "nav_advanced" -> "Advanced"
            "nav_ai_tutor" -> "AI Tutor"
            "nav_saved" -> "Saved"
            else -> key
        }
    }
}

// --- APP GLOBAL FONTS HELPER ---
fun getTypography(selectedFont: String): Typography {
    val fontFamily = when (selectedFont) {
        "Developer Mono" -> FontFamily.Monospace
        "Display Bold" -> FontFamily.Serif
        "Playful Comfort" -> FontFamily.SansSerif
        else -> FontFamily.Default
    }
    
    return Typography(
        displayLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
        displayMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
        displaySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
        headlineLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
        headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
        headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold),
        titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold),
        titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold),
        titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
        bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal),
        bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal),
        bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal),
        labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
        labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
        labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium)
    )
}

// --- SETTINGS DIALOG DIALOG OVERLAY ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    viewModel: CalculatorViewModel,
    isDark: Boolean,
    selectedLanguage: String
) {
    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
    val selectedFont by viewModel.selectedFont.collectAsStateWithLifecycle()
    val decimalPrecision by viewModel.decimalPrecision.collectAsStateWithLifecycle()
    val hapticFeedbackEnabled by viewModel.hapticFeedbackEnabled.collectAsStateWithLifecycle()
    val autoSaveHistoryEnabled by viewModel.autoSaveHistoryEnabled.collectAsStateWithLifecycle()
    val soundEffectsEnabled by viewModel.soundEffectsEnabled.collectAsStateWithLifecycle()
    val mathDifficultyLevel by viewModel.mathDifficultyLevel.collectAsStateWithLifecycle()

    var showConfirmClearHistory by remember { mutableStateOf(false) }
    var showConfirmClearNotes by remember { mutableStateOf(false) }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = { viewModel.closeSettings() }
    ) {
        val bgBrush = if (isDark) {
            Brush.verticalGradient(listOf(Color(0xFF1E193C), Color(0xFF140F2D)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF1EEF8)))
        }

        val textPrimaryColor = if (isDark) Color(0xFFE2E0EC) else Color(0xFF1D1B20)
        val textSecondaryColor = if (isDark) Color(0xFFAFA9C7) else Color(0xFF49454F)
        val dividerColor = if (isDark) Color(0xFF322B55) else Color(0xFFEADDFF)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .testTag("settings_dialog"),
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 8.dp,
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgBrush)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    // Title Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings Icon",
                                tint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = getTranslation("settings", selectedLanguage),
                                style = MaterialTheme.typography.titleLarge,
                                color = textPrimaryColor,
                                fontWeight = FontWeight.Black
                            )
                        }

                        IconButton(
                            onClick = { viewModel.closeSettings() },
                            modifier = Modifier.testTag("close_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = textSecondaryColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(color = dividerColor, thickness = 1.dp)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Settings Scrollable list
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // SECTION 1: APPEARANCE
                        item {
                            SettingsSectionHeader(
                                title = getTranslation("appearance", selectedLanguage),
                                icon = Icons.Default.Palette,
                                isDark = isDark
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Theme Selector Options
                            Text(
                                text = getTranslation("theme", selectedLanguage),
                                style = MaterialTheme.typography.titleSmall,
                                color = textSecondaryColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val themes = listOf("Default", "Cosmic Indigo", "Aether Mint", "Warm Sunset", "Slate Mono")
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(themes) { th ->
                                        val isSelected = selectedTheme == th
                                        val thBg = when (th) {
                                            "Cosmic Indigo" -> Color(0xFF00D8F6)
                                            "Aether Mint" -> Color(0xFF34D399)
                                            "Warm Sunset" -> Color(0xFFFBBF24)
                                            "Slate Mono" -> Color(0xFF737373)
                                            else -> Color(0xFF818CF8)
                                        }

                                        ElevatedFilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.updateTheme(th) },
                                            label = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(12.dp)
                                                            .clip(CircleShape)
                                                            .background(thBg)
                                                    )
                                                    Text(th)
                                                }
                                            },
                                            modifier = Modifier.testTag("theme_chip_$th")
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Font Selector Options
                            Text(
                                text = getTranslation("font", selectedLanguage),
                                style = MaterialTheme.typography.titleSmall,
                                color = textSecondaryColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                            )

                            val fonts = listOf("Default", "Playful Comfort", "Developer Mono", "Display Bold")
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                fonts.forEach { f ->
                                    val isSelected = selectedFont == f
                                    val thFontFamily = when (f) {
                                        "Developer Mono" -> FontFamily.Monospace
                                        "Display Bold" -> FontFamily.Serif
                                        "Playful Comfort" -> FontFamily.SansSerif
                                        else -> FontFamily.Default
                                    }

                                    Surface(
                                        onClick = { viewModel.updateFont(f) },
                                        color = if (isSelected) {
                                            if (isDark) Color(0xFF2E2651) else Color(0xFFEADDFF)
                                        } else {
                                            Color.Transparent
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isSelected) {
                                                if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                                            } else {
                                                if (isDark) Color(0xFF2C254C) else Color(0xFFE5DEED)
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("font_option_$f")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = f,
                                                fontFamily = thFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = textPrimaryColor,
                                                fontSize = 14.sp
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // SECTION 2: LANGUAGES
                        item {
                            SettingsSectionHeader(
                                title = getTranslation("language", selectedLanguage),
                                icon = Icons.Default.Translate,
                                isDark = isDark
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            val languages = listOf("English", "Hindi (हिन्दी)", "Spanish", "German", "French")
                            Row(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(languages) { lang ->
                                        val isSelected = selectedLanguage == lang
                                        val flag = when (lang) {
                                            "Hindi (हिन्दी)" -> "🇮🇳"
                                            "Spanish" -> "🇪🇸"
                                            "German" -> "🇩🇪"
                                            "French" -> "🇫🇷"
                                            else -> "🇺🇸"
                                        }
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.updateLanguage(lang) },
                                            label = { Text("$flag $lang") },
                                            modifier = Modifier.testTag("lang_chip_$lang")
                                        )
                                    }
                                }
                            }
                        }

                        // SECTION 3: CALCULATION ENGINE CONFIG
                        item {
                            SettingsSectionHeader(
                                title = getTranslation("engine_config", selectedLanguage),
                                icon = Icons.Default.Build,
                                isDark = isDark
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Slide Parameter - Decimal Precision
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = getTranslation("decimal_precision", selectedLanguage),
                                        color = textPrimaryColor,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "$decimalPrecision digits",
                                        color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                                        fontWeight = FontWeight.Black,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                Slider(
                                    value = decimalPrecision.toFloat(),
                                    onValueChange = { viewModel.updatePrecision(it.toInt()) },
                                    valueRange = 1f..8f,
                                    steps = 6,
                                    colors = SliderDefaults.colors(
                                        thumbColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                                        activeTrackColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                                        inactiveTrackColor = if (isDark) Color(0xFF2C254C) else Color(0xFFE5DEED)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("precision_slider")
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Toggles List
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Haptics
                                SettingsToggleRow(
                                    title = getTranslation("haptic_feedback", selectedLanguage),
                                    checked = hapticFeedbackEnabled,
                                    onCheckedChange = { viewModel.updateHapticFeedback(it) },
                                    isDark = isDark,
                                    tag = "toggle_haptic"
                                )

                                // Auto-Save calculation History
                                SettingsToggleRow(
                                    title = getTranslation("auto_save_history", selectedLanguage),
                                    checked = autoSaveHistoryEnabled,
                                    onCheckedChange = { viewModel.updateAutoSaveHistory(it) },
                                    isDark = isDark,
                                    tag = "toggle_auto_save"
                                )

                                // Sound Effects
                                SettingsToggleRow(
                                    title = getTranslation("sound_effects", selectedLanguage),
                                    checked = soundEffectsEnabled,
                                    onCheckedChange = { viewModel.updateSoundEffects(it) },
                                    isDark = isDark,
                                    tag = "toggle_sound_effects"
                                )
                            }
                        }

                        // SECTION 4: LESSON DIFFICULTY PREFERENCE
                        item {
                            SettingsSectionHeader(
                                title = getTranslation("difficulty_level", selectedLanguage),
                                icon = Icons.Default.Book,
                                isDark = isDark
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            val levels = listOf("Primary School", "High School", "University")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                levels.forEach { lvl ->
                                    val isSelected = mathDifficultyLevel == lvl
                                    val itemBg = if (isSelected) {
                                        if (isDark) Color(0xFF32285E) else Color(0xFFE0D8F5)
                                    } else {
                                        Color.Transparent
                                    }
                                    val itemBorderColor = if (isSelected) {
                                        if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                                    } else {
                                        if (isDark) Color(0xFF2C244F) else Color(0xFFE5DEED)
                                    }

                                    Surface(
                                        onClick = { viewModel.updateMathDifficulty(lvl) },
                                        color = itemBg,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, itemBorderColor),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 3.dp)
                                            .testTag("diff_option_$lvl")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (lvl == "University") "College" else lvl.replace(" School", ""),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = textPrimaryColor
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // SECTION 5: UTILITY DATA RESET (DANGEROUS ZONE)
                        item {
                            SettingsSectionHeader(
                                title = getTranslation("clear_all", selectedLanguage),
                                icon = Icons.Default.DeleteForever,
                                isDark = isDark,
                                iconColor = Color(0xFFEF4444)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showConfirmClearHistory = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFFECEF),
                                        contentColor = Color(0xFFEF4444)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("clear_history_btn")
                                ) {
                                    Text(
                                        text = "Reset History",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Button(
                                    onClick = { showConfirmClearNotes = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFFECEF),
                                        contentColor = Color(0xFFEF4444)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("clear_notes_btn")
                                ) {
                                    Text(
                                        text = "Reset Studies",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // SECTION 6: ABOUT THE APP PLATFORM
                        item {
                            SettingsSectionHeader(
                                title = getTranslation("about", selectedLanguage),
                                icon = Icons.Default.Info,
                                isDark = isDark
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                color = if (isDark) Color(0xFF201B3A) else Color(0xFFFBF8FF),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, if (isDark) Color(0xFF2F2856) else Color(0xFFECE5F4)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AboutInfoRow(
                                        label = getTranslation("app_version", selectedLanguage),
                                        value = "2.1.0-Aura",
                                        isDark = isDark
                                    )
                                    AboutInfoRow(
                                        label = getTranslation("developed_by", selectedLanguage),
                                        value = "Student Companion AI Project",
                                        isDark = isDark
                                    )
                                    AboutInfoRow(
                                        label = getTranslation("contact_email", selectedLanguage),
                                        value = "codedbymayank@gmail.com",
                                        isDark = isDark
                                    )

                                    HorizontalDivider(
                                        color = if (isDark) Color(0xFF2D2453) else Color(0xFFF1E9F7),
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )

                                    Text(
                                        text = "Designed beautifully with Material Design 3 guidelines to provide a fully robust, smart offline tutoring environment for STEM students globally.",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 10.sSp,
                                        color = textSecondaryColor,
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Confirm Clear History Dialog
                if (showConfirmClearHistory) {
                    AlertDialog(
                        onDismissRequest = { showConfirmClearHistory = false },
                        title = { Text("Reset History Logs") },
                        text = { Text(getTranslation("confirm_clear_history", selectedLanguage)) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    viewModel.clearAllHistory()
                                    showConfirmClearHistory = false
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFEF4444))
                            ) {
                                Text(getTranslation("yes", selectedLanguage))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showConfirmClearHistory = false }) {
                                Text(getTranslation("no", selectedLanguage))
                            }
                        },
                        modifier = Modifier.testTag("confirm_clear_history_alert")
                    )
                }

                // Confirm Clear Notes Dialog
                if (showConfirmClearNotes) {
                    AlertDialog(
                        onDismissRequest = { showConfirmClearNotes = false },
                        title = { Text("Reset Saved Studies") },
                        text = { Text(getTranslation("confirm_clear_notes", selectedLanguage)) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    viewModel.clearAllStudyNotes()
                                    showConfirmClearNotes = false
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFEF4444))
                            ) {
                                Text(getTranslation("yes", selectedLanguage))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showConfirmClearNotes = false }) {
                                Text(getTranslation("no", selectedLanguage))
                            }
                        },
                        modifier = Modifier.testTag("confirm_clear_notes_alert")
                    )
                }
            }
        }
    }
}

// Support Font scaling manually in about note
private val Int.sSp: TextUnit get() = sp

@Composable
fun SettingsSectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isDark: Boolean,
    iconColor: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor ?: (if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)),
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isDark) Color(0xFFE2E0EC) else Color(0xFF1D1B20)
        )
    }
}

@Composable
fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isDark: Boolean,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = if (isDark) Color(0xFFE2E0EC) else Color(0xFF1D1B20),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                checkedTrackColor = if (isDark) Color(0xFF383060) else Color(0xFFEADDFF),
                uncheckedThumbColor = if (isDark) Color(0xFF9CA3AF) else Color(0xFF4B5563),
                uncheckedTrackColor = if (isDark) Color(0xFF1F1B35) else Color(0xFFF3EEFA)
            ),
            modifier = Modifier.testTag(tag + "_switch")
        )
    }
}

@Composable
fun AboutInfoRow(
    label: String,
    value: String,
    isDark: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            color = if (isDark) Color(0xFFAFA9C7) else Color(0xFF49454F),
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = if (isDark) Color(0xFFE2E0EC) else Color(0xFF1D1B20),
            fontWeight = FontWeight.Bold
        )
    }
}

// --- SCREEN 1: THE PRIMARY CALCULATOR ---
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    isDark: Boolean,
    cardColor: Color,
    textPrimary: Color
) {
    val expression by viewModel.expression.collectAsStateWithLifecycle()
    val result by viewModel.result.collectAsStateWithLifecycle()
    val subMode by viewModel.calculatorSubMode.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEffectsEnabled.collectAsStateWithLifecycle()
    val hapticEnabled by viewModel.hapticFeedbackEnabled.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // App header
        AppHeader(
            title = getTranslation("app_title", selectedLanguage),
            isDark = isDark,
            textPrimary = textPrimary,
            onSettingsClick = { viewModel.openSettings() }
        )

        // Submode dynamic pills selector
        Row(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SubModePill(
                label = getTranslation("basic", selectedLanguage),
                isSelected = subMode == "BASIC",
                onClick = { viewModel.selectCalculatorSubMode("BASIC") },
                isDark = isDark
            )
            SubModePill(
                label = getTranslation("scientific", selectedLanguage),
                isSelected = subMode == "SCIENTIFIC",
                onClick = { viewModel.selectCalculatorSubMode("SCIENTIFIC") },
                isDark = isDark
            )
        }

        Spacer(modifier = Modifier.height(if (subMode == "SCIENTIFIC") 6.dp else 12.dp))

        // Digital math monitor card screen with top tips warning bubble
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = if (subMode == "SCIENTIFIC") 8.dp else 16.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (subMode == "SCIENTIFIC") 12.dp else 20.dp)
            ) {
                // Vibrant AI suggestion tips bubble (Only shown in BASIC mode to save precious vertical space in SCIENTIFIC mode)
                if (subMode == "BASIC") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) Color(0xFF1B163B) else Color(0xFFEEF2FF))
                            .border(1.dp, if (isDark) Color(0xFF2C2456) else Color(0xFFE0E7FF), RoundedCornerShape(16.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "Tips",
                                tint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (selectedLanguage == "Hindi (हिन्दी)") "सुझाव: चरण-दर-चरण ट्यूशन के लिए 'एआई गुरु' दबाएं!" else "Tip: Tap 'AI Tutor' tab anytime to get step-by-step tutoring!",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF3730A3)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Expression display
                Text(
                    text = expression.ifEmpty { "0" },
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Light,
                        color = textPrimary,
                        textAlign = TextAlign.End,
                        fontFamily = FontFamily.Monospace
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculator_expression")
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                // Calculated Result display
                AnimatedVisibility(
                    visible = result.isNotEmpty(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Text(
                        text = result,
                        style = TextStyle(
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                            textAlign = TextAlign.End,
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculator_result")
                    )
                }
            }
        }

        // Grids of beautifully rounded interactive buttons
        val buttons = remember(subMode) {
            if (subMode == "BASIC") {
                listOf(
                    listOf("C", "⌫", "%", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "-"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "(", ")"),
                    listOf("=")
                )
            } else {
                listOf(
                    listOf("sin", "cos", "tan", "ln"),
                    listOf("asin", "acos", "atan", "log"),
                    listOf("π", "e", "^", "√"),
                    listOf("C", "⌫", "!", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "-"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "(", ")"),
                    listOf("=")
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (subMode == "SCIENTIFIC") 4.dp else 8.dp)
        ) {
            buttons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (subMode == "SCIENTIFIC") 4.dp else 8.dp)
                ) {
                    row.forEach { char ->
                        val isSingleFullWidth = row.size == 1
                        CalculatorButton(
                            char = char,
                            onClick = { viewModel.onCalculatorButtonClick(char) },
                            isDark = isDark,
                            hapticEnabled = hapticEnabled,
                            soundEnabled = soundEnabled,
                            isScientific = subMode == "SCIENTIFIC",
                            modifier = Modifier
                                .weight(if (isSingleFullWidth) 1f else 1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubModePill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    isDark: Boolean
) {
    val containerColor = if (isSelected) {
        if (isDark) Color(0xFFD0BCFF) else Color(0xFF21005D)
    } else {
        Color.Transparent
    }
    val contentColor = if (isSelected) {
        if (isDark) Color(0xFF21005D) else Color(0xFFFFFFFF)
    } else {
        if (isDark) Color(0xFFCABCDD) else Color(0xFF49454F)
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = contentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CalculatorButton(
    char: String,
    onClick: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    hapticEnabled: Boolean = true,
    soundEnabled: Boolean = false,
    isScientific: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    val specialOperators = listOf("+", "-", "×", "÷", "()", "(", ")")
    val mathFunctions = listOf("sin", "cos", "tan", "asin", "acos", "atan", "log", "ln", "^", "√", "!")
    val destructiveButtons = listOf("C", "⌫", "%")

    val (bgColor, contentColor) = when {
        char == "=" -> {
            val bg = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
            val fg = if (isDark) Color(0xFF0F0C20) else Color(0xFFFFFFFF)
            Pair(bg, fg)
        }
        destructiveButtons.contains(char) -> {
            val bg = if (isDark) Color(0xFF3D213B) else Color(0xFFFEF7FF)
            val fg = if (isDark) Color(0xFFFDA4AF) else Color(0xFFF43F5E)
            Pair(bg, fg)
        }
        specialOperators.contains(char) || mathFunctions.contains(char) -> {
            val bg = if (isDark) Color(0xFF2A2355) else Color(0xFFF3EDF7)
            val fg = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
            Pair(bg, fg)
        }
        else -> {
            // Numbers or .
            val bg = if (isDark) Color(0xFF1C1834) else Color(0xFFFEF7FF)
            val fg = if (isDark) Color(0xFFE2E0EC) else Color(0xFF1D1B20)
            Pair(bg, fg)
        }
    }

    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedScale by animateFloatAsState(if (isPressed) 0.90f else 1.0f, label = "ButtonScale")

    Surface(
        onClick = {
            if (hapticEnabled) {
                try {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                } catch (e: Exception) {
                    // Suppress platform exceptions if haptics are not supported
                }
            }
            if (soundEnabled) {
                try {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                } catch (e: Exception) {
                    // Suppress platform exceptions if view is unattached or sound unavailable
                }
            }
            onClick()
        },
        color = bgColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(if (isScientific) 16.dp else 24.dp), // More playful and fitted rounded keys
        interactionSource = interactionSource,
        modifier = modifier
            .graphicsLayer(scaleX = animatedScale, scaleY = animatedScale)
            .height(
                if (char == "=") {
                    if (isScientific) 42.dp else 56.dp
                } else {
                    val isSciFunc = isScientific && (mathFunctions.contains(char) || char == "π" || char == "e")
                    if (isSciFunc) 32.dp else if (isScientific) 36.dp else 48.dp
                }
            )
            .testTag("btn_$char")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = char,
                fontSize = if (char.length > 2) (if (isScientific) 11.sp else 13.sp) else (if (isScientific) 15.sp else 18.sp),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}


// --- SCREEN 2: ADVANCED CALCULATORS (EQUATIONS, MATRICES, GRAPHING) ---
@Composable
fun AdvancedScreen(
    viewModel: CalculatorViewModel,
    isDark: Boolean,
    cardColor: Color,
    textPrimary: Color
) {
    val subTab by viewModel.advancedSubTab.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        AppHeader(
            title = getTranslation("advanced_solvers", selectedLanguage),
            isDark = isDark,
            textPrimary = textPrimary,
            onSettingsClick = { viewModel.openSettings() }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Three-way sub-tab selectors
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SubModePillFullWidth(
                    label = getTranslation("equations", selectedLanguage),
                    isSelected = subTab == "equations",
                    onClick = { viewModel.selectAdvancedSubTab("equations") },
                    isDark = isDark
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                SubModePillFullWidth(
                    label = getTranslation("matrix", selectedLanguage),
                    isSelected = subTab == "matrix",
                    onClick = { viewModel.selectAdvancedSubTab("matrix") },
                    isDark = isDark
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                SubModePillFullWidth(
                    label = getTranslation("graphing", selectedLanguage),
                    isSelected = subTab == "graphing",
                    onClick = { viewModel.selectAdvancedSubTab("graphing") },
                    isDark = isDark
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamic views
        when (subTab) {
            "equations" -> EquationSolverView(viewModel = viewModel, isDark = isDark, cardColor = cardColor)
            "matrix" -> MatrixSolverView(viewModel = viewModel, isDark = isDark, cardColor = cardColor)
            "graphing" -> GraphingView(viewModel = viewModel, isDark = isDark, cardColor = cardColor)
        }
    }
}

@Composable
fun SubModePillFullWidth(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    isDark: Boolean
) {
    val containerColor = if (isSelected) {
        if (isDark) Color(0xFFD0BCFF) else Color(0xFF21005D)
    } else {
        Color.Transparent
    }
    val contentColor = if (isSelected) {
        if (isDark) Color(0xFF21005D) else Color(0xFFFFFFFF)
    } else {
        if (isDark) Color(0xFFCABCDD) else Color(0xFF49454F)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(containerColor)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = contentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun EquationSolverView(
    viewModel: CalculatorViewModel,
    isDark: Boolean,
    cardColor: Color
) {
    val textPrimary = if (isDark) Color(0xFFE2E0EC) else Color(0xFF1D1B20)
    val eqA by viewModel.eqA.collectAsStateWithLifecycle()
    val eqB by viewModel.eqB.collectAsStateWithLifecycle()
    val eqC by viewModel.eqC.collectAsStateWithLifecycle()
    val isQuad by viewModel.isQuadratic.collectAsStateWithLifecycle()

    val roots by viewModel.eqSolutionRoots.collectAsStateWithLifecycle()
    val steps by viewModel.eqSolutionSteps.collectAsStateWithLifecycle()

    val kbController = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Mode switcher inside Equation Tab (Linear vs Quadratic)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF1C1834) else Color(0xFFEADDFF).copy(alpha = 0.3f))
                        .padding(4.dp)
                ) {
                    val activeBg = if (isDark) Color(0xFFD0BCFF) else Color(0xFF21005D)
                    val activeFg = if (isDark) Color(0xFF21005D) else Color(0xFFFFFFFF)
                    val inactiveFg = if (isDark) Color(0xFFCABCDD) else Color(0xFF49454F)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!isQuad) activeBg else Color.Transparent)
                            .clickable { viewModel.isQuadratic.value = false }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text("Linear (ax + b = 0)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (!isQuad) activeFg else inactiveFg)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isQuad) activeBg else Color.Transparent)
                            .clickable { viewModel.isQuadratic.value = true }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text("Quadratic (ax² + bx + c = 0)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isQuad) activeFg else inactiveFg)
                    }
                }
            }
        }

        item {
            // Structural inputs row
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Enter Coefficients",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = eqA,
                            onValueChange = { viewModel.eqA.value = it },
                            label = { Text("a") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("coef_a"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = eqB,
                            onValueChange = { viewModel.eqB.value = it },
                            label = { Text("b") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("coef_b"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        if (isQuad) {
                            OutlinedTextField(
                                value = eqC,
                                onValueChange = { viewModel.eqC.value = it },
                                label = { Text("c") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("coef_c"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val btnBg = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                    val btnFg = if (isDark) Color(0xFF0F0C20) else Color(0xFFFFFFFF)
                    Button(
                        onClick = {
                            kbController?.hide()
                            viewModel.solveEquation()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = btnBg,
                            contentColor = btnFg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("equation_solve_btn")
                    ) {
                        Text("Solve Offline Step-by-Step", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (roots.isNotEmpty()) {
            item {
                Card(
                     colors = CardDefaults.cardColors(containerColor = cardColor),
                     shape = RoundedCornerShape(20.dp),
                     modifier = Modifier.fillMaxWidth(),
                     border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Solutions (Roots)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            roots.forEachIndexed { idx, root ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isDark) Color(0xFF2A2355) else Color(0xFFF3EDF7))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("x${idx + 1} = $root", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textPrimary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Tutoring Step-by-Step Derivation",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        steps.forEach { step ->
                            Text(
                                text = step,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(vertical = 2.dp),
                                color = textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatrixSolverView(
    viewModel: CalculatorViewModel,
    isDark: Boolean,
    cardColor: Color
) {
    val textPrimary = if (isDark) Color(0xFFE2E0EC) else Color(0xFF1D1B20)
    val a by viewModel.m00.collectAsStateWithLifecycle()
    val b by viewModel.m01.collectAsStateWithLifecycle()
    val c by viewModel.m10.collectAsStateWithLifecycle()
    val d by viewModel.m11.collectAsStateWithLifecycle()

    val matrixRes by viewModel.matrixResult.collectAsStateWithLifecycle()
    val matrixSteps by viewModel.matrixSteps.collectAsStateWithLifecycle()

    val kbController = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "2x2 Matrix Input",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Represent 2x2 Matrix graphically
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(180.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = a,
                                onValueChange = { viewModel.m00.value = it },
                                label = { Text(" m11 ") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("matrix_00"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = b,
                                onValueChange = { viewModel.m01.value = it },
                                label = { Text(" m12 ") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("matrix_01"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = c,
                                onValueChange = { viewModel.m10.value = it },
                                label = { Text(" m21 ") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("matrix_10"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = d,
                                onValueChange = { viewModel.m11.value = it },
                                label = { Text(" m22 ") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("matrix_11"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Operations buttons row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val activeColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                        val activeFg = if (isDark) Color(0xFF0F0C20) else Color(0xFFFFFFFF)

                        Button(
                            onClick = {
                                kbController?.hide()
                                viewModel.solveMatrixDet()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = activeColor, contentColor = activeFg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("matrix_det_btn")
                        ) {
                            Text("Det |A|", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                kbController?.hide()
                                viewModel.solveMatrixInverse()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = activeColor, contentColor = activeFg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("matrix_inv_btn")
                        ) {
                            Text("Inverse", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                kbController?.hide()
                                viewModel.solveMatrixTranspose()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = activeColor, contentColor = activeFg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("matrix_tran_btn")
                        ) {
                            Text("Transpose", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (matrixRes.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Calculation Output",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = matrixRes,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace,
                            color = textPrimary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Derivation Steps",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        matrixSteps.forEach { step ->
                            Text(
                                text = step,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(vertical = 2.dp),
                                color = textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GraphingView(
    viewModel: CalculatorViewModel,
    isDark: Boolean,
    cardColor: Color
) {
    val graphFunc by viewModel.graphFunctionInput.collectAsStateWithLifecycle()
    val kbController = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Plot Function f(x) Offline",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = graphFunc,
                        onValueChange = { viewModel.graphFunctionInput.value = it },
                        placeholder = { Text("e.g. sin(x), x^2, x^3") },
                        label = { Text("f(x) = ") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("graph_function"),
                        singleLine = true,
                        trailingIcon = {
                            if (graphFunc.isNotEmpty()) {
                                IconButton(onClick = { viewModel.graphFunctionInput.value = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Variables: x. Functions: sin, cos, tan, log, ln, ^, √, !.",
                        fontSize = 11.sp,
                        color = if (isDark) Color(0xFF8880A4) else Color(0xFF8F8D9A)
                    )
                }
            }
        }

        item {
            // THE AWESOME GRAPHING CANVAS PLOTTER
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    GraphingCanvasComponent(functionExpr = graphFunc, isDark = isDark)
                }
            }
        }
    }
}

@Composable
fun GraphingCanvasComponent(
    functionExpr: String,
    isDark: Boolean
) {
    val evaluator = remember { MathEvaluator() }
    val lineColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val gridColor = if (isDark) Color(0xFF2A2355) else Color(0xFFEADDFF).copy(alpha = 0.3f)
    val axisColor = if (isDark) Color(0xFF8880A4) else Color(0xFF6F6D7A)

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .testTag("graph_canvas")
    ) {
        val w = size.width
        val h = size.height

        // 1. Draw Cartesian Coordinate plane grids
        // X and Y Math range: -10 to +10
        val minX = -10.0
        val maxX = 10.0
        val minY = -10.0
        val maxY = 10.0

        val rangeX = maxX - minX
        val rangeY = maxY - minY

        // Vertical grid lines
        for (i in -10..10) {
            val mathX = i.toDouble()
            val screenX = ((mathX - minX) / rangeX) * w
            drawLine(
                color = gridColor,
                start = Offset(screenX.toFloat(), 0f),
                end = Offset(screenX.toFloat(), h),
                strokeWidth = 1f
            )

            val mathY = i.toDouble()
            val screenY = h - (((mathY - minY) / rangeY) * h)
            drawLine(
                color = gridColor,
                start = Offset(0f, screenY.toFloat()),
                end = Offset(w, screenY.toFloat()),
                strokeWidth = 1f
            )
        }

        // 2. Draw axes lines
        val screenOriginX = ((0.0 - minX) / rangeX) * w
        val screenOriginY = h - (((0.0 - minY) / rangeY) * h)

        drawLine(
            color = axisColor,
            start = Offset(screenOriginX.toFloat(), 0f),
            end = Offset(screenOriginX.toFloat(), h),
            strokeWidth = 3f
        )
        drawLine(
            color = axisColor,
            start = Offset(0f, screenOriginY.toFloat()),
            end = Offset(w, screenOriginY.toFloat()),
            strokeWidth = 3f
        )

        // 3. Evaluate and Draw curves
        val path = Path()
        var firstPoint = true

        val stepsPoints = 200
        for (step in 0..stepsPoints) {
            val screenX = (step.toFloat() / stepsPoints) * w
            val mathX = minX + (step.toDouble() / stepsPoints) * rangeX

            val mathY = evaluator.evaluateWithX(functionExpr, mathX)
            if (mathY.isFinite() && !mathY.isNaN()) {
                val screenY = h - (((mathY - minY) / rangeY) * h)
                
                // Keep inside canvas bounds gracefully for cleaner drawing
                if (screenY in 0.0..h.toDouble()) {
                    if (firstPoint) {
                        path.moveTo(screenX, screenY.toFloat())
                        firstPoint = false
                    } else {
                        path.lineTo(screenX, screenY.toFloat())
                    }
                } else {
                    firstPoint = true // reset path sequence to prevent strange trailing vertical lines
                }
            } else {
                firstPoint = true
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 6f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )
    }
}


// --- SCREEN 3: STUDENT AI TUTORING ASSISTANT ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    viewModel: CalculatorViewModel,
    isDark: Boolean,
    cardColor: Color,
    textPrimary: Color
) {
    val aiSubTab by viewModel.aiSubTab.collectAsStateWithLifecycle()
    val prompt by viewModel.aiPrompt.collectAsStateWithLifecycle()
    val response by viewModel.aiResult.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()

    val solverEquations by viewModel.solverEquations.collectAsStateWithLifecycle()
    val solverVariables by viewModel.solverVariables.collectAsStateWithLifecycle()
    val solverResult by viewModel.solverResult.collectAsStateWithLifecycle()
    val isSolverLoading by viewModel.isSolverLoading.collectAsStateWithLifecycle()

    val kbController = LocalSoftwareKeyboardController.current

    val suggs = listOf(
        "Factor x² - 5x + 6 step-by-step",
        "Derivative of sin(x) * x²",
        "Calculate integral of 3x² from 0 to 2",
        "Explain how Matrix Determinant is calculated"
    )

    val solverSuggs = listOf(
        Pair("3x + 12 = 36", "x"),
        Pair("x² - 5x + 6 = 0", "x"),
        Pair("2x + y = 10, x - y = 4", "x, y"),
        Pair("3a + 2b = 18, a - b = 1", "a, b")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AppHeader(
                    title = getTranslation("ai_tutor", selectedLanguage),
                    isDark = isDark,
                    textPrimary = textPrimary,
                    onSettingsClick = { viewModel.openSettings() }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Break down complex algebra, calculus, or multi-variable equations.",
                    fontSize = 12.sp,
                    color = if (isDark) Color(0xFF8880A4) else Color(0xFF6F6D7A),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                )
            }
        }

        // Switcher tab
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SubModePillFullWidth(
                        label = getTranslation("tutor", selectedLanguage),
                        isSelected = aiSubTab == "tutor",
                        onClick = { viewModel.selectAiSubTab("tutor") },
                        isDark = isDark
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    SubModePillFullWidth(
                        label = getTranslation("solver", selectedLanguage),
                        isSelected = aiSubTab == "solver",
                        onClick = { viewModel.selectAiSubTab("solver") },
                        isDark = isDark
                    )
                }
            }
        }

        if (aiSubTab == "tutor") {
            // Suggestions block
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Suggested Questions",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggs.forEach { sug ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDark) Color(0xFF2A2355) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                                    .clickable {
                                        kbController?.hide()
                                        viewModel.usePremadeAiPrompt(sug)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = sug,
                                    fontSize = 11.sp,
                                    color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Prompt input area
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = prompt,
                            onValueChange = { viewModel.aiPrompt.value = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .testTag("ai_prompt_input"),
                            placeholder = { Text("How do I evaluate limit as x goes to infinity of (x²+1)/(2x²)? Explain like I'm 15.") },
                            label = { Text("Math Question") },
                            maxLines = 4
                        )

                        val btnBg = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                        val btnFg = if (isDark) Color(0xFF0F0C20) else Color(0xFFFFFFFF)
                        Button(
                            onClick = {
                                kbController?.hide()
                                viewModel.askAiAssistant()
                            },
                            enabled = !isAiLoading && prompt.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = btnBg,
                                contentColor = btnFg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("ai_ask_btn")
                        ) {
                            if (isAiLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                    color = btnFg
                                )
                            } else {
                                Text("Solve with Gemini Tutor", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Response displays
            if (response.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BeautifulMathResultView(
                            rawText = response,
                            isDark = isDark,
                            cardColor = cardColor,
                            textPrimary = textPrimary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDark) Color(0xFF2A2355) else Color(0xFFF3EDF7))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudQueue,
                                contentDescription = "Saves Offline",
                                modifier = Modifier.size(14.dp),
                                tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                            )
                            Text(
                                text = "Saved locally! Re-access anytime offline.",
                                fontSize = 11.sp,
                                color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        } else {
            // Equations solver suggestions block
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Practice Equations",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        solverSuggs.forEach { pair ->
                            val txt = "${pair.first} (find: ${pair.second})"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDark) Color(0xFF2A2355) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                                    .clickable {
                                        kbController?.hide()
                                        viewModel.setSolverEquationAndVariables(pair.first, pair.second)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = txt,
                                    fontSize = 11.sp,
                                    color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Equation solver input area
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Accepts single equations (e.g. 5x + 3 = 18) or multi-variable systems (e.g. x + y = 10, x - y = 2).",
                            fontSize = 11.sp,
                            color = if (isDark) Color(0xFF8880A4) else Color(0xFF6F6D7A)
                        )

                        OutlinedTextField(
                            value = solverEquations,
                            onValueChange = { viewModel.solverEquations.value = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_solver_equations_input"),
                            placeholder = { Text("e.g. 2x + 3y = 12, 3x - y = 7") },
                            label = { Text("Equations") },
                            maxLines = 3
                        )

                        OutlinedTextField(
                            value = solverVariables,
                            onValueChange = { viewModel.solverVariables.value = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_solver_variables_input"),
                            placeholder = { Text("e.g. x, y") },
                            label = { Text("Variables to solve for") },
                            singleLine = true
                        )

                        val btnBg = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                        val btnFg = if (isDark) Color(0xFF0F0C20) else Color(0xFFFFFFFF)
                        Button(
                            onClick = {
                                kbController?.hide()
                                viewModel.solveEquationWithAi()
                            },
                            enabled = !isSolverLoading && solverEquations.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = btnBg,
                                contentColor = btnFg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("ai_solve_equation_btn")
                        ) {
                            if (isSolverLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                    color = btnFg
                                )
                            } else {
                                Text("Solve with Gemini Tutor", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (solverResult.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BeautifulMathResultView(
                            rawText = solverResult,
                            isDark = isDark,
                            cardColor = cardColor,
                            textPrimary = textPrimary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDark) Color(0xFF2A2355) else Color(0xFFF3EDF7))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudQueue,
                                contentDescription = "Saves Offline",
                                modifier = Modifier.size(14.dp),
                                tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                            )
                            Text(
                                text = "Saved locally! Re-access anytime offline.",
                                fontSize = 11.sp,
                                color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 4: OFFLINE LOCAL SAVED NOTES AND HISTORY ---
@Composable
fun HistoryScreen(
    viewModel: CalculatorViewModel,
    isDark: Boolean,
    cardColor: Color,
    textPrimary: Color
) {
    val history by viewModel.historyList.collectAsStateWithLifecycle()
    val notes by viewModel.studyNotesList.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()

    var activeSubHistory by remember { mutableStateOf("notes") } // "notes" or "calculations"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        AppHeader(
            title = getTranslation("saved_studies", selectedLanguage),
            isDark = isDark,
            textPrimary = textPrimary,
            onSettingsClick = { viewModel.openSettings() }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // History switcher tab
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                val notesLabel = when (selectedLanguage) {
                    "Hindi (हिन्दी)" -> "एआई नोट्स (${notes.size})"
                    "Spanish" -> "Notas IA (${notes.size})"
                    "German" -> "KI Notizen (${notes.size})"
                    "French" -> "Notes d'IA (${notes.size})"
                    else -> "AI Notes (${notes.size})"
                }
                SubModePillFullWidth(
                    label = notesLabel,
                    isSelected = activeSubHistory == "notes",
                    onClick = { activeSubHistory = "notes" },
                    isDark = isDark
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                val calcsLabel = when (selectedLanguage) {
                    "Hindi (हिन्दी)" -> "गणना इतिहास (${history.size})"
                    "Spanish" -> "Cálculos (${history.size})"
                    "German" -> "Rechnungen (${history.size})"
                    "French" -> "Calculs (${history.size})"
                    else -> "Calculations (${history.size})"
                }
                SubModePillFullWidth(
                    label = calcsLabel,
                    isSelected = activeSubHistory == "calculations",
                    onClick = { activeSubHistory = "calculations" },
                    isDark = isDark
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeSubHistory == "notes") {
            if (notes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Empty Notes",
                            tint = if (isDark) Color(0xFF433E55) else Color(0xFFD3CBE0),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No saved tutor sessions.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                        )
                        Text(
                            text = "Ask questions in AI Tutor to persist notes offline.",
                            fontSize = 12.sp,
                            color = if (isDark) Color(0xFF8880A4) else Color(0xFF8F8D9A)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { viewModel.clearAllStudyNotes() },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFF87171))
                    ) {
                        Text("Clear All Notes", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notes, key = { it.id }) { note ->
                        StudyNoteItemView(note = note, isDark = isDark, cardColor = cardColor, textPrimary = textPrimary, onDelete = {
                            viewModel.deleteStudyNote(note.id)
                        })
                    }
                }
            }
        } else {
            if (history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = "Empty History",
                            tint = if (isDark) Color(0xFF433E55) else Color(0xFFD3CBE0),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No calculations recorded.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { viewModel.clearAllHistory() },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFF87171))
                    ) {
                        Text("Clear Logs", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(history, key = { it.id }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.expression,
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF6F6D7A)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "= ${item.result}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isDark) Color(0xFF2A2355) else Color(0xFFF3EDF7))
                                        .clickable { viewModel.deleteHistoryItem(item.id) }
                                        .padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                                        modifier = Modifier.size(16.dp)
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
fun StudyNoteItemView(
    note: AiStudyNote,
    isDark: Boolean,
    cardColor: Color,
    textPrimary: Color,
    onDelete: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Study Title",
                        tint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = note.topic,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Note",
                            tint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = note.prompt,
                fontSize = 11.sp,
                color = if (isDark) Color(0xFF8880A4) else Color(0xFF8F8D9A)
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))
                    BeautifulMathResultView(
                        rawText = note.response,
                        isDark = isDark,
                        cardColor = cardColor,
                        textPrimary = textPrimary,
                        isSavedNote = true
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable FlowRowScope.() -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = content
    )
}

// --- HIGH FIDELITY RICH MATH TUTOR EXPLANATION RENDERERS ---

data class ParsedMathResponse(
    val conceptOverview: String,
    val steps: List<String>,
    val finalAnswer: String,
    val rawText: String
)

fun parseMathResponse(rawText: String): ParsedMathResponse {
    try {
        var concept = ""
        val steps = mutableListOf<String>()
        var finalAns = ""

        val normalized = rawText.replace("\r\n", "\n")
        if (!normalized.contains("###")) {
            return ParsedMathResponse("", emptyList(), "", rawText)
        }

        val sections = normalized.split("###")
        for (sec in sections) {
            val trimmed = sec.trim()
            if (trimmed.isEmpty()) continue

            val lines = trimmed.split("\n")
            val encabezado = lines.firstOrNull()?.trim()?.uppercase() ?: ""
            val body = lines.drop(1).joinToString("\n").trim()

            if (encabezado.contains("CONCEPT") || encabezado.contains("OVERVIEW")) {
                concept = body
            } else if (encabezado.contains("STEP") || encabezado.contains("SOLUTION") || encabezado.contains("DERIVATION")) {
                // Split by lines starting with Step, or look for step markers
                val stepBlocks = body.split(Regex("(?=(?i)Step \\d+|(?i)Step [ivx]+)"))
                for (sb in stepBlocks) {
                    val tsb = sb.trim()
                    if (tsb.isNotEmpty()) {
                        steps.add(tsb)
                    }
                }
            } else if (encabezado.contains("FINAL") || encabezado.contains("ANSWER") || encabezado.contains("RESULT")) {
                finalAns = body
            }
        }

        if (concept.isEmpty() && steps.isEmpty() && finalAns.isEmpty()) {
            return ParsedMathResponse("", emptyList(), "", rawText)
        }

        // Filter secondary spacing
        val filteredSteps = steps.map { it.replace(Regex("^- "), "").trim() }.filter { it.isNotEmpty() }
        return ParsedMathResponse(concept, filteredSteps, finalAns, "")
    } catch (e: Exception) {
        return ParsedMathResponse("", emptyList(), "", rawText)
    }
}

@Composable
fun ParsedMarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = 22.sp,
    isDark: Boolean = true
) {
    val annotatedString = remember(text, isDark) {
        try {
            buildAnnotatedString {
                val parts = text.split("**")
                for (i in parts.indices) {
                    val part = parts[i]
                    if (i % 2 == 1) {
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFC7D2FE) else Color(0xFF4338CA)
                            )
                        ) {
                            append(part)
                        }
                    } else {
                        val subParts = part.split("`")
                        for (j in subParts.indices) {
                            val subPart = subParts[j]
                            if (j % 2 == 1) {
                                withStyle(
                                    SpanStyle(
                                        fontFamily = FontFamily.Monospace,
                                        color = if (isDark) Color(0xFF38BDF8) else Color(0xFF0369A1),
                                        background = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append(" $subPart ")
                                }
                            } else {
                                append(subPart)
                            }
                        }
                    }
                }
            }
        } catch (e: java.lang.Exception) {
            AnnotatedString(text)
        }
    }

    Text(
        text = annotatedString,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        lineHeight = lineHeight
    )
}

@Composable
fun BeautifulMathResultView(
    rawText: String,
    isDark: Boolean,
    cardColor: Color,
    textPrimary: Color,
    isSavedNote: Boolean = false
) {
    val clipboardManager = LocalClipboardManager.current
    var hasCopied by remember { mutableStateOf(false) }

    val parsed = remember(rawText) { parseMathResponse(rawText) }

    LaunchedEffect(hasCopied) {
        if (hasCopied) {
            kotlinx.coroutines.delay(2000)
            hasCopied = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (parsed.rawText.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ParsedMarkdownText(
                        text = parsed.rawText,
                        color = textPrimary,
                        isDark = isDark,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            // 💡 Concept Overview
            if (parsed.conceptOverview.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF211B3D) else Color(0xFFF3E8FF)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) Color(0xFF4C3D75) else Color(0xFFD6BCFA)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "Concept Overview",
                                tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Lighthouse Concept Quick-Guide",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
                            )
                        }
                        
                        ParsedMarkdownText(
                            text = parsed.conceptOverview,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = textPrimary,
                            isDark = isDark,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 🛠️ Step-by-Step walkthrough sequence
            if (parsed.steps.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = "Steps Path",
                            tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Walkthrough Solution Path",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                        )
                    }

                    parsed.steps.forEachIndexed { index, stepText ->
                        var displayTitle = "Step ${index + 1}"
                        var displayContent = stepText
                        
                        val firstColon = stepText.indexOf(":")
                        if (firstColon in 1..20) {
                            val prefix = stepText.substring(0, firstColon).trim()
                            val body = stepText.substring(firstColon + 1).trim()
                            
                            if (prefix.lowercase().contains("step")) {
                                displayTitle = prefix
                                displayContent = body
                            }
                        } else {
                            val dotMatch = Regex("^Step \\d+[.:]").find(stepText)
                            if (dotMatch != null) {
                                displayTitle = dotMatch.value.replace(Regex("[.:]"), "").trim()
                                displayContent = stepText.substring(dotMatch.value.length).trim()
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isDark) Color(0xFF2C2541) else Color(0xFFEADDFF).copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isDark) Color(0xFF2A2355) else Color(0xFFEADDFF)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = displayTitle.uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                ParsedMarkdownText(
                                    text = displayContent,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    color = textPrimary,
                                    isDark = isDark,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 🎯 Final Solution banner
            if (parsed.finalAnswer.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF132D28) else Color(0xFFE6FFFA)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (isDark) Color(0xFF10B981) else Color(0xFF34D399)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Success",
                                    tint = if (isDark) Color(0xFF34D399) else Color(0xFF0F766E),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Final Calculated Solution Key",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFF34D399) else Color(0xFF0F766E)
                                )
                            }
                            
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(parsed.finalAnswer))
                                    hasCopied = true
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (hasCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copy solution key",
                                    tint = if (isDark) Color(0xFF34D399) else Color(0xFF0F766E),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isDark) Color(0xFF0D1E1B) else Color(0xFFCCFBED)
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ParsedMarkdownText(
                                text = parsed.finalAnswer,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF34D399) else Color(0xFF047857),
                                isDark = isDark,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }
    }
}

