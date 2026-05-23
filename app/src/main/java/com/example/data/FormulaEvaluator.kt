package com.example.data

import java.util.Locale

object FormulaEvaluator {

    /**
     * Evaluates cell formulas starting with '='.
     * e.g., "=SUM(A1:B2)", "=AVERAGE(C1:C4)", "=A1+B1"
     */
    fun evaluate(formula: String, allCells: Map<String, String>): String {
        if (!formula.startsWith("=")) return formula
        
        val cleanFormula = formula.substring(1).trim().uppercase(Locale.ROOT)
        
        try {
            // Check for SUM
            if (cleanFormula.startsWith("SUM(")) {
                val rangeStr = extractParentheses(cleanFormula, "SUM(")
                val values = getValuesInRange(rangeStr, allCells)
                return values.sum().toString()
            }
            // Check for AVERAGE
            if (cleanFormula.startsWith("AVERAGE(")) {
                val rangeStr = extractParentheses(cleanFormula, "AVERAGE(")
                val values = getValuesInRange(rangeStr, allCells)
                if (values.isEmpty()) return "0"
                return (values.sum() / values.size).toString()
            }
            // Check for MIN
            if (cleanFormula.startsWith("MIN(")) {
                val rangeStr = extractParentheses(cleanFormula, "MIN(")
                val values = getValuesInRange(rangeStr, allCells)
                if (values.isEmpty()) return "0"
                return values.minOrNull().toString()
            }
            // Check for MAX
            if (cleanFormula.startsWith("MAX(")) {
                val rangeStr = extractParentheses(cleanFormula, "MAX(")
                val values = getValuesInRange(rangeStr, allCells)
                if (values.isEmpty()) return "0"
                return values.maxOrNull().toString()
            }

            // Check for simple math formulas like A1+B1 or C2-D2
            if (cleanFormula.contains("+")) {
                val parts = cleanFormula.split("+")
                val left = getCellValue(parts[0].trim(), allCells)
                val right = getCellValue(parts[1].trim(), allCells)
                return (left + right).toString()
            }
            if (cleanFormula.contains("-")) {
                val parts = cleanFormula.split("-")
                val left = getCellValue(parts[0].trim(), allCells)
                val right = getCellValue(parts[1].trim(), allCells)
                return (left - right).toString()
            }
            if (cleanFormula.contains("*")) {
                val parts = cleanFormula.split("*")
                val left = getCellValue(parts[0].trim(), allCells)
                val right = getCellValue(parts[1].trim(), allCells)
                return (left * right).toString()
            }
            if (cleanFormula.contains("/")) {
                val parts = cleanFormula.split("/")
                val left = getCellValue(parts[0].trim(), allCells)
                val right = getCellValue(parts[1].trim(), allCells)
                if (right == 0.0) return "#DIV/0!"
                return (left / right).toString()
            }

            // Single cell reference like =A1
            if (isCellReference(cleanFormula)) {
                return getCellValue(cleanFormula, allCells).toString()
            }

        } catch (e: Exception) {
            return "#VALUE!"
        }
        return "#FORMULA!"
    }

    private fun extractParentheses(formula: String, prefix: String): String {
        return formula.removePrefix(prefix).removeSuffix(")")
    }

    private fun isCellReference(ref: String): Boolean {
        if (ref.isEmpty()) return false
        val col = ref.filter { it.isLetter() }
        val row = ref.filter { it.isDigit() }
        return col.isNotEmpty() && row.isNotEmpty() && col.length == 1
    }

    private fun getCellValue(ref: String, allCells: Map<String, String>): Double {
        val raw = allCells[ref] ?: "0"
        if (raw.startsWith("=")) {
            // Avoid infinite loops, evaluate reference once
            val evaluated = evaluateReferenceOnly(raw, allCells)
            return evaluated.toDoubleOrNull() ?: 0.0
        }
        return raw.toDoubleOrNull() ?: 0.0
    }

    private fun evaluateReferenceOnly(formula: String, allCells: Map<String, String>): String {
        val clean = formula.substring(1).trim().uppercase(Locale.ROOT)
        val rawValue = allCells[clean] ?: "0"
        return if (rawValue.startsWith("=")) "0" else rawValue
    }

    private fun getValuesInRange(rangeStr: String, allCells: Map<String, String>): List<Double> {
        val values = mutableListOf<Double>()
        if (rangeStr.contains(":")) {
            val parts = rangeStr.split(":")
            if (parts.size == 2) {
                val start = parts[0].trim()
                val end = parts[1].trim()
                
                val startCol = start.firstOrNull()?.uppercaseChar() ?: 'A'
                val startRow = start.drop(1).toIntOrNull() ?: 1
                
                val endCol = end.firstOrNull()?.uppercaseChar() ?: 'A'
                val endRow = end.drop(1).toIntOrNull() ?: 1
                
                val colRange = startCol..endCol
                val rowRange = if (startRow <= endRow) startRow..endRow else endRow..startRow
                
                for (col in colRange) {
                    for (row in rowRange) {
                        val cellRef = "$col$row"
                        values.add(getCellValue(cellRef, allCells))
                    }
                }
            }
        } else {
            // Single cell or comma-separated list of cells
            val parts = rangeStr.split(",")
            parts.forEach { part ->
                values.add(getCellValue(part.trim(), allCells))
            }
        }
        return values
    }
}
