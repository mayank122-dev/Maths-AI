package com.example.util

import kotlin.math.sqrt

object EquationSolver {
    data class Solution(
        val roots: List<String>,
        val steps: List<String>
    )

    fun solveLinear(a: Double, b: Double): Solution {
        val steps = mutableListOf<String>()
        steps.add("Step 1: Write down the linear equation form:")
        steps.add("    ${a}x + ($b) = 0")
        
        if (a == 0.0) {
            if (b == 0.0) {
                steps.add("Because a = 0 and b = 0, the equation is 0 = 0.")
                steps.add("Conclusion: Infinitely many solutions.")
                return Solution(listOf("All real numbers"), steps)
            } else {
                steps.add("Because a = 0 but b ≠ 0, the equation states $b = 0, which is incorrect.")
                steps.add("Conclusion: No real solution.")
                return Solution(listOf("No solution"), steps)
            }
        }

        steps.add("Step 2: Subtract constant $b from both sides:")
        steps.add("    ${a}x = -($b)")
        steps.add("    ${a}x = ${-b}")
        
        steps.add("Step 3: Divide both sides by coefficient $a:")
        val x = -b / a
        steps.add("    x = (${-b}) / $a")
        steps.add("    x = $x")
        
        return Solution(listOf(x.toString()), steps)
    }

    fun solveQuadratic(a: Double, b: Double, c: Double): Solution {
        val steps = mutableListOf<String>()
        steps.add("Step 1: Write down the general quadratic equation:")
        steps.add("    (${a})x² + (${b})x + (${c}) = 0")

        if (a == 0.0) {
            steps.add("Since a = 0, this is a linear equation. Solving linearly instead:")
            val linearResult = solveLinear(b, c)
            return Solution(linearResult.roots, steps + linearResult.steps)
        }

        steps.add("Step 2: Identify structural coefficients:")
        steps.add("    a = $a,  b = $b,  c = $c")
        
        steps.add("Step 3: Calculate discriminant (Δ = b² - 4ac):")
        val d = b * b - 4 * a * c
        steps.add("    Δ = ($b)² - 4 * ($a) * ($c)")
        steps.add("    Δ = ${b * b} - ${4 * a * c}")
        steps.add("    Δ = $d")

        return when {
            d > 0 -> {
                steps.add("Since Δ > 0, there are two distinct real root solutions.")
                steps.add("Step 4: Apply democratic quadratic formula:")
                steps.add("    x = [-b ± √Δ] / 2a")
                val rD = sqrt(d)
                steps.add("    x = [-$b ± √$d] / (2 * $a)")
                steps.add("    x = [-$b ± $rD] / ${2 * a}")
                
                val x1 = (-b + rD) / (2 * a)
                val x2 = (-b - rD) / (2 * a)
                
                steps.add("    x₁ = (-$b + $rD) / ${2 * a} = $x1")
                steps.add("    x₂ = (-$b - $rD) / ${2 * a} = $x2")
                
                Solution(listOf(x1.toString(), x2.toString()), steps)
            }
            d == 0.0 -> {
                steps.add("Since Δ = 0, there is exactly one repeated real root.")
                steps.add("Step 4: Apply quadratic formula:")
                steps.add("    x = -b / 2a")
                val x = -b / (2 * a)
                steps.add("    x = -$b / (2 * $a) = $x")
                Solution(listOf(x.toString()), steps)
            }
            else -> {
                steps.add("Since Δ < 0, there are no real solutions (only complex roots).")
                steps.add("Step 4: Write with imaginary unit 'i' where i = √(-1):")
                val rD = sqrt(-d)
                val realPart = -b / (2 * a)
                val imagPart = rD / (2 * a)
                
                val x1Str = "$realPart + ${imagPart}i"
                val x2Str = "$realPart - ${imagPart}i"
                
                steps.add("    x₁ = [-$b + i√${-d}] / ${2 * a} = $x1Str")
                steps.add("    x₂ = [-$b - i√${-d}] / ${2 * a} = $x2Str")
                
                Solution(listOf(x1Str, x2Str), steps)
            }
        }
    }
}

object MatrixSolver {
    fun calculateDeterminant2x2(matrix: Array<DoubleArray>): Double {
        return matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0]
    }

    fun getTranspose2x2(matrix: Array<DoubleArray>): Array<DoubleArray> {
        return arrayOf(
            doubleArrayOf(matrix[0][0], matrix[1][0]),
            doubleArrayOf(matrix[0][1], matrix[1][1])
        )
    }

    fun getInverse2x2(matrix: Array<DoubleArray>): Array<DoubleArray>? {
        val det = calculateDeterminant2x2(matrix)
        if (det == 0.0) return null
        return arrayOf(
            doubleArrayOf(matrix[1][1] / det, -matrix[0][1] / det),
            doubleArrayOf(-matrix[1][0] / det, matrix[0][0] / det)
        )
    }

    // Step descriptions
    fun steps2x2Determinant(m: Array<DoubleArray>): List<String> {
        val steps = mutableListOf<String>()
        steps.add("Determinant of a 2x2 Matrix:")
        steps.add("    | A | = ad - bc")
        steps.add("    a = ${m[0][0]},  b = ${m[0][1]}")
        steps.add("    c = ${m[1][0]},  d = ${m[1][1]}")
        val res = calculateDeterminant2x2(m)
        steps.add("    | A | = (${m[0][0]} * ${m[1][1]}) - (${m[0][1]} * ${m[1][0]})")
        steps.add("    | A | = ${m[0][0] * m[1][1]} - ${m[0][1] * m[1][0]}")
        steps.add("    | A | = $res")
        return steps
    }

    fun steps2x2Inverse(m: Array<DoubleArray>): List<String> {
        val steps = mutableListOf<String>()
        val det = calculateDeterminant2x2(m)
        steps.add("Inverse of a 2x2 Matrix A:")
        steps.add("    A⁻¹ = (1/|A|) * [ d  -b ]")
        steps.add("                    [ -c  a ]")
        steps.add("Step 1: Find determinant |A|:")
        steps.add("    |A| = ${m[0][0]} * ${m[1][1]} - ${m[0][1]} * ${m[1][0]} = $det")
        
        if (det == 0.0) {
            steps.add("Since |A| = 0, the matrix is singular and has NO inverse!")
            return steps
        }

        steps.add("Step 2: Rearrange elements in adjoint matrix:")
        steps.add("    [  ${m[1][1]}  ${-m[0][1]} ]")
        steps.add("    [ ${-m[1][0]}   ${m[0][0]} ]")
        
        steps.add("Step 3: Multiply by 1/|A| (divided by $det):")
        steps.add("    A⁻¹ = \n" +
                  "    [  ${m[1][1] / det}  ${-m[0][1] / det} ]\n" +
                  "    [ ${-m[1][0] / det}  ${m[0][0] / det} ]")
        return steps
    }
}
