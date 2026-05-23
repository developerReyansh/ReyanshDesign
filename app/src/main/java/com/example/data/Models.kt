package com.example.data

import org.json.JSONArray
import org.json.JSONObject

// Define Canvas elements
data class CanvasElement(
    val id: String,
    val type: String, // "TEXT", "IMAGE", "VIDEO", "SHAPE", "CLIP"
    val content: String,
    val colorHex: String = "#6200EE",
    val x: Float = 100f,
    val y: Float = 100f,
    val width: Float = 200f,
    val height: Float = 150f,
    val rotation: Float = 0f,
    val fontSize: Float = 18f
) {
    fun toJsonObject(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("type", type)
            put("content", content)
            put("colorHex", colorHex)
            put("x", x.toDouble())
            put("y", y.toDouble())
            put("width", width.toDouble())
            put("height", height.toDouble())
            put("rotation", rotation.toDouble())
            put("fontSize", fontSize.toDouble())
        }
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): CanvasElement {
            return CanvasElement(
                id = obj.getString("id"),
                type = obj.getString("type"),
                content = obj.getString("content"),
                colorHex = obj.optString("colorHex", "#6200EE"),
                x = obj.optDouble("x", 100.0).toFloat(),
                y = obj.optDouble("y", 100.0).toFloat(),
                width = obj.optDouble("width", 200.0).toFloat(),
                height = obj.optDouble("height", 150.0).toFloat(),
                rotation = obj.optDouble("rotation", 0.0).toFloat(),
                fontSize = obj.optDouble("fontSize", 18.0).toFloat()
            )
        }
    }
}

// Convert lists of canvas elements to/from JSON
object CanvasSerializer {
    fun serialize(elements: List<CanvasElement>): String {
        val array = JSONArray()
        elements.forEach { array.put(it.toJsonObject()) }
        return array.toString()
    }

    fun deserialize(json: String): List<CanvasElement> {
        if (json.isBlank()) return emptyList()
        val list = mutableListOf<CanvasElement>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                list.add(CanvasElement.fromJsonObject(array.getJSONObject(i)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}

// Define Docs structure
data class DocData(
    val text: String = "",
    val alignment: String = "LEFT", // "LEFT", "CENTER", "RIGHT"
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val fontSize: Int = 16,
    val fontColorHex: String = "#000000"
) {
    fun toJsonString(): String {
        return JSONObject().apply {
            put("text", text)
            put("alignment", alignment)
            put("isBold", isBold)
            put("isItalic", isItalic)
            put("isUnderline", isUnderline)
            put("fontSize", fontSize)
            put("fontColorHex", fontColorHex)
        }.toString()
    }

    companion object {
        fun fromJsonString(json: String): DocData {
            if (json.isBlank()) return DocData()
            return try {
                val obj = JSONObject(json)
                DocData(
                    text = obj.optString("text", ""),
                    alignment = obj.optString("alignment", "LEFT"),
                    isBold = obj.optBoolean("isBold", false),
                    isItalic = obj.optBoolean("isItalic", false),
                    isUnderline = obj.optBoolean("isUnderline", false),
                    fontSize = obj.optInt("fontSize", 16),
                    fontColorHex = obj.optString("fontColorHex", "#000000")
                )
            } catch (e: Exception) {
                DocData(text = json) // Fallback for raw text stored
            }
        }
    }
}

// Define Sheets Grid cells (Excel alternative)
data class SheetData(
    val cells: Map<String, String> = emptyMap() // Map of A1 => "Hello", B2 => "=SUM(A1:B1)"
) {
    fun toJsonString(): String {
        val obj = JSONObject()
        val cellsObj = JSONObject()
        cells.forEach { (key, value) ->
            cellsObj.put(key, value)
        }
        obj.put("cells", cellsObj)
        return obj.toString()
    }

    companion object {
        fun fromJsonString(json: String): SheetData {
            if (json.isBlank()) return SheetData()
            return try {
                val obj = JSONObject(json)
                val cellsObj = obj.optJSONObject("cells") ?: JSONObject()
                val cellsMap = mutableMapOf<String, String>()
                cellsObj.keys().forEach { key ->
                    cellsMap[key] = cellsObj.getString(key)
                }
                SheetData(cellsMap)
            } catch (e: Exception) {
                SheetData()
            }
        }
    }
}
