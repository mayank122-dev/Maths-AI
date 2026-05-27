package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiApiHelper
import com.example.data.AppDatabase
import com.example.data.AiStudyNote
import com.example.data.CalculationHistory
import com.example.data.CalculatorRepository
import com.example.util.EquationSolver
import com.example.util.MathEvaluator
import com.example.util.MatrixSolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CalculatorRepository
    val historyList: StateFlow<List<CalculationHistory>>
    val studyNotesList: StateFlow<List<AiStudyNote>>

    // --- Persisted Settings Backend ---
    private val sharedPrefs = application.getSharedPreferences("app_settings", android.content.Context.MODE_PRIVATE)

    val selectedTheme = MutableStateFlow(sharedPrefs.getString("selected_theme", "Default") ?: "Default")
    val selectedFont = MutableStateFlow(sharedPrefs.getString("selected_font", "Default") ?: "Default")
    val selectedLanguage = MutableStateFlow(sharedPrefs.getString("selected_language", "English") ?: "English")
    val decimalPrecision = MutableStateFlow(sharedPrefs.getInt("decimal_precision", 4))
    val hapticFeedbackEnabled = MutableStateFlow(sharedPrefs.getBoolean("haptic_feedback", true))
    val autoSaveHistoryEnabled = MutableStateFlow(sharedPrefs.getBoolean("auto_save_history", true))
    val soundEffectsEnabled = MutableStateFlow(sharedPrefs.getBoolean("sound_effects", false))
    val mathDifficultyLevel = MutableStateFlow(sharedPrefs.getString("math_difficulty", "High School") ?: "High School")

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    fun openSettings() {
        _isSettingsOpen.value = true
    }

    fun closeSettings() {
        _isSettingsOpen.value = false
    }

    fun updateTheme(theme: String) {
        selectedTheme.value = theme
        sharedPrefs.edit().putString("selected_theme", theme).apply()
    }

    fun updateFont(font: String) {
        selectedFont.value = font
        sharedPrefs.edit().putString("selected_font", font).apply()
    }

    fun updateLanguage(lang: String) {
        selectedLanguage.value = lang
        sharedPrefs.edit().putString("selected_language", lang).apply()
    }

    fun updatePrecision(prec: Int) {
        decimalPrecision.value = prec
        sharedPrefs.edit().putInt("decimal_precision", prec).apply()
    }

    fun updateHapticFeedback(enabled: Boolean) {
        hapticFeedbackEnabled.value = enabled
        sharedPrefs.edit().putBoolean("haptic_feedback", enabled).apply()
    }

    fun updateAutoSaveHistory(enabled: Boolean) {
        autoSaveHistoryEnabled.value = enabled
        sharedPrefs.edit().putBoolean("auto_save_history", enabled).apply()
    }

    fun updateSoundEffects(enabled: Boolean) {
        soundEffectsEnabled.value = enabled
        sharedPrefs.edit().putBoolean("sound_effects", enabled).apply()
    }

    fun updateMathDifficulty(level: String) {
        mathDifficultyLevel.value = level
        sharedPrefs.edit().putString("math_difficulty", level).apply()
    }

    init {
        val database = AppDatabase.getDatabase(application)
        repository = CalculatorRepository(database.calculationDao(), database.studyNoteDao())
        
        historyList = repository.allHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        studyNotesList = repository.allStudyNotes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // --- Tab states ---
    private val _currentTab = MutableStateFlow("calculator") // "calculator", "advanced", "ai_assistant", "history"
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    fun selectTab(tab: String) {
        _currentTab.value = tab
    }

    // --- Calculator States ---
    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _result = MutableStateFlow("")
    val result: StateFlow<String> = _result.asStateFlow()

    private val _calculatorSubMode = MutableStateFlow("BASIC") // "BASIC", "SCIENTIFIC"
    val calculatorSubMode: StateFlow<String> = _calculatorSubMode.asStateFlow()

    private val evaluator = MathEvaluator()

    fun selectCalculatorSubMode(mode: String) {
        _calculatorSubMode.value = mode
    }

    fun onCalculatorButtonClick(value: String) {
        when (value) {
            "C" -> {
                _expression.value = ""
                _result.value = ""
            }
            "⌫" -> {
                val current = _expression.value
                if (current.isNotEmpty()) {
                    _expression.value = current.dropLast(1)
                }
            }
            "=" -> {
                val expr = _expression.value
                if (expr.isNotEmpty()) {
                    viewModelScope.launch {
                        val computed = evaluator.evaluate(expr)
                        _result.value = computed
                        if (computed != "Error" && computed != "Syntax Error" && computed != "Divide by 0" && computed.isNotEmpty()) {
                            if (autoSaveHistoryEnabled.value) {
                                repository.insertCalculation(
                                    CalculationHistory(
                                        expression = expr,
                                        result = computed,
                                        mode = _calculatorSubMode.value
                                    )
                                )
                            }
                        }
                    }
                }
            }
            "sin", "cos", "tan", "asin", "acos", "atan", "log", "ln" -> {
                _expression.value += "$value("
            }
            "√" -> {
                _expression.value += "√("
            }
            else -> {
                _expression.value += value
            }
        }
    }

    // --- Advanced Active Sub-tab ---
    private val _advancedSubTab = MutableStateFlow("equations") // "equations", "matrix", "graphing"
    val advancedSubTab: StateFlow<String> = _advancedSubTab.asStateFlow()

    fun selectAdvancedSubTab(tab: String) {
        _advancedSubTab.value = tab
    }

    // --- Active Equation States ---
    val eqA = MutableStateFlow("1")
    val eqB = MutableStateFlow("-3")
    val eqC = MutableStateFlow("2")
    val isQuadratic = MutableStateFlow(true) // true for Quadratic, false for Linear

    private val _eqSolutionRoots = MutableStateFlow<List<String>>(emptyList())
    val eqSolutionRoots = _eqSolutionRoots.asStateFlow()

    private val _eqSolutionSteps = MutableStateFlow<List<String>>(emptyList())
    val eqSolutionSteps = _eqSolutionSteps.asStateFlow()

    fun solveEquation() {
        val aVal = eqA.value.toDoubleOrNull() ?: 0.0
        val bVal = eqB.value.toDoubleOrNull() ?: 0.0
        val cVal = eqC.value.toDoubleOrNull() ?: 0.0

        viewModelScope.launch {
            if (isQuadratic.value) {
                val sol = EquationSolver.solveQuadratic(aVal, bVal, cVal)
                _eqSolutionRoots.value = sol.roots
                _eqSolutionSteps.value = sol.steps
                
                if (autoSaveHistoryEnabled.value) {
                    // Add to general calculation history
                    repository.insertCalculation(
                        CalculationHistory(
                            expression = "QuadEq: ${aVal}x² + ${bVal}x + $cVal = 0",
                            result = sol.roots.joinToString(", "),
                            mode = "EQUATION"
                        )
                    )
                }
            } else {
                val sol = EquationSolver.solveLinear(aVal, bVal)
                _eqSolutionRoots.value = sol.roots
                _eqSolutionSteps.value = sol.steps
                
                if (autoSaveHistoryEnabled.value) {
                    repository.insertCalculation(
                        CalculationHistory(
                            expression = "LinEq: ${aVal}x + $bVal = 0",
                            result = sol.roots.joinToString(", "),
                            mode = "EQUATION"
                        )
                    )
                }
            }
        }
    }

    // --- Active Matrix States ---
    val m00 = MutableStateFlow("1")
    val m01 = MutableStateFlow("2")
    val m10 = MutableStateFlow("3")
    val m11 = MutableStateFlow("4")

    private val _matrixResult = MutableStateFlow("")
    val matrixResult = _matrixResult.asStateFlow()

    private val _matrixSteps = MutableStateFlow<List<String>>(emptyList())
    val matrixSteps = _matrixSteps.asStateFlow()

    fun solveMatrixDet() {
        val a = m00.value.toDoubleOrNull() ?: 0.0
        val b = m01.value.toDoubleOrNull() ?: 0.0
        val c = m10.value.toDoubleOrNull() ?: 0.0
        val d = m11.value.toDoubleOrNull() ?: 0.0
        val m = arrayOf(doubleArrayOf(a, b), doubleArrayOf(c, d))

        viewModelScope.launch {
            val det = MatrixSolver.calculateDeterminant2x2(m)
            _matrixResult.value = "Determinant |A| = $det"
            _matrixSteps.value = MatrixSolver.steps2x2Determinant(m)
            
            if (autoSaveHistoryEnabled.value) {
                repository.insertCalculation(
                    CalculationHistory(
                        expression = "Det [ [$a, $b], [$c, $d] ]",
                        result = det.toString(),
                        mode = "MATRIX"
                    )
                )
            }
        }
    }

    fun solveMatrixInverse() {
        val a = m00.value.toDoubleOrNull() ?: 0.0
        val b = m01.value.toDoubleOrNull() ?: 0.0
        val c = m10.value.toDoubleOrNull() ?: 0.0
        val d = m11.value.toDoubleOrNull() ?: 0.0
        val m = arrayOf(doubleArrayOf(a, b), doubleArrayOf(c, d))

        viewModelScope.launch {
            val inv = MatrixSolver.getInverse2x2(m)
            _matrixSteps.value = MatrixSolver.steps2x2Inverse(m)
            if (inv != null) {
                val formatted = "[ [${inv[0][0]}, ${inv[0][1]}], [${inv[1][0]}, ${inv[1][1]}] ]"
                _matrixResult.value = "Inverse A⁻¹: \n$formatted"
                
                if (autoSaveHistoryEnabled.value) {
                    repository.insertCalculation(
                        CalculationHistory(
                            expression = "Inv [ [$a, $b], [$c, $d] ]",
                            result = formatted,
                            mode = "MATRIX"
                        )
                    )
                }
            } else {
                _matrixResult.value = "Singular. No inverse exists."
            }
        }
    }

    fun solveMatrixTranspose() {
        val a = m00.value.toDoubleOrNull() ?: 0.0
        val b = m01.value.toDoubleOrNull() ?: 0.0
        val c = m10.value.toDoubleOrNull() ?: 0.0
        val d = m11.value.toDoubleOrNull() ?: 0.0
        val m = arrayOf(doubleArrayOf(a, b), doubleArrayOf(c, d))

        viewModelScope.launch {
            val trans = MatrixSolver.getTranspose2x2(m)
            val formatted = "[ [${trans[0][0]}, ${trans[0][1]}], [${trans[1][0]}, ${trans[1][1]}] ]"
            _matrixResult.value = "Transpose Aᵀ: \n$formatted"
            _matrixSteps.value = listOf(
                "Matrix Transposition Transposes elements:",
                "    Aᵀ_{i,j} = A_{j,i}",
                "    Original:  [ [$a, $b], [$c, $d] ]",
                "    Swapping b ($b) and c ($c):",
                "    Transposed: $formatted"
            )
            
            if (autoSaveHistoryEnabled.value) {
                repository.insertCalculation(
                    CalculationHistory(
                        expression = "Transp [ [$a, $b], [$c, $d] ]",
                        result = formatted,
                        mode = "MATRIX"
                    )
                )
            }
        }
    }

    // --- Interactive Graphing States ---
    val graphFunctionInput = MutableStateFlow("sin(x)")

    // --- Student AI Assistant States ---
    private val _aiSubTab = MutableStateFlow("tutor") // "tutor", "solver"
    val aiSubTab: StateFlow<String> = _aiSubTab.asStateFlow()

    fun selectAiSubTab(tab: String) {
        _aiSubTab.value = tab
    }

    val aiPrompt = MutableStateFlow("")
    
    private val _aiResult = MutableStateFlow("")
    val aiResult: StateFlow<String> = _aiResult.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Equation Solver specific states
    val solverEquations = MutableStateFlow("")
    val solverVariables = MutableStateFlow("x")

    private val _solverResult = MutableStateFlow("")
    val solverResult: StateFlow<String> = _solverResult.asStateFlow()

    private val _isSolverLoading = MutableStateFlow(false)
    val isSolverLoading: StateFlow<Boolean> = _isSolverLoading.asStateFlow()

    private val geminiHelper = GeminiApiHelper()

    fun askAiAssistant() {
        val prompt = aiPrompt.value.trim()
        if (prompt.isEmpty()) return

        _isAiLoading.value = true
        _aiResult.value = "Analyzing and consulting math tutor AI templates..."

        viewModelScope.launch {
            val result = geminiHelper.explainMathWithAi(prompt)
            _aiResult.value = result
            _isAiLoading.value = false

            // Save tutor note inside local database for offline recall & study!
            if (result.isNotEmpty() && !result.startsWith("Offline or network connection error") && !result.startsWith("Student AI Help key not configured")) {
                val topicName = if (prompt.length > 28) prompt.take(25) + "..." else prompt
                repository.insertStudyNote(
                    AiStudyNote(
                        topic = topicName,
                        prompt = prompt,
                        response = result
                    )
                )
            }
        }
    }

    fun usePremadeAiPrompt(prompt: String) {
        aiPrompt.value = prompt
        askAiAssistant()
    }

    fun solveEquationWithAi() {
        val eq = solverEquations.value.trim()
        val vars = solverVariables.value.trim()
        if (eq.isEmpty()) return

        _isSolverLoading.value = true
        _solverResult.value = "Analyzing equation(s) and deriving step-by-step algebraic steps..."

        viewModelScope.launch {
            val result = geminiHelper.solveEquationWithAi(eq, vars)
            _solverResult.value = result
            _isSolverLoading.value = false

            // Save solver note inside local database for offline study notes recall!
            if (result.isNotEmpty() && !result.startsWith("Offline or network connection error") && !result.startsWith("Student AI Help key not configured")) {
                val topicName = "Solve: " + (if (eq.length > 20) eq.take(17) + "..." else eq)
                repository.insertStudyNote(
                    AiStudyNote(
                        topic = topicName,
                        prompt = "Solve '$eq' for variables '$vars'",
                        response = result
                    )
                )
            }
        }
    }

    fun setSolverEquationAndVariables(eq: String, vars: String) {
        solverEquations.value = eq
        solverVariables.value = vars
        solveEquationWithAi()
    }

    // --- Clear helpers ---
    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearHistory()
        }
    }

    fun deleteStudyNote(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteStudyNote(id)
        }
    }

    fun clearAllStudyNotes() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearStudyNotes()
        }
    }
}
